package com.camsen.model;

/** Filters available on the activity log screen. */
public enum ActivityFilter {
    ALL("All"),
    ALERTS("Alerts"),
    HEALTH("Health"),
    DEVICES("Devices");

    private final String label;

    ActivityFilter(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public boolean matches(ActivityEvent event) {
        return switch (this) {
            case ALL -> true;
            case ALERTS -> event.isAlert();
            case HEALTH -> event.type() == ActivityType.HEALTH;
            case DEVICES -> event.type() == ActivityType.PRESENCE
                    || event.type() == ActivityType.DEVICE
                    || event.type() == ActivityType.SYSTEM
                    || event.type() == ActivityType.SECURITY;
        };
    }
}
