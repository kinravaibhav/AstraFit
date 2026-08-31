import '../models/device.dart';
import '../models/health.dart';
import '../models/profile.dart';
import '../models/reminders.dart';

/// What a sync pulled off the band in one pass.
class BandSyncResult {
  const BandSyncResult({
    this.days = const [],
    this.workouts = const [],
    this.battery,
    this.deviceInfo,
  });

  final List<DailyMetrics> days;
  final List<WorkoutRecord> workouts;
  final BandBattery? battery;
  final BandDeviceInfo? deviceInfo;

  bool get isEmpty => days.isEmpty && workouts.isEmpty;
}

/// Raised for band failures the UI is expected to show verbatim.
class BandException implements Exception {
  const BandException(this.message, {this.code});

  final String message;
  final String? code;

  @override
  String toString() => 'BandException($code): $message';
}

/// The contract between the app and a physical band.
///
/// Two implementations exist: [UteBandService] talks to the real UTE SDK over
/// a platform channel on Android, and [MockBandService] generates plausible
/// data for the web preview and for development without hardware. Every screen
/// depends on this interface only, so nothing above this layer knows or cares
/// which one is live.
abstract class BandService {
  /// False on platforms with no BLE bridge (web, desktop). The UI uses this to
  /// explain why binding is unavailable instead of failing silently.
  bool get isSupported;

  BandConnectionState get state;

  Stream<BandConnectionState> get stateStream;

  /// Emits each band as it is discovered during a scan.
  Stream<DiscoveredBand> get discoveries;

  /// Requests Bluetooth/location permissions. Returns false if the user
  /// declined; callers should not proceed to scan.
  Future<bool> ensurePermissions();

  Future<bool> isBluetoothEnabled();

  /// Discovery runs for [timeout] then stops on its own. Android throttles
  /// scans to 5 per 30s, so callers should not restart this in a tight loop.
  Future<void> startScan({Duration timeout = const Duration(seconds: 12)});

  Future<void> stopScan();

  /// Binds and connects. Screenless bands have no confirm button, so this also
  /// performs the SDK's pairing handshake.
  Future<bool> connect(String address);

  Future<void> disconnect();

  /// Clears the pairing on the band side as well as locally.
  Future<void> unbind();

  Future<BandDeviceInfo?> readDeviceInfo();

  Future<BandBattery?> readBattery();

  /// Pulls fitness, sleep, stress and workout history for the window.
  Future<BandSyncResult> sync({required DateTime from, required DateTime to});

  /// Pushes phone time and timezone to the band.
  Future<void> syncTime();

  Future<void> pushProfile(UserProfile profile);

  Future<void> pushGoals(DailyGoals goals);

  Future<void> pushAlarms(List<AlarmItem> alarms);

  Future<void> pushDrinkWaterReminder(IntervalReminder reminder);

  Future<void> pushSedentaryReminder(IntervalReminder reminder);

  Future<void> pushMonitoring(HealthMonitoringSettings settings);

  Future<void> pushNotificationSettings(NotificationRelaySettings settings);

  /// Buzzes the band so the user can find it.
  Future<void> findBand();

  /// Enables the band's button-press-rings-the-phone feature.
  Future<void> setFindPhoneEnabled(bool enabled);

  /// Triggers an immediate on-demand HR/SpO2/stress reading.
  Future<void> measureNow();

  Future<void> factoryReset();

  Future<void> dispose();
}
