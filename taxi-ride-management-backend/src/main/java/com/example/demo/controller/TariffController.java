package com.example.demo.controller;

import com.example.demo.dto.UpdateTariffRequest;
import com.example.demo.entity.Tariff;
import com.example.demo.service.TariffService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tariffs")
public class TariffController {
    private final TariffService tariffService;
    public TariffController(TariffService tariffService) { this.tariffService = tariffService; }

    @PutMapping("/{id}")
    public Tariff update(@PathVariable Long id, @Valid @RequestBody UpdateTariffRequest request) {
        return tariffService.update(id, request);
    }
}
