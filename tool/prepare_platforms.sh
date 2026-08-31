#!/usr/bin/env bash
#
# Generates the Flutter platform scaffolding and applies the AstraFit overlay.
#
# The repo intentionally does not commit android/ or web/: those directories
# are large, version-specific and entirely generated. This script recreates
# them, protecting the hand-written parts of the project from the generator.
#
# Usage:  ./tool/prepare_platforms.sh [--android-overlay]
# Idempotent — safe to run repeatedly.

set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"

APPLY_OVERLAY=0
if [ "${1:-}" = "--android-overlay" ]; then
  APPLY_OVERLAY=1
fi

BACKUP="$(mktemp -d)"
trap 'rm -rf "$BACKUP"' EXIT

# `flutter create` on an existing directory regenerates template files and,
# depending on the version, will happily overwrite pubspec.yaml and
# lib/main.dart. Everything hand-written is stashed and restored around it.
echo "==> Protecting hand-written sources"
cp pubspec.yaml "$BACKUP/pubspec.yaml"
cp -R lib "$BACKUP/lib"
[ -f analysis_options.yaml ] && cp analysis_options.yaml "$BACKUP/analysis_options.yaml"

echo "==> flutter create (platform scaffolding)"
flutter create --platforms=android,web --org com.astrafit --project-name astrafit .

echo "==> Restoring hand-written sources"
cp "$BACKUP/pubspec.yaml" pubspec.yaml
rm -rf lib
cp -R "$BACKUP/lib" lib
[ -f "$BACKUP/analysis_options.yaml" ] && cp "$BACKUP/analysis_options.yaml" analysis_options.yaml

if [ "$APPLY_OVERLAY" = "1" ]; then
  chmod +x tool/apply_platform_overlay.sh
  ./tool/apply_platform_overlay.sh
fi

echo "==> Platforms ready"
