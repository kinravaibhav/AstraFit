import 'dart:async';

import 'package:flutter/foundation.dart';

import '../../data/band/band_service.dart';
import '../../data/band/band_service_factory.dart';
import '../../data/models/device.dart';
import '../../data/repositories/metrics_repository.dart';
import '../../data/repositories/settings_repository.dart';

/// Owns the band relationship: discovery, binding, connection and sync.
///
/// It writes synced data straight into [MetricsRepository] and then calls
/// [onDataChanged] so the metric-facing controllers can reload. That keeps the
/// dependency one-directional — nothing here knows about the UI.
class BandController extends ChangeNotifier {
  BandController({
    required BandService service,
    required SettingsRepository settings,
    required MetricsRepository metrics,
    required this.onDataChanged,
  })  : _service = service,
        _settings = settings,
        _metrics = metrics;

  final BandService _service;
  final SettingsRepository _settings;
  final MetricsRepository _metrics;
  final Future<void> Function() onDataChanged;

  StreamSubscription<BandConnectionState>? _stateSub;
  StreamSubscription<DiscoveredBand>? _scanSub;
  Timer? _scanTimeout;

  BandConnectionState _state = BandConnectionState.disconnected;
  BoundBand? _boundBand;
  final List<DiscoveredBand> _discovered = [];
  bool _isScanning = false;
  bool _isSyncing = false;
  String? _error;

  BandConnectionState get state => _state;
  BoundBand? get boundBand => _boundBand;
  bool get hasBoundBand => _boundBand != null;
  List<DiscoveredBand> get discovered => List.unmodifiable(_discovered);
  bool get isScanning => _isScanning;
  bool get isSyncing => _isSyncing;
  String? get error => _error;
  DateTime? get lastSyncedAt => _metrics.lastSyncedAt();

  /// False on the web preview, where no band can be reached.
  bool get canUseRealBand => supportsRealBand;

  Future<void> init() async {
    _boundBand = _settings.boundBand();
    _state = _service.state;
    _stateSub = _service.stateStream.listen((next) {
      _state = next;
      notifyListeners();
    });
    notifyListeners();

    // Auto-reconnect to a previously bound band, then top up its data.
    final bound = _boundBand;
    if (bound != null) {
      unawaited(_reconnectAndSync(bound.address));
    }
  }

  Future<void> _reconnectAndSync(String address) async {
    try {
      final connected = await _service.connect(address);
      if (connected) await syncNow();
    } on BandException catch (e) {
      _setError(e.message);
    }
  }

  Future<bool> startScan() async {
    _clearError();
    if (_isScanning) return true;

    try {
      if (!await _service.ensurePermissions()) {
        _setError('Bluetooth and location permissions are required to find '
            'your band.');
        return false;
      }
      if (!await _service.isBluetoothEnabled()) {
        _setError('Turn on Bluetooth to scan for your band.');
        return false;
      }
    } on BandException catch (e) {
      _setError(e.message);
      return false;
    }

    _discovered.clear();
    _isScanning = true;
    notifyListeners();

    _scanSub?.cancel();
    _scanSub = _service.discoveries.listen((band) {
      final index = _discovered.indexWhere((d) => d.address == band.address);
      if (index == -1) {
        _discovered.add(band);
      } else {
        _discovered[index] = band;
      }
      _discovered.sort((a, b) => b.rssi.compareTo(a.rssi));
      notifyListeners();
    });

    const window = Duration(seconds: 12);
    try {
      await _service.startScan(timeout: window);
    } on BandException catch (e) {
      _isScanning = false;
      _setError(e.message);
      return false;
    }

    // Android throttles scans; stop cleanly on our own timer rather than
    // leaving the radio running.
    _scanTimeout?.cancel();
    _scanTimeout = Timer(window, stopScan);
    return true;
  }

  Future<void> stopScan() async {
    _scanTimeout?.cancel();
    await _scanSub?.cancel();
    _scanSub = null;
    if (_isScanning) {
      await _service.stopScan();
      _isScanning = false;
      notifyListeners();
    }
  }

  /// Binds, persists the pairing, pushes current settings and pulls history.
  Future<bool> bind(DiscoveredBand band) async {
    _clearError();
    await stopScan();
    try {
      final connected = await _service.connect(band.address);
      if (!connected) {
        _setError('Could not connect to ${band.name}. Bring it closer and '
            'try again.');
        return false;
      }

      final info = await _service.readDeviceInfo();
      final battery = await _service.readBattery();

      final bound = BoundBand(
        name: band.name,
        address: band.address,
        boundAt: DateTime.now(),
        firmwareVersion: info?.firmwareVersion,
        model: info?.model,
        serialNumber: info?.serialNumber,
        batteryPercent: battery?.percent,
        batteryCharging: battery?.charging ?? false,
      );
      await _settings.saveBoundBand(bound);
      _boundBand = bound;
      notifyListeners();

      await pushAllSettings();
      await syncNow(days: 14);
      return true;
    } on BandException catch (e) {
      _setError(e.message);
      return false;
    }
  }

  /// Mirrors every locally stored preference onto the band. Called after
  /// binding and whenever settings change, so the two never drift.
  Future<void> pushAllSettings() async {
    try {
      await _service.syncTime();
      await _service.pushProfile(_settings.profile());
      await _service.pushGoals(_settings.goals());
      await _service.pushAlarms(_settings.alarms());
      await _service.pushDrinkWaterReminder(_settings.drinkWaterReminder());
      await _service.pushSedentaryReminder(_settings.sedentaryReminder());
      await _service.pushMonitoring(_settings.monitoring());
      await _service.pushNotificationSettings(_settings.notifications());
    } on BandException catch (e) {
      _setError(e.message);
    }
  }

  Future<void> syncNow({int days = 7}) async {
    if (_isSyncing) return;
    _isSyncing = true;
    _clearError();
    notifyListeners();

    try {
      final to = DateTime.now();
      final from = DateTime(to.year, to.month, to.day)
          .subtract(Duration(days: days - 1));
      final result = await _service.sync(from: from, to: to);

      await _metrics.upsertDays(result.days);
      await _metrics.upsertWorkouts(result.workouts);
      await _metrics.markSynced(DateTime.now());

      final bound = _boundBand;
      if (bound != null) {
        final updated = bound.copyWith(
          batteryPercent: result.battery?.percent,
          batteryCharging: result.battery?.charging,
          firmwareVersion: result.deviceInfo?.firmwareVersion,
          model: result.deviceInfo?.model,
          serialNumber: result.deviceInfo?.serialNumber,
          lastSyncedAt: DateTime.now(),
        );
        await _settings.saveBoundBand(updated);
        _boundBand = updated;
      }

      await onDataChanged();
    } on BandException catch (e) {
      _setError(e.message);
    } finally {
      _isSyncing = false;
      notifyListeners();
    }
  }

  Future<void> reconnect() async {
    final bound = _boundBand;
    if (bound == null) return;
    _clearError();
    await _reconnectAndSync(bound.address);
  }

  Future<void> disconnect() async {
    try {
      await _service.disconnect();
    } on BandException catch (e) {
      _setError(e.message);
    }
  }

  Future<void> unbind() async {
    try {
      await _service.unbind();
    } on BandException catch (_) {
      // Even if the band cannot be told, drop it locally — otherwise the user
      // is stuck bound to a device they no longer have.
    }
    await _settings.clearBoundBand();
    _boundBand = null;
    _state = BandConnectionState.disconnected;
    notifyListeners();
  }

  Future<void> findBand() async => _guard(() => _service.findBand());

  Future<void> measureNow() async => _guard(() => _service.measureNow());

  Future<void> factoryReset() async {
    await _guard(() => _service.factoryReset());
    await unbind();
  }

  Future<void> _guard(Future<void> Function() action) async {
    _clearError();
    try {
      await action();
    } on BandException catch (e) {
      _setError(e.message);
    }
  }

  void _setError(String message) {
    _error = message;
    notifyListeners();
  }

  void _clearError() {
    if (_error != null) {
      _error = null;
      notifyListeners();
    }
  }

  void dismissError() => _clearError();

  @override
  void dispose() {
    _scanTimeout?.cancel();
    _stateSub?.cancel();
    _scanSub?.cancel();
    _service.dispose();
    super.dispose();
  }
}
