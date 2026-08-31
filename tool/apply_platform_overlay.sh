#!/usr/bin/env bash
#
# Applies the AstraFit Android overlay on top of the platform scaffolding that
# `flutter create` generates.
#
# Why an overlay rather than a committed android/ directory: the generated
# Gradle files, wrapper and resources vary between Flutter versions. Letting
# `flutter create` produce them and then layering only our own files on top
# keeps the repo small and survives a Flutter upgrade.
#
# Idempotent — safe to run more than once.

set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
OVERLAY="$ROOT/platform/android"
ANDROID="$ROOT/android"

if [ ! -d "$ANDROID" ]; then
  echo "ERROR: $ANDROID does not exist. Run 'flutter create .' first." >&2
  exit 1
fi

echo "==> Applying Android overlay"

# 1. Kotlin sources. flutter create emits a MainActivity under its own package
#    path; remove the generated tree so only ours remains.
rm -rf "$ANDROID/app/src/main/kotlin"
rm -rf "$ANDROID/app/src/main/java/com/astrafit"
mkdir -p "$ANDROID/app/src/main/kotlin"
cp -R "$OVERLAY/app/src/main/kotlin/." "$ANDROID/app/src/main/kotlin/"
echo "    kotlin sources"

# 2. Manifest.
cp "$OVERLAY/app/src/main/AndroidManifest.xml" \
   "$ANDROID/app/src/main/AndroidManifest.xml"
echo "    AndroidManifest.xml"

# 3. The UTE SDK aar.
mkdir -p "$ANDROID/app/libs"
cp "$OVERLAY/app/libs/"*.aar "$ANDROID/app/libs/"
echo "    libs: $(ls "$ANDROID/app/libs" | tr '\n' ' ')"

# 4. Launcher icons — replaces the Flutter template's default blue icon at
#    every density with the AstraFit mark.
for density in mdpi hdpi xhdpi xxhdpi xxxhdpi; do
  src="$OVERLAY/app/src/main/res/mipmap-$density/ic_launcher.png"
  dest="$ANDROID/app/src/main/res/mipmap-$density"
  if [ -f "$src" ]; then
    mkdir -p "$dest"
    cp "$src" "$dest/ic_launcher.png"
  fi
done
echo "    launcher icons"

# 5. Gradle additions. Appending re-opens the android/dependencies blocks
#    rather than overwriting the generated file. Guarded so a second run does
#    not append twice.
APP_GRADLE="$ANDROID/app/build.gradle"
if [ ! -f "$APP_GRADLE" ]; then
  APP_GRADLE="$ANDROID/app/build.gradle.kts"
  echo "ERROR: this Flutter version generated build.gradle.kts, which the" >&2
  echo "       overlay's Groovy snippet cannot extend. Pin Flutter to 3.24.5." >&2
  exit 1
fi

if grep -q "AstraFit platform overlay" "$APP_GRADLE"; then
  echo "    build.gradle already patched, skipping"
else
  cat "$OVERLAY/app/build.gradle.append" >> "$APP_GRADLE"
  echo "    build.gradle patched"
fi

echo "==> Overlay applied"
