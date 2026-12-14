package com.camsen.service;

import com.camsen.model.Room;

/** Source of live presence data. Swap the simulation for real CSI hardware. */
public interface WifiSensingService {
    void start();

    void stop();

    boolean isRunning();

    void forcePresence(Room room, boolean present);
}
