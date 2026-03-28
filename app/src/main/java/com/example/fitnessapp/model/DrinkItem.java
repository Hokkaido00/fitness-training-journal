// com.example.fitnessapp.model.DrinkItem
package com.example.fitnessapp.model;

import java.io.Serializable;

public class DrinkItem implements Serializable {
    private Long id;
    private Long userId;
    private String drinkName;
    private Integer ml;
    private int imageResId; // ← новое поле
    private String drinkDate;

    public DrinkItem() {}

    // Конструктор для кэша (с изображением)
    public DrinkItem(Long id, String drinkName, Integer ml, int imageResId) {
        this.id = id;
        this.drinkName = drinkName;
        this.ml = ml;
        this.imageResId = imageResId;
    }

    // Геттеры и сеттеры
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getDrinkName() { return drinkName; }
    public void setDrinkName(String drinkName) { this.drinkName = drinkName; }

    public Integer getMl() { return ml; }
    public void setMl(Integer ml) { this.ml = ml; }

    // Новый геттер для изображения
    public int getImageResId() { return imageResId; }
    public String getDrinkDate(){return drinkDate;}
    public void setDrinkDate(String drinkDate) { this.drinkDate = drinkDate; }

}