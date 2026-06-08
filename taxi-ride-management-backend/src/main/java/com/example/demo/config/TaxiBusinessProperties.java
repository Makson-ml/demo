package com.example.demo.config;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;

@Component
@Validated
@ConfigurationProperties(prefix = "taxi.business")
public class TaxiBusinessProperties {

    @Positive
    private BigDecimal surgeMultiplierHigh;

    @Min(1)
    @Max(1440)
    private int cancellationPenaltyMinutes;

    @Min(1)
    @Max(1440)
    private int archiveThresholdMinutes;

    public BigDecimal getSurgeMultiplierHigh() { return surgeMultiplierHigh; }
    public void setSurgeMultiplierHigh(BigDecimal surgeMultiplierHigh) { this.surgeMultiplierHigh = surgeMultiplierHigh; }
    public int getCancellationPenaltyMinutes() { return cancellationPenaltyMinutes; }
    public void setCancellationPenaltyMinutes(int cancellationPenaltyMinutes) { this.cancellationPenaltyMinutes = cancellationPenaltyMinutes; }
    public int getArchiveThresholdMinutes() { return archiveThresholdMinutes; }
    public void setArchiveThresholdMinutes(int archiveThresholdMinutes) { this.archiveThresholdMinutes = archiveThresholdMinutes; }
}
