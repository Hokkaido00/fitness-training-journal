package com.example.fitnessapp.model;

public class PendingFood {
    private Long id;
    private String name;
    private Integer caloriesPer100g;
    private Integer protein;
    private Integer fat;
    private Integer carbs;
    private String imageBase64;
    private String status;

    // Геттеры (можно без сеттеров)
    public Long getId() { return id; }
    public String getName() { return name; }
    public Integer getCaloriesPer100g() { return caloriesPer100g; }
    public Integer getProtein(){return protein;}
    public Integer getFat(){return fat;}
    public Integer getCarbs(){return carbs;}
    public String getImageBase64(){return imageBase64;}
    public String getStatus(){return status;}
}
