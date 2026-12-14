package com.camsen.model;

/** Result of analysing Wi-Fi features. */
public enum PresenceState {
    PRESENT("Person detected", "presence-present"),
    AWAY("Room empty", "presence-away"),
    UNCERTAIN("Analysing", "presence-uncertain");

    private final String label;
    private final String styleClass;

    PresenceState(String label, String styleClass) {
        this.label = label;
        this.styleClass = styleClass;
    }

    public String getLabel() {
        return label;
    }

    public String getStyleClass() {
        return styleClass;
    }
}
