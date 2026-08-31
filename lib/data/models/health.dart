import 'dart:convert';

/// A single timestamped reading of one metric.
class MetricSample {
  const MetricSample({required this.timestamp, required this.value});

  final DateTime timestamp;
  final double value;

  Map<String, dynamic> toJson() => {
        't': timestamp.millisecondsSinceEpoch,
        'v': value,
      };

  factory MetricSample.fromJson(Map<String, dynamic> json) => MetricSample(
        timestamp:
            DateTime.fromMillisecondsSinceEpoch((json['t'] as num).toInt()),
        value: (json['v'] as num).toDouble(),
      );
}

/// Sleep is reported by the band as a run of typed segments, not a total.
enum SleepStage { awake, light, deep, rem }

class SleepSegment {
  const SleepSegment({
    required this.start,
    required this.end,
    required this.stage,
  });

  final DateTime start;
  final DateTime end;
  final SleepStage stage;

  int get minutes => end.difference(start).inMinutes;

  Map<String, dynamic> toJson() => {
        's': start.millisecondsSinceEpoch,
        'e': end.millisecondsSinceEpoch,
        'g': stage.index,
      };

  factory SleepSegment.fromJson(Map<String, dynamic> json) => SleepSegment(
        start: DateTime.fromMillisecondsSinceEpoch((json['s'] as num).toInt()),
        end: DateTime.fromMillisecondsSinceEpoch((json['e'] as num).toInt()),
        stage: SleepStage.values[(json['g'] as num).toInt().clamp(
              0,
              SleepStage.values.length - 1,
            ).toInt()],
      );
}

/// Everything the app knows about one calendar day.
///
/// Stored one record per day, keyed by [dateKey]. All fields are nullable
/// because a band may not support — or may not have captured — a given metric.
class DailyMetrics {
  const DailyMetrics({
    required this.date,
    this.steps = 0,
    this.calories = 0,
    this.distanceMeters = 0,
    this.activeMinutes = 0,
    this.restingHeartRate,
    this.averageHeartRate,
    this.maxHeartRate,
    this.hrvMs,
    this.spo2,
    this.stress,
    this.bodyTempC,
    this.sleepSegments = const [],
    this.heartRateSeries = const [],
    this.stepSeries = const [],
  });

  final DateTime date;
  final int steps;
  final double calories;
  final int distanceMeters;
  final int activeMinutes;

  final int? restingHeartRate;
  final int? averageHeartRate;
  final int? maxHeartRate;
  final int? hrvMs;
  final int? spo2;
  final int? stress;
  final double? bodyTempC;

  final List<SleepSegment> sleepSegments;
  final List<MetricSample> heartRateSeries;
  final List<MetricSample> stepSeries;

  /// `yyyy-MM-dd`, the storage key and the unit of merge.
  String get dateKey => formatDateKey(date);

  static String formatDateKey(DateTime d) =>
      '${d.year.toString().padLeft(4, '0')}-'
      '${d.month.toString().padLeft(2, '0')}-'
      '${d.day.toString().padLeft(2, '0')}';

  static DateTime parseDateKey(String key) {
    final parts = key.split('-');
    return DateTime(
      int.parse(parts[0]),
      int.parse(parts[1]),
      int.parse(parts[2]),
    );
  }

  int get totalSleepMinutes => sleepSegments
      .where((s) => s.stage != SleepStage.awake)
      .fold(0, (sum, s) => sum + s.minutes);

  int sleepMinutesIn(SleepStage stage) => sleepSegments
      .where((s) => s.stage == stage)
      .fold(0, (sum, s) => sum + s.minutes);

  double get distanceKm => distanceMeters / 1000.0;

  bool get isEmpty =>
      steps == 0 &&
      calories == 0 &&
      restingHeartRate == null &&
      hrvMs == null &&
      sleepSegments.isEmpty;

  DailyMetrics copyWith({
    int? steps,
    double? calories,
    int? distanceMeters,
    int? activeMinutes,
    int? restingHeartRate,
    int? averageHeartRate,
    int? maxHeartRate,
    int? hrvMs,
    int? spo2,
    int? stress,
    double? bodyTempC,
    List<SleepSegment>? sleepSegments,
    List<MetricSample>? heartRateSeries,
    List<MetricSample>? stepSeries,
  }) {
    return DailyMetrics(
      date: date,
      steps: steps ?? this.steps,
      calories: calories ?? this.calories,
      distanceMeters: distanceMeters ?? this.distanceMeters,
      activeMinutes: activeMinutes ?? this.activeMinutes,
      restingHeartRate: restingHeartRate ?? this.restingHeartRate,
      averageHeartRate: averageHeartRate ?? this.averageHeartRate,
      maxHeartRate: maxHeartRate ?? this.maxHeartRate,
      hrvMs: hrvMs ?? this.hrvMs,
      spo2: spo2 ?? this.spo2,
      stress: stress ?? this.stress,
      bodyTempC: bodyTempC ?? this.bodyTempC,
      sleepSegments: sleepSegments ?? this.sleepSegments,
      heartRateSeries: heartRateSeries ?? this.heartRateSeries,
      stepSeries: stepSeries ?? this.stepSeries,
    );
  }

  /// Band syncs are incremental and overlapping; later reads win per field,
  /// and cumulative counters take the maximum rather than the last value so a
  /// partial re-sync can never walk a day's step count backwards.
  DailyMetrics mergeWith(DailyMetrics other) {
    return DailyMetrics(
      date: date,
      steps: steps > other.steps ? steps : other.steps,
      calories: calories > other.calories ? calories : other.calories,
      distanceMeters: distanceMeters > other.distanceMeters
          ? distanceMeters
          : other.distanceMeters,
      activeMinutes:
          activeMinutes > other.activeMinutes ? activeMinutes : other.activeMinutes,
      restingHeartRate: other.restingHeartRate ?? restingHeartRate,
      averageHeartRate: other.averageHeartRate ?? averageHeartRate,
      maxHeartRate: other.maxHeartRate ?? maxHeartRate,
      hrvMs: other.hrvMs ?? hrvMs,
      spo2: other.spo2 ?? spo2,
      stress: other.stress ?? stress,
      bodyTempC: other.bodyTempC ?? bodyTempC,
      sleepSegments:
          other.sleepSegments.isNotEmpty ? other.sleepSegments : sleepSegments,
      heartRateSeries: other.heartRateSeries.isNotEmpty
          ? other.heartRateSeries
          : heartRateSeries,
      stepSeries:
          other.stepSeries.isNotEmpty ? other.stepSeries : stepSeries,
    );
  }

  Map<String, dynamic> toJson() => {
        'date': dateKey,
        'steps': steps,
        'calories': calories,
        'distanceMeters': distanceMeters,
        'activeMinutes': activeMinutes,
        'restingHeartRate': restingHeartRate,
        'averageHeartRate': averageHeartRate,
        'maxHeartRate': maxHeartRate,
        'hrvMs': hrvMs,
        'spo2': spo2,
        'stress': stress,
        'bodyTempC': bodyTempC,
        'sleepSegments': sleepSegments.map((s) => s.toJson()).toList(),
        'heartRateSeries': heartRateSeries.map((s) => s.toJson()).toList(),
        'stepSeries': stepSeries.map((s) => s.toJson()).toList(),
      };

  factory DailyMetrics.fromJson(Map<String, dynamic> json) => DailyMetrics(
        date: parseDateKey(json['date'] as String),
        steps: (json['steps'] as num?)?.toInt() ?? 0,
        calories: (json['calories'] as num?)?.toDouble() ?? 0,
        distanceMeters: (json['distanceMeters'] as num?)?.toInt() ?? 0,
        activeMinutes: (json['activeMinutes'] as num?)?.toInt() ?? 0,
        restingHeartRate: (json['restingHeartRate'] as num?)?.toInt(),
        averageHeartRate: (json['averageHeartRate'] as num?)?.toInt(),
        maxHeartRate: (json['maxHeartRate'] as num?)?.toInt(),
        hrvMs: (json['hrvMs'] as num?)?.toInt(),
        spo2: (json['spo2'] as num?)?.toInt(),
        stress: (json['stress'] as num?)?.toInt(),
        bodyTempC: (json['bodyTempC'] as num?)?.toDouble(),
        sleepSegments: (json['sleepSegments'] as List<dynamic>? ?? const [])
            .map((e) => SleepSegment.fromJson(e as Map<String, dynamic>))
            .toList(),
        heartRateSeries: (json['heartRateSeries'] as List<dynamic>? ?? const [])
            .map((e) => MetricSample.fromJson(e as Map<String, dynamic>))
            .toList(),
        stepSeries: (json['stepSeries'] as List<dynamic>? ?? const [])
            .map((e) => MetricSample.fromJson(e as Map<String, dynamic>))
            .toList(),
      );

  String encode() => jsonEncode(toJson());

  static DailyMetrics decode(String source) =>
      DailyMetrics.fromJson(jsonDecode(source) as Map<String, dynamic>);
}

/// A completed workout pulled off the band's record list.
class WorkoutRecord {
  const WorkoutRecord({
    required this.id,
    required this.start,
    required this.durationSeconds,
    required this.typeCode,
    this.calories = 0,
    this.distanceMeters = 0,
    this.steps = 0,
    this.averageHeartRate,
    this.maxHeartRate,
  });

  final String id;
  final DateTime start;
  final int durationSeconds;

  /// Raw UTE workout type code; mapped to a label by [workoutTypeLabel].
  final int typeCode;

  final int calories;
  final int distanceMeters;
  final int steps;
  final int? averageHeartRate;
  final int? maxHeartRate;

  Duration get duration => Duration(seconds: durationSeconds);

  /// Metres per second, or null when the workout logged no distance.
  double? get paceSecondsPerKm {
    if (distanceMeters <= 0 || durationSeconds <= 0) return null;
    return durationSeconds / (distanceMeters / 1000.0);
  }

  Map<String, dynamic> toJson() => {
        'id': id,
        'start': start.millisecondsSinceEpoch,
        'durationSeconds': durationSeconds,
        'typeCode': typeCode,
        'calories': calories,
        'distanceMeters': distanceMeters,
        'steps': steps,
        'averageHeartRate': averageHeartRate,
        'maxHeartRate': maxHeartRate,
      };

  factory WorkoutRecord.fromJson(Map<String, dynamic> json) => WorkoutRecord(
        id: json['id'] as String,
        start:
            DateTime.fromMillisecondsSinceEpoch((json['start'] as num).toInt()),
        durationSeconds: (json['durationSeconds'] as num?)?.toInt() ?? 0,
        typeCode: (json['typeCode'] as num?)?.toInt() ?? 0,
        calories: (json['calories'] as num?)?.toInt() ?? 0,
        distanceMeters: (json['distanceMeters'] as num?)?.toInt() ?? 0,
        steps: (json['steps'] as num?)?.toInt() ?? 0,
        averageHeartRate: (json['averageHeartRate'] as num?)?.toInt(),
        maxHeartRate: (json['maxHeartRate'] as num?)?.toInt(),
      );
}

/// UTE `MotionTypes` codes we surface with a friendly name. Unknown codes fall
/// back to a generic label rather than being dropped.
String workoutTypeLabel(int code) {
  const labels = <int, String>{
    0: 'Walk',
    1: 'Run',
    2: 'Cycling',
    3: 'Skipping',
    4: 'Badminton',
    5: 'Basketball',
    6: 'Football',
    7: 'Swimming',
    8: 'Mountaineering',
    9: 'Tennis',
    10: 'Rugby',
    11: 'Golf',
    12: 'Yoga',
    13: 'Workout',
    14: 'Dance',
    15: 'Elliptical',
    16: 'Rowing',
    17: 'Treadmill',
    18: 'Hiking',
    19: 'Indoor Cycling',
  };
  return labels[code] ?? 'Activity';
}
