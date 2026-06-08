package com.example.demo.service;

import com.example.demo.dto.UpdateTariffRequest;
import com.example.demo.entity.Tariff;
import com.example.demo.repository.TariffRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class TariffService {
    private final TariffRepository tariffRepository;
    public TariffService(TariffRepository tariffRepository) { this.tariffRepository = tariffRepository; }

    @Transactional
    public Tariff update(Long id, UpdateTariffRequest request) {
        Tariff tariff = tariffRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Tariff not found"));
        tariff.setComfortClass(request.getComfortClass());
        tariff.setBaseRate(request.getBaseRate());
        tariff.setPerKmRate(request.getPerKmRate());
        tariff.setPerMinuteRate(request.getPerMinuteRate());
        Tariff saved = tariffRepository.save(tariff);
        log.info("Tariff updated: tariffId={}", saved.getId());
        return saved;
    }
}
