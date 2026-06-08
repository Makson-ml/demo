package com.example.demo.dto;

import jakarta.validation.constraints.*;

public class CreateUserRequest {
    @Email @NotBlank @Size(max = 255)
    private String email;
    @NotBlank @Size(min = 6, max = 100)
    private String password;
    @NotBlank @Pattern(regexp = "^(PASSENGER|DRIVER|ADMIN)$")
    private String role;
    @NotBlank @Pattern(regexp = "^\\+?[0-9]{10,15}$")
    private String phone;

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
}
