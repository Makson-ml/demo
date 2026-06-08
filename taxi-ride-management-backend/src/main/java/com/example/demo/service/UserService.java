package com.example.demo.service;

import com.example.demo.dto.CreateUserRequest;
import com.example.demo.entity.User;
import com.example.demo.exception.BusinessException;
import com.example.demo.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Slf4j
@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) { this.userRepository = userRepository; }

    @Transactional
    public User create(CreateUserRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("Email already exists");
        }
        User user = new User();
        user.setEmail(request.getEmail());
        user.setPasswordHash("{noop}" + request.getPassword());
        user.setRole(User.Role.valueOf(request.getRole()));
        user.setPhone(request.getPhone());
        user.setBalance(BigDecimal.ZERO);
        User saved = userRepository.save(user);
        log.info("User created: userId={}, email={}", saved.getId(), saved.getEmail());
        return saved;
    }
}
