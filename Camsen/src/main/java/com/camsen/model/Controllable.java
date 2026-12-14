package com.camsen.model;

/** Contract for anything that can be switched on or off. */
public interface Controllable {
    void turnOn();

    void turnOff();

    boolean isOn();

    default void toggle() {
        if (isOn()) {
            turnOff();
        } else {
            turnOn();
        }
    }
}
