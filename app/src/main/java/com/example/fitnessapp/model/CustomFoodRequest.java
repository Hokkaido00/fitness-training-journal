package com.example.fitnessapp.model;

public class CustomFoodRequest {
    private String name;
    private Integer caloriesPer100g;
    private Integer protein;
    private Integer fat;
    private Integer carbs;

    private String imageBase64;

    // Конструктор
    public CustomFoodRequest(String name, Integer calories, Integer protein, Integer fat, Integer carbs) {
        this.name = name;
        this.caloriesPer100g = calories;
        this.protein = protein;
        this.fat = fat;
        this.carbs = carbs;
    }
    // Геттеры и сеттеры
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Integer getCaloriesPer100g() { return caloriesPer100g; }
    public void setCaloriesPer100g(Integer caloriesPer100g) { this.caloriesPer100g = caloriesPer100g; }

    public Integer getProtein() { return protein; }
    public void setProtein(Integer protein) { this.protein = protein; }

    public Integer getFat() { return fat; }
    public void setFat(Integer fat) { this.fat = fat; }

    public Integer getCarbs() { return carbs; }
    public void setCarbs(Integer carbs) { this.carbs = carbs; }
    public String getImageBase64() { return imageBase64; }
    public void setImageBase64(String imageBase64) { this.imageBase64 = imageBase64; }

}
