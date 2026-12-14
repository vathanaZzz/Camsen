package com.camsen.service;

import com.camsen.model.Vitals;

/** Contract for turning Wi-Fi features into vital-sign estimates. */
public interface VitalsEstimator {
    Vitals estimate(boolean present, double motionIndex, double csiVariance);
}
