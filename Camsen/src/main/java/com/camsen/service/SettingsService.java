package com.camsen.service;

import com.camsen.model.Settings;

import java.util.prefs.Preferences;

/** Loads and saves preferences with the standard Java Preferences store. */
public class SettingsService {
    private final Preferences preferences =
            Preferences.userNodeForPackage(SettingsService.class);
    private final Settings settings = new Settings();

    public SettingsService() {
        load();
    }

    public Settings getSettings() {
        return settings;
    }

    private void load() {
        try {
            settings.fallPushProperty().set(preferences.getBoolean("fallPush", true));
            settings.fallEmailProperty().set(preferences.getBoolean("fallEmail", true));
            settings.dailySummaryProperty().set(preferences.getBoolean("dailySummary", true));
            settings.summaryTimeProperty().set(preferences.get("summaryTime", "08:00"));
            settings.blurInViewProperty().set(preferences.getBoolean("blurInView", true));
            settings.poseOnlyProperty().set(preferences.getBoolean("poseOnly", true));
            settings.presenceSensingProperty().set(preferences.getBoolean("presenceSensing", true));
            settings.vitalsSensingProperty().set(preferences.getBoolean("vitalsSensing", true));
            settings.languageProperty().set(preferences.get("language", "English"));
        } catch (RuntimeException ignored) {
            // A locked-down machine may not expose a Preferences store; defaults
            // are already in place.
        }
    }

    public void save() {
        try {
            preferences.putBoolean("fallPush", settings.isFallPush());
            preferences.putBoolean("fallEmail", settings.isFallEmail());
            preferences.putBoolean("dailySummary", settings.isDailySummary());
            preferences.put("summaryTime", settings.getSummaryTime());
            preferences.putBoolean("blurInView", settings.isBlurInView());
            preferences.putBoolean("poseOnly", settings.isPoseOnly());
            preferences.putBoolean("presenceSensing", settings.isPresenceSensing());
            preferences.putBoolean("vitalsSensing", settings.isVitalsSensing());
            preferences.put("language", settings.getLanguage());
        } catch (RuntimeException ignored) {
            // Preferences are best-effort for this desktop demo.
        }
    }
}
