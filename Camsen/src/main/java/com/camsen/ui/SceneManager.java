package com.camsen.ui;

import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.Objects;

/** Singleton navigator. */
public final class SceneManager {
    private static final SceneManager INSTANCE = new SceneManager();

    private Stage stage;
    private Scene scene;
    private View current;

    private SceneManager() {
    }

    public static SceneManager getInstance() {
        return INSTANCE;
    }

    public void init(Stage stage) {
        this.stage = stage;
    }

    public void show(View view) {
        if (current != null) {
            current.onHide();
        }
        current = view;
        if (scene == null) {
            scene = new Scene(view.getRoot(), 1280, 820);
            scene.getStylesheets().add(Objects.requireNonNull(
                    getClass().getResource("/com/camsen/styles.css")).toExternalForm());
            stage.setScene(scene);
        } else {
            scene.setRoot(view.getRoot());
        }
        view.onShow();
    }

    public String stylesheet() {
        return Objects.requireNonNull(getClass().getResource("/com/camsen/styles.css"))
                .toExternalForm();
    }
}
