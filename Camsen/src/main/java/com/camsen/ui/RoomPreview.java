package com.camsen.ui;

import com.camsen.model.PresenceState;
import com.camsen.model.Room;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.ArcType;

/** Small animated preview of a room's Wi-Fi field and detected occupant. */
public class RoomPreview extends Region {
    private final Canvas canvas = new Canvas();
    private final Room room;
    private double phase;

    public RoomPreview(Room room) {
        this.room = room;
        getStyleClass().add("room-preview");
        setMinHeight(96);
        setPrefHeight(96);
        getChildren().add(canvas);
        canvas.setMouseTransparent(true);

        room.presenceStateProperty().addListener((observable, oldValue, newValue) -> draw());
        room.fallDetectedProperty().addListener((observable, oldValue, newValue) -> draw());
        room.lastDetectionProperty().addListener((observable, oldValue, newValue) -> draw());
        widthProperty().addListener((observable, oldValue, newValue) -> draw());
        heightProperty().addListener((observable, oldValue, newValue) -> draw());
    }

    @Override
    protected void layoutChildren() {
        canvas.setWidth(getWidth());
        canvas.setHeight(getHeight());
        draw();
    }

    private void draw() {
        double width = getWidth();
        double height = getHeight();
        if (width <= 0 || height <= 0) {
            return;
        }
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.clearRect(0, 0, width, height);

        gc.setFill(new LinearGradient(0, 0, 1, 1, true, null,
                new Stop(0, Color.web("#071b13")),
                new Stop(1, Color.web("#0c2d1e"))));
        gc.fillRoundRect(0, 0, width, height, 14, 14);

        gc.setStroke(Color.web("#37e2a4", 0.07));
        gc.setLineWidth(1);
        for (double x = 12; x < width; x += 22) {
            gc.strokeLine(x, 0, x, height);
        }
        for (double y = 12; y < height; y += 22) {
            gc.strokeLine(0, y, width, y);
        }

        double originX = width * 0.14;
        double originY = height * 0.58;
        gc.setStroke(Color.web("#37e2a4", 0.25));
        for (int i = 1; i <= 3; i++) {
            double radius = i * width * 0.14 + phase;
            gc.strokeArc(originX - radius, originY - radius, radius * 2, radius * 2,
                    -55, 110, ArcType.OPEN);
        }
        gc.setFill(Color.web("#37e2a4", 0.9));
        gc.fillOval(originX - 3, originY - 3, 6, 6);

        PresenceState state = room.getPresenceState();
        if (room.isFallDetected()) {
            drawFall(gc, width, height);
        } else if (state == PresenceState.PRESENT) {
            drawPerson(gc, width * 0.63, height * 0.58, width, height, false);
        } else if (state == PresenceState.UNCERTAIN) {
            gc.setStroke(Color.web("#fdb022", 0.65));
            gc.setLineWidth(1.5);
            gc.strokeOval(width * 0.63 - 9, height * 0.44 - 9, 18, 18);
        } else {
            gc.setStroke(Color.web("#98a2b3", 0.32));
            gc.setLineWidth(1.2);
            gc.strokeRoundRect(width * 0.55, height * 0.35, width * 0.18, height * 0.28, 8, 8);
            gc.setStroke(Color.web("#98a2b3", 0.18));
            gc.strokeLine(width * 0.55, height * 0.63, width * 0.73, height * 0.63);
        }

        String tag = room.isFallDetected() ? "FALL" : state == PresenceState.PRESENT
                ? "SIGNAL LOCK" : state == PresenceState.UNCERTAIN ? "ANALYSING" : "NO MOTION";
        gc.setFont(javafx.scene.text.Font.font("Segoe UI", 8));
        gc.setFill(Color.web(room.isFallDetected() ? "#ff7b72" : "#7fe6bd", 0.9));
        gc.fillText(tag, 10, height - 9);
    }

    private void drawPerson(GraphicsContext gc, double x, double y,
                            double width, double height, boolean fall) {
        gc.setStroke(Color.web("#59ffc2", 0.18));
        gc.setLineWidth(8);
        gc.strokeOval(x - 9, y - 28, 18, 18);
        gc.strokeLine(x, y - 10, x, y + 12);
        gc.strokeLine(x - 13, y - 2, x + 13, y - 2);
        gc.strokeLine(x, y + 12, x - 10, y + 28);
        gc.strokeLine(x, y + 12, x + 10, y + 28);

        gc.setStroke(Color.web("#6dffc8", 0.95));
        gc.setLineWidth(1.8);
        gc.strokeOval(x - 7, y - 26, 14, 14);
        gc.strokeLine(x, y - 10, x, y + 10);
        gc.strokeLine(x - 11, y - 1, x + 11, y - 1);
        gc.strokeLine(x, y + 10, x - 9, y + 25);
        gc.strokeLine(x, y + 10, x + 9, y + 25);
        gc.setFill(Color.web("#d8fff1", 0.92));
        gc.fillOval(x - 2.5, y - 36, 5, 5);
    }

    private void drawFall(GraphicsContext gc, double width, double height) {
        double x = width * 0.63;
        double y = height * 0.63;
        gc.setStroke(Color.web("#ff6b6b", 0.24));
        gc.setLineWidth(9);
        gc.strokeOval(x - 26, y - 8, 15, 15);
        gc.strokeLine(x - 12, y, x + 12, y);
        gc.strokeLine(x - 7, y, x - 2, y + 16);
        gc.strokeLine(x + 4, y, x + 9, y + 16);
        gc.setStroke(Color.web("#ff8b85", 0.95));
        gc.setLineWidth(1.8);
        gc.strokeOval(x - 24, y - 6, 11, 11);
        gc.strokeLine(x - 11, y + 1, x + 12, y + 1);
        gc.strokeLine(x - 5, y + 1, x - 1, y + 15);
        gc.strokeLine(x + 4, y + 1, x + 8, y + 15);
    }
}
