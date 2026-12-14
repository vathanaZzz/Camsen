package com.camsen.ui;

/** A full page hosted inside the main shell. */
public abstract class AppPage extends BaseView {
    public abstract String title();

    public abstract String subtitle();

    @Override
    public void onShow() {
    }

    @Override
    public void onHide() {
    }
}
