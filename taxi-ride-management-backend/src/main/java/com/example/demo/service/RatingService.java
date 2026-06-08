package com.example.demo.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class RatingService {
    @Async
    public void recalculateDriverRatingAsync(Long driverId, Double ratingValue) {
        log.info("Driver rating recalculation requested: driverId={}, rating={}", driverId, ratingValue);
    }
}
