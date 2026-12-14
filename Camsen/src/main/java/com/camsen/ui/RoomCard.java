package com.camsen.ui;

import com.camsen.model.Room;
import com.camsen.model.WifiReading;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.function.Consumer;

/** Room summary card with a live thumbnail and occupants indicator. */
public class RoomCard extends VBox {
    private final Room room;
    private final Label status = UI.text("", "chip");
    private final Label signal = UI.text("--", "room-signal-text");
    private final RoomPreview preview;
    private boolean selected;

    public RoomCard(Room room, Consumer<Room> onSelect, Consumer<Room> onEnlarge) {
        super(10);
        this.room = room;
        this.preview = new RoomPreview(room);
        getStyleClass().add("card");
        getStyleClass().add("room-card");
        setPadding(new Insets(13));
        setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(this, Priority.ALWAYS);

        StackPane roomIcon = new StackPane(Icons.view("home", 17));
        roomIcon.getStyleClass().add("room-icon");
        Label name = UI.text(room.getName(), "room-name");
        Label detail = UI.text(room.getCamera().getResolution() + " camera", "room-detail");
        VBox titles = new VBox(1, name, detail);
        HBox titleBox = new HBox(9, roomIcon, titles);
        titleBox.setAlignment(Pos.CENTER_LEFT);

        HBox head = new HBox(8, titleBox, UI.spacer(), status);
        head.setAlignment(Pos.CENTER_LEFT);

        Button enlarge = new Button("Enlarge View");
        enlarge.setGraphic(Icons.view("expand", 14));
        enlarge.getStyleClass().addAll("link-button", "room-link");
        enlarge.setOnAction(event -> {
            event.consume();
            onEnlarge.accept(room);
        });

        Label signalIcon = new Label();
        signalIcon.setGraphic(Icons.view("wifi", 14));
        HBox signalBox = new HBox(5, signalIcon, signal);
        signalBox.setAlignment(Pos.CENTER_LEFT);
        HBox foot = new HBox(8, signalBox, UI.spacer(), enlarge);
        foot.setAlignment(Pos.CENTER_LEFT);

        getChildren().addAll(head, preview, foot);
        setOnMouseClicked(event -> onSelect.accept(room));
        status.setMouseTransparent(true);
        updateState();
        updateSignal();

        room.presenceStateProperty().addListener((observable, oldValue, newValue) -> updateState());
        room.fallDetectedProperty().addListener((observable, oldValue, newValue) -> updateState());
        room.getSensor().lastReadingProperty().addListener(
                (observable, oldValue, newValue) -> updateSignal());
    }

    public Room getRoom() {
        return room;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
        getStyleClass().remove("room-card-selected");
        if (selected) {
            getStyleClass().add("room-card-selected");
        }
    }

    private void updateState() {
        status.getStyleClass().removeAll("chip-green", "chip-amber", "chip-red", "chip-grey");
        if (room.isFallDetected()) {
            status.setText("Fall alert");
            status.getStyleClass().add("chip-red");
        } else if (room.isOccupied()) {
            status.setText("Person detected");
            status.getStyleClass().add("chip-green");
        } else if (room.getPresenceState() == com.camsen.model.PresenceState.UNCERTAIN) {
            status.setText("Analysing");
            status.getStyleClass().add("chip-amber");
        } else {
            status.setText("Room empty");
            status.getStyleClass().add("chip-grey");
        }
    }

    private void updateSignal() {
        WifiReading reading = room.getSensor().getLastReading();
        if (reading == null) {
            signal.setText("Waiting for signal");
            return;
        }
        signal.setText(String.format("%.0f dBm · %s", reading.rssiDbm(), reading.signalLabel()));
    }
}
