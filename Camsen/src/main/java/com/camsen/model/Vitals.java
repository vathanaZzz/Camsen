package com.camsen.model;

/** Estimated vitals derived from subtle Wi-Fi signal periodicity. */
public record Vitals(int heartRateBpm, int breathingRatePerMin) {
    public static Vitals none() {
        return new Vitals(0, 0);
    }

    public boolean hasReading() {
        return heartRateBpm > 0;
    }

    public String heartLabel() {
        return hasReading() ? heartRateBpm + " bpm" : "--";
    }

    public String breathingLabel() {
        return hasReading() ? breathingRatePerMin + "/min" : "--";
    }
}
