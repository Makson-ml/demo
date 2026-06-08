package com.example.demo.service;

import com.example.demo.entity.Payment;
import com.example.demo.entity.Ride;
import com.example.demo.entity.User;
import com.example.demo.exception.BusinessException;
import com.example.demo.repository.PaymentRepository;
import com.example.demo.repository.RideRepository;
import com.example.demo.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class PaymentService {
    private final PaymentRepository paymentRepository;
    private final RideRepository rideRepository;
    private final UserRepository userRepository;

    public PaymentService(PaymentRepository paymentRepository, RideRepository rideRepository, UserRepository userRepository) {
        this.paymentRepository = paymentRepository;
        this.rideRepository = rideRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public Payment payRide(Long rideId, Long userId, String idempotencyKey) {
        return paymentRepository.findByIdempotencyKey(idempotencyKey).orElseGet(() -> createPayment(rideId, userId, idempotencyKey));
    }

    private Payment createPayment(Long rideId, Long userId, String idempotencyKey) {
        Ride ride = rideRepository.findById(rideId).orElseThrow(() -> new EntityNotFoundException("Ride not found"));
        User user = userRepository.findById(userId).orElseThrow(() -> new EntityNotFoundException("User not found"));
        if (!ride.getPassenger().getId().equals(user.getId())) throw new BusinessException("Only passenger can pay this ride");
        if (ride.getPrice() == null) throw new BusinessException("Ride price is not set");
        if (user.getBalance().compareTo(ride.getPrice()) < 0) throw new BusinessException("Insufficient balance");
        user.setBalance(user.getBalance().subtract(ride.getPrice()));
        Payment payment = new Payment();
        payment.setRide(ride);
        payment.setAmount(ride.getPrice());
        payment.setStatus(Payment.STATUS_PAID);
        payment.setIdempotencyKey(idempotencyKey);
        userRepository.save(user);
        Payment saved = paymentRepository.save(payment);
        log.info("Ride paid: rideId={}, userId={}, paymentId={}", rideId, userId, saved.getId());
        return saved;
    }
}
