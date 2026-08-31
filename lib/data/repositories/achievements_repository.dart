import '../local/key_value_store.dart';
import '../models/health.dart';
import '../models/profile.dart';
import '../models/social.dart';
import 'metrics_repository.dart';

/// A badge definition plus the rule that decides how close the user is to it.
///
/// [evaluate] returns 0..1. Keeping progress as a pure function of stored
/// metrics means badges recompute correctly after any backfill or re-sync —
/// only the earn *date* is persisted.
class AchievementDefinition {
  const AchievementDefinition({
    required this.id,
    required this.title,
    required this.requirement,
    required this.category,
    required this.icon,
    required this.evaluate,
  });

  final String id;
  final String title;
  final String requirement;
  final AchievementCategory category;
  final String icon;
  final double Function(AchievementContext ctx) evaluate;
}

/// Everything a badge rule is allowed to look at.
class AchievementContext {
  const AchievementContext({
    required this.days,
    required this.workouts,
    required this.goals,
    required this.streak,
    required this.lifetimeSteps,
  });

  /// Most recent first.
  final List<DailyMetrics> days;
  final List<WorkoutRecord> workouts;
  final DailyGoals goals;
  final int streak;
  final int lifetimeSteps;

  /// Longest run of consecutive recent days where [test] holds.
  int consecutiveDays(bool Function(DailyMetrics day) test) {
    var best = 0;
    var run = 0;
    for (final day in days) {
      if (test(day)) {
        run++;
        if (run > best) best = run;
      } else {
        run = 0;
      }
    }
    return best;
  }

  int countDays(bool Function(DailyMetrics day) test) =>
      days.where(test).length;
}

double _ratio(num value, num target) =>
    target <= 0 ? 0 : (value / target).clamp(0.0, 1.0).toDouble();

/// The badge catalogue. Adding a badge is a single entry here — nothing in the
/// UI needs to change.
const List<AchievementDefinition> kAchievements = [
  AchievementDefinition(
    id: 'century_club',
    title: 'Century Club',
    requirement: '100 workouts',
    category: AchievementCategory.activity,
    icon: 'flame',
    evaluate: _centuryClub,
  ),
  AchievementDefinition(
    id: 'first_steps',
    title: 'First Steps',
    requirement: 'Hit your step goal once',
    category: AchievementCategory.activity,
    icon: 'footprint',
    evaluate: _firstSteps,
  ),
  AchievementDefinition(
    id: 'peak_ascendant',
    title: 'Peak Ascendant',
    requirement: 'Walk 500,000 steps',
    category: AchievementCategory.activity,
    icon: 'mountain',
    evaluate: _peakAscendant,
  ),
  AchievementDefinition(
    id: 'distance_demon',
    title: 'Distance Demon',
    requirement: 'A single 10 km session',
    category: AchievementCategory.activity,
    icon: 'route',
    evaluate: _distanceDemon,
  ),
  AchievementDefinition(
    id: 'zen_master',
    title: 'Zen Master',
    requirement: 'HRV > 80ms for 5 days',
    category: AchievementCategory.recovery,
    icon: 'pulse',
    evaluate: _zenMaster,
  ),
  AchievementDefinition(
    id: 'full_battery',
    title: 'Full Battery',
    requirement: '100% recovery',
    category: AchievementCategory.recovery,
    icon: 'battery',
    evaluate: _fullBattery,
  ),
  AchievementDefinition(
    id: 'sleep_master',
    title: 'Sleep Master',
    requirement: '7 nights hitting your sleep goal',
    category: AchievementCategory.recovery,
    icon: 'moon',
    evaluate: _sleepMaster,
  ),
  AchievementDefinition(
    id: 'steady_pulse',
    title: 'Steady Pulse',
    requirement: 'Resting HR under 50 bpm',
    category: AchievementCategory.recovery,
    icon: 'heart',
    evaluate: _steadyPulse,
  ),
  AchievementDefinition(
    id: 'week_warrior',
    title: 'Week Warrior',
    requirement: '7-day goal streak',
    category: AchievementCategory.consistency,
    icon: 'calendar',
    evaluate: _weekWarrior,
  ),
  AchievementDefinition(
    id: 'iron_month',
    title: 'Iron Month',
    requirement: '30-day goal streak',
    category: AchievementCategory.consistency,
    icon: 'shield',
    evaluate: _ironMonth,
  ),
  AchievementDefinition(
    id: 'always_on',
    title: 'Always On',
    requirement: 'Band worn 14 days running',
    category: AchievementCategory.consistency,
    icon: 'watch',
    evaluate: _alwaysOn,
  ),
  AchievementDefinition(
    id: 'first_post',
    title: 'Signal Sent',
    requirement: 'Share your first activity',
    category: AchievementCategory.social,
    icon: 'share',
    evaluate: _neverAuto,
  ),
];

double _centuryClub(AchievementContext c) => _ratio(c.workouts.length, 100);

double _firstSteps(AchievementContext c) =>
    _ratio(c.countDays((d) => d.steps >= c.goals.steps), 1);

double _peakAscendant(AchievementContext c) => _ratio(c.lifetimeSteps, 500000);

double _distanceDemon(AchievementContext c) {
  var best = 0;
  for (final w in c.workouts) {
    if (w.distanceMeters > best) best = w.distanceMeters;
  }
  return _ratio(best, 10000);
}

double _zenMaster(AchievementContext c) =>
    _ratio(c.consecutiveDays((d) => (d.hrvMs ?? 0) > 80), 5);

double _fullBattery(AchievementContext c) {
  // Proxy for a perfect recovery day: sleep goal met, low stress, HRV strong.
  final hit = c.countDays((d) =>
      d.totalSleepMinutes >= c.goals.sleepMinutes &&
      (d.stress ?? 100) < 25 &&
      (d.hrvMs ?? 0) >= 70);
  return _ratio(hit, 1);
}

double _sleepMaster(AchievementContext c) => _ratio(
      c.consecutiveDays((d) => d.totalSleepMinutes >= c.goals.sleepMinutes),
      7,
    );

double _steadyPulse(AchievementContext c) {
  var lowest = 999;
  for (final d in c.days) {
    final rhr = d.restingHeartRate;
    if (rhr != null && rhr > 0 && rhr < lowest) lowest = rhr;
  }
  if (lowest == 999) return 0;
  // 60 bpm is the floor of the bar, 50 is the target.
  return _ratio((60 - lowest).clamp(0, 10), 10);
}

double _weekWarrior(AchievementContext c) => _ratio(c.streak, 7);

double _ironMonth(AchievementContext c) => _ratio(c.streak, 30);

double _alwaysOn(AchievementContext c) =>
    _ratio(c.consecutiveDays((d) => !d.isEmpty), 14);

/// Awarded explicitly by the feed, never by metric evaluation.
double _neverAuto(AchievementContext c) => 0;

/// Computes badge state and remembers when each one was first earned.
class AchievementsRepository {
  AchievementsRepository(this._store, this._metrics);

  final KeyValueStore _store;
  final MetricsRepository _metrics;

  Map<String, DateTime> _earned() {
    final json = _store.getJson(StorageKeys.earnedAchievements) ?? {};
    return json.map(
      (k, v) => MapEntry(
        k,
        DateTime.fromMillisecondsSinceEpoch((v as num).toInt()),
      ),
    );
  }

  /// Recomputes progress for every badge and persists newly earned ones.
  /// Returns the full list, and reports which badges were earned *this* call
  /// so the caller can celebrate them.
  Future<AchievementUpdate> refresh(DailyGoals goals) async {
    final ctx = AchievementContext(
      days: _metrics.denseSeries(90).reversed.toList(),
      workouts: _metrics.workouts(),
      goals: goals,
      streak: _metrics.currentStreak(goals.steps),
      lifetimeSteps: _metrics.lifetimeSteps(),
    );

    final earned = _earned();
    final newlyEarned = <Achievement>[];
    final result = <Achievement>[];

    for (final def in kAchievements) {
      final progress = def.evaluate(ctx).clamp(0.0, 1.0).toDouble();
      var earnedAt = earned[def.id];
      if (progress >= 1.0 && earnedAt == null) {
        earnedAt = DateTime.now();
        earned[def.id] = earnedAt;
      }
      final achievement = Achievement(
        id: def.id,
        title: def.title,
        requirement: def.requirement,
        category: def.category,
        icon: def.icon,
        progress: progress,
        earnedAt: earnedAt,
      );
      result.add(achievement);
      if (progress >= 1.0 && !_wasKnownEarned(def.id)) {
        newlyEarned.add(achievement);
      }
    }

    await _store.setJson(
      StorageKeys.earnedAchievements,
      earned.map((k, v) => MapEntry(k, v.millisecondsSinceEpoch)),
    );

    return AchievementUpdate(all: result, newlyEarned: newlyEarned);
  }

  /// Manually grant a badge that has no metric rule (e.g. the first post).
  Future<void> grant(String id) async {
    final earned = _earned();
    if (earned.containsKey(id)) return;
    earned[id] = DateTime.now();
    await _store.setJson(
      StorageKeys.earnedAchievements,
      earned.map((k, v) => MapEntry(k, v.millisecondsSinceEpoch)),
    );
  }

  bool _wasKnownEarned(String id) => _knownAtLoad.contains(id);

  late final Set<String> _knownAtLoad = _earned().keys.toSet();
}

class AchievementUpdate {
  const AchievementUpdate({required this.all, required this.newlyEarned});

  final List<Achievement> all;
  final List<Achievement> newlyEarned;

  int get earnedCount => all.where((a) => a.isEarned).length;

  List<Achievement> inCategory(AchievementCategory category) =>
      all.where((a) => a.category == category).toList();
}
