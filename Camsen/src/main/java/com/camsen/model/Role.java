package com.camsen.model;

/** Account roles shown on the user management screen. */
public enum Role {
    ADMIN("Admin", "Full access to users, rooms and devices"),
    CAREGIVER("Caregiver", "Day-to-day monitoring and care access");

    private final String label;
    private final String description;

    Role(String label, String description) {
        this.label = label;
        this.description = description;
    }

    public String getLabel() {
        return label;
    }

    public String getDescription() {
        return description;
    }
}
