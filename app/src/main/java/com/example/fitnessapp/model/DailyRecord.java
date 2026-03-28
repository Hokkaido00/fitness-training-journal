// com.example.fitnessapp.model.DailyRecord
package com.example.fitnessapp.model;

import java.io.Serializable;


public class DailyRecord implements Serializable {
    private Long id;
    private Long userId;
    private String recordDate;
    private Integer targetCalories;
    private Integer targetWaterMl;
    private Integer actualCalories;
    private Integer actualWaterMl;
    private Float weightKg;

    // Геттеры/сеттеры (обязательны для Retrofit)
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }


    public void setRecordDate(String recordDate) {
        this.recordDate = recordDate;
    }
    public String getRecordDate() {
        return recordDate;
    }
    public Integer getTargetCalories() { return targetCalories; }
    public void setTargetCalories(Integer targetCalories) { this.targetCalories = targetCalories; }

    public Integer getTargetWaterMl() { return targetWaterMl; }
    public void setTargetWaterMl(Integer targetWaterMl) { this.targetWaterMl = targetWaterMl; }

    public Integer getActualCalories() { return actualCalories; }
    public void setActualCalories(Integer actualCalories) { this.actualCalories = actualCalories; }

    public Integer getActualWaterMl() { return actualWaterMl; }
    public void setActualWaterMl(Integer actualWaterMl) { this.actualWaterMl = actualWaterMl; }

    public Float getWeightKg() { return weightKg; }
    public void setWeightKg(Float weightKg) { this.weightKg = weightKg; }
}