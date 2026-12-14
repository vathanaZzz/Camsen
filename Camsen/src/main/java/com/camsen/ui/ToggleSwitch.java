package com.camsen.ui;

import javafx.animation.TranslateTransition;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.geometry.Pos;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

/** An iOS-style switch that binds cleanly to boolean model properties. */
public class ToggleSwitch extends StackPane {
    private final BooleanProperty selected = new SimpleBooleanProperty(false);
    private final Region thumb = new Region();

    public ToggleSwitch() {
        getStyleClass().add("toggle-switch");
        thumb.getStyleClass().add("toggle-thumb");
        setAlignment(Pos.CENTER_LEFT);
        setMinSize(42, 24);
        setPrefSize(42, 24);
        setMaxSize(42, 24);
        thumb.setMinSize(18, 18);
        thumb.setPrefSize(18, 18);
        thumb.setMaxSize(18, 18);
        thumb.setTranslateX(3);
        getChildren().add(thumb);

        setOnMouseClicked(event -> selected.set(!selected.get()));
        selected.addListener((observable, oldValue, newValue) -> render(newValue, true));
    }

    public BooleanProperty selectedProperty() {
        return selected;
    }

    public boolean isSelected() {
        return selected.get();
    }

    public void setSelected(boolean value) {
        selected.set(value);
        render(value, false);
    }

    private void render(boolean on, boolean animate) {
        getStyleClass().remove("on");
        if (on) {
            getStyleClass().add("on");
        }
        double target = on ? 21 : 3;
        if (animate) {
            TranslateTransition transition = new TranslateTransition(Duration.millis(130), thumb);
            transition.setToX(target);
            transition.play();
        } else {
            thumb.setTranslateX(target);
        }
    }
}
