// com.example.fitnessapp.model.MealItem
package com.example.fitnessapp.model;

import java.io.Serializable;

public class MealItem implements Serializable {
    private Long id;
    private Long userId;
    private String mealTime;
    private Long foodId;
    private String foodName;
    private Integer calories;
    private String mealDate;

    // Обязательно: конструктор без параметров (для Gson/Retrofit)
    public MealItem() {}

    // Геттеры и сеттеры
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getMealTime() { return mealTime; }
    public void setMealTime(String mealTime) { this.mealTime = mealTime; }

    public Long getFoodId() { return foodId; }
    public void setFoodId(Long foodId) { this.foodId = foodId; }

    public String getFoodName() { return foodName; }
    public void setFoodName(String foodName) { this.foodName = foodName; }

    public Integer getCalories() { return calories; }
    public void setCalories(Integer calories) { this.calories = calories; }
    public String getMealDate(){return mealDate;}
    public void setMealDate(String mealDate) { this.mealDate = mealDate; }
}