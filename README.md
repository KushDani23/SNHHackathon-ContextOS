# ContextOS (SNH Hackathon 2026)

ContextOS is an adaptive Android execution-policy prototype that continuously adjusts device behavior—notification delivery, sensor sampling rate, background sync cadence, screen timeout, and TTS audio—based on real-time device and environmental context.

## Vision & Roadmap

The full ContextOS architecture is designed around five pillars:
1. **Multi-Sensor Context Pipeline**: Continuous collection of motion, ambient noise, battery, connectivity, and screen state.
2. **Predictive Forecasting**: Exponential Moving Average (EMA) `TemporalPredictor` to anticipate context transitions (e.g., impending low battery or noisy commute) before they happen.
3. **Data-Driven Policy Engine & Runtime Applicator**: JSON-configured rule matching with WorkManager sync scheduling, system screen-timeout control, and notification/sensor throttling.
4. **Feedback Loop & Preference Learning**: On-device adaptation from user notification dismissals and manual overrides.
5. **Metrics Dashboard & Background Service**: Before/after battery and radio comparison, CSV telemetry logging, a persistent foreground service, and two reference demo apps (`DemoNotificationApp` and `DemoSensorApp`).

---

## Current Status

| Component | Status | Notes |
|---|---|---|
| Multi-sensor collection (`SensorCollector`, `FeatureExtractor`) | **Partial** | Accel, mic RMS, battery %, connectivity implemented; screen state is a `TODO`. |
| Context classification (`ContextClassifier`) | **Partial** | `WALKING`/`STATIONARY`, `NOISY`/`QUIET`, `LOW`/`NORMAL`/`CHARGING`, `GOOD`/`POOR` work; `DRIVING` is a stub. |
| Data-driven `PolicyEngine` (`policies.json`) | **Done** | JSON rule matching with specificity ordering; no hardcoded `if/else` chains. |
| `PolicyApplicator` | **Partial** | Applies `sensorSamplingHz` and `notificationMode`; WorkManager & `screenTimeoutMs` are `TODO`s. |
| `TemporalPredictor` + `ContextHistoryStore` | **Partial** | Implemented, unit-tested (`TemporalPredictorTest`), and shown as read-only preview on `ForecastScreen`; not wired into `PolicyEngine`. |
| `SimulatorScreen` | **Done** | Sliders for battery, noise, network + walking toggle override `ContextState` live. |
| `DemoNotificationApp` | **Done** | Demonstrates `NORMAL`, `IMPORTANT_ONLY`, `SILENT`, and `TextToSpeech` readout. |
| `DemoSensorApp` | **Done** | Displays requested `sensorSamplingHz` vs measured accelerometer Hz. |
| Metrics dashboard & CSV logging | **Partial** | `MetricsScreen` shows before/after baseline comparison & in-memory session counters; CSV logging not started. |
| Feedback loop / preference learning | **Not started** | Planned for future sprint. |
| Explainability layer | **Partial** | One-line `reason` string shown on `PolicyScreen`. |
| Foreground service | **Not started** | Runs in `MainActivity` lifecycle. |

TODO: move ContextEngine into a foreground service for production.

---

## Why this build is incomplete

The prediction and metrics layers were designed first but integration was deprioritized to get a runnable simulator demo working. Foreground service and second demo app are next-sprint work.

---

## Demo script

> **Note:** This demo script covers the **Simulator path only** — **the real-sensor path is not demo-ready.**

1. Launch **ContextOS** on an Android device or emulator (API 26+). Grant or dismiss the microphone/notification prompts (the app degrades silently if denied).
2. You land on the **Simulator** tab with **Override Real Sensors** enabled by default.
3. **Baseline state**: Set Battery = `80%`, Ambient Noise = `40 dB`, Network Quality = `85%`, Walking = `OFF`.
   - Observe the resulting policy card: `NORMAL` notifications, `5 Hz` sensor sampling, `30 s` sync interval, `60 s` screen timeout, `audioTtsEnabled = false`.
4. **Simulate "Walking + Noisy + Low Battery"**:
   - Drag **Battery** down to `12%` (`LOW`).
   - Drag **Ambient Noise** up to `85 dB` (`NOISY`).
   - Toggle **Activity** to `WALKING`.
   - Observe the policy card immediately update to: `IMPORTANT_ONLY` notifications, `1 Hz` sensor sampling, `600 s` sync interval, `10 s` screen timeout, `audioTtsEnabled = true`, with the one-line explanation.
5. **Verify in Demo App**:
   - Switch to the **Demo** tab (`DemoNotificationApp`).
   - Tap **Send Normal Notification** — it is deferred (`Deferred non-urgent alert (mode=IMPORTANT_ONLY)`).
   - Tap **Send Important Notification** — it delivers the notification and speaks it via `TextToSpeech`.
6. **Inspect Policy & Placeholders**:
   - Switch to **Policy** to view the active policy and `reason` string.
   - Switch to **Forecast** (`WIP — predictor not yet wired`) and **Metrics** (`Coming soon`).

---

## Known gaps

- **No CSV telemetry logging**: `MetricsScreen` shows in-memory before/after comparisons, but no persistent CSV export.
- **No feedback learning**: No user override or dismissal feedback loop.
- **No foreground service**: Context loop runs inside `MainActivity` lifecycle only.
- **Predictor not wired to policy**: `TemporalPredictor` is unit-tested and previewed on `ForecastScreen`, but not consumed by `PolicyEngine`.
- **Partial runtime applicator & permissions**: `WorkManager` sync intervals, `SCREEN_OFF_TIMEOUT`, screen-state sensing, `DRIVING` classification, and `ACTIVITY_RECOGNITION` permission handling are unimplemented.

---

## Assumptions

- **Gradle / Android SDK**: Project targets Android `compileSdk = 34`, `minSdk = 26`, Kotlin `1.9.24`, and Jetpack Compose BOM `2024.06.00`.
- **Simulator thresholds**: Simulator sliders map `Battery <= 20%` to `LOW`, `Noise >= 65 dB` to `NOISY`, and `Network < 40%` to `POOR`, matching `ContextClassifier` semantics.
- **JSON parsing**: Built-in `org.json` is used in `PolicyEngine` to avoid extra serialization dependencies.
- **Degraded permissions**: If `RECORD_AUDIO` or `POST_NOTIFICATIONS` is denied, `SensorCollector` returns `0f` for mic RMS and `DemoNotificationApp` reports delivery status in-app without crashing.
