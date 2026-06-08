package com.example.demo.controller;

import com.example.demo.dto.CreateRideRequest;
import com.example.demo.dto.RideUpdateRequest;
import com.example.demo.entity.Ride;
import com.example.demo.service.RideService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Validated
@RestController
@RequestMapping("/api/rides")
public class RideController {
    private final RideService rideService;
    public RideController(RideService rideService) { this.rideService = rideService; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Ride create(@Valid @RequestBody CreateRideRequest request) { return rideService.createRide(request); }

    @GetMapping
    public Page<Ride> findAll(@RequestParam(required = false) String status,
                              @RequestParam(required = false) String requestedClass,
                              Pageable pageable) {
        return rideService.findAll(status, requestedClass, pageable);
    }

    @GetMapping("/{id}")
    public Ride getById(@PathVariable Long id) { return rideService.getRideById(id); }

    @PutMapping("/{id}")
    public Ride update(@PathVariable Long id, @Valid @RequestBody RideUpdateRequest request) { return rideService.updateRide(id, request); }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { rideService.deleteRide(id); }

    @PostMapping("/{id}/cancel")
    public Ride cancel(@PathVariable Long id, @RequestParam @Positive Long userId) { return rideService.cancelRide(id, userId); }

    @PostMapping("/{id}/assign")
    public Ride assign(@PathVariable Long id) { return rideService.assignDriver(id); }
}
