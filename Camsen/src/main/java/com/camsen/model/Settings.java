package com.camsen.model;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

/** User-editable preferences shown on the settings screen. */
public class Settings {
    private final BooleanProperty fallPush = new SimpleBooleanProperty(true);
    private final BooleanProperty fallEmail = new SimpleBooleanProperty(true);
    private final BooleanProperty dailySummary = new SimpleBooleanProperty(true);
    private final StringProperty summaryTime = new SimpleStringProperty("08:00");
    private final BooleanProperty blurInView = new SimpleBooleanProperty(true);
    private final BooleanProperty poseOnly = new SimpleBooleanProperty(true);
    private final BooleanProperty presenceSensing = new SimpleBooleanProperty(true);
    private final BooleanProperty vitalsSensing = new SimpleBooleanProperty(true);
    private final StringProperty language = new SimpleStringProperty("English");

    public BooleanProperty fallPushProperty() {
        return fallPush;
    }

    public boolean isFallPush() {
        return fallPush.get();
    }

    public BooleanProperty fallEmailProperty() {
        return fallEmail;
    }

    public boolean isFallEmail() {
        return fallEmail.get();
    }

    public BooleanProperty dailySummaryProperty() {
        return dailySummary;
    }

    public boolean isDailySummary() {
        return dailySummary.get();
    }

    public StringProperty summaryTimeProperty() {
        return summaryTime;
    }

    public String getSummaryTime() {
        return summaryTime.get();
    }

    public BooleanProperty blurInViewProperty() {
        return blurInView;
    }

    public boolean isBlurInView() {
        return blurInView.get();
    }

    public BooleanProperty poseOnlyProperty() {
        return poseOnly;
    }

    public boolean isPoseOnly() {
        return poseOnly.get();
    }

    public BooleanProperty presenceSensingProperty() {
        return presenceSensing;
    }

    public boolean isPresenceSensing() {
        return presenceSensing.get();
    }

    public BooleanProperty vitalsSensingProperty() {
        return vitalsSensing;
    }

    public boolean isVitalsSensing() {
        return vitalsSensing.get();
    }

    public StringProperty languageProperty() {
        return language;
    }

    public String getLanguage() {
        return language.get();
    }
}
