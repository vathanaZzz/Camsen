package com.camsen.model;

/** Severity used for colours and alert counters. */
public enum Severity {
    INFO("Info", "severity-info"),
    WARNING("Warning", "severity-warning"),
    CRITICAL("Critical", "severity-critical");

    private final String label;
    private final String styleClass;

    Severity(String label, String styleClass) {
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
