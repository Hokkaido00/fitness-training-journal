package com.example.fitnessapp.model;

// com.example.fitnessapp.model.UserExercise
public class UserExercise {
    public Long id;
    public Long userId;        // ← должно быть
    public String name;
    public String description;
    public String category;
    public Integer sets;
    public Long exerciseTemplateId;
    public Integer reps;
    public Double weightKg;


    // конструктор для отправки

    public UserExercise(
            Long id,
            Long userId,
            Long exerciseTemplateId,
            String name,
            String description,
            String category,
            Integer sets,
            Integer reps,
            Double weightKg // ← 9-й параметр

    ) {
        this.id = id;
        this.userId = userId;
        this.exerciseTemplateId = exerciseTemplateId;
        this.name = name;
        this.description = description;
        this.category = category;
        this.sets = sets;
        this.reps = reps;
        this.weightKg = weightKg;

    }



    public void setSets(Integer sets) { this.sets = sets; }
    public void setReps(Integer reps) { this.reps = reps; }
    public void setWeightKg(Double weightKg) { this.weightKg = weightKg; }
    public void  setDescription(String description){this.description = description;}
    public void setExerciseTemplateId(Long exerciseTemplateId){this.exerciseTemplateId = exerciseTemplateId;}
    // геттеры

    public Long getUserId() { return userId; }
    public String getName() { return name; }
    public Long getId() {
        return id;
    }

    public Long getExerciseTemplateId(){return exerciseTemplateId;}
    public String getDescription() { return description; }
    public Integer getSets() { return sets; }
    public Integer getReps() { return reps; }
    public Double getWeightKg() { return weightKg; }
}