package com.example.demo;

import com.example.demo.entity.Ride;
import com.example.demo.entity.User;
import com.example.demo.repository.RideRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.RideService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@SpringBootTest
class RideConcurrencyIT {
    @Container
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("taxi_test")
            .withUsername("taxi_test")
            .withPassword("taxi_test");

    @DynamicPropertySource
    static void postgresProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "validate");
        registry.add("spring.flyway.enabled", () -> "true");
    }

    @Autowired private RideService rideService;
    @Autowired private RideRepository rideRepository;
    @Autowired private UserRepository userRepository;

    @Test
    void twoConcurrentCancellationRequestsOnlyOneShouldWin() throws Exception {
        User passenger = userRepository.findById(1L).orElseThrow();

        Ride ride = new Ride();
        ride.setPassenger(passenger);
        ride.setStatus(Ride.STATUS_PENDING);
        ride.setRequestedClass("COMFORT");
        ride.setFromAddress("Start address");
        ride.setToAddress("Finish address");
        ride.setPickupLatitude(55.755864);
        ride.setPickupLongitude(37.617698);
        ride.setDestinationLatitude(55.751244);
        ride.setDestinationLongitude(37.618423);
        ride.setPrice(new BigDecimal("1000.00"));
        ride.setCreatedAt(LocalDateTime.now().minusMinutes(10));
        Ride savedRide = rideRepository.saveAndFlush(ride);

        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService executorService = Executors.newFixedThreadPool(2);

        CompletableFuture<Object> first = CompletableFuture.supplyAsync(() -> cancelAtSameTime(savedRide.getId(), passenger.getId(), ready, start), executorService);
        CompletableFuture<Object> second = CompletableFuture.supplyAsync(() -> cancelAtSameTime(savedRide.getId(), passenger.getId(), ready, start), executorService);

        ready.await();
        start.countDown();

        Object firstResult = first.join();
        Object secondResult = second.join();

        long successCount = java.util.stream.Stream.of(firstResult, secondResult).filter(Ride.class::isInstance).count();
        long conflictOrBusinessCount = java.util.stream.Stream.of(firstResult, secondResult)
                .filter(result -> result instanceof ObjectOptimisticLockingFailureException || result instanceof RuntimeException)
                .count();

        assertThat(successCount).isEqualTo(1);
        assertThat(conflictOrBusinessCount).isEqualTo(1);
        assertThat(rideRepository.findById(savedRide.getId()).orElseThrow().getStatus()).isEqualTo(Ride.STATUS_CANCELLED);
        executorService.shutdown();
    }

    private Object cancelAtSameTime(Long rideId, Long passengerId, CountDownLatch ready, CountDownLatch start) {
        try {
            ready.countDown();
            start.await();
            return rideService.cancelRide(rideId, passengerId);
        } catch (Exception e) {
            Throwable cause = e;
            while (cause != null) {
                if (cause instanceof ObjectOptimisticLockingFailureException optimisticLockingFailureException) return optimisticLockingFailureException;
                cause = cause.getCause();
            }
            return e;
        }
    }
}
