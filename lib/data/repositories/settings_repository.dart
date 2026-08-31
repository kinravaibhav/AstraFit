import '../local/key_value_store.dart';
import '../models/device.dart';
import '../models/profile.dart';
import '../models/reminders.dart';

/// Owns everything the user configures: profile, goals, reminders, the bound
/// band record and relay preferences.
class SettingsRepository {
  SettingsRepository(this._store);

  final KeyValueStore _store;

  UserProfile profile() {
    final json = _store.getJson(StorageKeys.profile);
    if (json == null) return const UserProfile();
    try {
      return UserProfile.fromJson(json);
    } catch (_) {
      return const UserProfile();
    }
  }

  Future<void> saveProfile(UserProfile profile) =>
      _store.setJson(StorageKeys.profile, profile.toJson());

  DailyGoals goals() {
    final json = _store.getJson(StorageKeys.goals);
    if (json == null) return const DailyGoals();
    try {
      return DailyGoals.fromJson(json);
    } catch (_) {
      return const DailyGoals();
    }
  }

  Future<void> saveGoals(DailyGoals goals) =>
      _store.setJson(StorageKeys.goals, goals.toJson());

  BoundBand? boundBand() {
    final json = _store.getJson(StorageKeys.boundBand);
    if (json == null) return null;
    try {
      return BoundBand.fromJson(json);
    } catch (_) {
      return null;
    }
  }

  Future<void> saveBoundBand(BoundBand band) =>
      _store.setJson(StorageKeys.boundBand, band.toJson());

  Future<void> clearBoundBand() => _store.remove(StorageKeys.boundBand);

  List<AlarmItem> alarms() => _store
      .getJsonList(StorageKeys.alarms)
      .map((e) {
        try {
          return AlarmItem.fromJson(
            (e as Map).map((k, v) => MapEntry(k.toString(), v)),
          );
        } catch (_) {
          return null;
        }
      })
      .whereType<AlarmItem>()
      .toList()
    ..sort((a, b) => (a.hour * 60 + a.minute).compareTo(b.hour * 60 + b.minute));

  Future<void> saveAlarms(List<AlarmItem> alarms) => _store.setJsonList(
        StorageKeys.alarms,
        alarms.map((a) => a.toJson()).toList(),
      );

  IntervalReminder drinkWaterReminder() =>
      _interval(StorageKeys.drinkWater, const IntervalReminder());

  Future<void> saveDrinkWaterReminder(IntervalReminder r) =>
      _store.setJson(StorageKeys.drinkWater, r.toJson());

  IntervalReminder sedentaryReminder() => _interval(
        StorageKeys.sedentary,
        const IntervalReminder(intervalMinutes: 90),
      );

  Future<void> saveSedentaryReminder(IntervalReminder r) =>
      _store.setJson(StorageKeys.sedentary, r.toJson());

  HealthMonitoringSettings monitoring() {
    final json = _store.getJson(StorageKeys.monitoring);
    if (json == null) return const HealthMonitoringSettings();
    try {
      return HealthMonitoringSettings.fromJson(json);
    } catch (_) {
      return const HealthMonitoringSettings();
    }
  }

  Future<void> saveMonitoring(HealthMonitoringSettings s) =>
      _store.setJson(StorageKeys.monitoring, s.toJson());

  NotificationRelaySettings notifications() {
    final json = _store.getJson(StorageKeys.notifications);
    if (json == null) return const NotificationRelaySettings();
    try {
      return NotificationRelaySettings.fromJson(json);
    } catch (_) {
      return const NotificationRelaySettings();
    }
  }

  Future<void> saveNotifications(NotificationRelaySettings s) =>
      _store.setJson(StorageKeys.notifications, s.toJson());

  bool onboardingComplete() =>
      _store.getBool(StorageKeys.onboardingComplete) ?? false;

  Future<void> setOnboardingComplete(bool value) =>
      _store.setBool(StorageKeys.onboardingComplete, value);

  IntervalReminder _interval(String key, IntervalReminder fallback) {
    final json = _store.getJson(key);
    if (json == null) return fallback;
    try {
      return IntervalReminder.fromJson(json);
    } catch (_) {
      return fallback;
    }
  }
}
