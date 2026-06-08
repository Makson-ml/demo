package com.example.demo.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class CreateRideRequest {
    @NotNull(message = "Passenger id is required")
    @Positive(message = "Passenger id must be positive")
    private Long passengerId;

    @NotBlank(message = "Requested class is required")
    @Size(min = 3, max = 30)
    @Pattern(regexp = "^[A-Z_]+$", message = "Requested class must contain only uppercase letters and underscores")
    private String requestedClass;

    @NotBlank @Size(min = 3, max = 255)
    private String fromAddress;

    @NotBlank @Size(min = 3, max = 255)
    private String toAddress;

    @NotBlank
    @Pattern(regexp = "^-?([0-8]?\\d(\\.\\d+)?|90(\\.0+)?)$", message = "Pickup latitude must be a valid coordinate from -90 to 90")
    private String pickupLatitude;

    @NotBlank
    @Pattern(regexp = "^-?((1[0-7]\\d|[0-9]?\\d)(\\.\\d+)?|180(\\.0+)?)$", message = "Pickup longitude must be a valid coordinate from -180 to 180")
    private String pickupLongitude;

    @NotBlank
    @Pattern(regexp = "^-?([0-8]?\\d(\\.\\d+)?|90(\\.0+)?)$", message = "Destination latitude must be a valid coordinate from -90 to 90")
    private String destinationLatitude;

    @NotBlank
    @Pattern(regexp = "^-?((1[0-7]\\d|[0-9]?\\d)(\\.\\d+)?|180(\\.0+)?)$", message = "Destination longitude must be a valid coordinate from -180 to 180")
    private String destinationLongitude;

    @NotNull @Positive
    private BigDecimal estimatedPrice;

    public Long getPassengerId() { return passengerId; }
    public void setPassengerId(Long passengerId) { this.passengerId = passengerId; }
    public String getRequestedClass() { return requestedClass; }
    public void setRequestedClass(String requestedClass) { this.requestedClass = requestedClass; }
    public String getFromAddress() { return fromAddress; }
    public void setFromAddress(String fromAddress) { this.fromAddress = fromAddress; }
    public String getToAddress() { return toAddress; }
    public void setToAddress(String toAddress) { this.toAddress = toAddress; }
    public String getPickupLatitude() { return pickupLatitude; }
    public void setPickupLatitude(String pickupLatitude) { this.pickupLatitude = pickupLatitude; }
    public String getPickupLongitude() { return pickupLongitude; }
    public void setPickupLongitude(String pickupLongitude) { this.pickupLongitude = pickupLongitude; }
    public String getDestinationLatitude() { return destinationLatitude; }
    public void setDestinationLatitude(String destinationLatitude) { this.destinationLatitude = destinationLatitude; }
    public String getDestinationLongitude() { return destinationLongitude; }
    public void setDestinationLongitude(String destinationLongitude) { this.destinationLongitude = destinationLongitude; }
    public BigDecimal getEstimatedPrice() { return estimatedPrice; }
    public void setEstimatedPrice(BigDecimal estimatedPrice) { this.estimatedPrice = estimatedPrice; }
}
