import 'package:flutter/foundation.dart';

import '../../data/models/profile.dart';
import '../../data/models/reminders.dart';
import '../../data/repositories/settings_repository.dart';

/// Read/write model for user configuration.
///
/// Every mutation persists locally and then asks [onPushToBand] to mirror the
/// change onto the hardware, so the band never falls out of step with the UI.
class SettingsController extends ChangeNotifier {
  SettingsController({
    required SettingsRepository repository,
    required this.onPushToBand,
  }) : _repository = repository;

  final SettingsRepository _repository;
  final Future<void> Function() onPushToBand;

  late UserProfile _profile = _repository.profile();
  late DailyGoals _goals = _repository.goals();
  late List<AlarmItem> _alarms = _repository.alarms();
  late IntervalReminder _drinkWater = _repository.drinkWaterReminder();
  late IntervalReminder _sedentary = _repository.sedentaryReminder();
  late HealthMonitoringSettings _monitoring = _repository.monitoring();
  late NotificationRelaySettings _notifications = _repository.notifications();

  UserProfile get profile => _profile;
  DailyGoals get goals => _goals;
  List<AlarmItem> get alarms => List.unmodifiable(_alarms);
  IntervalReminder get drinkWater => _drinkWater;
  IntervalReminder get sedentary => _sedentary;
  HealthMonitoringSettings get monitoring => _monitoring;
  NotificationRelaySettings get notifications => _notifications;

  void reload() {
    _profile = _repository.profile();
    _goals = _repository.goals();
    _alarms = _repository.alarms();
    _drinkWater = _repository.drinkWaterReminder();
    _sedentary = _repository.sedentaryReminder();
    _monitoring = _repository.monitoring();
    _notifications = _repository.notifications();
    notifyListeners();
  }

  Future<void> updateProfile(UserProfile profile) async {
    _profile = profile;
    await _repository.saveProfile(profile);
    notifyListeners();
    await onPushToBand();
  }

  Future<void> updateGoals(DailyGoals goals) async {
    _goals = goals;
    await _repository.saveGoals(goals);
    notifyListeners();
    await onPushToBand();
  }

  Future<void> upsertAlarm(AlarmItem alarm) async {
    final next = [..._alarms];
    final index = next.indexWhere((a) => a.id == alarm.id);
    if (index == -1) {
      next.add(alarm);
    } else {
      next[index] = alarm;
    }
    await _saveAlarms(next);
  }

  Future<void> removeAlarm(String id) async {
    await _saveAlarms(_alarms.where((a) => a.id != id).toList());
  }

  Future<void> toggleAlarm(String id, bool enabled) async {
    final next = [
      for (final a in _alarms) a.id == id ? a.copyWith(enabled: enabled) : a,
    ];
    await _saveAlarms(next);
  }

  Future<void> _saveAlarms(List<AlarmItem> alarms) async {
    alarms.sort(
      (a, b) => (a.hour * 60 + a.minute).compareTo(b.hour * 60 + b.minute),
    );
    _alarms = alarms;
    await _repository.saveAlarms(alarms);
    notifyListeners();
    await onPushToBand();
  }

  Future<void> updateDrinkWater(IntervalReminder reminder) async {
    _drinkWater = reminder;
    await _repository.saveDrinkWaterReminder(reminder);
    notifyListeners();
    await onPushToBand();
  }

  Future<void> updateSedentary(IntervalReminder reminder) async {
    _sedentary = reminder;
    await _repository.saveSedentaryReminder(reminder);
    notifyListeners();
    await onPushToBand();
  }

  Future<void> updateMonitoring(HealthMonitoringSettings settings) async {
    _monitoring = settings;
    await _repository.saveMonitoring(settings);
    notifyListeners();
    await onPushToBand();
  }

  Future<void> updateNotifications(NotificationRelaySettings settings) async {
    _notifications = settings;
    await _repository.saveNotifications(settings);
    notifyListeners();
    await onPushToBand();
  }
}
