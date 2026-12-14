package com.camsen.model;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;

/**
 * Shared state for every CAMSEN device. JavaFX properties let the UI observe
 * changes directly (observer pattern) without polling.
 */
public abstract class Device implements Controllable {
    private final String id;
    private final String name;
    private final String location;
    private final BooleanProperty online = new SimpleBooleanProperty(true);
    private final BooleanProperty active = new SimpleBooleanProperty(true);

    protected Device(String id, String name, String location) {
        this.id = id;
        this.name = name;
        this.location = location;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getLocation() {
        return location;
    }

    public BooleanProperty onlineProperty() {
        return online;
    }

    public boolean isOnline() {
        return online.get();
    }

    public void setOnline(boolean value) {
        online.set(value);
    }

    public BooleanProperty activeProperty() {
        return active;
    }

    @Override
    public boolean isOn() {
        return active.get();
    }

    @Override
    public void turnOn() {
        active.set(true);
        onStateChanged(true);
    }

    @Override
    public void turnOff() {
        active.set(false);
        onStateChanged(false);
    }

    /** Template-method hook for subclasses. */
    protected abstract void onStateChanged(boolean nowOn);

    /** Human readable label used by the device panels. */
    public abstract String getTypeLabel();

    /** Icon key understood by the UI icon factory. */
    public abstract String getIconKey();

    public String describe() {
        return getTypeLabel() + " '" + name + "' in " + location;
    }
}
