import '../local/key_value_store.dart';
import '../models/health.dart';

/// Owns everything measured: day records and workout history.
///
/// Days are stored one key per date so a sync only rewrites the days it
/// touched, rather than serialising the whole history on every write.
class MetricsRepository {
  MetricsRepository(this._store);

  final KeyValueStore _store;

  /// How much history is kept on device. Older days are pruned on write so
  /// storage stays bounded without needing a background job.
  static const int retentionDays = 180;

  DailyMetrics? dayFor(DateTime date) {
    final json = _store.getJson(
      StorageKeys.day(DailyMetrics.formatDateKey(date)),
    );
    if (json == null) return null;
    try {
      return DailyMetrics.fromJson(json);
    } catch (_) {
      return null;
    }
  }

  DailyMetrics today() =>
      dayFor(DateTime.now()) ?? DailyMetrics(date: _startOfDay(DateTime.now()));

  /// Most recent first, excluding today unless [includeToday].
  List<DailyMetrics> recentDays(int count, {bool includeToday = true}) {
    final result = <DailyMetrics>[];
    final start = _startOfDay(DateTime.now());
    for (var i = includeToday ? 0 : 1; result.length < count && i < count + 5; i++) {
      final date = start.subtract(Duration(days: i));
      final day = dayFor(date);
      if (day != null) result.add(day);
    }
    return result;
  }

  /// A dense series for charts: always returns [count] entries, filling gaps
  /// with empty days so bar charts keep a stable x-axis.
  List<DailyMetrics> denseSeries(int count) {
    final start = _startOfDay(DateTime.now());
    return List.generate(count, (i) {
      final date = start.subtract(Duration(days: count - 1 - i));
      return dayFor(date) ?? DailyMetrics(date: date);
    });
  }

  Future<void> upsertDay(DailyMetrics day) async {
    final existing = dayFor(day.date);
    final merged = existing == null ? day : existing.mergeWith(day);
    await _store.setJson(StorageKeys.day(merged.dateKey), merged.toJson());
  }

  Future<void> upsertDays(Iterable<DailyMetrics> days) async {
    for (final day in days) {
      await upsertDay(day);
    }
    await _prune();
  }

  List<WorkoutRecord> workouts() {
    return _store
        .getJsonList(StorageKeys.workouts)
        .map((e) {
          try {
            return WorkoutRecord.fromJson(
              (e as Map).map((k, v) => MapEntry(k.toString(), v)),
            );
          } catch (_) {
            return null;
          }
        })
        .whereType<WorkoutRecord>()
        .toList()
      ..sort((a, b) => b.start.compareTo(a.start));
  }

  /// Workouts are keyed by id, so re-syncing an overlapping window updates
  /// rather than duplicates.
  Future<void> upsertWorkouts(Iterable<WorkoutRecord> incoming) async {
    final byId = {for (final w in workouts()) w.id: w};
    for (final w in incoming) {
      byId[w.id] = w;
    }
    final sorted = byId.values.toList()
      ..sort((a, b) => b.start.compareTo(a.start));
    await _store.setJsonList(
      StorageKeys.workouts,
      sorted.take(500).map((w) => w.toJson()).toList(),
    );
  }

  DateTime? lastSyncedAt() {
    final millis = _store.getInt(StorageKeys.lastSyncMillis);
    return millis == null ? null : DateTime.fromMillisecondsSinceEpoch(millis);
  }

  Future<void> markSynced(DateTime when) =>
      _store.setInt(StorageKeys.lastSyncMillis, when.millisecondsSinceEpoch);

  /// Longest run of consecutive days ending today (or yesterday) that met the
  /// step goal — used by the consistency badges.
  int currentStreak(int stepGoal) {
    var streak = 0;
    final start = _startOfDay(DateTime.now());
    for (var i = 0; i < retentionDays; i++) {
      final day = dayFor(start.subtract(Duration(days: i)));
      if (day == null || day.steps < stepGoal) {
        // Today not yet hitting goal shouldn't break a streak that is still
        // live, so skip index 0 before giving up.
        if (i == 0) continue;
        break;
      }
      streak++;
    }
    return streak;
  }

  int totalWorkouts() => workouts().length;

  int lifetimeSteps() {
    var total = 0;
    for (final key in _store.keysWithPrefix(StorageKeys.dayPrefix)) {
      final json = _store.getJson(key);
      total += (json?['steps'] as num?)?.toInt() ?? 0;
    }
    return total;
  }

  Future<void> _prune() async {
    final cutoff = _startOfDay(DateTime.now())
        .subtract(const Duration(days: retentionDays));
    for (final key in _store.keysWithPrefix(StorageKeys.dayPrefix).toList()) {
      final dateKey = key.substring(StorageKeys.dayPrefix.length);
      try {
        if (DailyMetrics.parseDateKey(dateKey).isBefore(cutoff)) {
          await _store.remove(key);
        }
      } catch (_) {
        await _store.remove(key);
      }
    }
  }

  static DateTime _startOfDay(DateTime d) => DateTime(d.year, d.month, d.day);
}
