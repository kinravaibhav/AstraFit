# AstraFit

Flutter app for screenless UTE biometric bands, built to the AstraFit
"cyber-minimalism" design system. Ships an Android APK and a web preview.

## What it does

- **Bind a band** — scan, pair and auto-reconnect to a screenless UTE band over BLE.
- **Sync health data** — steps, calories, distance, heart rate, resting HR, sleep
  stages, SpO2, stress and workouts, pulled from the band's history.
- **Readiness** — Recovery and Strain derived from HRV, resting HR, sleep and
  stress (see `lib/core/readiness.dart` — the formulas are documented, not magic).
- **Daily use** — alarms, hydration and move reminders, continuous-measurement
  settings, notification relay, goals and physical profile, all mirrored to the band.
- **Badges, feed and leaderboard** — badge progress is computed from your real
  synced metrics; the rival athletes are seeded fixtures (there is no backend).

Everything persists on the phone. No account, no server, no telemetry.

## Repository layout

```
lib/
  app/          MaterialApp, theme, navigation shell, state controllers
    theme/      design tokens transcribed from DESIGN.md
    state/      ChangeNotifier controllers (band, metrics, settings, social)
  core/         readiness maths
  data/
    models/     immutable domain models + JSON
    local/      shared_preferences wrapper, all storage keys
    repositories/  metrics, settings, achievements, social
    band/       BandService interface + UTE and mock implementations
  features/     one directory per screen
  shared/       formatting, icon mapping, reusable widgets
platform/android/   Android overlay (Kotlin bridge, manifest, gradle, .aar)
tool/               platform generation + overlay scripts
```

The dependency direction is one-way: `features → app/state → data → models`.
Nothing in `data/` imports Flutter widgets.

## Band integration

`BandService` (`lib/data/band/band_service.dart`) is the only contract the app
knows. Two implementations:

- **`UteBandService`** — Android only. Talks over a `MethodChannel` to
  `UteBandBridge.kt`, which calls the `uteWatchSdk` `.aar`. The Kotlin side is a
  dumb transport: it calls the SDK and returns near-raw lists, and all
  aggregation happens in `UtePayloadParser` so the domain logic is not
  duplicated per platform.
- **`MockBandService`** — web and any non-Android platform. Generates
  deterministic data seeded by the calendar date, so the preview is stable.

`createBandService()` picks between them. **The web build always uses the mock:**
browsers cannot reach a BLE peripheral.

### Known gaps

- **HRV and body temperature read as `—` with a real band.** The SDK's documented
  history-sync surface covers steps, heart rate, SpO2, stress, sleep and
  workouts; it exposes no equivalent call for HRV or skin temperature. The parser
  already accepts both keys, so wiring them up later is a Kotlin-side change only.
- Sleep-stage codes are mapped from the vendor's reference app, not from public
  constants. If stages look wrong on your band, correct
  `UtePayloadParser.mapSleepStage`.
- Notification relay pushes the band-side toggles, but forwarding actual Android
  notifications needs a `NotificationListenerService` and the user granting
  notification access — not implemented.

## Building

`android/` and `web/` are **not** committed: they are generated, large and
version-specific. `tool/prepare_platforms.sh` recreates them and re-applies the
overlay, protecting `pubspec.yaml` and `lib/` from the generator.

Flutter is pinned to **3.24.5**. The overlay appends Groovy to
`android/app/build.gradle`, which newer templates replace with Kotlin DSL.

### Locally

```bash
flutter --version                    # must be 3.24.5
./tool/prepare_platforms.sh --android-overlay
flutter pub get
flutter run -d chrome                # web preview (mock band)
flutter run -d <device-id>           # Android, real band
```

### CI

Push to GitHub. `.github/workflows/build.yml` runs three jobs:

| Job | Output |
|---|---|
| Analyze | `flutter analyze` gate |
| Android APK | `astrafit-debug-apk` artifact → `app-debug.apk` |
| Web preview | published to GitHub Pages on the default branch |

Enable Pages once, under **Settings → Pages → Source: GitHub Actions**.

Download the APK from the run page's Artifacts section, unzip, and install:

```bash
adb install -r app-debug.apk
```

It is debug-signed, so Play Protect will warn; install anyway.

## On device

Grant Bluetooth **and** Location when asked — Android returns no BLE scan
results without location on many builds, even on Android 12+. Then
**Settings → Bind a band**.
