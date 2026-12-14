package com.camsen.service;

import com.camsen.model.DetectionResult;
import com.camsen.model.WifiReading;

import java.util.List;

/** Analyses a sliding window of Wi-Fi samples. */
public interface PresenceDetector {
    DetectionResult detect(List<WifiReading> readings);
}
