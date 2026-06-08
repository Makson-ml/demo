package com.example.demo.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

@Entity
@Table(name = "vehicles")
public class Vehicle {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank @Size(min = 2, max = 100)
    @Column(nullable = false)
    private String brand;

    @NotBlank @Size(min = 1, max = 100)
    @Column(nullable = false)
    private String model;

    @NotBlank @Pattern(regexp = "^[A-ZА-Я0-9-]{5,20}$")
    @Column(name = "license_plate", nullable = false, unique = true)
    private String licensePlate;

    @NotBlank @Size(min = 3, max = 30)
    @Column(name = "comfort_class", nullable = false)
    private String comfortClass;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    public Long getId() { return id; }
    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public String getLicensePlate() { return licensePlate; }
    public void setLicensePlate(String licensePlate) { this.licensePlate = licensePlate; }
    public String getComfortClass() { return comfortClass; }
    public void setComfortClass(String comfortClass) { this.comfortClass = comfortClass; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
