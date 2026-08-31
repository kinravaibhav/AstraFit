import 'dart:async';

import 'package:flutter/foundation.dart';
import 'package:flutter/services.dart';
import 'package:permission_handler/permission_handler.dart';

import '../models/device.dart';
import '../models/profile.dart';
import '../models/reminders.dart';
import 'band_service.dart';
import 'ute_payload_parser.dart';

/// Talks to the UTE `uteWatchSdk` AAR through a platform channel.
///
/// The Kotlin side is intentionally a dumb transport: it calls the SDK and
/// hands back near-raw lists. All aggregation into [DailyMetrics] happens in
/// [UtePayloadParser] so the domain logic stays testable in Dart and is not
/// duplicated per platform.
class UteBandService implements BandService {
  UteBandService() {
    _stateSub = _stateChannel.receiveBroadcastStream().listen(
      (event) {
        final next = _parseState(event);
        if (next != null) {
          _state = next;
          _stateController.add(next);
        }
      },
      onError: (Object error) {
        _state = BandConnectionState.disconnected;
        _stateController.add(_state);
      },
    );
  }

  static const MethodChannel _methods = MethodChannel('astrafit/band');
  static const EventChannel _stateChannel = EventChannel('astrafit/band/state');
  static const EventChannel _scanChannel = EventChannel('astrafit/band/scan');

  final StreamController<BandConnectionState> _stateController =
      StreamController<BandConnectionState>.broadcast();

  StreamSubscription<dynamic>? _stateSub;
  BandConnectionState _state = BandConnectionState.disconnected;

  @override
  bool get isSupported => defaultTargetPlatform == TargetPlatform.android;

  @override
  BandConnectionState get state => _state;

  @override
  Stream<BandConnectionState> get stateStream => _stateController.stream;

  @override
  Stream<DiscoveredBand> get discoveries =>
      _scanChannel.receiveBroadcastStream().map((event) {
        final map = _asMap(event);
        return DiscoveredBand.fromJson(map);
      }).where((d) => d.address.isNotEmpty);

  /// Handled in Dart rather than natively so the permission set stays in one
  /// place. Android 12 split Bluetooth into scan/connect permissions; older
  /// versions gate BLE scanning behind location instead, so both are requested
  /// and either grant path is accepted.
  @override
  Future<bool> ensurePermissions() async {
    final results = await [
      Permission.bluetoothScan,
      Permission.bluetoothConnect,
      Permission.location,
    ].request();

    final scanOk = results[Permission.bluetoothScan]?.isGranted ?? false;
    final connectOk = results[Permission.bluetoothConnect]?.isGranted ?? false;
    final locationOk = results[Permission.location]?.isGranted ?? false;

    // Pre-Android-12 devices report the new Bluetooth permissions as
    // permanently denied because they do not exist; location alone suffices.
    return (scanOk && connectOk) || locationOk;
  }

  @override
  Future<bool> isBluetoothEnabled() =>
      _invoke<bool>('isBluetoothEnabled').then((v) => v ?? false);

  @override
  Future<void> startScan({Duration timeout = const Duration(seconds: 12)}) =>
      _invoke<void>('startScan', {'timeoutMs': timeout.inMilliseconds});

  @override
  Future<void> stopScan() => _invoke<void>('stopScan');

  @override
  Future<bool> connect(String address) =>
      _invoke<bool>('connect', {'address': address}).then((v) => v ?? false);

  @override
  Future<void> disconnect() => _invoke<void>('disconnect');

  @override
  Future<void> unbind() => _invoke<void>('unbind');

  @override
  Future<BandDeviceInfo?> readDeviceInfo() async {
    final raw = await _invoke<dynamic>('readDeviceInfo');
    if (raw == null) return null;
    return BandDeviceInfo.fromJson(_asMap(raw));
  }

  @override
  Future<BandBattery?> readBattery() async {
    final raw = await _invoke<dynamic>('readBattery');
    if (raw == null) return null;
    return BandBattery.fromJson(_asMap(raw));
  }

  @override
  Future<BandSyncResult> sync({
    required DateTime from,
    required DateTime to,
  }) async {
    final raw = await _invoke<dynamic>('sync', {
      'fromSeconds': from.millisecondsSinceEpoch ~/ 1000,
      'toSeconds': to.millisecondsSinceEpoch ~/ 1000,
    });
    if (raw == null) return const BandSyncResult();
    return const UtePayloadParser().parse(_asMap(raw));
  }

  @override
  Future<void> syncTime() => _invoke<void>('syncTime', {
        'epochSeconds': DateTime.now().millisecondsSinceEpoch ~/ 1000,
        'timezoneOffsetMinutes': DateTime.now().timeZoneOffset.inMinutes,
      });

  @override
  Future<void> pushProfile(UserProfile profile) => _invoke<void>('pushProfile', {
        'gender': profile.gender.index,
        'age': profile.age,
        'birthYear': profile.birthday?.year ?? 1995,
        'birthMonth': profile.birthday?.month ?? 1,
        'birthDay': profile.birthday?.day ?? 1,
        'heightCm': profile.heightCm,
        'weightKg': profile.weightKg,
        'walkStepLengthCm': profile.walkStepLengthCm,
        'runStepLengthCm': profile.runStepLengthCm,
        'lengthUnit': profile.lengthUnit.index,
        'temperatureUnit': profile.temperatureUnit.index,
      });

  @override
  Future<void> pushGoals(DailyGoals goals) => _invoke<void>('pushGoals', {
        'steps': goals.steps,
        'calories': goals.calories,
        'distanceMeters': goals.distanceMeters,
        'activeSeconds': goals.activeMinutes * 60,
      });

  @override
  Future<void> pushAlarms(List<AlarmItem> alarms) => _invoke<void>('pushAlarms', {
        'alarms': alarms
            .map((a) => {
                  'hour': a.hour,
                  'minute': a.minute,
                  'enabled': a.enabled,
                  'days': a.days.mask,
                })
            .toList(),
      });

  @override
  Future<void> pushDrinkWaterReminder(IntervalReminder reminder) =>
      _invoke<void>('pushDrinkWaterReminder', _intervalPayload(reminder));

  @override
  Future<void> pushSedentaryReminder(IntervalReminder reminder) =>
      _invoke<void>('pushSedentaryReminder', _intervalPayload(reminder));

  @override
  Future<void> pushMonitoring(HealthMonitoringSettings settings) =>
      _invoke<void>('pushMonitoring', {
        'continuousHeartRate': settings.continuousHeartRate,
        'heartRateIntervalMinutes': settings.heartRateIntervalMinutes,
        'continuousSpo2': settings.continuousSpo2,
        'spo2IntervalMinutes': settings.spo2IntervalMinutes,
        'autoStress': settings.autoStress,
        'sciSleep': settings.sciSleep,
        'highHeartRateAlert': settings.highHeartRateAlert,
        'lowHeartRateAlert': settings.lowHeartRateAlert,
      });

  @override
  Future<void> pushNotificationSettings(NotificationRelaySettings settings) =>
      _invoke<void>('pushNotificationSettings', {
        'calls': settings.calls,
        'messages': settings.messages,
        'apps': settings.apps.toList(),
        'disconnectAlert': settings.disconnectAlert,
        'findPhoneEnabled': settings.findPhoneEnabled,
      });

  @override
  Future<void> findBand() => _invoke<void>('findBand');

  @override
  Future<void> setFindPhoneEnabled(bool enabled) =>
      _invoke<void>('setFindPhoneEnabled', {'enabled': enabled});

  @override
  Future<void> measureNow() => _invoke<void>('measureNow');

  @override
  Future<void> factoryReset() => _invoke<void>('factoryReset');

  @override
  Future<void> dispose() async {
    await _stateSub?.cancel();
    await _stateController.close();
  }

  Map<String, dynamic> _intervalPayload(IntervalReminder r) => {
        'enabled': r.enabled,
        'startHour': r.startHour,
        'endHour': r.endHour,
        'intervalMinutes': r.intervalMinutes,
        'days': r.days.mask,
      };

  /// Every platform error is normalised into a [BandException] so callers never
  /// have to catch `PlatformException` directly.
  Future<T?> _invoke<T>(String method, [Map<String, dynamic>? args]) async {
    try {
      return await _methods.invokeMethod<T>(method, args);
    } on PlatformException catch (e) {
      throw BandException(e.message ?? 'Band command failed', code: e.code);
    } on MissingPluginException {
      throw const BandException(
        'Band support is not available on this platform.',
        code: 'unsupported',
      );
    }
  }

  BandConnectionState? _parseState(dynamic event) {
    final value = event is Map ? event['state'] : event;
    return switch (value) {
      'disconnected' => BandConnectionState.disconnected,
      'connecting' => BandConnectionState.connecting,
      'connected' => BandConnectionState.connected,
      'syncing' => BandConnectionState.syncing,
      _ => null,
    };
  }

  /// Platform channels hand back `Map<Object?, Object?>`; normalise once here
  /// rather than casting at every call site.
  static Map<String, dynamic> _asMap(dynamic value) {
    if (value is Map) {
      return value.map((k, v) => MapEntry(k.toString(), v));
    }
    return <String, dynamic>{};
  }
}
