package com.example.demo.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class UpdateTariffRequest {
    @NotBlank @Size(min = 3, max = 30) @Pattern(regexp = "^[A-Z_]+$")
    private String comfortClass;
    @NotNull @Positive
    private BigDecimal baseRate;
    @NotNull @Positive
    private BigDecimal perKmRate;
    @NotNull @Positive
    private BigDecimal perMinuteRate;

    public String getComfortClass() { return comfortClass; }
    public void setComfortClass(String comfortClass) { this.comfortClass = comfortClass; }
    public BigDecimal getBaseRate() { return baseRate; }
    public void setBaseRate(BigDecimal baseRate) { this.baseRate = baseRate; }
    public BigDecimal getPerKmRate() { return perKmRate; }
    public void setPerKmRate(BigDecimal perKmRate) { this.perKmRate = perKmRate; }
    public BigDecimal getPerMinuteRate() { return perMinuteRate; }
    public void setPerMinuteRate(BigDecimal perMinuteRate) { this.perMinuteRate = perMinuteRate; }
}
