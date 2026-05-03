package com.example.practica_hacktn1.dto;

public class AuthResponse {
    private String token;
    private String role;
    private String branch;
    private long expiresIn;

    public AuthResponse() {}

    public AuthResponse(String token, String role, String branch, long expiresIn) {
        this.token = token;
        this.role = role;
        this.branch = branch;
        this.expiresIn = expiresIn;
    }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getBranch() { return branch; }
    public void setBranch(String branch) { this.branch = branch; }
    public long getExpiresIn() { return expiresIn; }
    public void setExpiresIn(long expiresIn) { this.expiresIn = expiresIn; }
}
