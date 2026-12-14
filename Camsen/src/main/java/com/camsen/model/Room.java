package com.camsen.model;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;

import java.time.LocalDateTime;

/**
 * A monitored room. Composition: a room owns a camera and a Wi-Fi sensor,
 * and exposes observable detection state for the dashboard.
 */
public class Room {
    private final String id;
    private final String name;
    private final Camera camera;
    private final WifiSensor sensor;

    private final ObjectProperty<PresenceState> presenceState =
            new SimpleObjectProperty<>(PresenceState.UNCERTAIN);
    private final DoubleProperty confidence = new SimpleDoubleProperty(0);
    private final IntegerProperty peopleCount = new SimpleIntegerProperty(0);
    private final ObjectProperty<DetectionResult> lastDetection = new SimpleObjectProperty<>();
    private final ObjectProperty<LocalDateTime> lastSeen = new SimpleObjectProperty<>();
    private final BooleanProperty fallDetected = new SimpleBooleanProperty(false);

    public Room(String id, String name, Camera camera, WifiSensor sensor) {
        this.id = id;
        this.name = name;
        this.camera = camera;
        this.sensor = sensor;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Camera getCamera() {
        return camera;
    }

    public WifiSensor getSensor() {
        return sensor;
    }

    public ObjectProperty<PresenceState> presenceStateProperty() {
        return presenceState;
    }

    public PresenceState getPresenceState() {
        return presenceState.get();
    }

    public DoubleProperty confidenceProperty() {
        return confidence;
    }

    public double getConfidence() {
        return confidence.get();
    }

    public IntegerProperty peopleCountProperty() {
        return peopleCount;
    }

    public int getPeopleCount() {
        return peopleCount.get();
    }

    public ObjectProperty<DetectionResult> lastDetectionProperty() {
        return lastDetection;
    }

    public DetectionResult getLastDetection() {
        return lastDetection.get();
    }

    public ObjectProperty<LocalDateTime> lastSeenProperty() {
        return lastSeen;
    }

    public BooleanProperty fallDetectedProperty() {
        return fallDetected;
    }

    public boolean isFallDetected() {
        return fallDetected.get();
    }

    public void setFallDetected(boolean value) {
        fallDetected.set(value);
    }

    public boolean isOccupied() {
        return presenceState.get() == PresenceState.PRESENT;
    }

    public void applyDetection(DetectionResult result) {
        lastDetection.set(result);
        confidence.set(result.confidence());
        presenceState.set(result.state());
        peopleCount.set(result.peopleCount());
        if (result.present()) {
            lastSeen.set(result.timestamp());
        }
    }

    public String statusText() {
        if (fallDetected.get()) {
            return "Fall alert";
        }
        return presenceState.get().getLabel();
    }
}
