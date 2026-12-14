package com.camsen.service;

import com.camsen.model.DetectionResult;
import com.camsen.model.PresenceState;
import com.camsen.model.Vitals;
import com.camsen.model.WifiReading;

import java.time.LocalDateTime;
import java.util.List;

/**
 * CSI-based presence detector.
 *
 * <p>A moving body scatters Wi-Fi energy, so the variance of CSI subcarriers,
 * short-term RSSI variance and the motion index all rise. The three normalised
 * features are weighted into a confidence score and then mapped to a state.</p>
 */
public class CsiPresenceDetector implements PresenceDetector {
    private static final int WINDOW = 12;
    private static final double PRESENT_THRESHOLD = 0.54;
    private static final double UNCERTAIN_THRESHOLD = 0.36;

    private final VitalsEstimator vitalsEstimator;

    public CsiPresenceDetector(VitalsEstimator vitalsEstimator) {
        this.vitalsEstimator = vitalsEstimator;
    }

    @Override
    public DetectionResult detect(List<WifiReading> readings) {
        if (readings == null || readings.isEmpty()) {
            return new DetectionResult(PresenceState.UNCERTAIN, 0.0, 0.0, 0,
                    Vitals.none(), LocalDateTime.now());
        }

        int from = Math.max(0, readings.size() - WINDOW);
        List<WifiReading> window = readings.subList(from, readings.size());
        WifiReading latest = window.get(window.size() - 1);

        double avgCsi = window.stream().mapToDouble(WifiReading::csiVariance).average().orElse(0);
        double avgMotion = window.stream().mapToDouble(WifiReading::motionIndex).average().orElse(0);
        double avgRssi = window.stream().mapToDouble(WifiReading::rssiDbm).average().orElse(-90);

        double rssiVariance = 0;
        for (WifiReading reading : window) {
            double delta = reading.rssiDbm() - avgRssi;
            rssiVariance += delta * delta;
        }
        double rssiStdDev = Math.sqrt(rssiVariance / window.size());

        double csiScore = clamp01((avgCsi - 0.12) / 0.38);
        double motionScore = clamp01((avgMotion - 0.04) / 0.46);
        double rssiScore = clamp01((rssiStdDev - 0.35) / 1.30);
        double score = clamp01(0.62 * csiScore + 0.23 * motionScore + 0.15 * rssiScore);

        PresenceState state;
        if (score >= PRESENT_THRESHOLD) {
            state = PresenceState.PRESENT;
        } else if (score >= UNCERTAIN_THRESHOLD) {
            state = PresenceState.UNCERTAIN;
        } else {
            state = PresenceState.AWAY;
        }

        boolean present = state == PresenceState.PRESENT;
        double confidence = switch (state) {
            case PRESENT -> score;
            case AWAY -> 1.0 - score;
            case UNCERTAIN -> 0.50 + Math.abs(score - 0.5) * 0.5;
        };

        int people = present ? (avgMotion > 0.78 ? 2 : 1) : 0;
        Vitals vitals = vitalsEstimator.estimate(present, avgMotion, avgCsi);

        return new DetectionResult(state, confidence, avgMotion, people, vitals,
                latest.timestamp());
    }

    private static double clamp01(double value) {
        return Math.max(0, Math.min(1, value));
    }
}
