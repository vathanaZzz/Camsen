package com.camsen;

import com.camsen.service.ActivityService;
import com.camsen.service.AuthService;
import com.camsen.service.CsiPresenceDetector;
import com.camsen.service.DeviceService;
import com.camsen.service.InMemoryAuthService;
import com.camsen.service.SettingsService;
import com.camsen.service.SimulatedWifiSensingService;
import com.camsen.service.UserService;
import com.camsen.service.WifiSensingService;
import com.camsen.service.WifiVitalsEstimator;

/** Composition root: creates and wires every service exactly once. */
public final class AppContext {
    private final UserService userService;
    private final AuthService authService;
    private final DeviceService deviceService;
    private final ActivityService activityService;
    private final SettingsService settingsService;
    private final WifiSensingService sensingService;

    public AppContext() {
        userService = new UserService();
        authService = new InMemoryAuthService(userService);
        deviceService = new DeviceService();
        activityService = new ActivityService();
        settingsService = new SettingsService();

        userService.grantAllRooms(deviceService.getRoomIds());
        activityService.seedDemoEvents(deviceService.getRooms());

        sensingService = new SimulatedWifiSensingService(deviceService, activityService,
                new CsiPresenceDetector(new WifiVitalsEstimator()),
                settingsService.getSettings());
    }

    public UserService userService() {
        return userService;
    }

    public AuthService authService() {
        return authService;
    }

    public DeviceService deviceService() {
        return deviceService;
    }

    public ActivityService activityService() {
        return activityService;
    }

    public SettingsService settingsService() {
        return settingsService;
    }

    public WifiSensingService sensingService() {
        return sensingService;
    }

    public void shutdown() {
        sensingService.stop();
        settingsService.save();
    }
}
