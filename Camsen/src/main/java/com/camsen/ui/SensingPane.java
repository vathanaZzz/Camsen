package com.camsen.ui;

import com.camsen.model.DetectionResult;
import com.camsen.model.PresenceState;
import com.camsen.model.Room;
import com.camsen.model.WifiReading;
import javafx.animation.AnimationTimer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.ArcType;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.List;

/** Large RuView live viewer: draws the Wi-Fi field, pose and signal waveform. */
public class SensingPane extends StackPane {
    private final Room room;
    private final Canvas canvas = new Canvas();
    private final Label stateLabel = UI.text("", "chip");
    private final Label confidenceLabel = UI.text("--", "sensing-meta");
    private final Label roomLabel = UI.text("", "sensing-room");
    private final Label heartLabel = UI.text("--", "sensing-value");
    private final Label breathingLabel = UI.text("--", "sensing-value");
    private final Label rssiLabel = UI.text("--", "sensing-value");
    private final Label peopleLabel = UI.text("--", "sensing-value");
    private final Label sensorLabel = UI.text("Sensing node online", "sensing-meta");
    private AnimationTimer timer;
    private double phase;

    public SensingPane(Room room) {
        this.room = room;
        setMinSize(620, 392);
        setPrefSize(720, 440);
        getStyleClass().add("sensing-pane");
        setClip(new javafx.scene.shape.Rectangle());

        getChildren().addAll(canvas, buildOverlay());
        canvas.setMouseTransparent(true);
        setOnMouseClicked(event -> requestFocus());

        room.presenceStateProperty().addListener((observable, oldValue, newValue) -> refresh());
        room.lastDetectionProperty().addListener((observable, oldValue, newValue) -> refresh());
        room.fallDetectedProperty().addListener((observable, oldValue, newValue) -> refresh());
        room.getSensor().onlineProperty().addListener((observable, oldValue, newValue) -> refresh());
        room.getSensor().lastReadingProperty().addListener(
                (observable, oldValue, newValue) -> refresh());
        widthProperty().addListener((observable, oldValue, newValue) -> resizeCanvas());
        heightProperty().addListener((observable, oldValue, newValue) -> resizeCanvas());
        refresh();
    }

    private BorderPane buildOverlay() {
        BorderPane overlay = new BorderPane();
        overlay.setPadding(new Insets(18, 20, 16, 20));
        overlay.setMouseTransparent(true);

        Label brand = UI.text("RuView", "sensing-brand");
        Label subtitle = UI.text("WI-FI DENSEPOSE SENSING OBSERVATORY", "sensing-subtitle");
        VBox brandBox = new VBox(1, brand, subtitle);

        Region dot = new Region();
        dot.getStyleClass().addAll("dot", "dot-green");
        dot.setMinSize(7, 7);
        dot.setPrefSize(7, 7);
        dot.setMaxSize(7, 7);
        Label live = UI.text("LIVE", "live-badge");
        HBox liveBox = new HBox(6, dot, live);
        liveBox.getStyleClass().add("live-pill");
        liveBox.setAlignment(Pos.CENTER);

        HBox top = new HBox(10, brandBox, UI.spacer(), roomLabel, liveBox);
        top.setAlignment(Pos.CENTER_LEFT);

        HBox stateRow = new HBox(10, stateLabel, confidenceLabel, UI.spacer(), sensorLabel);
        stateRow.setAlignment(Pos.CENTER_LEFT);

        HBox metrics = new HBox(26,
                metric("heart", "Heart rate", heartLabel),
                metric("radio", "Breathing", breathingLabel),
                metric("wifi", "Signal", rssiLabel),
                metric("users", "In room", peopleLabel));

        VBox bottom = new VBox(10, stateRow, metrics);
        bottom.getStyleClass().add("sensing-bottom");

        overlay.setTop(top);
        overlay.setBottom(bottom);
        return overlay;
    }

    private VBox metric(String icon, String title, Label value) {
        HBox head = new HBox(6, Icons.view(icon, 14, "icon-soft"), UI.text(title, "sensing-label"));
        head.setAlignment(Pos.CENTER_LEFT);
        VBox box = new VBox(2, head, value);
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }

    public void start() {
        if (timer != null) {
            return;
        }
        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                phase += 0.038;
                draw();
            }
        };
        timer.start();
    }

    public void stop() {
        if (timer != null) {
            timer.stop();
            timer = null;
        }
    }

    @Override
    protected void layoutChildren() {
        super.layoutChildren();
        resizeCanvas();
    }

    private void resizeCanvas() {
        double width = getWidth();
        double height = getHeight();
        if (width > 0 && height > 0) {
            canvas.setWidth(width);
            canvas.setHeight(height);
            if (getClip() instanceof javafx.scene.shape.Rectangle clip) {
                clip.setWidth(width);
                clip.setHeight(height);
                clip.setArcWidth(26);
                clip.setArcHeight(26);
            }
            draw();
        }
    }

    private void refresh() {
        stateLabel.getStyleClass().removeAll("chip-green", "chip-amber", "chip-red", "chip-grey");
        if (room.isFallDetected()) {
            stateLabel.setText("Fall detected");
            stateLabel.getStyleClass().add("chip-red");
        } else if (room.getPresenceState() == PresenceState.PRESENT) {
            stateLabel.setText("Person detected");
            stateLabel.getStyleClass().add("chip-green");
        } else if (room.getPresenceState() == PresenceState.UNCERTAIN) {
            stateLabel.setText("Analysing signal");
            stateLabel.getStyleClass().add("chip-amber");
        } else {
            stateLabel.setText("Room empty");
            stateLabel.getStyleClass().add("chip-grey");
        }

        DetectionResult detection = room.getLastDetection();
        confidenceLabel.setText(detection == null ? "--" : detection.confidenceLabel() + " confidence");
        heartLabel.setText(detection == null || !detection.vitals().hasReading()
                ? "--" : detection.vitals().heartLabel());
        breathingLabel.setText(detection == null || !detection.vitals().hasReading()
                ? "--" : detection.vitals().breathingLabel());
        WifiReading reading = room.getSensor().getLastReading();
        rssiLabel.setText(reading == null ? "--" : String.format("%.0f dBm", reading.rssiDbm()));
        peopleLabel.setText(detection == null ? "--" : String.valueOf(detection.peopleCount()));
        roomLabel.setText(room.getName() + " · " + room.getCamera().getResolution());
        sensorLabel.setText(room.getSensor().isOnline()
                ? "Sensing node online" : "Sensing node offline");
        draw();
    }

    private void draw() {
        double width = canvas.getWidth();
        double height = canvas.getHeight();
        if (width <= 0 || height <= 0) {
            return;
        }
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.clearRect(0, 0, width, height);

        gc.setFill(new LinearGradient(0, 0, 1, 1, true, null,
                new Stop(0, Color.web("#04140e")),
                new Stop(0.55, Color.web("#082117")),
                new Stop(1, Color.web("#0c2d1e"))));
        gc.fillRoundRect(0, 0, width, height, 26, 26);

        gc.setFill(new RadialGradient(0, 0, 0.62, 0.52, 0.52, true, null,
                new Stop(0, Color.web("#21e6a1", 0.10)),
                new Stop(1, Color.web("#21e6a1", 0))));
        gc.fillRoundRect(0, 0, width, height, 26, 26);

        gc.setStroke(Color.web("#4df0b4", 0.055));
        gc.setLineWidth(1);
        double cell = 34;
        for (double x = 18; x < width - 10; x += cell) {
            gc.strokeLine(x, 12, x, height - 12);
        }
        for (double y = 16; y < height - 10; y += cell) {
            gc.strokeLine(12, y, width - 12, y);
        }

        double originX = width * 0.16;
        double originY = height * 0.57;

        gc.setStroke(Color.web("#52ffc4", 0.22));
        gc.setLineWidth(1.2);
        for (int i = 1; i <= 4; i++) {
            double radius = i * 40 + (phase * 22 % 40);
            gc.strokeArc(originX - radius, originY - radius, radius * 2, radius * 2,
                    -62, 124, ArcType.OPEN);
        }

        gc.setFill(Color.web("#a9ffdc", 0.9));
        gc.fillOval(originX - 5, originY - 5, 10, 10);
        gc.setStroke(Color.web("#52ffc4", 0.7));
        gc.setLineWidth(1.4);
        gc.strokeOval(originX - 10, originY - 10, 20, 20);

        PresenceState state = room.getPresenceState();
        if (room.isFallDetected()) {
            drawPerson(gc, width * 0.64, height * 0.60, true);
            drawAlertHalo(gc, width * 0.64, height * 0.59);
        } else if (state == PresenceState.PRESENT) {
            drawPerson(gc, width * 0.64, height * 0.57, false);
        } else if (state == PresenceState.UNCERTAIN) {
            gc.setStroke(Color.web("#fdb022", 0.7));
            gc.setLineWidth(1.6);
            gc.strokeOval(width * 0.64 - 36, height * 0.46 - 36, 72, 72);
            gc.setFont(Font.font("Segoe UI", FontWeight.MEDIUM, 10));
            gc.setFill(Color.web("#fdb022", 0.9));
            gc.fillText("No body signature yet", width * 0.64 - 54, height * 0.70);
        } else {
            drawEmptyRoom(gc, width, height);
        }

        drawWaveform(gc, width, height);
    }

    private void drawPerson(GraphicsContext gc, double x, double y, boolean fall) {
        double wave = Math.sin(phase) * 4;
        Color glow = fall ? Color.web("#ff6b6b", 0.18) : Color.web("#49ffbe", 0.18);
        Color bone = fall ? Color.web("#ff8d88", 0.95) : Color.web("#6dffc8", 0.95);

        gc.setStroke(glow);
        gc.setLineWidth(9);
        if (fall) {
            gc.strokeOval(x - 22 + wave, y + 18, 18, 18);
            gc.strokeLine(x - 4, y + 28, x + 34, y + 28);
            gc.strokeLine(x + 4, y + 28, x + 12, y + 44);
            gc.strokeLine(x + 22, y + 28, x + 30, y + 44);
        } else {
            gc.strokeOval(x - 11, y - 54, 22, 22);
            gc.strokeLine(x, y - 32, x, y + 2);
            gc.strokeLine(x - 22, y - 30 + wave, x + 22, y - 30 - wave);
            gc.strokeLine(x, y + 2, x - 17, y + 38);
            gc.strokeLine(x, y + 2, x + 17, y + 38);
        }

        gc.setStroke(bone);
        gc.setLineWidth(2.0);
        if (fall) {
            gc.strokeOval(x - 19 + wave, y + 21, 13, 13);
            gc.strokeLine(x - 3, y + 29, x + 33, y + 29);
            gc.strokeLine(x + 5, y + 29, x + 13, y + 43);
            gc.strokeLine(x + 22, y + 29, x + 30, y + 43);
            gc.setFill(Color.web("#ffe3e1", 0.95));
            gc.fillOval(x + wave - 15, y + 24, 5, 5);
        } else {
            gc.strokeOval(x - 9, y - 52, 18, 18);
            gc.strokeLine(x, y - 32, x, y + 0);
            gc.strokeLine(x - 20, y - 28 + wave, x + 20, y - 28 - wave);
            gc.strokeLine(x, y + 0, x - 15, y + 34);
            gc.strokeLine(x, y + 0, x + 15, y + 34);
            gc.setFill(Color.web("#e2fff5", 0.95));
            gc.fillOval(x - 2.5, y - 45, 5, 5);
        }
    }

    private void drawAlertHalo(GraphicsContext gc, double x, double y) {
        gc.setStroke(Color.web("#ff5c55", 0.22));
        gc.setLineWidth(2);
        double radius = 76 + Math.sin(phase * 2) * 8;
        gc.strokeOval(x - radius, y - radius, radius * 2, radius * 2);
    }

    private void drawEmptyRoom(GraphicsContext gc, double width, double height) {
        double x = width * 0.64;
        double y = height * 0.57;
        gc.setStroke(Color.web("#93a7a0", 0.30));
        gc.setLineWidth(1.2);
        gc.strokeRoundRect(x - 52, y - 82, 104, 132, 12, 12);
        gc.strokeLine(x - 52, y - 54, x + 52, y - 54);
        gc.setStroke(Color.web("#93a7a0", 0.18));
        gc.strokeLine(x - 38, y + 50, x + 38, y + 50);
        gc.setFont(Font.font("Segoe UI", FontWeight.MEDIUM, 10));
        gc.setFill(Color.web("#c2d6ce", 0.65));
        gc.fillText("No body signature", x - 42, y + 72);
    }

    private void drawWaveform(GraphicsContext gc, double width, double height) {
        List<WifiReading> history = room.getSensor().getHistory();
        if (history.size() < 2) {
            return;
        }
        int from = Math.max(0, history.size() - 42);
        List<WifiReading> points = history.subList(from, history.size());

        double left = width * 0.34;
        double right = width - 28;
        double base = height * 0.83;
        double amplitude = height * 0.055;

        gc.setStroke(Color.web("#52ffc4", 0.10));
        gc.setLineWidth(1);
        gc.strokeLine(left, base, right, base);

        gc.setStroke(Color.web("#52ffc4", 0.65));
        gc.setLineWidth(1.5);
        gc.beginPath();
        for (int i = 0; i < points.size(); i++) {
            double x = left + (right - left) * i / (points.size() - 1.0);
            double normalized = (points.get(i).csiVariance() - 0.05) / 0.85;
            double y = base - Math.max(0, Math.min(1, normalized)) * amplitude * 3;
            if (i == 0) {
                gc.moveTo(x, y);
            } else {
                gc.lineTo(x, y);
            }
        }
        gc.stroke();

        gc.setStroke(Color.web("#fdb022", 0.5));
        gc.setLineWidth(1);
        gc.beginPath();
        for (int i = 0; i < points.size(); i++) {
            double x = left + (right - left) * i / (points.size() - 1.0);
            double normalized = (points.get(i).rssiDbm() + 70) / 28;
            double y = base + 16 - Math.max(0, Math.min(1, normalized)) * amplitude;
            if (i == 0) {
                gc.moveTo(x, y);
            } else {
                gc.lineTo(x, y);
            }
        }
        gc.stroke();

        gc.setFont(Font.font("Segoe UI", 8));
        gc.setFill(Color.web("#7fb9a1", 0.7));
        gc.fillText("CSI VARIANCE", left, base - amplitude * 3 - 7);
        gc.fillText("RSSI", left, base + 30);
    }
}
