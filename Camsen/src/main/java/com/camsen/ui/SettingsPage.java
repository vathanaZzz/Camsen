package com.camsen.ui;

import com.camsen.AppContext;
import com.camsen.model.ActivityType;
import com.camsen.model.Room;
import com.camsen.model.Settings;
import com.camsen.model.Severity;
import com.camsen.model.User;
import com.camsen.util.SessionManager;
import javafx.beans.property.BooleanProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.LinkedHashMap;
import java.util.Map;

/** Profile, alert, privacy and system settings. */
public class SettingsPage extends AppPage {
    private final AppContext context;
    private final Settings settings;
    private final User user;
    private final TextField fullName = new TextField();
    private final Label saved = UI.text("", "saved-label");
    private final Map<String, String> times = new LinkedHashMap<>();

    public SettingsPage(AppContext context) {
        this.context = context;
        this.settings = context.settingsService().getSettings();
        this.user = SessionManager.getInstance().getCurrentUser();
    }

    @Override
    public String title() {
        return "Settings";
    }

    @Override
    public String subtitle() {
        return "Account, alerts, privacy and system health";
    }

    @Override
    protected javafx.scene.Parent build() {
        times.put("6:00 AM", "06:00");
        times.put("7:00 AM", "07:00");
        times.put("8:00 AM", "08:00");
        times.put("9:00 AM", "09:00");
        times.put("6:00 PM", "18:00");

        VBox left = new VBox(16,
                buildProfileCard(),
                buildFallCard(),
                buildHealthSummaryCard(),
                buildPrivacyCard());
        HBox.setHgrow(left, Priority.ALWAYS);
        left.setMaxWidth(Double.MAX_VALUE);

        VBox right = new VBox(16, buildSystemCard(), buildQuickLinksCard());
        right.setPrefWidth(324);
        right.setMinWidth(300);

        HBox columns = new HBox(18, left, right);
        columns.setAlignment(Pos.TOP_LEFT);

        VBox page = new VBox(columns);
        page.getStyleClass().add("page");
        page.setPadding(new Insets(24, 26, 28, 26));

        ScrollPane scroll = new ScrollPane(page);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("page-scroll");
        return scroll;
    }

    private VBox buildProfileCard() {
        VBox card = section("Profile", "How you appear to the rest of the care team");

        fullName.setText(user.getFullName());
        fullName.getStyleClass().add("dialog-field");
        TextField email = new TextField(user.getEmail());
        email.setEditable(false);
        email.getStyleClass().add("dialog-field");

        HBox identity = new HBox(12,
                new Avatar(user.getFullName(), 46),
                new VBox(2, UI.text(user.getFullName(), "detail-name"),
                        UI.chip(user.getRole().getLabel(),
                                user.getRole() == com.camsen.model.Role.ADMIN
                                        ? "chip-purple" : "chip-blue")));
        identity.setAlignment(Pos.CENTER_LEFT);

        HBox fields = new HBox(12,
                field("Full name", fullName),
                field("Email", email));
        HBox.setHgrow(fields.getChildren().get(0), Priority.ALWAYS);
        HBox.setHgrow(fields.getChildren().get(1), Priority.ALWAYS);

        Button save = UI.button("Save changes", "primary-button");
        save.setOnAction(event -> saveProfile());
        HBox actions = new HBox(10, saved, UI.spacer(), save);
        actions.setAlignment(Pos.CENTER_LEFT);

        card.getChildren().addAll(identity, fields, actions);
        return card;
    }

    private VBox buildFallCard() {
        VBox card = section("Fall alerts", "Choose how CAMSEN reaches you when a fall is detected");
        card.getChildren().addAll(
                switchRow("alert", "Push notifications", "Show an alert on this device",
                        settings.fallPushProperty()),
                switchRow("globe", "Email", "Send a message to " + user.getEmail(),
                        settings.fallEmailProperty()));
        return card;
    }

    private VBox buildHealthSummaryCard() {
        VBox card = section("Health check summary", "A daily digest of room occupancy and vitals");
        ComboBox<String> time = new ComboBox<>();
        time.getItems().addAll(times.keySet());
        time.setValue(labelForTime(settings.getSummaryTime()));
        time.getStyleClass().add("filter-combo");
        time.disableProperty().bind(settings.dailySummaryProperty().not());
        time.valueProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                settings.summaryTimeProperty().set(times.get(newValue));
            }
        });

        HBox row = switchRow("clock", "Daily summary", "Send a summary at a fixed time",
                settings.dailySummaryProperty());
        HBox timeRow = new HBox(10, UI.text("Delivery time", "switch-title"), UI.spacer(), time);
        timeRow.setAlignment(Pos.CENTER_LEFT);
        timeRow.setPadding(new Insets(2, 2, 2, 44));
        card.getChildren().addAll(row, timeRow);
        return card;
    }

    private VBox buildPrivacyCard() {
        VBox card = section("Privacy and detection",
                "CAMSEN senses presence, never identity");
        card.getChildren().addAll(
                switchRow("eye", "Blur in view", "Blur the live camera image by default",
                        settings.blurInViewProperty()),
                switchRow("shield", "Pose only, no identity", "Draw a skeleton instead of a person",
                        settings.poseOnlyProperty()),
                switchRow("wifi", "Wi-Fi sensing (RuView)", "Room presence and movement detection",
                        settings.presenceSensingProperty()),
                switchRow("heart", "Vital signs", "Estimate heart rate and breathing",
                        settings.vitalsSensingProperty()));
        return card;
    }

    private VBox buildSystemCard() {
        VBox card = section("System status", "Live health of your CAMSEN home");
        long cameras = context.deviceService().onlineCameras();
        long sensors = context.deviceService().onlineSensors();
        int total = context.deviceService().getRooms().size();

        card.getChildren().addAll(
                statusRow("server", "Server", "Online", true),
                statusRow("camera", "Cameras", cameras + "/" + total, cameras == total),
                statusRow("wifi", "Wi-Fi sensing", sensors + "/" + total + " nodes", sensors == total));
        return card;
    }

    private VBox buildQuickLinksCard() {
        VBox card = section("Quick links", "Language, help and version");

        ComboBox<String> language = new ComboBox<>();
        language.getItems().addAll("English", "Khmer", "French", "Chinese");
        language.setValue(settings.getLanguage());
        language.getStyleClass().add("filter-combo");
        language.valueProperty().bindBidirectional(settings.languageProperty());
        HBox languageRow = new HBox(10, Icons.view("globe", 17),
                UI.text("Language", "switch-title"), UI.spacer(), language);
        languageRow.setAlignment(Pos.CENTER_LEFT);

        Button help = UI.button("Open help centre", "link-button");
        help.setGraphic(Icons.view("help", 16));
        help.setOnAction(event -> UI.info("CAMSEN help",
                "Presence is estimated from Wi-Fi CSI. No cameras are required, "
                        + "and identity is never inferred."));

        card.getChildren().addAll(languageRow, new javafx.scene.control.Separator(),
                help,
                UI.text("Version 2.0.3 · Active", "version-label"));
        return card;
    }

    private VBox section(String title, String subtitle) {
        VBox card = new VBox(12);
        card.getStyleClass().add("card");
        card.setPadding(new Insets(18));
        card.getChildren().add(new VBox(2,
                UI.text(title, "card-title"),
                UI.text(subtitle, "card-subtitle")));
        return card;
    }

    private Node field(String label, TextField field) {
        VBox box = new VBox(4, UI.text(label, "field-label"), field);
        box.setMaxWidth(Double.MAX_VALUE);
        return box;
    }

    private HBox switchRow(String icon, String title, String subtitle,
                           BooleanProperty property) {
        StackPane mark = new StackPane(Icons.view(icon, 16));
        mark.getStyleClass().add("permission-icon");
        VBox text = new VBox(0,
                UI.text(title, "switch-title"),
                UI.text(subtitle, "switch-sub"));
        ToggleSwitch toggle = new ToggleSwitch();
        toggle.setSelected(property.get());
        toggle.selectedProperty().bindBidirectional(property);
        HBox row = new HBox(9, mark, text, UI.spacer(), toggle);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("switch-row");
        return row;
    }

    private HBox statusRow(String icon, String name, String value, boolean good) {
        StackPane mark = new StackPane(Icons.view(icon, 16));
        mark.getStyleClass().add("permission-icon");
        Label valueLabel = UI.text(value, good ? "status-good" : "status-warn");
        HBox row = new HBox(9, mark, UI.text(name, "switch-title"), UI.spacer(), valueLabel);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("switch-row");
        return row;
    }

    private String labelForTime(String value) {
        return times.entrySet().stream()
                .filter(entry -> entry.getValue().equals(value))
                .map(Map.Entry::getKey)
                .findFirst()
                .orElse("8:00 AM");
    }

    private void saveProfile() {
        String name = fullName.getText() == null ? "" : fullName.getText().trim();
        if (name.isEmpty()) {
            UI.info("Name required", "Please enter a display name.");
            return;
        }
        user.setFullName(name);
        context.settingsService().save();
        saved.setText("Saved just now");
        context.activityService().add(ActivityType.SECURITY, Severity.INFO,
                "Settings updated", "Profile and preferences saved", "Account");
    }

    @Override
    public void onShow() {
        fullName.setText(user.getFullName());
        saved.setText("");
    }
}
