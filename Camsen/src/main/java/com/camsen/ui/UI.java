package com.camsen.ui;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Optional;

/** Small factory helpers so views stay focused on layout. */
public final class UI {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH);
    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.ENGLISH);

    private UI() {
    }

    public static Region spacer() {
        Region region = new Region();
        HBox.setHgrow(region, Priority.ALWAYS);
        return region;
    }

    public static Region vSpacer() {
        Region region = new Region();
        VBox.setVgrow(region, Priority.ALWAYS);
        return region;
    }

    public static Label text(String value, String... styleClasses) {
        Label label = new Label(value);
        label.getStyleClass().addAll(styleClasses);
        return label;
    }

    public static HBox row(double spacing, Node... nodes) {
        HBox box = new HBox(spacing, nodes);
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }

    public static VBox column(double spacing, Node... nodes) {
        return new VBox(spacing, nodes);
    }

    public static Button button(String text, String... styleClasses) {
        Button button = new Button(text);
        button.getStyleClass().addAll(styleClasses);
        return button;
    }

    public static Button iconButton(String icon, String tooltip, String... styleClasses) {
        Button button = new Button();
        button.setGraphic(Icons.view(icon, 18));
        button.getStyleClass().addAll(styleClasses);
        button.setTooltip(new javafx.scene.control.Tooltip(tooltip));
        button.setFocusTraversable(false);
        return button;
    }

    public static Label chip(String text, String... styleClasses) {
        Label label = text(text, "chip");
        label.getStyleClass().addAll(styleClasses);
        return label;
    }

    public static String formatTime(LocalDateTime time) {
        return TIME.format(time);
    }

    public static String formatDay(LocalDateTime time) {
        return DAY.format(time);
    }

    public static String dayGroup(LocalDateTime time) {
        if (time.toLocalDate().equals(LocalDateTime.now().toLocalDate())) {
            return "Today";
        }
        if (time.toLocalDate().equals(LocalDateTime.now().minusDays(1).toLocalDate())) {
            return "Yesterday";
        }
        return time.format(DateTimeFormatter.ofPattern("d MMMM", Locale.ENGLISH));
    }

    public static String relativeTime(LocalDateTime time) {
        Duration elapsed = Duration.between(time, LocalDateTime.now());
        long minutes = Math.max(0, elapsed.toMinutes());
        if (minutes < 1) {
            return "just now";
        }
        if (minutes < 60) {
            return minutes + "m ago";
        }
        long hours = elapsed.toHours();
        if (hours < 24) {
            return hours + "h ago";
        }
        return time.format(DateTimeFormatter.ofPattern("d MMM · h:mm a", Locale.ENGLISH));
    }

    public static void info(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, message, ButtonType.OK);
        alert.setTitle("CAMSEN");
        alert.setHeaderText(title);
        alert.showAndWait();
    }

    public static boolean confirm(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message,
                ButtonType.CANCEL, ButtonType.OK);
        alert.setTitle("CAMSEN");
        alert.setHeaderText(title);
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }
}
