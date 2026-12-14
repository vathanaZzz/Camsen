package com.camsen.ui;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

/** Round initials avatar with a deterministic colour. */
public class Avatar extends StackPane {
    private static final String[] BACKGROUNDS = {
            "linear-gradient(to bottom right, #6366f1, #4338ca)",
            "linear-gradient(to bottom right, #0ea5e9, #0369a1)",
            "linear-gradient(to bottom right, #10b981, #047857)",
            "linear-gradient(to bottom right, #f59e0b, #b45309)",
            "linear-gradient(to bottom right, #ef4444, #b91c1c)",
            "linear-gradient(to bottom right, #8b5cf6, #6d28d9)"
    };

    public Avatar(String fullName, double size) {
        Label initials = new Label(initials(fullName));
        initials.getStyleClass().add("avatar-initials");
        initials.setStyle("-fx-font-size: " + Math.max(9, size * 0.34) + "px;");
        getChildren().add(initials);
        setAlignment(Pos.CENTER);
        setMinSize(size, size);
        setPrefSize(size, size);
        setMaxSize(size, size);
        int index = Math.floorMod(fullName == null ? 0 : fullName.hashCode(), BACKGROUNDS.length);
        setStyle("-fx-background-radius: " + (size / 2) + "; -fx-background-color: "
                + BACKGROUNDS[index] + ";");
    }

    private static String initials(String name) {
        if (name == null || name.isBlank()) {
            return "?";
        }
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
        }
        return (parts[0].charAt(0) + "" + parts[parts.length - 1].charAt(0)).toUpperCase();
    }
}
