package com.example.fitnessapp.model;

import java.time.LocalDateTime;

public class PendingDrink {
    private Long id;
    private String name;
    private Integer ml;
    private Integer caloriesPer100ml;
    private String imageBase64;
    private String submittedAt;
    private String status; // "PENDING", "APPROVED", "REJECTED"

    // Геттеры
    public Long getId() { return id; }
    public String getName() { return name; }
    public Integer getMl() { return ml; }
    public Integer getCaloriesPer100ml() { return caloriesPer100ml; }
    public String getImageBase64() { return imageBase64; }
    public String getSubmittedAt() { return submittedAt; }
    public String getStatus() { return status; }

    // Сеттеры (опциональны для Retrofit, но полезны)
    public void setId(Long id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setMl(Integer ml) { this.ml = ml; }
    public void setCaloriesPer100ml(Integer caloriesPer100ml) { this.caloriesPer100ml = caloriesPer100ml; }
    public void setImageBase64(String imageBase64) { this.imageBase64 = imageBase64; }
    public void setSubmittedAt(String submittedAt) { this.submittedAt = submittedAt; }
    public void setStatus(String status) { this.status = status; }
}