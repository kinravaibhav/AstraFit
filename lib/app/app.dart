import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import 'bootstrap.dart';
import 'home_shell.dart';
import 'state/band_controller.dart';
import 'state/metrics_controller.dart';
import 'state/settings_controller.dart';
import 'state/social_controller.dart';
import 'theme/app_theme.dart';

class AstraFitApp extends StatelessWidget {
  const AstraFitApp({super.key, required this.dependencies});

  final AppDependencies dependencies;

  @override
  Widget build(BuildContext context) {
    return MultiProvider(
      providers: [
        ChangeNotifierProvider.value(value: dependencies.bandController),
        ChangeNotifierProvider.value(value: dependencies.metricsController),
        ChangeNotifierProvider.value(value: dependencies.settingsController),
        ChangeNotifierProvider.value(value: dependencies.socialController),
        Provider.value(value: dependencies.metricsRepository),
        Provider.value(value: dependencies.settingsRepository),
      ],
      child: MaterialApp(
        title: 'AstraFit',
        debugShowCheckedModeBanner: false,
        theme: buildAppTheme(),
        // The design is dark-only by intent, so the system setting is ignored
        // rather than half-supported.
        themeMode: ThemeMode.dark,
        darkTheme: buildAppTheme(),
        home: const HomeShell(),
        builder: (context, child) {
          // Clamp text scaling: the dashboard's dense metric layout breaks
          // apart past ~1.3x, and the numbers are already large by design.
          final media = MediaQuery.of(context);
          return MediaQuery(
            data: media.copyWith(
              textScaler: media.textScaler.clamp(
                minScaleFactor: 0.9,
                maxScaleFactor: 1.3,
              ),
            ),
            child: child ?? const SizedBox.shrink(),
          );
        },
      ),
    );
  }
}

/// Convenience accessors so screens read `context.bandController` instead of
/// spelling out the provider generic every time.
extension ControllerAccess on BuildContext {
  BandController get bandController => read<BandController>();
  MetricsController get metricsController => read<MetricsController>();
  SettingsController get settingsController => read<SettingsController>();
  SocialController get socialController => read<SocialController>();
}
