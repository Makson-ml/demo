package com.example.demo.service;

import com.example.demo.config.TaxiBusinessProperties;
import com.example.demo.dto.CreateRideRequest;
import com.example.demo.dto.RideUpdateRequest;
import com.example.demo.entity.DriverProfile;
import com.example.demo.entity.Payment;
import com.example.demo.entity.Ride;
import com.example.demo.entity.User;
import com.example.demo.exception.BusinessException;
import com.example.demo.repository.DriverRepository;
import com.example.demo.repository.PaymentRepository;
import com.example.demo.repository.RideRepository;
import com.example.demo.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class RideService {
    private final RideRepository rideRepository;
    private final DriverRepository driverRepository;
    private final UserRepository userRepository;
    private final PaymentRepository paymentRepository;
    private final RatingService ratingService;
    private final TaxiBusinessProperties taxiBusinessProperties;

    public RideService(RideRepository rideRepository,
                       DriverRepository driverRepository,
                       UserRepository userRepository,
                       PaymentRepository paymentRepository,
                       RatingService ratingService,
                       TaxiBusinessProperties taxiBusinessProperties) {
        this.rideRepository = rideRepository;
        this.driverRepository = driverRepository;
        this.userRepository = userRepository;
        this.paymentRepository = paymentRepository;
        this.ratingService = ratingService;
        this.taxiBusinessProperties = taxiBusinessProperties;
    }

    @Transactional
    public Ride createRide(CreateRideRequest request) {
        User passenger = userRepository.findById(request.getPassengerId())
                .orElseThrow(() -> new EntityNotFoundException("Passenger not found"));

        Ride ride = new Ride();
        ride.setPassenger(passenger);
        ride.setRequestedClass(request.getRequestedClass());
        ride.setFromAddress(request.getFromAddress());
        ride.setToAddress(request.getToAddress());
        ride.setPickupLatitude(Double.valueOf(request.getPickupLatitude()));
        ride.setPickupLongitude(Double.valueOf(request.getPickupLongitude()));
        ride.setDestinationLatitude(Double.valueOf(request.getDestinationLatitude()));
        ride.setDestinationLongitude(Double.valueOf(request.getDestinationLongitude()));
        ride.setPrice(request.getEstimatedPrice());
        ride.setStatus(Ride.STATUS_PENDING);

        Ride saved = rideRepository.save(ride);
        log.info("Ride created: rideId={}, passengerId={}", saved.getId(), passenger.getId());
        return saved;
    }

    @Transactional
    public Ride assignDriver(Long rideId) {
        Ride ride = getRideById(rideId);
        if (!Ride.STATUS_PENDING.equals(ride.getStatus())) {
            throw new BusinessException("Ride is not available for driver assignment");
        }
        List<DriverProfile> drivers = driverRepository.findAvailableByVehicleClass(ride.getRequestedClass());
        if (drivers.isEmpty()) {
            throw new BusinessException("No available drivers for requested class");
        }
        DriverProfile driver = drivers.get(0);
        driver.setAvailable(false);
        ride.setDriver(driver);
        ride.setStatus(Ride.STATUS_ASSIGNED);
        log.info("Driver assigned: rideId={}, driverId={}", rideId, driver.getId());
        return rideRepository.save(ride);
    }

    @Transactional
    public Ride cancelRide(Long rideId, Long userId) {
        try {
            Ride ride = getRideById(rideId);
            User passenger = ride.getPassenger();

            if (!passenger.getId().equals(userId)) {
                throw new BusinessException("Only passenger can cancel this ride");
            }
            if (!Ride.STATUS_PENDING.equals(ride.getStatus()) && !Ride.STATUS_ASSIGNED.equals(ride.getStatus())) {
                throw new BusinessException("Ride cannot be cancelled in current status");
            }

            Duration sinceCreation = Duration.between(ride.getCreatedAt(), LocalDateTime.now());
            BigDecimal penalty = calculateCancellationPenalty(ride, sinceCreation);

            ride.setStatus(Ride.STATUS_CANCELLED);
            if (ride.getDriver() != null) {
                ride.getDriver().setAvailable(true);
            }

            createCancellationPayment(ride, penalty);
            passenger.setBalance(passenger.getBalance().subtract(penalty));
            userRepository.save(passenger);

            Ride saved = rideRepository.saveAndFlush(ride);
            log.info("Ride cancelled: rideId={}, passengerId={}, penalty={}", rideId, userId, penalty);
            return saved;
        } catch (ObjectOptimisticLockingFailureException e) {
            log.error("Concurrent cancellation conflict: rideId={}, userId={}", rideId, userId, e);
            throw e;
        } catch (OptimisticLockingFailureException e) {
            log.error("Concurrent cancellation conflict: rideId={}, userId={}", rideId, userId, e);
            throw e;
        }
    }

    private BigDecimal calculateCancellationPenalty(Ride ride, Duration sinceCreation) {
        if (sinceCreation.toMinutes() <= taxiBusinessProperties.getCancellationPenaltyMinutes()) {
            return BigDecimal.ZERO;
        }
        if (ride.getPrice() == null) {
            return BigDecimal.ZERO;
        }
        return ride.getPrice().multiply(taxiBusinessProperties.getSurgeMultiplierHigh()).subtract(ride.getPrice());
    }

    private void createCancellationPayment(Ride ride, BigDecimal penalty) {
        Payment payment = new Payment();
        payment.setRide(ride);
        payment.setAmount(penalty);
        payment.setStatus(penalty.signum() > BigDecimal.ZERO.signum() ? Payment.STATUS_PENALTY : Payment.STATUS_NOT_REQUIRED);
        paymentRepository.save(payment);
    }

    public Ride getRideById(Long id) {
        return rideRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Ride not found"));
    }

    @Transactional
    public Ride updateRide(Long id, RideUpdateRequest request) {
        Ride ride = getRideById(id);
        if (request.getStatus() != null) ride.setStatus(request.getStatus());
        if (request.getToAddress() != null) ride.setToAddress(request.getToAddress());
        log.info("Ride updated: rideId={}", id);
        return rideRepository.save(ride);
    }

    @Transactional
    public void deleteRide(Long id) {
        if (!rideRepository.existsById(id)) {
            throw new EntityNotFoundException("Ride not found");
        }
        rideRepository.deleteById(id);
        log.info("Ride deleted: rideId={}", id);
    }

    @Transactional
    public Ride completeRide(Long rideId, Double ratingValue) {
        Ride ride = getRideById(rideId);
        if (!Ride.STATUS_ASSIGNED.equals(ride.getStatus())) {
            throw new BusinessException("Only assigned ride can be completed");
        }
        ride.setStatus(Ride.STATUS_COMPLETED);
        if (ride.getDriver() != null) {
            DriverProfile driver = ride.getDriver();
            driver.setAvailable(true);
            if (ratingValue != null) ratingService.recalculateDriverRatingAsync(driver.getId(), ratingValue);
        }
        log.info("Ride completed: rideId={}", rideId);
        return rideRepository.save(ride);
    }

    public Page<Ride> findAll(String status, String requestedClass, Pageable pageable) {
        return rideRepository.findAllByFilters(status, requestedClass, pageable);
    }
}
