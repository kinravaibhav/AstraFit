import 'package:flutter/foundation.dart';

import '../../core/readiness.dart';
import '../../data/models/health.dart';
import '../../data/models/profile.dart';
import '../../data/repositories/metrics_repository.dart';
import '../../data/repositories/settings_repository.dart';

/// Read model for every metric surface: dashboard, trends and detail screens.
///
/// Holds derived values (readiness, trend windows) so widgets stay dumb and
/// the same numbers are used everywhere.
class MetricsController extends ChangeNotifier {
  MetricsController({
    required MetricsRepository metrics,
    required SettingsRepository settings,
  })  : _metrics = metrics,
        _settings = settings;

  final MetricsRepository _metrics;
  final SettingsRepository _settings;
  static const _calculator = ReadinessCalculator();

  DailyMetrics _today = DailyMetrics(date: DateTime.now());
  List<DailyMetrics> _week = const [];
  List<DailyMetrics> _month = const [];
  List<WorkoutRecord> _workouts = const [];
  Readiness _readiness =
      const Readiness(recovery: 0, strain: 0, hasEnoughData: false);

  DailyMetrics get today => _today;

  /// Oldest → newest, always 7 entries, gaps filled with empty days.
  List<DailyMetrics> get week => _week;

  /// Oldest → newest, always 30 entries.
  List<DailyMetrics> get month => _month;

  List<WorkoutRecord> get workouts => _workouts;
  Readiness get readiness => _readiness;
  DailyGoals get goals => _settings.goals();
  DateTime? get lastSyncedAt => _metrics.lastSyncedAt();
  int get streak => _metrics.currentStreak(goals.steps);

  bool get hasAnyData => _today.isEmpty == false || _week.any((d) => !d.isEmpty);

  Future<void> load() async {
    _today = _metrics.today();
    _week = _metrics.denseSeries(7);
    _month = _metrics.denseSeries(30);
    _workouts = _metrics.workouts();

    // History for the baseline excludes today, most recent first.
    final history = _month.reversed.skip(1).toList();
    _readiness = _calculator.compute(
      today: _today,
      history: history,
      goals: goals,
    );
    notifyListeners();
  }

  /// Values for a bar chart over the selected range.
  List<double> seriesFor(MetricKind kind, {bool monthly = false}) {
    final source = monthly ? _month : _week;
    return source.map((d) => _valueOf(kind, d)).toList();
  }

  List<String> labelsFor({bool monthly = false}) {
    final source = monthly ? _month : _week;
    const weekdayLetters = ['M', 'T', 'W', 'T', 'F', 'S', 'S'];
    return source
        .map((d) => monthly
            ? d.date.day.toString()
            : weekdayLetters[d.date.weekday - 1])
        .toList();
  }

  double _valueOf(MetricKind kind, DailyMetrics d) => switch (kind) {
        MetricKind.steps => d.steps.toDouble(),
        MetricKind.calories => d.calories,
        MetricKind.distance => d.distanceKm,
        MetricKind.sleep => d.totalSleepMinutes / 60.0,
        MetricKind.restingHeartRate => (d.restingHeartRate ?? 0).toDouble(),
        MetricKind.hrv => (d.hrvMs ?? 0).toDouble(),
        MetricKind.spo2 => (d.spo2 ?? 0).toDouble(),
        MetricKind.stress => (d.stress ?? 0).toDouble(),
        MetricKind.bodyTemp => d.bodyTempC ?? 0,
      };

  double averageOf(MetricKind kind, {bool monthly = false}) {
    final values = seriesFor(kind, monthly: monthly).where((v) => v > 0);
    if (values.isEmpty) return 0;
    return values.reduce((a, b) => a + b) / values.length;
  }

  double todayValueOf(MetricKind kind) => _valueOf(kind, _today);

  List<WorkoutRecord> workoutsOn(DateTime day) => _workouts
      .where((w) =>
          w.start.year == day.year &&
          w.start.month == day.month &&
          w.start.day == day.day)
      .toList();
}

/// Every metric the app can chart or drill into.
enum MetricKind {
  steps,
  calories,
  distance,
  sleep,
  restingHeartRate,
  hrv,
  spo2,
  stress,
  bodyTemp,
}

extension MetricKindX on MetricKind {
  String get label => switch (this) {
        MetricKind.steps => 'Steps',
        MetricKind.calories => 'Calories',
        MetricKind.distance => 'Distance',
        MetricKind.sleep => 'Sleep',
        MetricKind.restingHeartRate => 'Resting HR',
        MetricKind.hrv => 'HRV',
        MetricKind.spo2 => 'SpO2',
        MetricKind.stress => 'Stress',
        MetricKind.bodyTemp => 'Body Temp',
      };

  String get unit => switch (this) {
        MetricKind.steps => '',
        MetricKind.calories => 'kcal',
        MetricKind.distance => 'km',
        MetricKind.sleep => 'h',
        MetricKind.restingHeartRate => 'bpm',
        MetricKind.hrv => 'ms',
        MetricKind.spo2 => '%',
        MetricKind.stress => '',
        MetricKind.bodyTemp => '°C',
      };

  /// Icon key resolved by the UI layer.
  String get icon => switch (this) {
        MetricKind.steps => 'footprint',
        MetricKind.calories => 'flame',
        MetricKind.distance => 'route',
        MetricKind.sleep => 'moon',
        MetricKind.restingHeartRate => 'heart',
        MetricKind.hrv => 'pulse',
        MetricKind.spo2 => 'droplet',
        MetricKind.stress => 'brain',
        MetricKind.bodyTemp => 'thermometer',
      };

  /// How many decimals to show. Steps and bpm are whole numbers; distance and
  /// temperature are not.
  int get decimals => switch (this) {
        MetricKind.distance => 1,
        MetricKind.sleep => 1,
        MetricKind.bodyTemp => 1,
        _ => 0,
      };
}
