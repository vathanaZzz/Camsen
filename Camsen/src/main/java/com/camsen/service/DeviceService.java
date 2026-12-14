package com.camsen.service;

import com.camsen.model.Camera;
import com.camsen.model.Room;
import com.camsen.model.SmartControl;
import com.camsen.model.WifiSensor;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.List;

/** Owns the demo home: rooms, cameras, sensing nodes and smart controls. */
public class DeviceService {
    private final ObservableList<Room> rooms = FXCollections.observableArrayList();
    private final ObservableList<SmartControl> controls = FXCollections.observableArrayList();

    public DeviceService() {
        rooms.add(createRoom("room1", "Room 1", "CAMSEN-1", -46.0,
                "1080p", "rtsp://192.168.1.10/stream"));
        rooms.add(createRoom("room2", "Room 2", "CAMSEN-2", -49.0,
                "1080p", "rtsp://192.168.1.11/stream"));
        rooms.add(createRoom("room3", "Room 3", "CAMSEN-3", -52.0,
                "720p", "rtsp://192.168.1.12/stream"));

        controls.addAll(
                new SmartControl("c1", "Night light", "Living area", "Lighting", "light"),
                new SmartControl("c2", "Door lock", "Entrance", "Access", "lock"),
                new SmartControl("c3", "Fall alarm", "Whole home", "Safety", "alert"));
    }

    private Room createRoom(String id, String name, String ssid, double rssi,
                            String resolution, String streamUrl) {
        Camera camera = new Camera("cam-" + id, name + " Camera", name, resolution, streamUrl);
        WifiSensor sensor = new WifiSensor("sensor-" + id, name + " Wi-Fi sensor",
                name, ssid, rssi);
        return new Room(id, name, camera, sensor);
    }

    public ObservableList<Room> getRooms() {
        return rooms;
    }

    public List<String> getRoomIds() {
        return rooms.stream().map(Room::getId).toList();
    }

    public Room getRoom(String id) {
        return rooms.stream()
                .filter(room -> room.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    public ObservableList<SmartControl> getControls() {
        return controls;
    }

    public long onlineCameras() {
        return rooms.stream().filter(room -> room.getCamera().isOnline()).count();
    }

    public long onlineSensors() {
        return rooms.stream().filter(room -> room.getSensor().isOnline()).count();
    }

    public long totalSensors() {
        return rooms.size();
    }
}
