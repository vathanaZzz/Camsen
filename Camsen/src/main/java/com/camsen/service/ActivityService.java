package com.camsen.service;

import com.camsen.model.ActivityEvent;
import com.camsen.model.ActivityFilter;
import com.camsen.model.ActivityType;
import com.camsen.model.Room;
import com.camsen.model.Severity;
import javafx.beans.property.ReadOnlyIntegerProperty;
import javafx.beans.property.ReadOnlyIntegerWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.time.LocalDateTime;
import java.util.List;

/** Observable activity feed shared by the bell, dashboard and activity page. */
public class ActivityService {
    private final ObservableList<ActivityEvent> events = FXCollections.observableArrayList();
    private final ReadOnlyIntegerWrapper unreadAlerts = new ReadOnlyIntegerWrapper();
    private int sequence;

    public ObservableList<ActivityEvent> getEvents() {
        return events;
    }

    public ReadOnlyIntegerProperty unreadAlertsProperty() {
        return unreadAlerts.getReadOnlyProperty();
    }

    public void add(ActivityType type, Severity severity, String title,
                    String detail, String roomName) {
        addAt(type, severity, title, detail, roomName, LocalDateTime.now());
    }

    private void addAt(ActivityType type, Severity severity, String title,
                       String detail, String roomName, LocalDateTime time) {
        ActivityEvent event = new ActivityEvent(
                "e" + (++sequence), type, severity, title, detail, roomName, time);
        events.add(0, event);
        if (event.isAlert()) {
            unreadAlerts.set(unreadAlerts.get() + 1);
        }
    }

    public void markAlertsRead() {
        unreadAlerts.set(0);
    }

    public long count(ActivityFilter filter) {
        return events.stream().filter(filter::matches).count();
    }

    public long countAlerts() {
        return events.stream().filter(ActivityEvent::isAlert).count();
    }

    public long countToday() {
        LocalDateTime start = LocalDateTime.now().toLocalDate().atStartOfDay();
        return events.stream().filter(event -> !event.timestamp().isBefore(start)).count();
    }

    /** Initial history reproduced from the activity-log design. */
    public void seedDemoEvents(List<Room> rooms) {
        String room1 = rooms.size() > 0 ? rooms.get(0).getName() : "Room 1";
        String room2 = rooms.size() > 1 ? rooms.get(1).getName() : "Room 2";
        String room3 = rooms.size() > 2 ? rooms.get(2).getName() : "Room 3";
        LocalDateTime now = LocalDateTime.now();

        addAt(ActivityType.FALL, Severity.CRITICAL, "Fall detected in " + room1,
                "Pose fusion + CSI impact detected · check immediately",
                room1, now.minusMinutes(36));
        addAt(ActivityType.HEALTH, Severity.INFO, "Health check completed",
                "72 bpm · breathing 14/min · normal", room1, now.minusMinutes(41));
        addAt(ActivityType.PRESENCE, Severity.INFO, "Person entered " + room3,
                "Wi-Fi CSI signature detected by RuView", room3, now.minusMinutes(54));
        addAt(ActivityType.SYSTEM, Severity.WARNING, "Wi-Fi signal lost",
                "Reconnected automatically · packet loss 18%", room2, now.minusMinutes(96));
        addAt(ActivityType.HEALTH, Severity.INFO, "Health check completed",
                "68 bpm · breathing 13/min · normal", room2, now.minusMinutes(109));
        addAt(ActivityType.DEVICE, Severity.INFO, "Sensing node online",
                "CSI stream stable · " + room3 + " node 3", room3, now.minusMinutes(124));

        unreadAlerts.set((int) countAlerts());
    }
}
