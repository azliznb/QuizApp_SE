package com.example.quizapp_azzalizainab;

public class Category {
    private String name;
    private String description;
    private int iconResId;

    public Category(String name, String description, int iconResId) {
        this.name = name;
        this.description = description;
        this.iconResId = iconResId;
    }

    public String getName() { return name; }
    public String getDescription() { return description; }
    public int getIconResId() { return iconResId; }
}
