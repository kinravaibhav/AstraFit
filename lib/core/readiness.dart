import 'dart:math' as math;

import '../data/models/health.dart';
import '../data/models/profile.dart';

/// Recovery and Strain are not values the UTE band reports — the band gives
/// raw HRV, resting heart rate, sleep and stress. These are derived here so
/// the dashboard's headline numbers are reproducible rather than decorative.
///
/// Both scores are deliberately simple and documented: they are directional
/// training signals, not clinical measurements.
class Readiness {
  const Readiness({
    required this.recovery,
    required this.strain,
    required this.hasEnoughData,
  });

  /// 0–100. Higher means better recovered.
  final int recovery;

  /// 0–21, the conventional cardiovascular-strain scale.
  final double strain;

  /// False until there is at least one prior day to build a baseline from,
  /// so the UI can say "building baseline" instead of showing a fake score.
  final bool hasEnoughData;

  String get recoveryLabel {
    if (recovery >= 80) return 'Primed';
    if (recovery >= 60) return 'Ready';
    if (recovery >= 40) return 'Moderate';
    return 'Compromised';
  }

  String get guidance {
    if (!hasEnoughData) {
      return 'Wear your band overnight for a few days to build your baseline.';
    }
    if (recovery >= 80) {
      return 'Your readiness is optimal. Push harder in your training today.';
    }
    if (recovery >= 60) {
      return 'Solid recovery. A normal training load is well within range.';
    }
    if (recovery >= 40) {
      return 'Recovery is middling. Favour moderate intensity over intervals.';
    }
    return 'Your body is still repairing. Keep today light and prioritise sleep.';
  }
}

class ReadinessCalculator {
  const ReadinessCalculator();

  /// Weightings for the four recovery inputs. They sum to 1.0; a missing input
  /// is dropped and the remaining weights are renormalised, so a band that
  /// cannot measure HRV still produces a meaningful score.
  static const _hrvWeight = 0.40;
  static const _restingHrWeight = 0.25;
  static const _sleepWeight = 0.25;
  static const _stressWeight = 0.10;

  /// [history] should be the trailing days *excluding* [today], most recent
  /// first. 14 days is plenty; more is ignored.
  Readiness compute({
    required DailyMetrics today,
    required List<DailyMetrics> history,
    required DailyGoals goals,
  }) {
    final baseline = _Baseline.from(history);

    var weighted = 0.0;
    var weightUsed = 0.0;

    // HRV: higher than baseline is good. ±30% maps across the full range.
    final hrv = today.hrvMs;
    if (hrv != null && hrv > 0 && baseline.hrv != null) {
      final ratio = hrv / baseline.hrv!;
      weighted += _hrvWeight * _curve((ratio - 0.7) / 0.6);
      weightUsed += _hrvWeight;
    }

    // Resting HR: lower than baseline is good, so the ratio is inverted.
    final rhr = today.restingHeartRate;
    if (rhr != null && rhr > 0 && baseline.restingHr != null) {
      final ratio = baseline.restingHr! / rhr;
      weighted += _restingHrWeight * _curve((ratio - 0.85) / 0.3);
      weightUsed += _restingHrWeight;
    }

    // Sleep: measured against the user's own goal, capped at 110%.
    final sleepMinutes = today.totalSleepMinutes;
    if (sleepMinutes > 0 && goals.sleepMinutes > 0) {
      final ratio = math.min(sleepMinutes / goals.sleepMinutes, 1.1);
      weighted += _sleepWeight * _curve(ratio / 1.1);
      weightUsed += _sleepWeight;
    }

    // Stress: the band reports 0–100 where higher is worse.
    final stress = today.stress;
    if (stress != null && stress > 0) {
      weighted += _stressWeight * _curve(1 - (stress / 100.0));
      weightUsed += _stressWeight;
    }

    final recovery = weightUsed == 0
        ? 0
        : ((weighted / weightUsed) * 100).round().clamp(0, 100).toInt();

    return Readiness(
      recovery: recovery,
      strain: _strain(today, goals),
      hasEnoughData: weightUsed > 0 && history.isNotEmpty,
    );
  }

  /// Strain approximates cardiovascular load. Without continuous HR coverage we
  /// fall back to movement volume, which under-reports but never invents data.
  double _strain(DailyMetrics day, DailyGoals goals) {
    final hrSeries = day.heartRateSeries;
    if (hrSeries.isNotEmpty && day.maxHeartRate != null && day.maxHeartRate! > 0) {
      // Time-weighted sum of intensity above resting, normalised to 0–21.
      final resting = (day.restingHeartRate ?? 60).toDouble();
      final peak = day.maxHeartRate!.toDouble();
      final span = math.max(peak - resting, 1);
      var load = 0.0;
      for (final sample in hrSeries) {
        final intensity = ((sample.value - resting) / span).clamp(0.0, 1.0);
        // Cube weighting: hard minutes count far more than easy ones.
        load += intensity * intensity * intensity;
      }
      final normalised = load / math.max(hrSeries.length, 1);
      return (normalised * 21 * 2.2).clamp(0, 21).toDouble();
    }

    final stepPart = goals.steps > 0 ? day.steps / goals.steps : 0.0;
    final activePart =
        goals.activeMinutes > 0 ? day.activeMinutes / goals.activeMinutes : 0.0;
    final blended = (stepPart * 0.6) + (activePart * 0.4);
    return (blended * 14).clamp(0, 21).toDouble();
  }

  /// Smoothstep, so scores cluster sensibly instead of saturating at the ends.
  double _curve(double x) {
    final t = x.clamp(0.0, 1.0).toDouble();
    return t * t * (3 - 2 * t);
  }
}

class _Baseline {
  const _Baseline({this.hrv, this.restingHr});

  final double? hrv;
  final double? restingHr;

  /// Median is used rather than mean — a single bad night should not move the
  /// baseline that every subsequent day is judged against.
  factory _Baseline.from(List<DailyMetrics> history) {
    final window = history.take(14).toList();
    return _Baseline(
      hrv: _median(
        window.map((d) => d.hrvMs).whereType<int>().where((v) => v > 0),
      ),
      restingHr: _median(
        window
            .map((d) => d.restingHeartRate)
            .whereType<int>()
            .where((v) => v > 0),
      ),
    );
  }

  static double? _median(Iterable<int> values) {
    final list = values.toList()..sort();
    if (list.isEmpty) return null;
    final mid = list.length ~/ 2;
    if (list.length.isOdd) return list[mid].toDouble();
    return (list[mid - 1] + list[mid]) / 2.0;
  }
}
