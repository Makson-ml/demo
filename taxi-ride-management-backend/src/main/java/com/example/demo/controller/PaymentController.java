package com.example.demo.controller;

import com.example.demo.dto.PayRideRequest;
import com.example.demo.entity.Payment;
import com.example.demo.service.PaymentService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Validated
@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    private final PaymentService paymentService;
    public PaymentController(PaymentService paymentService) { this.paymentService = paymentService; }

    @PostMapping("/rides/{rideId}/pay")
    public Payment pay(@PathVariable Long rideId,
                       @RequestHeader("Idempotency-Key") @NotBlank String idempotencyKey,
                       @Valid @RequestBody PayRideRequest request) {
        return paymentService.payRide(rideId, request.getUserId(), idempotencyKey);
    }
}
