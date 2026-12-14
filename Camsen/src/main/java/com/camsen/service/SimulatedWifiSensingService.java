package com.camsen.service;

import com.camsen.model.ActivityType;
import com.camsen.model.DetectionResult;
import com.camsen.model.Room;
import com.camsen.model.Severity;
import com.camsen.model.Settings;
import com.camsen.model.Vitals;
import com.camsen.model.WifiReading;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * Demo Wi-Fi sensing engine. Every second each room produces a CSI sample,
 * the detector classifies it and the observable room state is updated.
 *
 * <p>Replace this class with a hardware implementation of
 * {@link WifiSensingService} without touching the UI.</p>
 */
public class SimulatedWifiSensingService implements WifiSensingService {
    private final DeviceService deviceService;
    private final ActivityService activityService;
    private final PresenceDetector detector;
    private final Settings settings;
    private final Random random = new Random(202603);
    private final Map<String, Scenario> scenarios = new HashMap<>();
    private Timeline timeline;

    public SimulatedWifiSensingService(DeviceService deviceService,
                                       ActivityService activityService,
                                       PresenceDetector detector,
                                       Settings settings) {
        this.deviceService = deviceService;
        this.activityService = activityService;
        this.detector = detector;
        this.settings = settings;
        initialiseScenarios();
    }

    private void initialiseScenarios() {
        for (int i = 0; i < deviceService.getRooms().size(); i++) {
            Room room = deviceService.getRooms().get(i);
            Scenario scenario = new Scenario();
            scenario.occupied = i != 1;
            scenario.dwellTicks = 10 + random.nextInt(14);
            scenario.healthIn = 12 + random.nextInt(14);
            scenario.phase = random.nextDouble() * Math.PI * 2;
            scenarios.put(room.getId(), scenario);
        }
    }

    @Override
    public void start() {
        if (timeline != null) {
            return;
        }
        timeline = new Timeline(new KeyFrame(Duration.seconds(1), event -> tick()));
        timeline.setCycleCount(Animation.INDEFINITE);
        timeline.play();
        tick();
    }

    @Override
    public void stop() {
        if (timeline != null) {
            timeline.stop();
            timeline = null;
        }
    }

    @Override
    public boolean isRunning() {
        return timeline != null;
    }

    @Override
    public void forcePresence(Room room, boolean present) {
        Scenario scenario = scenarios.get(room.getId());
        if (scenario != null) {
            scenario.occupied = present;
            scenario.dwellTicks = 12 + random.nextInt(10);
            scenario.fall = false;
            scenario.healthIn = 8 + random.nextInt(8);
            room.setFallDetected(false);
        }
    }

    private void tick() {
        if (!settings.isPresenceSensing()) {
            return;
        }
        for (Room room : deviceService.getRooms()) {
            Scenario scenario = scenarios.get(room.getId());
            if (scenario == null) {
                continue;
            }
            tickRoom(room, scenario);
        }
    }

    private void tickRoom(Room room, Scenario scenario) {
        if (scenario.offlineTicks > 0) {
            scenario.offlineTicks--;
            if (scenario.offlineTicks == 0) {
                room.getSensor().setOnline(true);
                activityService.add(ActivityType.SYSTEM, Severity.INFO,
                        "Wi-Fi signal restored in " + room.getName(),
                        "Sensing node reconnected · CSI stream stable", room.getName());
            }
            return;
        }

        if (random.nextDouble() < 0.0025) {
            scenario.offlineTicks = 5;
            room.getSensor().setOnline(false);
            activityService.add(ActivityType.SYSTEM, Severity.WARNING,
                    "Wi-Fi signal lost in " + room.getName(),
                    "Sensing node offline · presence detection paused", room.getName());
            return;
        }

        scenario.phase += 0.20 + random.nextDouble() * 0.15;
        double motion = motionValue(scenario);
        boolean occupied = scenario.occupied;

        double attenuation = occupied ? 4.0 + random.nextDouble() * 2.2 : 0.0;
        double rssi = room.getSensor().getBaseRssiDbm() - attenuation
                + random.nextGaussian() * 0.55;
        double csi = occupied
                ? 0.32 + motion * 0.48 + random.nextDouble() * 0.08
                : 0.025 + random.nextDouble() * 0.055;
        double subcarrier = occupied
                ? 0.40 + motion * 0.48 + random.nextDouble() * 0.06
                : 0.035 + random.nextDouble() * 0.05;
        int packetLoss = occupied ? random.nextInt(3) : 1 + random.nextInt(5);

        room.getSensor().record(new WifiReading(LocalDateTime.now(), rssi, csi,
                motion, subcarrier, packetLoss));

        boolean wasPresent = room.isOccupied();
        DetectionResult result = detector.detect(room.getSensor().snapshot());
        if (!settings.isVitalsSensing() && result.vitals().hasReading()) {
            result = new DetectionResult(result.state(), result.confidence(),
                    result.motionIndex(), result.peopleCount(), Vitals.none(),
                    result.timestamp());
        }
        room.applyDetection(result);

        if (result.present() && !wasPresent) {
            activityService.add(ActivityType.PRESENCE, Severity.INFO,
                    "Person entered " + room.getName(),
                    "Wi-Fi CSI signature detected · confidence " + result.confidenceLabel(),
                    room.getName());
        } else if (!result.present() && wasPresent
                && result.state() == com.camsen.model.PresenceState.AWAY) {
            activityService.add(ActivityType.PRESENCE, Severity.INFO,
                    room.getName() + " is now empty",
                    "No body signature in the CSI stream", room.getName());
        }

        if (occupied && !scenario.fall && random.nextDouble() < 0.0035) {
            scenario.fall = true;
            scenario.fallTicks = 12;
            room.setFallDetected(true);
            activityService.add(ActivityType.FALL, Severity.CRITICAL,
                    "Fall detected in " + room.getName(),
                    "Pose fusion + CSI impact detected · check immediately",
                    room.getName());
        }

        if (scenario.fall) {
            scenario.fallTicks--;
            if (scenario.fallTicks <= 0) {
                scenario.fall = false;
                room.setFallDetected(false);
                activityService.add(ActivityType.SECURITY, Severity.INFO,
                        "Fall alert cleared in " + room.getName(),
                        "Person moving normally again", room.getName());
            }
        }

        if (result.present()) {
            scenario.healthIn--;
            if (scenario.healthIn <= 0) {
                activityService.add(ActivityType.HEALTH, Severity.INFO,
                        "Health check completed · " + room.getName(),
                        result.vitals().heartLabel() + " · breathing "
                                + result.vitals().breathingLabel() + " · normal",
                        room.getName());
                scenario.healthIn = 22 + random.nextInt(18);
            }
        }

        scenario.dwellTicks--;
        if (scenario.dwellTicks <= 0) {
            scenario.occupied = !scenario.occupied;
            scenario.dwellTicks = 12 + random.nextInt(16);
            scenario.healthIn = 8 + random.nextInt(10);
            if (!scenario.occupied) {
                scenario.fall = false;
                room.setFallDetected(false);
            }
        }
    }

    private double motionValue(Scenario scenario) {
        if (!scenario.occupied) {
            return 0.012 + random.nextDouble() * 0.028;
        }
        if (scenario.fall) {
            return 0.90 + random.nextDouble() * 0.08;
        }
        double wave = 0.5 + 0.5 * Math.sin(scenario.phase);
        return 0.14 + wave * 0.62 + random.nextDouble() * 0.10;
    }

    private static final class Scenario {
        private boolean occupied;
        private int dwellTicks;
        private int healthIn;
        private boolean fall;
        private int fallTicks;
        private int offlineTicks;
        private double phase;
    }
}
