import 'dart:async';
import 'dart:math';

import '../models/device.dart';
import '../models/health.dart';
import '../models/profile.dart';
import '../models/reminders.dart';
import 'band_service.dart';

/// Stand-in band used by the web preview and by development builds with no
/// hardware attached.
///
/// It fabricates data, but deterministically: the seed is derived from the
/// calendar date, so a given day always produces the same numbers and the
/// preview does not reshuffle itself on every hot reload.
class MockBandService implements BandService {
  MockBandService({this.simulateLatency = true});

  final bool simulateLatency;

  final StreamController<BandConnectionState> _stateController =
      StreamController<BandConnectionState>.broadcast();
  final StreamController<DiscoveredBand> _scanController =
      StreamController<DiscoveredBand>.broadcast();

  BandConnectionState _state = BandConnectionState.disconnected;
  Timer? _scanTimer;

  static const _fakeBands = [
    DiscoveredBand(name: 'AstraFit Band 2', address: 'C4:2F:19:0A:8B:31', rssi: -48),
    DiscoveredBand(name: 'AT-9821', address: 'D1:07:66:3E:1C:90', rssi: -63),
    DiscoveredBand(name: 'Tic-Band Pro', address: 'F8:AB:22:71:5D:04', rssi: -79),
  ];

  @override
  bool get isSupported => true;

  @override
  BandConnectionState get state => _state;

  @override
  Stream<BandConnectionState> get stateStream => _stateController.stream;

  @override
  Stream<DiscoveredBand> get discoveries => _scanController.stream;

  @override
  Future<bool> ensurePermissions() async => true;

  @override
  Future<bool> isBluetoothEnabled() async => true;

  @override
  Future<void> startScan({Duration timeout = const Duration(seconds: 12)}) async {
    _scanTimer?.cancel();
    var index = 0;
    // Trickle results in the way a real scan does, so the binding UI's loading
    // and empty states are actually exercised in the preview.
    _scanTimer = Timer.periodic(const Duration(milliseconds: 900), (timer) {
      if (index >= _fakeBands.length) {
        timer.cancel();
        return;
      }
      _scanController.add(_fakeBands[index++]);
    });
  }

  @override
  Future<void> stopScan() async {
    _scanTimer?.cancel();
    _scanTimer = null;
  }

  @override
  Future<bool> connect(String address) async {
    _emit(BandConnectionState.connecting);
    await _delay(const Duration(milliseconds: 1200));
    _emit(BandConnectionState.connected);
    return true;
  }

  @override
  Future<void> disconnect() async {
    _emit(BandConnectionState.disconnected);
  }

  @override
  Future<void> unbind() async {
    _emit(BandConnectionState.disconnected);
  }

  @override
  Future<BandDeviceInfo?> readDeviceInfo() async => const BandDeviceInfo(
        firmwareVersion: '1.3.4',
        model: 'AstraFit Band 2',
        serialNumber: 'AF2-PREVIEW-0001',
        protocolVersion: '2.1',
      );

  @override
  Future<BandBattery?> readBattery() async {
    final rng = Random(_daySeed(DateTime.now()));
    return BandBattery(percent: 62 + rng.nextInt(30), charging: false);
  }

  @override
  Future<BandSyncResult> sync({
    required DateTime from,
    required DateTime to,
  }) async {
    _emit(BandConnectionState.syncing);
    await _delay(const Duration(milliseconds: 1400));

    final days = <DailyMetrics>[];
    var cursor = DateTime(to.year, to.month, to.day);
    final firstDay = DateTime(from.year, from.month, from.day);
    while (!cursor.isBefore(firstDay)) {
      days.add(_generateDay(cursor));
      cursor = cursor.subtract(const Duration(days: 1));
    }

    _emit(BandConnectionState.connected);
    return BandSyncResult(
      days: days,
      workouts: _generateWorkouts(days),
      battery: await readBattery(),
      deviceInfo: await readDeviceInfo(),
    );
  }

  DailyMetrics _generateDay(DateTime day) {
    final rng = Random(_daySeed(day));
    final isToday = _isSameDay(day, DateTime.now());
    // Today is partial: scale everything by how much of the day has elapsed.
    final dayProgress = isToday
        ? (DateTime.now().difference(day).inMinutes / (24 * 60)).clamp(0.05, 1.0)
        : 1.0;

    final baseSteps = 6200 + rng.nextInt(6500);
    final steps = (baseSteps * dayProgress).round();
    final distance = (steps * 0.72).round();
    final calories = steps * 0.048;

    final restingHr = 46 + rng.nextInt(10);
    final hrv = 58 + rng.nextInt(28);
    final stress = 18 + rng.nextInt(40);
    final spo2 = 95 + rng.nextInt(4);

    final hrSeries = <MetricSample>[];
    final stepSeries = <MetricSample>[];
    final buckets = (24 * dayProgress).floor().clamp(1, 24);
    for (var hour = 0; hour < buckets; hour++) {
      final isActive = hour > 6 && hour < 22;
      final hr = restingHr +
          (isActive ? 12 + rng.nextInt(45) : rng.nextInt(6)) +
          (hour == 18 ? 30 : 0);
      hrSeries.add(
        MetricSample(
          timestamp: DateTime(day.year, day.month, day.day, hour),
          value: hr.toDouble(),
        ),
      );
      stepSeries.add(
        MetricSample(
          timestamp: DateTime(day.year, day.month, day.day, hour),
          value: (isActive ? rng.nextInt(900) : rng.nextInt(40)).toDouble(),
        ),
      );
    }

    return DailyMetrics(
      date: day,
      steps: steps,
      calories: calories,
      distanceMeters: distance,
      activeMinutes: (38 + rng.nextInt(45)) * dayProgress ~/ 1,
      restingHeartRate: restingHr,
      averageHeartRate: restingHr + 18 + rng.nextInt(12),
      maxHeartRate: 128 + rng.nextInt(45),
      hrvMs: hrv,
      spo2: spo2,
      stress: stress,
      bodyTempC: 36.4 + rng.nextInt(9) / 10,
      sleepSegments: _generateSleep(day, rng),
      heartRateSeries: hrSeries,
      stepSeries: stepSeries,
    );
  }

  List<SleepSegment> _generateSleep(DateTime day, Random rng) {
    // Sleep is attributed to the day it wakes into, so it starts the evening
    // before — matching how the real parser attributes segments.
    var cursor = DateTime(day.year, day.month, day.day)
        .subtract(Duration(hours: 1, minutes: rng.nextInt(120)))
        .subtract(const Duration(hours: 22));
    final segments = <SleepSegment>[];
    const pattern = [
      SleepStage.light,
      SleepStage.deep,
      SleepStage.light,
      SleepStage.rem,
      SleepStage.light,
      SleepStage.deep,
      SleepStage.awake,
      SleepStage.light,
      SleepStage.rem,
    ];
    for (final stage in pattern) {
      final minutes = switch (stage) {
        SleepStage.deep => 35 + rng.nextInt(35),
        SleepStage.rem => 25 + rng.nextInt(30),
        SleepStage.awake => 3 + rng.nextInt(9),
        SleepStage.light => 40 + rng.nextInt(40),
      };
      final end = cursor.add(Duration(minutes: minutes));
      segments.add(SleepSegment(start: cursor, end: end, stage: stage));
      cursor = end;
    }
    return segments;
  }

  List<WorkoutRecord> _generateWorkouts(List<DailyMetrics> days) {
    final workouts = <WorkoutRecord>[];
    for (final day in days) {
      final rng = Random(_daySeed(day.date) ^ 0x5EED);
      // Roughly four sessions a week.
      if (rng.nextInt(10) > 5) continue;
      final typeCode = [1, 2, 12, 13, 18][rng.nextInt(5)];
      final duration = (28 + rng.nextInt(45)) * 60;
      final distance = typeCode == 1 || typeCode == 2
          ? 3200 + rng.nextInt(9000)
          : 0;
      workouts.add(
        WorkoutRecord(
          id: '${day.dateKey}-$typeCode',
          start: DateTime(day.date.year, day.date.month, day.date.day, 18, 15),
          durationSeconds: duration,
          typeCode: typeCode,
          calories: 220 + rng.nextInt(400),
          distanceMeters: distance,
          steps: distance > 0 ? (distance / 0.75).round() : 0,
          averageHeartRate: 132 + rng.nextInt(28),
          maxHeartRate: 162 + rng.nextInt(25),
        ),
      );
    }
    return workouts;
  }

  @override
  Future<void> syncTime() async {}

  @override
  Future<void> pushProfile(UserProfile profile) async {}

  @override
  Future<void> pushGoals(DailyGoals goals) async {}

  @override
  Future<void> pushAlarms(List<AlarmItem> alarms) async {}

  @override
  Future<void> pushDrinkWaterReminder(IntervalReminder reminder) async {}

  @override
  Future<void> pushSedentaryReminder(IntervalReminder reminder) async {}

  @override
  Future<void> pushMonitoring(HealthMonitoringSettings settings) async {}

  @override
  Future<void> pushNotificationSettings(
      NotificationRelaySettings settings) async {}

  @override
  Future<void> findBand() async => _delay(const Duration(milliseconds: 400));

  @override
  Future<void> setFindPhoneEnabled(bool enabled) async {}

  @override
  Future<void> measureNow() async => _delay(const Duration(seconds: 2));

  @override
  Future<void> factoryReset() async {
    _emit(BandConnectionState.disconnected);
  }

  @override
  Future<void> dispose() async {
    _scanTimer?.cancel();
    await _stateController.close();
    await _scanController.close();
  }

  void _emit(BandConnectionState next) {
    _state = next;
    if (!_stateController.isClosed) _stateController.add(next);
  }

  Future<void> _delay(Duration d) =>
      simulateLatency ? Future.delayed(d) : Future.value();

  static int _daySeed(DateTime d) => d.year * 10000 + d.month * 100 + d.day;

  static bool _isSameDay(DateTime a, DateTime b) =>
      a.year == b.year && a.month == b.month && a.day == b.day;
}
