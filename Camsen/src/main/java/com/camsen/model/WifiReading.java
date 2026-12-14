package com.camsen.model;

import java.time.LocalDateTime;

/**
 * One raw Wi-Fi sample. Channel State Information (CSI) variance and motion
 * index are the features a presence detector uses to notice a body in a room.
 */
public record WifiReading(
        LocalDateTime timestamp,
        double rssiDbm,
        double csiVariance,
        double motionIndex,
        double subcarrierEnergy,
        int packetLossPercent) {

    public WifiReading {
        if (timestamp == null) {
            throw new IllegalArgumentException("timestamp is required");
        }
        if (csiVariance < 0 || motionIndex < 0 || subcarrierEnergy < 0) {
            throw new IllegalArgumentException("signal features cannot be negative");
        }
        packetLossPercent = Math.max(0, Math.min(100, packetLossPercent));
    }

    public int quality() {
        return (int) Math.round(clamp((rssiDbm + 90.0) / 60.0) * 100);
    }

    public String signalLabel() {
        int quality = quality();
        if (quality >= 75) {
            return "Excellent";
        }
        if (quality >= 50) {
            return "Good";
        }
        if (quality >= 25) {
            return "Weak";
        }
        return "Lost";
    }

    private static double clamp(double value) {
        return Math.max(0, Math.min(1, value));
    }
}
