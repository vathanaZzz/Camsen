package com.camsen.model;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.ArrayList;
import java.util.List;

/**
 * Wi-Fi sensing node. It keeps the last readings so a detector can analyse a
 * sliding window instead of a single noisy sample.
 */
public class WifiSensor extends Device {
    private static final int MAX_HISTORY = 90;

    private final String ssid;
    private final double baseRssiDbm;
    private final ObservableList<WifiReading> history = FXCollections.observableArrayList();
    private final ObjectProperty<WifiReading> lastReading = new SimpleObjectProperty<>();

    public WifiSensor(String id, String name, String roomName, String ssid, double baseRssiDbm) {
        super(id, name, roomName);
        this.ssid = ssid;
        this.baseRssiDbm = baseRssiDbm;
    }

    public String getSsid() {
        return ssid;
    }

    public double getBaseRssiDbm() {
        return baseRssiDbm;
    }

    public ObservableList<WifiReading> getHistory() {
        return history;
    }

    public ObjectProperty<WifiReading> lastReadingProperty() {
        return lastReading;
    }

    public WifiReading getLastReading() {
        return lastReading.get();
    }

    public void record(WifiReading reading) {
        history.add(reading);
        while (history.size() > MAX_HISTORY) {
            history.remove(0);
        }
        lastReading.set(reading);
    }

    public List<WifiReading> snapshot() {
        return new ArrayList<>(history);
    }

    @Override
    protected void onStateChanged(boolean nowOn) {
        // Sensors are always listening while online; the active flag is kept
        // for the shared device contract.
    }

    @Override
    public String getTypeLabel() {
        return "Wi-Fi sensor";
    }

    @Override
    public String getIconKey() {
        return "wifi";
    }
}
