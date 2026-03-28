package com.example.fitnessapp.model;

// com.example.fitnessapp.model.ExerciseTemplate
public class ExerciseTemplate {
    private Long id;
    private String name;
    private String description;
    private String category;
    private Integer defaultSets;
    private Integer defaultReps;
    private int imageId;

    // геттеры
    public String getName() { return name; }
    public String getDescription() { return description; }
    public Integer getDefaultSets() { return defaultSets; }
    public Integer getDefaultReps() { return defaultReps; }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCategory() {
        return category;
    }
    public int getImageId() { return imageId; }

    public void setCategory(String category) {
        this.category = category;
    }
    public void setName(String name) { this.name = name; }
    public void setDescription(String description) { this.description = description; }
    public void setDefaultSets(Integer defaultSets) { this.defaultSets = defaultSets; }
    public void setDefaultReps(Integer defaultReps) { this.defaultReps = defaultReps; }

    public void setImageId(int imageId) { this.imageId = imageId; }
}