package com.example.group6.models;

import java.io.Serializable;

public class Workout implements Serializable {
    private String name;
    private String category;
    private String description;
    private int durationMinutes;
    private String difficulty;
    private String instructions;
    private String benefits;
    private String emoji;

    public Workout(String name, String category, String description, int durationMinutes, String difficulty, String instructions, String benefits, String emoji) {
        this.name = name;
        this.category = category;
        this.description = description;
        this.durationMinutes = durationMinutes;
        this.difficulty = difficulty;
        this.instructions = instructions;
        this.benefits = benefits;
        this.emoji = emoji;
    }

    public String getName() { return name; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }
    public int getDurationMinutes() { return durationMinutes; }
    public String getDifficulty() { return difficulty; }
    public String getInstructions() { return instructions; }
    public String getBenefits() { return benefits; }
    public String getEmoji() { return emoji; }
}
