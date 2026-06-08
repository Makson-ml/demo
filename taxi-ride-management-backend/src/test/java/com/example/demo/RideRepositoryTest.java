package com.example.demo;

import com.example.demo.entity.DriverProfile;
import com.example.demo.entity.Ride;
import com.example.demo.entity.User;
import com.example.demo.entity.Vehicle;
import com.example.demo.repository.DriverRepository;
import com.example.demo.repository.RideRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.VehicleRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class RideRepositoryTest {
    @Autowired private RideRepository rideRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private DriverRepository driverRepository;
    @Autowired private VehicleRepository vehicleRepository;

    @Test
    void findByStatusAndDateRangeAndDriverIdShouldFilterByAllThreeParameters() {
        User passenger = new User();
        passenger.setEmail("repo-passenger@example.com");
        passenger.setPasswordHash("hash");
        passenger.setRole(User.Role.PASSENGER);
        passenger.setBalance(BigDecimal.ZERO);
        passenger.setPhone("+79991112233");
        passenger = userRepository.save(passenger);

        User driverUser = new User();
        driverUser.setEmail("repo-driver@example.com");
        driverUser.setPasswordHash("hash");
        driverUser.setRole(User.Role.DRIVER);
        driverUser.setBalance(BigDecimal.ZERO);
        driverUser.setPhone("+79991112234");
        driverUser = userRepository.save(driverUser);

        Vehicle vehicle = new Vehicle();
        vehicle.setBrand("Toyota");
        vehicle.setModel("Camry");
        vehicle.setLicensePlate("C333CC777");
        vehicle.setComfortClass("COMFORT");
        vehicle = vehicleRepository.save(vehicle);

        DriverProfile driver = new DriverProfile();
        driver.setUser(driverUser);
        driver.setVehicle(vehicle);
        driver.setAvailable(false);
        driver = driverRepository.save(driver);

        LocalDateTime baseTime = LocalDateTime.now();
        Ride matchingRide = buildRide(passenger, driver, Ride.STATUS_ASSIGNED, baseTime, "COMFORT");
        Ride wrongStatusRide = buildRide(passenger, driver, Ride.STATUS_CANCELLED, baseTime, "COMFORT");
        Ride outsideRangeRide = buildRide(passenger, driver, Ride.STATUS_ASSIGNED, baseTime.minusDays(3), "COMFORT");

        rideRepository.saveAll(List.of(matchingRide, wrongStatusRide, outsideRangeRide));
        rideRepository.flush();

        List<Ride> result = rideRepository.findByStatusAndDateRangeAndDriverId(
                Ride.STATUS_ASSIGNED,
                baseTime.minusHours(1),
                baseTime.plusHours(1),
                driver.getId()
        );

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getStatus()).isEqualTo(Ride.STATUS_ASSIGNED);
        assertThat(result.get(0).getDriver().getId()).isEqualTo(driver.getId());
    }

    private Ride buildRide(User passenger, DriverProfile driver, String status, LocalDateTime createdAt, String requestedClass) {
        Ride ride = new Ride();
        ride.setPassenger(passenger);
        ride.setDriver(driver);
        ride.setStatus(status);
        ride.setRequestedClass(requestedClass);
        ride.setFromAddress("Start address");
        ride.setToAddress("Finish address");
        ride.setPickupLatitude(55.755864);
        ride.setPickupLongitude(37.617698);
        ride.setDestinationLatitude(55.751244);
        ride.setDestinationLongitude(37.618423);
        ride.setPrice(new BigDecimal("500.00"));
        ride.setCreatedAt(createdAt);
        return ride;
    }
}
