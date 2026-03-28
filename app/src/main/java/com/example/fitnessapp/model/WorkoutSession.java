package com.example.fitnessapp.model;

import java.io.Serializable;
import java.time.LocalDate;

public class WorkoutSession implements Serializable {
    private Long id;
    private Long userId;
    private String workoutDate; // Используем String для простоты с JSON
    private Integer durationMinutes;
    private Integer caloriesBurned;

    // Пустой конструктор для Retrofit
    public WorkoutSession() {}

    public WorkoutSession(Long userId, String workoutDate, int durationMinutes) {
        this.userId = userId;
        this.workoutDate = workoutDate;
        this.durationMinutes = durationMinutes;
    }

    // Геттеры и сеттеры
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getWorkoutDate() { return workoutDate; }
    public void setWorkoutDate(String workoutDate) { this.workoutDate = workoutDate; }
    public Integer getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(Integer durationMinutes) { this.durationMinutes = durationMinutes; }
    public Integer getCaloriesBurned() { return caloriesBurned; }
    public void setCaloriesBurned(Integer caloriesBurned) { this.caloriesBurned = caloriesBurned; }
}