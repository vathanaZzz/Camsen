package com.camsen.ui;

import com.camsen.model.Room;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

/** Focused live-sensing window opened by "Enlarge View". */
public final class RoomFocusDialog {
    private RoomFocusDialog() {
    }

    public static void show(Room room) {
        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        Window owner = javafx.stage.Window.getWindows().stream()
                .filter(Window::isShowing)
                .findFirst().orElse(null);
        if (owner != null) {
            stage.initOwner(owner);
        }
        stage.setTitle("CAMSEN · " + room.getName() + " live sensing");

        SensingPane pane = new SensingPane(room);
        pane.setMinSize(900, 560);
        pane.setPrefSize(1040, 620);

        Label title = UI.text(room.getName(), "dialog-title");
        Label subtitle = UI.text("Wi-Fi presence, pose and vitals", "dialog-subtitle");
        VBox titles = new VBox(1, title, subtitle);

        Button close = UI.button("Close", "secondary-button");
        close.setOnAction(event -> stage.close());
        HBox header = new HBox(titles, UI.spacer(), close);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(19, 22, 19, 22));
        header.getStyleClass().add("dialog-header");

        BorderPane root = new BorderPane();
        root.getStyleClass().add("dialog-root");
        root.setTop(header);
        root.setCenter(pane);
        BorderPane.setMargin(pane, new Insets(0, 18, 18, 18));

        Scene scene = new Scene(root, 1080, 700);
        scene.getStylesheets().add(SceneManager.getInstance().stylesheet());
        stage.setScene(scene);
        stage.setOnShown(event -> pane.start());
        stage.setOnHidden(event -> pane.stop());
        stage.showAndWait();
    }
}
