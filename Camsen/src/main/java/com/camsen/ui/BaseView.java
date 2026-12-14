package com.camsen.ui;

import javafx.scene.Parent;

/** Template method: builds the root lazily, once. */
public abstract class BaseView implements View {
    private Parent root;

    @Override
    public final Parent getRoot() {
        if (root == null) {
            root = build();
        }
        return root;
    }

    protected abstract Parent build();
}
