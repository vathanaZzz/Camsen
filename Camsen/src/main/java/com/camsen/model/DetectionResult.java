package com.camsen.model;

import java.time.LocalDateTime;

/** Immutable snapshot produced by the presence detector. */
public record DetectionResult(
        PresenceState state,
        double confidence,
        double motionIndex,
        int peopleCount,
        Vitals vitals,
        LocalDateTime timestamp) {

    public DetectionResult {
        if (state == null || vitals == null || timestamp == null) {
            throw new IllegalArgumentException("state, vitals and timestamp are required");
        }
        confidence = Math.max(0, Math.min(1, confidence));
    }

    public boolean present() {
        return state == PresenceState.PRESENT;
    }

    public String confidenceLabel() {
        return Math.round(confidence * 100) + "%";
    }

    public String motionLabel() {
        if (motionIndex < 0.12) {
            return "Still";
        }
        if (motionIndex < 0.40) {
            return "Light";
        }
        if (motionIndex < 0.72) {
            return "Active";
        }
        return "High";
    }
}
