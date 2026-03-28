package com.example.fitnessapp;

public class RegisterRequest {
    private String name;
    private String email;
    private String password;
    private String gender;

    private Float weightKg;
    private Integer heightCm;

    private Integer goal;





    public RegisterRequest(String name, String email,
                           String password,String gender,Float weightKg, Integer heightCm, Integer goal) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.gender = gender;
        this.weightKg = weightKg;
        this.heightCm = heightCm;
        this.goal = goal;

    }


    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public String getGender() { return gender; }
    public Float getWeightKg() { return weightKg; }
    public Integer getHeightCm() { return heightCm; }
    public Integer getGoal() { return goal; }


}