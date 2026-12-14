package com.camsen.model;

/** Lifecycle of a CAMSEN account. */
public enum UserStatus {
    ACTIVE("Active", "chip-green"),
    INVITED("Invited", "chip-amber"),
    OFFLINE("Offline", "chip-grey");

    private final String label;
    private final String styleClass;

    UserStatus(String label, String styleClass) {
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
