package com.camsen.service;

import com.camsen.model.Vitals;

/**
 * Demo estimator. Real CSI vital-sign extraction would run FFT/band-pass
 * filtering over the subcarrier streams; this keeps the UI realistic while the
 * hardware integration is not connected.
 */
public class WifiVitalsEstimator implements VitalsEstimator {
    @Override
    public Vitals estimate(boolean present, double motionIndex, double csiVariance) {
        if (!present) {
            return Vitals.none();
        }
        int heart = (int) Math.round(64 + motionIndex * 16 + csiVariance * 7);
        int breathing = (int) Math.round(12 + motionIndex * 4);
        heart = Math.max(55, Math.min(105, heart));
        breathing = Math.max(10, Math.min(22, breathing));
        return new Vitals(heart, breathing);
    }
}
