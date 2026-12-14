package com.camsen.ui;

import com.camsen.AppContext;
import com.camsen.model.ActivityEvent;
import com.camsen.model.ActivityFilter;
import com.camsen.model.DetectionResult;
import com.camsen.model.Room;
import javafx.collections.ListChangeListener;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.List;

/** Activity log with summary counters and live health-check panel. */
public class ActivityLogPage extends AppPage {
    private final AppContext context;
    private final VBox eventList = new VBox(4);
    private final Label alertsValue = UI.text("0", "summary-value");
    private final Label healthValue = UI.text("0", "summary-value");
    private final Label devicesValue = UI.text("0/0", "summary-value");
    private ActivityFilter filter = ActivityFilter.ALL;
    private boolean listenerAdded;

    public ActivityLogPage(AppContext context) {
        this.context = context;
    }

    @Override
    public String title() {
        return "Activity Log";
    }

    @Override
    public String subtitle() {
        return "Every presence, alert and health check";
    }

    @Override
    protected javafx.scene.Parent build() {
        VBox page = new VBox(18);
        page.getStyleClass().add("page");
        page.setPadding(new Insets(24, 26, 28, 26));
        page.getChildren().addAll(buildSummary(), buildMain());

        ScrollPane scroll = new ScrollPane(page);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("page-scroll");
        return scroll;
    }

    private Node buildSummary() {
        HBox summary = new HBox(12,
                summaryCard("alert", "Alerts", alertsValue, "Need attention", "summary-red"),
                summaryCard("heart", "Health checks", healthValue, "Completed today", "summary-green"),
                summaryCard("wifi", "Devices online", devicesValue, "Cameras and sensing nodes", "summary-blue"));
        for (Node node : summary.getChildren()) {
            HBox.setHgrow(node, Priority.ALWAYS);
        }
        return summary;
    }

    private VBox summaryCard(String icon, String title, Label value,
                             String caption, String colorClass) {
        StackPane mark = new StackPane(Icons.view(icon, 18));
        mark.getStyleClass().addAll("summary-icon", colorClass);
        HBox head = new HBox(8, mark, UI.text(title, "summary-title"));
        head.setAlignment(Pos.CENTER_LEFT);
        VBox card = new VBox(7, head, value, UI.text(caption, "summary-caption"));
        card.getStyleClass().addAll("card", "summary-card");
        card.setPadding(new Insets(15, 17, 15, 17));
        card.setMaxWidth(Double.MAX_VALUE);
        return card;
    }

    private Node buildMain() {
        VBox eventCard = new VBox(10);
        eventCard.getStyleClass().add("card");
        eventCard.setPadding(new Insets(18));
        HBox.setHgrow(eventCard, Priority.ALWAYS);

        Label title = UI.text("Recent events", "card-title");
        Label subtitle = UI.text("Newest first · updates live", "card-subtitle");
        HBox filterBar = buildFilterBar();
        HBox head = new HBox(new VBox(1, title, subtitle), UI.spacer(), filterBar);
        head.setAlignment(Pos.CENTER_LEFT);
        eventCard.getChildren().addAll(head, eventList);

        VBox right = new VBox(16);
        right.setPrefWidth(320);
        right.setMinWidth(290);
        right.getChildren().addAll(buildHealthCard(), buildNodeCard());

        HBox main = new HBox(18, eventCard, right);
        main.setAlignment(Pos.TOP_LEFT);
        return main;
    }

    private HBox buildFilterBar() {
        ToggleGroup group = new ToggleGroup();
        HBox bar = new HBox(4);
        for (ActivityFilter value : ActivityFilter.values()) {
            ToggleButton button = new ToggleButton(value.getLabel());
            button.setToggleGroup(group);
            button.getStyleClass().add("filter-toggle");
            button.setSelected(value == filter);
            button.setOnAction(event -> {
                if (!button.isSelected()) {
                    button.setSelected(true);
                    return;
                }
                filter = value;
                rebuildEvents();
            });
            bar.getChildren().add(button);
        }
        return bar;
    }

    private VBox buildHealthCard() {
        VBox card = new VBox(12);
        card.getStyleClass().add("card");
        card.setPadding(new Insets(16));

        Label heading = UI.text("Health checks", "card-title");
        Label sub = UI.text("Latest estimates per room", "card-subtitle");
        HBox head = new HBox(new VBox(1, heading, sub), UI.spacer(),
                Icons.view("heart", 19));
        head.setAlignment(Pos.CENTER_LEFT);
        card.getChildren().add(head);

        for (Room room : context.deviceService().getRooms()) {
            card.getChildren().add(healthRow(room));
        }
        return card;
    }

    private HBox healthRow(Room room) {
        StackPane icon = new StackPane(Icons.view("home", 15));
        icon.getStyleClass().add("device-icon");
        Label name = UI.text(room.getName(), "device-name");
        Label state = UI.text(room.statusText(), "device-sub");
        VBox text = new VBox(0, name, state);
        Label bpm = UI.text("--", "health-bpm");

        Runnable refresh = () -> {
            DetectionResult detection = room.getLastDetection();
            state.setText(room.statusText());
            bpm.setText(detection == null || !detection.vitals().hasReading()
                    ? "--" : detection.vitals().heartLabel());
        };
        refresh.run();
        room.lastDetectionProperty().addListener((observable, oldValue, newValue) -> refresh.run());
        room.presenceStateProperty().addListener((observable, oldValue, newValue) -> refresh.run());

        HBox row = new HBox(9, icon, text, UI.spacer(), bpm);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("health-row");
        return row;
    }

    private VBox buildNodeCard() {
        VBox card = new VBox(10);
        card.getStyleClass().add("card");
        card.setPadding(new Insets(16));

        Label heading = UI.text("System status", "card-title");
        HBox head = new HBox(heading, UI.spacer(), Icons.view("server", 18));
        head.setAlignment(Pos.CENTER_LEFT);
        card.getChildren().add(head);

        for (Room room : context.deviceService().getRooms()) {
            card.getChildren().add(nodeRow(room));
        }
        return card;
    }

    private HBox nodeRow(Room room) {
        Region dot = new Region();
        dot.getStyleClass().addAll("dot", "dot-green");
        dot.setMinSize(7, 7);
        dot.setPrefSize(7, 7);
        dot.setMaxSize(7, 7);
        Label name = UI.text(room.getName() + " sensing node", "device-name");
        Label status = UI.text(room.getSensor().isOnline() ? "Online" : "Offline", "device-sub");

        Runnable refresh = () -> {
            boolean online = room.getSensor().isOnline();
            dot.getStyleClass().removeAll("dot-green", "dot-grey");
            dot.getStyleClass().add(online ? "dot-green" : "dot-grey");
            status.setText(online ? "Online" : "Offline");
        };
        refresh.run();
        room.getSensor().onlineProperty().addListener(
                (observable, oldValue, newValue) -> refresh.run());

        HBox row = new HBox(8, dot, name, UI.spacer(), status);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("node-row");
        return row;
    }

    @Override
    public void onShow() {
        context.activityService().markAlertsRead();
        if (!listenerAdded) {
            context.activityService().getEvents().addListener(
                    (ListChangeListener<ActivityEvent>) change -> rebuildAll());
            listenerAdded = true;
        }
        rebuildAll();
    }

    private void rebuildAll() {
        updateSummary();
        rebuildEvents();
    }

    private void updateSummary() {
        alertsValue.setText(String.valueOf(context.activityService().count(ActivityFilter.ALERTS)));
        healthValue.setText(String.valueOf(context.activityService().count(ActivityFilter.HEALTH)));
        devicesValue.setText(context.deviceService().onlineCameras()
                + "/" + context.deviceService().getRooms().size());
    }

    private void rebuildEvents() {
        eventList.getChildren().clear();
        List<ActivityEvent> events = context.activityService().getEvents().stream()
                .filter(filter::matches)
                .toList();

        if (events.isEmpty()) {
            eventList.getChildren().add(UI.text("Nothing here yet.", "empty-state"));
            return;
        }

        String lastGroup = "";
        for (ActivityEvent event : events) {
            String group = UI.dayGroup(event.timestamp());
            if (!group.equals(lastGroup)) {
                Label label = UI.text(group.toUpperCase(), "event-group");
                VBox.setMargin(label, new Insets(eventList.getChildren().isEmpty() ? 0 : 10, 0, 2, 2));
                eventList.getChildren().add(label);
                lastGroup = group;
            }
            eventList.getChildren().add(eventRow(event));
        }
    }

    private HBox eventRow(ActivityEvent event) {
        StackPane icon = new StackPane(Icons.view(event.iconKey(), 17));
        icon.getStyleClass().addAll("event-icon", event.severity().getStyleClass());
        Label title = UI.text(event.title(), "event-title");
        Label detail = UI.text(event.detail(), "event-detail");
        VBox text = new VBox(1, title, detail);
        Label time = UI.text(UI.relativeTime(event.timestamp()), "event-time");
        Label severity = UI.chip(event.severity().getLabel(), event.severity().getStyleClass());

        HBox row = new HBox(11, icon, text, UI.spacer(), new VBox(2, time, severity));
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("event-row");
        return row;
    }
}
