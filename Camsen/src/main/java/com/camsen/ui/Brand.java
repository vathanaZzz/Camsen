package com.camsen.ui;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/** CAMSEN wordmark with a small sensing mark. */
public class Brand extends HBox {
    public Brand(boolean large) {
        super(10);
        setAlignment(Pos.CENTER_LEFT);

        double markSize = large ? 44 : 36;
        StackPane mark = new StackPane(Icons.view("wifi", large ? 24 : 19, "icon-white"));
        mark.getStyleClass().add("brand-mark");
        mark.setMinSize(markSize, markSize);
        mark.setPrefSize(markSize, markSize);
        mark.setMaxSize(markSize, markSize);

        Label name = new Label("CAMSEN");
        name.getStyleClass().add(large ? "brand-name-large" : "brand-name");
        Label tag = new Label("SMART SECURITY");
        tag.getStyleClass().add("brand-tag");

        VBox words = new VBox(0, name, tag);
        words.setAlignment(Pos.CENTER_LEFT);
        getChildren().addAll(mark, words);
    }
}
