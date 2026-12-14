package com.camsen.model;

/** Fine-grained permissions that an administrator can grant to a caregiver. */
public enum Permission {
    LIVE_CAMERA("Live camera", "Watch live camera feeds from every room", "camera"),
    HEALTH_CHECK("Health check", "View wellness summaries and vitals", "heart"),
    CHANGE_SETTINGS("Change settings", "Edit rooms, devices and alerts", "settings");

    private final String label;
    private final String description;
    private final String icon;

    Permission(String label, String description, String icon) {
        this.label = label;
        this.description = description;
        this.icon = icon;
    }

    public String getLabel() {
        return label;
    }

    public String getDescription() {
        return description;
    }

    public String getIcon() {
        return icon;
    }
}
