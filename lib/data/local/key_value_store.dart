import 'dart:convert';

import 'package:shared_preferences/shared_preferences.dart';

/// Thin typed wrapper over `SharedPreferences`.
///
/// Everything the app persists goes through here, which keeps the storage
/// backend swappable — moving to sqflite or Hive later means reimplementing
/// this one class, not touching every repository.
class KeyValueStore {
  KeyValueStore(this._prefs);

  final SharedPreferences _prefs;

  static Future<KeyValueStore> open() async =>
      KeyValueStore(await SharedPreferences.getInstance());

  String? getString(String key) => _prefs.getString(key);

  Future<void> setString(String key, String value) =>
      _prefs.setString(key, value);

  bool? getBool(String key) => _prefs.getBool(key);

  Future<void> setBool(String key, bool value) => _prefs.setBool(key, value);

  int? getInt(String key) => _prefs.getInt(key);

  Future<void> setInt(String key, int value) => _prefs.setInt(key, value);

  Future<void> remove(String key) => _prefs.remove(key);

  Set<String> keys() => _prefs.getKeys();

  Iterable<String> keysWithPrefix(String prefix) =>
      _prefs.getKeys().where((k) => k.startsWith(prefix));

  /// Reads a JSON object, returning null on both "absent" and "corrupt".
  /// A decode failure must never brick the app on launch.
  Map<String, dynamic>? getJson(String key) {
    final raw = _prefs.getString(key);
    if (raw == null || raw.isEmpty) return null;
    try {
      final decoded = jsonDecode(raw);
      return decoded is Map<String, dynamic> ? decoded : null;
    } catch (_) {
      return null;
    }
  }

  Future<void> setJson(String key, Map<String, dynamic> value) =>
      _prefs.setString(key, jsonEncode(value));

  List<dynamic> getJsonList(String key) {
    final raw = _prefs.getString(key);
    if (raw == null || raw.isEmpty) return const [];
    try {
      final decoded = jsonDecode(raw);
      return decoded is List ? decoded : const [];
    } catch (_) {
      return const [];
    }
  }

  Future<void> setJsonList(String key, List<dynamic> value) =>
      _prefs.setString(key, jsonEncode(value));

  Future<void> clearAll() => _prefs.clear();
}

/// Every persisted key in one place, so nothing collides and a wipe is easy.
class StorageKeys {
  const StorageKeys._();

  static const profile = 'astrafit.profile';
  static const goals = 'astrafit.goals';
  static const boundBand = 'astrafit.band.bound';
  static const alarms = 'astrafit.reminders.alarms';
  static const drinkWater = 'astrafit.reminders.drinkWater';
  static const sedentary = 'astrafit.reminders.sedentary';
  static const monitoring = 'astrafit.settings.monitoring';
  static const notifications = 'astrafit.settings.notifications';
  static const workouts = 'astrafit.workouts';
  static const feedPosts = 'astrafit.social.posts';
  static const earnedAchievements = 'astrafit.social.earned';
  static const lastSyncMillis = 'astrafit.sync.last';
  static const onboardingComplete = 'astrafit.onboarding.done';
  static const seedInstalled = 'astrafit.seed.installed';

  /// Daily metric records are stored one key per day: `astrafit.day.2026-08-31`.
  static const dayPrefix = 'astrafit.day.';

  static String day(String dateKey) => '$dayPrefix$dateKey';
}
