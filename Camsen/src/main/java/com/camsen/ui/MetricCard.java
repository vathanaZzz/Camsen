package com.camsen.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/** Compact metric tile used below the live sensing view. */
public class MetricCard extends VBox {
    private final Label value = UI.text("--", "metric-value");
    private final Label caption = UI.text("", "metric-caption");
    private final ProgressBar progress = new ProgressBar(0);

    public MetricCard(String icon, String title) {
        super(8);
        getStyleClass().add("card");
        setPadding(new Insets(14, 16, 14, 16));

        StackPane mark = new StackPane(Icons.view(icon, 17));
        mark.getStyleClass().add("metric-icon");
        Label titleLabel = UI.text(title, "metric-title");
        HBox head = new HBox(8, mark, titleLabel);
        head.setAlignment(Pos.CENTER_LEFT);

        progress.getStyleClass().add("metric-progress");
        progress.setMaxWidth(Double.MAX_VALUE);
        progress.setPrefHeight(5);
        caption.setWrapText(true);

        getChildren().addAll(head, value, progress, caption);
    }

    public void setValue(String text) {
        value.setText(text);
    }

    public void setCaption(String text) {
        caption.setText(text);
    }

    public void setProgress(double value) {
        progress.setProgress(Math.max(0, Math.min(1, value)));
    }
}
