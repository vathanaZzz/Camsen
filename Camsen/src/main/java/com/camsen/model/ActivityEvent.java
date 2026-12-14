package com.camsen.model;

import java.time.LocalDateTime;

/** A single row in the activity log. */
public record ActivityEvent(
        String id,
        ActivityType type,
        Severity severity,
        String title,
        String detail,
        String roomName,
        LocalDateTime timestamp) {

    public boolean isAlert() {
        return severity == Severity.WARNING || severity == Severity.CRITICAL;
    }

    public String iconKey() {
        return type.getIcon();
    }
}
