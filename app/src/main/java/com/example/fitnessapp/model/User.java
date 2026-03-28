package com.example.fitnessapp.model;


import com.google.gson.annotations.SerializedName;

public class User {
    private String email;
    public Long id;
    @SerializedName("full_name")
    private String fullName;
    public String gender;
    public Float weightKg;
    private String role;
    public Integer heightCm;
    public Integer goal;

    // Геттеры
    public  Long getId(){return id;}
    public String getGender() { return gender; }
    public Float getWeightKg() { return weightKg; }
    public Integer getHeightCm() { return heightCm; }
    public Integer getGoal() { return goal; }

    public void setId(Long id){this.id = id;}
    public  String getEmail(){return email;}
    public void setEmail(String email){this.email = email;}
    public void setGender(String gender){this.gender = gender;}
public void setWeightKg(Float weightKg){this.weightKg = weightKg;}
    public void setHeightCm(Integer heightCm){this.heightCm = heightCm;}
    public void setGoal(Integer goal){this.goal = goal;}
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    @Override
    public String toString() {
        return "User{id=" + id + ", email='" + email + "', fullName='" + fullName + "'}";
    }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}