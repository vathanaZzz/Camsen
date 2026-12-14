package com.camsen.ui;

import com.camsen.model.SmartControl;
import com.camsen.service.DeviceService;
import com.camsen.util.SessionManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/** Toggle panel for personalized smart controls. */
public class ControlCard extends VBox {
    public ControlCard(DeviceService deviceService) {
        super(12);
        getStyleClass().add("card");
        setPadding(new Insets(16));

        Label title = UI.text("Personalized control", "card-title");
        Label subtitle = UI.text("Devices you choose to automate", "card-subtitle");
        HBox top = new HBox(new VBox(1, title, subtitle), UI.spacer(),
                Icons.view("power", 19));
        top.setAlignment(Pos.CENTER_LEFT);

        VBox rows = new VBox(10);
        boolean allowed = SessionManager.getInstance().isLoggedIn()
                && SessionManager.getInstance().getCurrentUser().canControlDevices();
        for (SmartControl control : deviceService.getControls()) {
            rows.getChildren().add(controlRow(control, allowed));
        }
        getChildren().addAll(top, rows);
    }

    private HBox controlRow(SmartControl control, boolean allowed) {
        StackPane icon = new StackPane(Icons.view(control.getIconKey(), 15));
        icon.getStyleClass().add("device-icon");
        Label name = UI.text(control.getName(), "device-name");
        Label category = UI.text(control.getCategory(), "device-sub");
        VBox text = new VBox(0, name, category);

        ToggleSwitch toggle = new ToggleSwitch();
        toggle.setSelected(control.isOn());
        toggle.setDisable(!allowed);
        toggle.selectedProperty().bindBidirectional(control.activeProperty());

        HBox row = new HBox(9, icon, text, UI.spacer(), toggle);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("control-row");
        row.setPadding(new Insets(2, 0, 2, 0));
        return row;
    }
}
