# CAMSEN — Wi-Fi Sensing Smart Security

CAMSEN is a JavaFX desktop application that uses Wi-Fi Channel State Information (CSI)
to detect whether a person is present in a room, without a camera image and without a
wearable. This repository is a complete, runnable demo built for the UI reference in
`UI.docx`.

The app follows the five screens in `UI.docx`: login, dashboard, user management,
settings and activity log.

## Highlights

- **Live presence detection** — a CSI-based detector fuses subcarrier variance, motion
  index and RSSI stability into a confidence score, then classifies each room as
  *Person detected*, *Analysing* or *Room empty*.
- **Wellness estimation** — heart rate and breathing rate are estimated from the same
  signal features (demo estimator; replaceable with real DSP).
- **RuView live view** — an animated Canvas visualisation of the Wi-Fi field, pose
  skeleton, alert halo and a scrolling CSI/RSSI waveform.
- **Dashboard** — room strip with live previews, a large RuView pane, metrics and
  device/control panels.
- **User management** — invite team members, choose Admin/Caregiver roles, toggle
  permissions and per-room access, remove users.
- **Activity log** — alerts, health checks and device events, filterable and updating
  live, with summary counters and system status.
- **Settings** — profile, fall alerts (push/email), daily health summary, privacy
  (blur / pose-only / Wi-Fi sensing / vitals), language, help and version.
- **Login** — hashed passwords, role-aware navigation, demo account shortcuts.

## Requirements

- JDK 21 or newer (built and tested with JDK 25)
- Maven 3.9+
- JavaFX 21.0.2 (resolved by Maven; no manual SDK install required)

## Run

```bash
mvn javafx:run
```

If you are offline and the JavaFX artifacts are already cached:

```bash
mvn -o javafx:run
```

Compile only:

```bash
mvn -o compile
```

## Demo accounts

| Account | Email | Password | Role |
| --- | --- | --- | --- |
| Soun Puthimonouk | `admin@camsen.app` | `admin123` | Administrator |
| Sok Dara | `sok.dara@camsen.app` | `care123` | Caregiver |
| Chan Vann Sophea | `chan.vann@camsen.app` | — | Invited (cannot sign in yet) |

The login screen also has one-click buttons that fill the admin and caregiver
credentials.

## Project layout

```
src/main/java/com/camsen
├── Main.java                  JavaFX entry point
├── AppContext.java            Composition root (wires every service once)
├── model                      Domain model (OOP core)
│   ├── User (abstract)        → AdminUser, CaregiverUser
│   ├── Device (abstract)      → Camera, WifiSensor, SmartControl
│   ├── Room                   Composition: camera + sensor + observable state
│   ├── DetectionResult, WifiReading, Vitals, PresenceState
│   ├── ActivityEvent, ActivityFilter, ActivityType, Severity
│   ├── Permission, Role, UserStatus
│   └── Settings
├── service                    Behaviour / contracts
│   ├── AuthService (interface) → InMemoryAuthService
│   ├── UserService, DeviceService, ActivityService
│   ├── PresenceDetector (interface) → CsiPresenceDetector
│   ├── VitalsEstimator (interface) → WifiVitalsEstimator
│   ├── WifiSensingService (interface) → SimulatedWifiSensingService
│   └── SettingsService
├── ui                         JavaFX views and components
│   ├── SceneManager, View, BaseView, AppPage
│   ├── LoginView, MainView
│   ├── DashboardPage, UserManagementPage, ActivityLogPage, SettingsPage
│   ├── Sidebar, HeaderBar, RoomCard, RoomPreview, SensingPane
│   ├── DeviceStatusCard, ControlCard, MetricCard, RoomFocusDialog
│   └── Brand, Avatar, ToggleSwitch, Icons, UI
└── util                       PasswordHasher, SessionManager
```

## OOP concepts demonstrated

- **Abstraction** — `User`, `Device`, `View`, `AppPage` and the service interfaces.
- **Inheritance** — `AdminUser`/`CaregiverUser`; `Camera`/`WifiSensor`/`SmartControl`.
- **Polymorphism** — `User.getRole()` and `canManageUsers()`; `Device.getTypeLabel()`
  and `getIconKey()` drive UI rendering without type checks.
- **Encapsulation** — private fields exposed through JavaFX properties.
- **Composition** — a `Room` owns a `Camera` and a `WifiSensor`; `AppContext` owns the
  services.
- **Interfaces / dependency inversion** — views depend on `AuthService`,
  `WifiSensingService`, `PresenceDetector` and `VitalsEstimator`, so the demo
  simulation can be replaced with real hardware or a backend without touching the UI.
- **Observer pattern** — JavaFX properties and `ObservableList` keep every screen in
  sync with the model in real time.
- **Template method** — `BaseView.getRoot()` builds a screen lazily; `Device.turnOn()`
  calls the subclass hook `onStateChanged`.
- **Singleton** — `SessionManager` and `SceneManager`.

## Replacing the simulation with real hardware

`SimulatedWifiSensingService` is the only place that fabricates data. To go live:

1. Implement `WifiSensingService` (or feed samples into `WifiSensor.record`).
2. Swap the instance created in `AppContext`.
3. Keep `CsiPresenceDetector` (or provide another `PresenceDetector`) and the UI is
   unchanged.

A production detector would calibrate against an empty room per node and use a longer
sliding window; the demo window is deliberately short so state changes are visible.

## Privacy

CAMSEN senses presence, never identity. The demo draws poses rather than video, blurs
camera views by default, and keeps credentials hashed (SHA-256) in memory only.
