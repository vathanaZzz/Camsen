package com.camsen.model;

/** Category of an activity event. */
public enum ActivityType {
    PRESENCE("Presence", "wifi"),
    HEALTH("Health check", "heart"),
    FALL("Fall alert", "alert"),
    DEVICE("Device", "camera"),
    SYSTEM("System", "server"),
    SECURITY("Security", "shield");

    private final String label;
    private final String icon;

    ActivityType(String label, String icon) {
        this.label = label;
        this.icon = icon;
    }

    public String getLabel() {
        return label;
    }

    public String getIcon() {
        return icon;
    }
}
