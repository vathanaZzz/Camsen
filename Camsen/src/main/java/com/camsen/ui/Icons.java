package com.camsen.ui;

import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;

import java.util.HashMap;
import java.util.Map;

/** Minimal inline SVG icon factory (no external icon font needed). */
public final class Icons {
    private static final Map<String, String> PATHS = new HashMap<>();

    static {
        PATHS.put("dashboard", "M3 3h7v7H3zM14 3h7v7h-7zM14 14h7v7h-7zM3 14h7v7H3z");
        PATHS.put("users", "M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2 M9 11a4 4 0 1 0 0-8 4 4 0 0 0 0 8 M23 21v-2a4 4 0 0 0-3-3.87 M16 3.13a4 4 0 0 1 0 7.75");
        PATHS.put("user", "M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2 M12 11a4 4 0 1 0 0-8 4 4 0 0 0 0 8");
        PATHS.put("activity", "M22 12h-4l-3 9L9 3l-3 9H2");
        PATHS.put("settings", "M4 21v-7 M4 10V3 M12 21v-9 M12 8V3 M20 21v-5 M20 12V3 M1 14h6 M9 8h6 M17 16h6");
        PATHS.put("logout", "M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4 M16 17l5-5-5-5 M21 12H9");
        PATHS.put("bell", "M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9 M13.73 21a2 2 0 0 1-3.46 0");
        PATHS.put("search", "M11 19a8 8 0 1 0 0-16 8 8 0 0 0 0 16z M21 21l-4.35-4.35");
        PATHS.put("plus", "M12 5v14 M5 12h14");
        PATHS.put("heart", "M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z");
        PATHS.put("wifi", "M5 12.55a11 11 0 0 1 14.08 0 M1.42 9a16 16 0 0 1 21.16 0 M8.53 16.11a6 6 0 0 1 6.95 0 M12 20h.01");
        PATHS.put("camera", "M23 19a2 2 0 0 1-2 2H3a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2h4l2-3h6l2 3h4a2 2 0 0 1 2 2z M12 17a4 4 0 1 0 0-8 4 4 0 0 0 0 8z");
        PATHS.put("home", "M3 9l9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z M9 22V12h6v10");
        PATHS.put("chevron-right", "M9 18l6-6-6-6");
        PATHS.put("chevron-down", "M6 9l6 6 6-6");
        PATHS.put("lock", "M5 11h14v11H5z M8 11V7a4 4 0 0 1 8 0v4");
        PATHS.put("shield", "M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z");
        PATHS.put("alert", "M10.29 3.86L1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.71 3.86a2 2 0 0 0-3.42 0z M12 9v4 M12 17h.01");
        PATHS.put("check", "M22 11.08V12a10 10 0 1 1-5.93-9.14 M22 4L12 14.01l-3-3");
        PATHS.put("server", "M4 4h16v6H4z M4 14h16v6H4z M8 7h.01 M8 17h.01");
        PATHS.put("light", "M9 18h6 M10 22h4 M12 2a7 7 0 0 0-4 12.74V17h8v-2.26A7 7 0 0 0 12 2z");
        PATHS.put("door", "M4 22h16 M6 22V4a2 2 0 0 1 2-2h8a2 2 0 0 1 2 2v18 M14 12h.01");
        PATHS.put("eye", "M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z M12 15a3 3 0 1 0 0-6 3 3 0 0 0 0 6z");
        PATHS.put("globe", "M12 22a10 10 0 1 0 0-20 10 10 0 0 0 0 20z M2 12h20 M12 2a15.3 15.3 0 0 1 4 10 15.3 15.3 0 0 1-4 10 15.3 15.3 0 0 1-4-10 15.3 15.3 0 0 1 4-10z");
        PATHS.put("help", "M12 22a10 10 0 1 0 0-20 10 10 0 0 0 0 20z M9.09 9a3 3 0 0 1 5.83 1c0 2-3 3-3 3 M12 17h.01");
        PATHS.put("arrow-right", "M5 12h14 M12 5l7 7-7 7");
        PATHS.put("clock", "M12 22a10 10 0 1 0 0-20 10 10 0 0 0 0 20z M12 6v6l4 2");
        PATHS.put("radio", "M4.9 19.1a10 10 0 0 1 0-14.2 M19.1 4.9a10 10 0 0 1 0 14.2 M7.8 16.2a6 6 0 0 1 0-8.4 M16.2 7.8a6 6 0 0 1 0 8.4 M12 13a1 1 0 1 0 0-2 1 1 0 0 0 0 2z");
        PATHS.put("moon", "M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z");
        PATHS.put("filter", "M22 3H2l8 9.46V19l4 2v-8.54L22 3z");
        PATHS.put("close", "M18 6L6 18 M6 6l12 12");
        PATHS.put("expand", "M8 3H5a2 2 0 0 0-2 2v3 M21 8V5a2 2 0 0 0-2-2h-3 M16 21h3a2 2 0 0 0 2-2v-3 M3 16v3a2 2 0 0 0 2 2h3");
        PATHS.put("map-pin", "M21 10c0 7-9 12-9 12S3 17 3 10a9 9 0 0 1 18 0z M12 13a3 3 0 1 0 0-6 3 3 0 0 0 0 6z");
        PATHS.put("power", "M18.36 6.64a9 9 0 1 1-12.73 0 M12 2v10");
    }

    private Icons() {
    }

    public static StackPane view(String key, double size) {
        return view(key, size, new String[0]);
    }

    public static StackPane view(String key, double size, String... extraClasses) {
        SVGPath path = new SVGPath();
        path.setContent(PATHS.getOrDefault(key, PATHS.get("activity")));
        path.getStyleClass().add("icon");
        path.getStyleClass().addAll(extraClasses);
        path.setFill(Color.TRANSPARENT);
        path.setStrokeWidth(1.7);
        path.setStrokeLineCap(StrokeLineCap.ROUND);
        path.setStrokeLineJoin(StrokeLineJoin.ROUND);

        double scale = size / 24.0;
        Group group = new Group(path);
        group.setScaleX(scale);
        group.setScaleY(scale);

        StackPane wrapper = new StackPane(group);
        wrapper.setMinSize(size, size);
        wrapper.setPrefSize(size, size);
        wrapper.setMaxSize(size, size);
        wrapper.setMouseTransparent(true);
        return wrapper;
    }

    public static Node glyph(String key, double size, String color) {
        StackPane wrapper = view(key, size);
        wrapper.getChildrenUnmodifiable().stream()
                .flatMap(node -> node instanceof Group group
                        ? group.getChildren().stream() : java.util.stream.Stream.of(node))
                .filter(node -> node instanceof SVGPath)
                .map(node -> (SVGPath) node)
                .forEach(path -> path.setStroke(Color.web(color)));
        return wrapper;
    }
}
