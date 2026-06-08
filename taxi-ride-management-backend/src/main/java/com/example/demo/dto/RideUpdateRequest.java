package com.example.demo.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class RideUpdateRequest {
    @Pattern(regexp = "^(PENDING|ASSIGNED|CANCELLED|COMPLETED)$")
    private String status;

    @Size(min = 3, max = 255)
    private String toAddress;

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getToAddress() { return toAddress; }
    public void setToAddress(String toAddress) { this.toAddress = toAddress; }
}
