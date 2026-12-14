package com.camsen.ui;

import javafx.scene.Parent;

/** Every screen exposes a root node and optional lifecycle hooks. */
public interface View {
    Parent getRoot();

    default void onShow() {
    }

    default void onHide() {
    }
}
