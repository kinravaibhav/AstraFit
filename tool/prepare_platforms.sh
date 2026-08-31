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
# `if` rather than `[ ... ] && ...`: under `set -e` a trailing false test as the
# script's last command would abort it.
if [ -f analysis_options.yaml ]; then
  cp analysis_options.yaml "$BACKUP/analysis_options.yaml"
fi
if [ -d test ]; then
  cp -R test "$BACKUP/test"
fi

echo "==> flutter create (platform scaffolding)"
flutter create --platforms=android,web --org com.astrafit --project-name astrafit .

echo "==> Restoring hand-written sources"
cp "$BACKUP/pubspec.yaml" pubspec.yaml
rm -rf lib
cp -R "$BACKUP/lib" lib
if [ -f "$BACKUP/analysis_options.yaml" ]; then
  cp "$BACKUP/analysis_options.yaml" analysis_options.yaml
fi

# `flutter create` also emits a placeholder widget test that pumps `MyApp`, a
# class this project does not have. It fails analysis, so drop it. Any real
# test committed under test/ is restored from the backup below and kept.
rm -f test/widget_test.dart
rmdir test 2>/dev/null || true
if [ -d "$BACKUP/test" ]; then
  cp -R "$BACKUP/test" test
fi

if [ "$APPLY_OVERLAY" = "1" ]; then
  chmod +x tool/apply_platform_overlay.sh
  ./tool/apply_platform_overlay.sh
fi

echo "==> Platforms ready"
