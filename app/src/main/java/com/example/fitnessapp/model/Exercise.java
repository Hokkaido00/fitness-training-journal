package com.example.fitnessapp.model;
public class Exercise {
    private Long id;          // id личного упражнения
    private Long templateId;  // id шаблона (для иконки)
    private String name;
    private String description;
    private int sets;
    private int reps;
    private boolean isCustom;

    // Конструкторы
    public Exercise(Long templateId, String name, String description, int sets, int reps) {
        this.templateId = templateId;
        this.name = name;
        this.description = description;
        this.sets = sets;
        this.reps = reps;
        this.isCustom = false;
    }

    public Exercise(Long id, Long templateId, String name, String description, int sets, int reps) {
        this.id = id;
        this.templateId = templateId;
        this.name = name;
        this.description = description;
        this.sets = sets;
        this.reps = reps;
        this.isCustom = true;
    }

    // Геттеры
    public Long getId() { return id; }
    public Long getTemplateId() { return templateId; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public int getSets() { return sets; }
    public int getReps() { return reps; }
    public boolean isCustom() { return isCustom; }
}