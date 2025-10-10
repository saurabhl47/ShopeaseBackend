// src/main/java/com/shopease/dto/LoginResponse.java
package com.shopease.dto;

public class LoginResponse {
    private String token;
    private String username;
    private String name;
    private String email;
    private String role;
    private String phone;
    private String address;

    public LoginResponse(String token, String username, String name, String email, String role, String phone, String address) {
        this.token = token;
        this.username = username;
        this.name = name;
        this.email = email;
        this.role = role;
        this.phone = phone;
        this.address = address;
    }

    // Getters and setters
    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
}
