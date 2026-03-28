package com.example.fitnessapp.model;


public class CustomDrinkRequest {
    private String name;
    private Integer ml;
    private Integer caloriesPer100ml;
    private String imageBase64;

    public CustomDrinkRequest(String name, Integer ml, Integer caloriesPer100ml) {
        this.name = name;
        this.ml = ml;
        this.caloriesPer100ml = caloriesPer100ml;
    }

    // Геттеры/сеттеры
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Integer getMl() { return ml; }
    public void setMl(Integer ml) { this.ml = ml; }

    public Integer getCaloriesPer100ml() { return caloriesPer100ml; }
    public void setCaloriesPer100ml(Integer caloriesPer100ml) { this.caloriesPer100ml = caloriesPer100ml; }

    public String getImageBase64() { return imageBase64; }
    public void setImageBase64(String imageBase64) { this.imageBase64 = imageBase64; }
}