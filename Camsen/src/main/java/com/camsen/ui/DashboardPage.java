package com.camsen.ui;

import com.camsen.AppContext;
import com.camsen.model.DetectionResult;
import com.camsen.model.Room;
import com.camsen.model.WifiReading;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

/** Main dashboard page: room strip, live RuView feed and side panels. */
public class DashboardPage extends AppPage {
    private final AppContext context;
    private final List<RoomCard> roomCards = new ArrayList<>();
    private final StackPane sensingHost = new StackPane();
    private final MetricCard signalMetric = new MetricCard("wifi", "Wi-Fi signal");
    private final MetricCard motionMetric = new MetricCard("activity", "CSI motion");
    private final MetricCard confidenceMetric = new MetricCard("shield", "Detection confidence");
    private final VBox rightPanel = new VBox(16);
    private Room selectedRoom;
    private SensingPane sensingPane;
    private boolean visible;
    private boolean listenersAdded;

    public DashboardPage(AppContext context) {
        this.context = context;
        this.selectedRoom = context.deviceService().getRooms().get(0);
    }

    @Override
    public String title() {
        return "Dashboard";
    }

    @Override
    public String subtitle() {
        return "Wi-Fi presence and control room";
    }

    @Override
    protected javafx.scene.Parent build() {
        VBox page = new VBox(18);
        page.getStyleClass().add("page");
        page.setPadding(new Insets(24, 26, 28, 26));

        page.getChildren().addAll(buildHeading(), buildRoomStrip(), buildBody());

        ScrollPane scroll = new ScrollPane(page);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("page-scroll");
        return scroll;
    }

    private Node buildHeading() {
        Label title = UI.text("Control room", "page-heading");
        Label subtitle = UI.text("Live presence and vital signs from your Wi-Fi sensing network",
                "page-subheading");
        VBox titles = new VBox(2, title, subtitle);

        Region dot = new Region();
        dot.getStyleClass().addAll("dot", "dot-green");
        dot.setMinSize(7, 7);
        dot.setPrefSize(7, 7);
        dot.setMaxSize(7, 7);
        Label active = UI.text("Sensing active", "status-pill-text");
        HBox pill = new HBox(7, dot, active);
        pill.getStyleClass().add("status-pill");
        pill.setAlignment(Pos.CENTER);

        HBox heading = new HBox(titles, UI.spacer(), pill);
        heading.setAlignment(Pos.CENTER_LEFT);
        return heading;
    }

    private Node buildRoomStrip() {
        HBox strip = new HBox(14);
        for (Room room : context.deviceService().getRooms()) {
            RoomCard card = new RoomCard(room, this::selectRoom, this::openFocus);
            roomCards.add(card);
            strip.getChildren().add(card);
            HBox.setHgrow(card, Priority.ALWAYS);
        }
        return strip;
    }

    private Node buildBody() {
        VBox left = new VBox(16);
        HBox.setHgrow(left, Priority.ALWAYS);

        sensingHost.getStyleClass().add("sensing-host");
        sensingHost.setMinHeight(392);
        VBox.setVgrow(sensingHost, Priority.ALWAYS);
        loadSensingPane(selectedRoom);

        HBox metrics = new HBox(12, signalMetric, motionMetric, confidenceMetric);
        for (MetricCard card : List.of(signalMetric, motionMetric, confidenceMetric)) {
            HBox.setHgrow(card, Priority.ALWAYS);
            card.setMaxWidth(Double.MAX_VALUE);
        }

        left.getChildren().addAll(sensingHost, metrics);

        rightPanel.setPrefWidth(316);
        rightPanel.setMinWidth(290);
        rightPanel.getChildren().addAll(
                new DeviceStatusCard(context.deviceService()),
                new ControlCard(context.deviceService()));

        HBox body = new HBox(18, left, rightPanel);
        body.setAlignment(Pos.TOP_LEFT);
        return body;
    }

    private void loadSensingPane(Room room) {
        if (sensingPane != null) {
            sensingPane.stop();
        }
        selectedRoom = room;
        sensingPane = new SensingPane(room);
        sensingHost.getChildren().setAll(sensingPane);
        if (visible) {
            sensingPane.start();
        }
        for (RoomCard card : roomCards) {
            card.setSelected(card.getRoom() == room);
        }
        refreshMetrics();
    }

    private void selectRoom(Room room) {
        if (room != selectedRoom) {
            loadSensingPane(room);
        }
    }

    private void openFocus(Room room) {
        RoomFocusDialog.show(room);
    }

    private void refreshMetrics() {
        if (selectedRoom == null) {
            return;
        }
        WifiReading reading = selectedRoom.getSensor().getLastReading();
        DetectionResult detection = selectedRoom.getLastDetection();

        if (reading == null) {
            signalMetric.setValue("--");
            signalMetric.setCaption("Waiting for a Wi-Fi sample");
            signalMetric.setProgress(0);
        } else {
            signalMetric.setValue(String.format("%.0f dBm", reading.rssiDbm()));
            signalMetric.setCaption(reading.signalLabel() + " link · CSI node online");
            signalMetric.setProgress(reading.quality() / 100.0);
        }

        if (detection == null) {
            motionMetric.setValue("--");
            motionMetric.setCaption("No detection window yet");
            motionMetric.setProgress(0);
            confidenceMetric.setValue("--");
            confidenceMetric.setCaption("Analysing first samples");
            confidenceMetric.setProgress(0);
        } else {
            motionMetric.setValue(String.format("%.2f", detection.motionIndex()));
            motionMetric.setCaption(detection.motionLabel() + " movement in "
                    + selectedRoom.getName());
            motionMetric.setProgress(Math.min(1, detection.motionIndex()));
            confidenceMetric.setValue(detection.confidenceLabel());
            confidenceMetric.setCaption(selectedRoom.statusText() + " · "
                    + detection.peopleCount() + " occupant(s)");
            confidenceMetric.setProgress(detection.confidence());
        }
    }

    @Override
    public void onShow() {
        visible = true;
        if (sensingPane != null) {
            sensingPane.start();
        }
        if (!listenersAdded) {
            for (Room room : context.deviceService().getRooms()) {
                room.lastDetectionProperty().addListener((observable, oldValue, newValue) -> {
                    if (room == selectedRoom) {
                        refreshMetrics();
                    }
                });
                room.getSensor().lastReadingProperty().addListener(
                        (observable, oldValue, newValue) -> {
                            if (room == selectedRoom) {
                                refreshMetrics();
                            }
                        });
            }
            listenersAdded = true;
        }
        refreshMetrics();
    }

    @Override
    public void onHide() {
        visible = false;
        if (sensingPane != null) {
            sensingPane.stop();
        }
    }
}
