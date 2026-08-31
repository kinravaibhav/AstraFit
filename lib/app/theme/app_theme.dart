import 'package:flutter/material.dart';

import 'tokens.dart';

/// Builds the single dark theme. The design system is dark-only by intent
/// ("cyber-minimalism"), so there is no light variant to keep in sync.
ThemeData buildAppTheme() {
  const scheme = ColorScheme(
    brightness: Brightness.dark,
    primary: AppColors.primary,
    onPrimary: AppColors.onPrimary,
    primaryContainer: AppColors.primaryContainer,
    onPrimaryContainer: AppColors.onPrimaryContainer,
    secondary: AppColors.secondary,
    onSecondary: AppColors.onSecondary,
    secondaryContainer: AppColors.secondaryContainer,
    onSecondaryContainer: AppColors.onSecondaryContainer,
    error: AppColors.error,
    onError: AppColors.onError,
    errorContainer: AppColors.errorContainer,
    onErrorContainer: AppColors.onErrorContainer,
    surface: AppColors.surface,
    onSurface: AppColors.onSurface,
    surfaceContainerHighest: AppColors.surfaceContainerHighest,
    onSurfaceVariant: AppColors.onSurfaceVariant,
    outline: AppColors.outline,
    outlineVariant: AppColors.outlineVariant,
    inverseSurface: AppColors.inverseSurface,
    onInverseSurface: AppColors.inverseOnSurface,
    inversePrimary: AppColors.inversePrimary,
  );

  final textTheme = const TextTheme(
    displayLarge: AppTypography.display,
    headlineLarge: AppTypography.headlineLg,
    headlineMedium: AppTypography.headlineLgMobile,
    headlineSmall: AppTypography.headlineMd,
    bodyLarge: AppTypography.bodyLg,
    bodyMedium: AppTypography.bodyMd,
    bodySmall: AppTypography.bodySm,
    labelLarge: AppTypography.labelLg,
    labelMedium: AppTypography.labelMd,
  ).apply(
    fontFamily: AppTypography.family,
    bodyColor: AppColors.onSurface,
    displayColor: AppColors.onSurface,
  );

  return ThemeData(
    useMaterial3: true,
    brightness: Brightness.dark,
    colorScheme: scheme,
    scaffoldBackgroundColor: AppColors.background,
    canvasColor: AppColors.background,
    fontFamily: AppTypography.family,
    textTheme: textTheme,
    splashFactory: InkSparkle.splashFactory,
    appBarTheme: const AppBarTheme(
      backgroundColor: AppColors.background,
      surfaceTintColor: Colors.transparent,
      elevation: 0,
      centerTitle: false,
      titleTextStyle: TextStyle(
        fontFamily: AppTypography.family,
        fontSize: 22,
        fontWeight: FontWeight.w700,
        color: AppColors.onSurface,
      ),
      iconTheme: IconThemeData(color: AppColors.onSurface),
    ),
    // Depth is architectural: flat surfaces, 1px outlines, never shadows.
    cardTheme: CardTheme(
      color: AppColors.surfaceContainer,
      elevation: 0,
      margin: EdgeInsets.zero,
      shape: RoundedRectangleBorder(
        borderRadius: AppRadius.cardRadius,
        side: const BorderSide(color: AppColors.surfaceContainerHigh, width: 1),
      ),
    ),
    dividerTheme: const DividerThemeData(
      color: AppColors.track,
      thickness: 1,
      space: 1,
    ),
    filledButtonTheme: FilledButtonThemeData(
      style: FilledButton.styleFrom(
        backgroundColor: AppColors.primaryContainer,
        foregroundColor: AppColors.onPrimary,
        minimumSize: const Size(0, 48),
        padding: const EdgeInsets.symmetric(horizontal: AppSpacing.lg),
        shape: const RoundedRectangleBorder(borderRadius: AppRadius.buttonRadius),
        textStyle: AppTypography.labelLg.copyWith(
          fontFamily: AppTypography.family,
        ),
      ),
    ),
    outlinedButtonTheme: OutlinedButtonThemeData(
      style: OutlinedButton.styleFrom(
        foregroundColor: AppColors.onSurface,
        minimumSize: const Size(0, 48),
        side: const BorderSide(color: AppColors.surfaceContainerHighest),
        shape: const RoundedRectangleBorder(borderRadius: AppRadius.buttonRadius),
        textStyle: AppTypography.labelLg.copyWith(
          fontFamily: AppTypography.family,
        ),
      ),
    ),
    textButtonTheme: TextButtonThemeData(
      style: TextButton.styleFrom(
        foregroundColor: AppColors.primary,
        textStyle: AppTypography.labelLg.copyWith(
          fontFamily: AppTypography.family,
        ),
      ),
    ),
    switchTheme: SwitchThemeData(
      thumbColor: WidgetStateProperty.resolveWith(
        (s) => s.contains(WidgetState.selected)
            ? AppColors.onPrimary
            : AppColors.onSurfaceVariant,
      ),
      trackColor: WidgetStateProperty.resolveWith(
        (s) => s.contains(WidgetState.selected)
            ? AppColors.primary
            : AppColors.surfaceContainerHigh,
      ),
      trackOutlineColor:
          WidgetStateProperty.all(AppColors.surfaceContainerHighest),
    ),
    progressIndicatorTheme: const ProgressIndicatorThemeData(
      color: AppColors.primary,
      linearTrackColor: AppColors.track,
      circularTrackColor: AppColors.track,
    ),
    listTileTheme: const ListTileThemeData(
      iconColor: AppColors.onSurfaceVariant,
      textColor: AppColors.onSurface,
    ),
    snackBarTheme: SnackBarThemeData(
      backgroundColor: AppColors.surfaceContainerHigh,
      contentTextStyle: AppTypography.bodySm.copyWith(
        fontFamily: AppTypography.family,
        color: AppColors.onSurface,
      ),
      behavior: SnackBarBehavior.floating,
      shape: const RoundedRectangleBorder(borderRadius: AppRadius.tileRadius),
    ),
    bottomSheetTheme: const BottomSheetThemeData(
      backgroundColor: AppColors.surfaceContainerLow,
      surfaceTintColor: Colors.transparent,
      shape: RoundedRectangleBorder(
        borderRadius: BorderRadius.vertical(top: Radius.circular(AppRadius.xl)),
      ),
    ),
    dialogTheme: const DialogTheme(
      backgroundColor: AppColors.surfaceContainer,
      surfaceTintColor: Colors.transparent,
      shape: RoundedRectangleBorder(borderRadius: AppRadius.cardRadius),
    ),
    inputDecorationTheme: InputDecorationTheme(
      filled: true,
      fillColor: AppColors.surfaceContainerLow,
      hintStyle: AppTypography.bodyMd.copyWith(
        fontFamily: AppTypography.family,
        color: AppColors.muted,
      ),
      contentPadding: const EdgeInsets.symmetric(
        horizontal: AppSpacing.md,
        vertical: AppSpacing.md,
      ),
      border: const OutlineInputBorder(
        borderRadius: AppRadius.tileRadius,
        borderSide: BorderSide(color: AppColors.surfaceContainerHighest),
      ),
      enabledBorder: const OutlineInputBorder(
        borderRadius: AppRadius.tileRadius,
        borderSide: BorderSide(color: AppColors.surfaceContainerHighest),
      ),
      focusedBorder: const OutlineInputBorder(
        borderRadius: AppRadius.tileRadius,
        borderSide: BorderSide(color: AppColors.primary),
      ),
    ),
  );
}
