package com.camsen.model;

/** A user-configurable smart control (light, lock, siren...). */
public class SmartControl extends Device {
    private final String category;
    private final String iconKey;

    public SmartControl(String id, String name, String roomName, String category, String iconKey) {
        super(id, name, roomName);
        this.category = category;
        this.iconKey = iconKey;
    }

    public String getCategory() {
        return category;
    }

    @Override
    protected void onStateChanged(boolean nowOn) {
        // A real implementation would publish MQTT/HTTP commands here.
    }

    @Override
    public String getTypeLabel() {
        return category;
    }

    @Override
    public String getIconKey() {
        return iconKey;
    }
}
