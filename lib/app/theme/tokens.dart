import 'package:flutter/widgets.dart';

/// Design tokens transcribed from `astrafit_design_system/DESIGN.md`.
///
/// Nothing in the app should hardcode a colour, radius or spacing value —
/// everything routes through here so the palette stays swappable.
class AppColors {
  const AppColors._();

  // Surfaces (tonal layering — depth comes from lightness, never shadows).
  static const surface = Color(0xFF121414);
  static const surfaceDim = Color(0xFF121414);
  static const surfaceBright = Color(0xFF38393A);
  static const surfaceContainerLowest = Color(0xFF0C0F0F);
  static const surfaceContainerLow = Color(0xFF1A1C1C);
  static const surfaceContainer = Color(0xFF1E2020);
  static const surfaceContainerHigh = Color(0xFF282A2B);
  static const surfaceContainerHighest = Color(0xFF333535);

  static const onSurface = Color(0xFFE2E2E2);
  static const onSurfaceVariant = Color(0xFFD4C3B9);

  static const outline = Color(0xFF9C8E85);
  static const outlineVariant = Color(0xFF50453D);

  // Primary — copper/bronze. High-priority actions and live metrics only.
  static const primary = Color(0xFFEABE9D);
  static const onPrimary = Color(0xFF452A13);
  static const primaryContainer = Color(0xFFB38B6D);
  static const onPrimaryContainer = Color(0xFF40260F);
  static const inversePrimary = Color(0xFF79573C);

  static const secondary = Color(0xFFC8C6C5);
  static const onSecondary = Color(0xFF313030);
  static const secondaryContainer = Color(0xFF474746);
  static const onSecondaryContainer = Color(0xFFB7B5B4);

  static const error = Color(0xFFFFB4AB);
  static const onError = Color(0xFF690005);
  static const errorContainer = Color(0xFF93000A);
  static const onErrorContainer = Color(0xFFFFDAD6);

  static const background = Color(0xFF121414);
  static const onBackground = Color(0xFFE2E2E2);
  static const surfaceVariant = Color(0xFF333535);

  static const inverseSurface = Color(0xFFE2E2E2);
  static const inverseOnSurface = Color(0xFF2F3131);

  /// Desaturated functional accents — the design system explicitly rejects
  /// loud neon status colours.
  static const success = Color(0xFF9CC5A1);
  static const warning = Color(0xFFE0C08B);

  /// Track colour behind progress rings and bars.
  static const track = Color(0xFF2C2C2C);

  /// Dimmed text for secondary metadata.
  static const muted = Color(0xFF8A8A8A);
}

class AppSpacing {
  const AppSpacing._();

  static const double unit = 4;
  static const double xs = 4;
  static const double sm = 8;
  static const double md = 16;
  static const double lg = 24;
  static const double xl = 32;
  static const double xxl = 48;

  static const double screenMargin = 20;
  static const double gutter = 16;
}

class AppRadius {
  const AppRadius._();

  static const double sm = 2;
  static const double base = 4;
  static const double md = 6;
  static const double lg = 8;
  static const double xl = 12;
  static const double full = 9999;

  static const cardRadius = BorderRadius.all(Radius.circular(lg));
  static const tileRadius = BorderRadius.all(Radius.circular(base));
  static const buttonRadius = BorderRadius.all(Radius.circular(lg));
}

/// Type scale. `fontFamily` is applied once in the theme; these are the
/// per-role sizes/weights so callers never guess.
class AppTypography {
  const AppTypography._();

  static const String family = 'HankenGrotesk';

  static const display = TextStyle(
    fontSize: 48,
    fontWeight: FontWeight.w700,
    height: 56 / 48,
    letterSpacing: -0.96,
  );

  static const headlineLg = TextStyle(
    fontSize: 32,
    fontWeight: FontWeight.w600,
    height: 40 / 32,
    letterSpacing: -0.32,
  );

  static const headlineLgMobile = TextStyle(
    fontSize: 24,
    fontWeight: FontWeight.w600,
    height: 32 / 24,
  );

  static const headlineMd = TextStyle(
    fontSize: 20,
    fontWeight: FontWeight.w600,
    height: 28 / 20,
  );

  static const bodyLg = TextStyle(
    fontSize: 18,
    fontWeight: FontWeight.w400,
    height: 28 / 18,
  );

  static const bodyMd = TextStyle(
    fontSize: 16,
    fontWeight: FontWeight.w400,
    height: 24 / 16,
  );

  static const bodySm = TextStyle(
    fontSize: 14,
    fontWeight: FontWeight.w400,
    height: 20 / 14,
  );

  /// Uppercase technical labels — the "data" voice of the system.
  static const labelLg = TextStyle(
    fontSize: 14,
    fontWeight: FontWeight.w600,
    height: 16 / 14,
    letterSpacing: 0.7,
  );

  static const labelMd = TextStyle(
    fontSize: 12,
    fontWeight: FontWeight.w500,
    height: 16 / 12,
    letterSpacing: 0.48,
  );

  /// Primary fitness numbers — readable at a glance, mid-movement.
  static const metricXl = TextStyle(
    fontSize: 40,
    fontWeight: FontWeight.w700,
    height: 1,
    letterSpacing: -0.8,
  );
}
