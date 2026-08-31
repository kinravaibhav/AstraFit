# Build the UteWatchSdkDemo APK via GitHub Actions

The project is cleaned and pre-configured. A CI workflow at `.github/workflows/build-apk.yml`
builds a **debug APK** (auto-signed with the standard Android debug key, so it installs on a
phone directly).

## Steps

1. Unzip `UteWatchSdkDemohx-ci.zip` somewhere on your Mac.

2. Create a new **private** repo on GitHub (no README, no .gitignore).

3. In Terminal, from inside the unzipped `UteWatchSdkDemohx` folder:

   ```bash
   git init
   git add -A
   git commit -m "UteWatchSdk demo + CI build"
   git branch -M main
   git remote add origin https://github.com/<your-user>/<your-repo>.git
   git push -u origin main
   ```

4. Open the repo → **Actions** tab → the "Build APK" run starts automatically
   (first run takes ~5–8 min).

5. When it finishes, download the artifact **`UteWatchSdkDemo-debug-apk`** from the run page.
   Unzip it → `app-debug.apk`.

6. Transfer it to your phone (AirDrop / USB / Drive), enable *Install unknown apps*, and tap it.
   Or with adb: `adb install -r app-debug.apk`

## What was changed

- Removed `local.properties` (it pointed at `F:\Android_SDK`, a Windows path). CI sets the SDK path itself.
- Removed IDE/build cruft: `.gradle/`, `.idea/`, `app/debug/`, `app/release/`, macOS `._*` files.
- Made `gradlew` executable.
- Added `.github/workflows/build-apk.yml`.

No source, dependency, or Gradle config was modified.

## App details

| | |
|---|---|
| Package | `com.yc.nadalsdkdemo` |
| Version | 1.3.4 (code 1) |
| minSdk / targetSdk | 21 / 34 |
| Gradle / AGP | 8.7 / 8.5.0 |
| JDK | 17 |

Needs Bluetooth + Location permissions at runtime — it's a BLE watch SDK demo, so it will want
Location enabled to scan for devices.

## If the build fails

Two dependencies are the likely culprits, both from Chinese repos declared in the root `build.gradle`:

- `com.artillery.pay:paycertification:leadingSmart_1.0.54` — from a **private** Aliyun repo whose
  username/password are hardcoded in `build.gradle`. If those credentials have expired, this fails.
  It's the offline-voice feature; commenting that one line out lets the rest build, as long as no
  code references it.
- `com.tbruyelle.rxpermissions:rxpermissions:0.9.4@aar` and
  `com.theartofdev.edmodo:android-image-cropper:2.8.0` — old JCenter artifacts, served here via the
  Aliyun public mirror. If the runner can't reach `maven.aliyun.com`, they won't resolve.

The workflow uploads build reports as an artifact on failure — send me the log and I'll fix it.
