package com.example.fitnessapp.model;

public class CustomFood {
    private Long id;
    private String name;
    private Integer caloriesPer100g;
    private Integer protein;
    private Integer fat;
    private Integer carbs;
    private String imageUrl;

    // Геттеры (можно без сеттеров)
    public Long getId() { return id; }
    public String getName() { return name; }
    public Integer getCaloriesPer100g() { return caloriesPer100g; }
    public Integer getProtein() { return protein; }
    public Integer getFat() { return fat; }
    public Integer getCarbs() { return carbs; }
    public String getImageUrl() { return imageUrl; }

}
