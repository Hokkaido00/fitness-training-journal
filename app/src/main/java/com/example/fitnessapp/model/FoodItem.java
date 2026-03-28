// com.example.fitnessapp.model.FoodItem
package com.example.fitnessapp.model;

import java.io.Serializable;

public class FoodItem implements Serializable {
    public long id;
    public String name;
    public int caloriesPer100g;
    public int imageResId;


    public FoodItem(long id, String name, int caloriesPer100g,  int imageResId) {
        this.id = id;
        this.name = name;
        this.caloriesPer100g = caloriesPer100g;
        this.imageResId = imageResId;
    }


    public long getId() { return id; }
    public String getName() { return name; }
    public int getCaloriesPer100g() { return caloriesPer100g; }
    public int imageResId() { return imageResId; }

}