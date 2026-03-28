
package com.example.fitnessapp.model;

public class DailyRecordRequest {
    private Long userId;
    private String recordDate;
    private Integer actualCalories;
    private Integer actualWaterMl;
    private Float weightKg;
    private Integer targetCalories;
    private Integer targetWaterMl;

    public DailyRecordRequest(Long userId, String recordDate,
                              Integer actualCalories, Integer actualWaterMl,
                              Float weightKg, Integer targetCalories, Integer targetWaterMl) {
        this.userId = userId;
        this.recordDate = recordDate;
        this.actualCalories = actualCalories;
        this.actualWaterMl = actualWaterMl;
        this.weightKg = weightKg;
        this.targetCalories = targetCalories;
        this.targetWaterMl = targetWaterMl;
    }


    // Геттеры
    public Long getUserId() { return userId; }
    public Float getWeightKg() { return weightKg; }
    public String getRecordDate() { return recordDate; }
    public Integer getActualCalories() { return actualCalories; }
    public Integer getActualWaterMl() { return actualWaterMl; }

    public Integer getTargetCalories(){return targetCalories;}
    public Integer getTargetWaterMl(){return targetWaterMl;}
}