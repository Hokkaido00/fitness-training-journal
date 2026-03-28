package com.example.fitnessapp;

public class ApiResponse {
    private String message;
    private Long userId;

    public String getMessage() { return message; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public void setMessage(String message) { this.message = message; }
}