package com.example.careercraft.models;

public class  Interview {
    private String type;
    private String difficulty;

    public Interview(String type, String difficulty) {
        this.type = type;
        this.difficulty = difficulty;
    }

    public String getType() {
        return type;
    }

    public String getDifficulty() {
        return difficulty;
    }
}
