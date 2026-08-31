import '../data/band/band_service.dart';
import '../data/band/band_service_factory.dart';
import '../data/local/key_value_store.dart';
import '../data/repositories/achievements_repository.dart';
import '../data/repositories/metrics_repository.dart';
import '../data/repositories/settings_repository.dart';
import '../data/repositories/social_repository.dart';
import 'state/band_controller.dart';
import 'state/metrics_controller.dart';
import 'state/settings_controller.dart';
import 'state/social_controller.dart';

/// Builds the object graph once at startup and wires the controllers together.
///
/// Composition lives here rather than in widgets so the dependency direction
/// stays explicit and a test can substitute any piece — most usefully the
/// [BandService].
class AppDependencies {
  AppDependencies._({
    required this.store,
    required this.bandService,
    required this.metricsRepository,
    required this.settingsRepository,
    required this.socialRepository,
    required this.achievementsRepository,
    required this.metricsController,
    required this.settingsController,
    required this.socialController,
    required this.bandController,
  });

  final KeyValueStore store;
  final BandService bandService;

  final MetricsRepository metricsRepository;
  final SettingsRepository settingsRepository;
  final SocialRepository socialRepository;
  final AchievementsRepository achievementsRepository;

  final MetricsController metricsController;
  final SettingsController settingsController;
  final SocialController socialController;
  final BandController bandController;

  static Future<AppDependencies> create({BandService? bandService}) async {
    final store = await KeyValueStore.open();
    final service = bandService ?? createBandService();

    final metricsRepo = MetricsRepository(store);
    final settingsRepo = SettingsRepository(store);
    final socialRepo = SocialRepository(store);
    final achievementsRepo = AchievementsRepository(store, metricsRepo);

    final metricsController = MetricsController(
      metrics: metricsRepo,
      settings: settingsRepo,
    );
    final socialController = SocialController(
      social: socialRepo,
      achievements: achievementsRepo,
      metrics: metricsRepo,
      settings: settingsRepo,
    );

    // Late-bound so the band controller can exist before the settings
    // controller that pushes through it.
    late final BandController bandController;

    final settingsController = SettingsController(
      repository: settingsRepo,
      onPushToBand: () => bandController.pushAllSettings(),
    );

    bandController = BandController(
      service: service,
      settings: settingsRepo,
      metrics: metricsRepo,
      onDataChanged: () async {
        await metricsController.load();
        await socialController.refresh();
        await socialController.announceNewBadges();
      },
    );

    await metricsController.load();
    await socialController.load();
    await bandController.init();

    return AppDependencies._(
      store: store,
      bandService: service,
      metricsRepository: metricsRepo,
      settingsRepository: settingsRepo,
      socialRepository: socialRepo,
      achievementsRepository: achievementsRepo,
      metricsController: metricsController,
      settingsController: settingsController,
      socialController: socialController,
      bandController: bandController,
    );
  }
}
