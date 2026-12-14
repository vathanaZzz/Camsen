package com.camsen.ui;

import com.camsen.model.Device;
import com.camsen.model.Room;
import com.camsen.service.DeviceService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/** Right-hand card listing cameras and Wi-Fi sensing nodes. */
public class DeviceStatusCard extends VBox {
    public DeviceStatusCard(DeviceService deviceService) {
        super(12);
        getStyleClass().add("card");
        setPadding(new Insets(16));

        Label title = UI.text("Devices", "card-title");
        Label count = UI.text(deviceService.onlineCameras() + "/" + deviceService.getRooms().size()
                + " cameras online", "card-subtitle");
        VBox head = new VBox(1, title, count);
        HBox top = new HBox(head, UI.spacer(), Icons.view("camera", 20));
        top.setAlignment(Pos.CENTER_LEFT);

        VBox rows = new VBox(4);
        for (Room room : deviceService.getRooms()) {
            rows.getChildren().add(roomSection(room));
        }
        getChildren().addAll(top, rows);
    }

    private VBox roomSection(Room room) {
        Label name = UI.text(room.getName(), "device-room");
        VBox items = new VBox(2, deviceRow(room.getCamera()), deviceRow(room.getSensor()));
        VBox box = new VBox(5, name, items);
        box.getStyleClass().add("device-room-box");
        return box;
    }

    private HBox deviceRow(Device device) {
        StackPane icon = new StackPane(Icons.view(device.getIconKey(), 15));
        icon.getStyleClass().add("device-icon");
        Label name = UI.text(device.getName(), "device-name");
        Region spacer = UI.spacer();
        Region dot = new Region();
        dot.getStyleClass().addAll("dot", "dot-green");
        dot.setMinSize(7, 7);
        dot.setPrefSize(7, 7);
        dot.setMaxSize(7, 7);
        Label status = UI.text("Online", "device-status");

        Runnable update = () -> {
            dot.getStyleClass().removeAll("dot-green", "dot-grey");
            dot.getStyleClass().add(device.isOnline() ? "dot-green" : "dot-grey");
            status.setText(device.isOnline() ? "Online" : "Offline");
        };
        update.run();
        device.onlineProperty().addListener((observable, oldValue, newValue) -> update.run());

        HBox row = new HBox(7, icon, name, spacer, dot, status);
        row.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(spacer, Priority.ALWAYS);
        return row;
    }
}
