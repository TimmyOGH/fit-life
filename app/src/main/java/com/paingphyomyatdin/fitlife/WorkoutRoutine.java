package com.paingphyomyatdin.fitlife;

public class WorkoutRoutine {

    private String id;
    private String title;
    private String imageUrl;
    private boolean isCompleted;

    // Constructor
    public WorkoutRoutine() {}

    // Getters and Setters
    public String getId() { return id; }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public boolean getIsCompleted() {
        return isCompleted;
    }

    public void setIsCompleted(boolean completed) {
        this.isCompleted = completed;
    }
}