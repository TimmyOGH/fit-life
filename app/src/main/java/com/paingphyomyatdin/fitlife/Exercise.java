package com.paingphyomyatdin.fitlife;

public class Exercise {

    private String id;
    private String name;
    private int sets;
    private int reps;
    private String equipment;
    private String instruction;
    private boolean isCompleted;
    private boolean isSelected = false;

    // Constructor
    public Exercise() {}

    public String getId() { return id; }

    public void setId(String id) { this.id = id; }

    public String getName() {
        return name;
    }

    public int getSets() {
        return sets;
    }

    public int getReps() {
        return reps;
    }

    public String getEquipment() {
        return equipment;
    }

    public String getInstruction() {
        return instruction;
    }

    public boolean getIsCompleted() {
        return isCompleted;
    }

    public void setIsCompleted(boolean completed) { this.isCompleted = completed; }

    public boolean isSelected() { return isSelected; }

    public void setSelected(boolean selected) { this.isSelected = selected; }
}