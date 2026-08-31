import '../models/device.dart';
import '../models/health.dart';
import 'band_service.dart';

/// Turns the flat, per-sample lists the Kotlin bridge returns into the app's
/// per-day domain model.
///
/// Kept separate from [UteBandService] so it can be exercised without a device
/// and so the mapping assumptions below live in one reviewable place.
class UtePayloadParser {
  const UtePayloadParser();

  BandSyncResult parse(Map<String, dynamic> payload) {
    final byDay = <String, _DayAccumulator>{};

    _DayAccumulator dayFor(DateTime timestamp) {
      final key = DailyMetrics.formatDateKey(timestamp);
      return byDay.putIfAbsent(key, () => _DayAccumulator(key));
    }

    for (final raw in _list(payload['steps'])) {
      final map = _map(raw);
      final ts = _time(map['time']);
      if (ts == null) continue;
      final acc = dayFor(ts);
      // The band reports cumulative-per-interval buckets; summing the buckets
      // gives the day total.
      acc.steps += _int(map['step']);
      acc.calories += _double(map['calories']);
      acc.distanceMeters += _int(map['distance']);
      final step = _int(map['step']);
      if (step > 0) {
        acc.stepSeries.add(MetricSample(timestamp: ts, value: step.toDouble()));
        // Any interval with movement counts toward active minutes.
        acc.activeMinutes += 1;
      }
    }

    for (final raw in _list(payload['heartRate'])) {
      final map = _map(raw);
      final ts = _time(map['time']);
      if (ts == null) continue;
      final acc = dayFor(ts);
      final rate = _int(map['rate']);
      if (rate > 0) {
        acc.heartRateSeries
            .add(MetricSample(timestamp: ts, value: rate.toDouble()));
        acc.heartRates.add(rate);
      }
      final resting = _firstPositive([
        map['restingHeartRate'],
        map['restingHeartRateV3'],
        map['restingHeartRateV2'],
      ]);
      if (resting != null) acc.restingHeartRate = resting;
      final max = _int(map['heartRateMax']);
      if (max > 0) acc.maxHeartRate = _maxOf(acc.maxHeartRate, max);
    }

    for (final raw in _list(payload['oxygen'])) {
      final map = _map(raw);
      final ts = _time(map['time']);
      if (ts == null) continue;
      final value = _int(map['oxygenValue']);
      if (value > 0) dayFor(ts).spo2Values.add(value);
    }

    for (final raw in _list(payload['stress'])) {
      final map = _map(raw);
      final ts = _time(map['time']);
      if (ts == null) continue;
      final value = _int(map['pressureValue']);
      if (value > 0) dayFor(ts).stressValues.add(value);
    }

    for (final raw in _list(payload['hrv'])) {
      final map = _map(raw);
      final ts = _time(map['time']);
      if (ts == null) continue;
      final value = _int(map['value']);
      if (value > 0) dayFor(ts).hrvValues.add(value);
    }

    for (final raw in _list(payload['temperature'])) {
      final map = _map(raw);
      final ts = _time(map['time']);
      if (ts == null) continue;
      final value = _double(map['value']);
      if (value > 0) dayFor(ts).temperatures.add(value);
    }

    for (final raw in _list(payload['sleep'])) {
      final map = _map(raw);
      final start = _time(map['startTime']);
      final end = _time(map['endTime']);
      if (start == null || end == null || !end.isAfter(start)) continue;
      // A night that starts before midnight belongs to the day it wakes into,
      // which is how every sleep tracker attributes it.
      final attributed = start.hour >= 18
          ? DateTime(start.year, start.month, start.day)
              .add(const Duration(days: 1))
          : start;
      dayFor(attributed).sleep.add(
            SleepSegment(
              start: start,
              end: end,
              stage: mapSleepStage(_int(map['sleepType'])),
            ),
          );
    }

    final workouts = <WorkoutRecord>[];
    for (final raw in _list(payload['workouts'])) {
      final map = _map(raw);
      final start = _time(map['startTime'] ?? map['time']);
      if (start == null) continue;
      workouts.add(
        WorkoutRecord(
          id: '${start.millisecondsSinceEpoch}-${_int(map['type'])}',
          start: start,
          durationSeconds: _int(map['totalTime']) > 0
              ? _int(map['totalTime'])
              : _int(map['sportsTime']),
          typeCode: _int(map['type']),
          calories: _int(map['calorie']),
          distanceMeters: _int(map['distance']),
          steps: _int(map['step']),
          averageHeartRate: _positiveOrNull(_int(map['heartRateAvg'])),
          maxHeartRate: _positiveOrNull(_int(map['heartRateMax'])),
        ),
      );
    }

    final days = byDay.values.map((a) => a.build()).toList()
      ..sort((a, b) => b.date.compareTo(a.date));

    return BandSyncResult(
      days: days,
      workouts: workouts,
      battery: payload['battery'] == null
          ? null
          : BandBattery.fromJson(_map(payload['battery'])),
      deviceInfo: payload['deviceInfo'] == null
          ? null
          : BandDeviceInfo.fromJson(_map(payload['deviceInfo'])),
    );
  }

  /// UTE's sleep type codes. The SDK ships no public constants for these, so
  /// the mapping is inferred from the vendor's reference app; unknown codes
  /// fall back to light sleep rather than being dropped, which would silently
  /// shorten the night.
  static SleepStage mapSleepStage(int code) => switch (code) {
        1 => SleepStage.deep,
        2 => SleepStage.light,
        3 => SleepStage.awake,
        4 => SleepStage.rem,
        _ => SleepStage.light,
      };

  static List<dynamic> _list(dynamic value) =>
      value is List ? value : const <dynamic>[];

  static Map<String, dynamic> _map(dynamic value) => value is Map
      ? value.map((k, v) => MapEntry(k.toString(), v))
      : <String, dynamic>{};

  static int _int(dynamic value) =>
      value is num ? value.toInt() : int.tryParse('$value') ?? 0;

  static double _double(dynamic value) =>
      value is num ? value.toDouble() : double.tryParse('$value') ?? 0;

  /// Band timestamps are Unix seconds. Values that are obviously not a date
  /// (zero, or before 2010) are treated as absent.
  static DateTime? _time(dynamic value) {
    final seconds = _int(value);
    if (seconds < 1262304000) return null;
    return DateTime.fromMillisecondsSinceEpoch(seconds * 1000);
  }

  static int? _firstPositive(List<dynamic> candidates) {
    for (final c in candidates) {
      final v = _int(c);
      if (v > 0) return v;
    }
    return null;
  }

  static int? _positiveOrNull(int value) => value > 0 ? value : null;

  static int _maxOf(int? current, int candidate) =>
      current == null || candidate > current ? candidate : current;
}

class _DayAccumulator {
  _DayAccumulator(this.dateKey);

  final String dateKey;

  int steps = 0;
  double calories = 0;
  int distanceMeters = 0;
  int activeMinutes = 0;
  int? restingHeartRate;
  int? maxHeartRate;

  final List<int> heartRates = [];
  final List<int> spo2Values = [];
  final List<int> stressValues = [];
  final List<int> hrvValues = [];
  final List<double> temperatures = [];
  final List<SleepSegment> sleep = [];
  final List<MetricSample> heartRateSeries = [];
  final List<MetricSample> stepSeries = [];

  DailyMetrics build() {
    return DailyMetrics(
      date: DailyMetrics.parseDateKey(dateKey),
      steps: steps,
      calories: calories,
      distanceMeters: distanceMeters,
      activeMinutes: activeMinutes,
      restingHeartRate: restingHeartRate ??
          (heartRates.isEmpty
              ? null
              : (heartRates.toList()..sort()).first),
      averageHeartRate: _average(heartRates),
      maxHeartRate: maxHeartRate ??
          (heartRates.isEmpty
              ? null
              : heartRates.reduce((a, b) => a > b ? a : b)),
      hrvMs: _average(hrvValues),
      spo2: _average(spo2Values),
      stress: _average(stressValues),
      bodyTempC: temperatures.isEmpty
          ? null
          : temperatures.reduce((a, b) => a + b) / temperatures.length,
      sleepSegments: sleep..sort((a, b) => a.start.compareTo(b.start)),
      heartRateSeries: heartRateSeries
        ..sort((a, b) => a.timestamp.compareTo(b.timestamp)),
      stepSeries: stepSeries..sort((a, b) => a.timestamp.compareTo(b.timestamp)),
    );
  }

  static int? _average(List<int> values) {
    if (values.isEmpty) return null;
    return (values.reduce((a, b) => a + b) / values.length).round();
  }
}
