/// Bit set for days of the week, matching UTE's `WeekCycle` ordering
/// (bit 0 = Monday … bit 6 = Sunday).
class WeekDays {
  const WeekDays(this.mask);

  final int mask;

  static const none = WeekDays(0);
  static const everyday = WeekDays(0x7F);
  static const weekdays = WeekDays(0x1F);

  bool contains(int weekdayIndex) => (mask >> weekdayIndex) & 1 == 1;

  WeekDays toggle(int weekdayIndex) => WeekDays(mask ^ (1 << weekdayIndex));

  bool get isEmpty => mask == 0;

  static const labels = ['M', 'T', 'W', 'T', 'F', 'S', 'S'];

  String get summary {
    if (mask == everyday.mask) return 'Every day';
    if (mask == weekdays.mask) return 'Weekdays';
    if (mask == 0) return 'Once';
    final on = <String>[];
    for (var i = 0; i < 7; i++) {
      if (contains(i)) on.add(labels[i]);
    }
    return on.join(' ');
  }
}

class AlarmItem {
  const AlarmItem({
    required this.id,
    required this.hour,
    required this.minute,
    this.enabled = true,
    this.days = WeekDays.everyday,
    this.label = '',
  });

  final String id;
  final int hour;
  final int minute;
  final bool enabled;
  final WeekDays days;
  final String label;

  String get timeLabel =>
      '${hour.toString().padLeft(2, '0')}:${minute.toString().padLeft(2, '0')}';

  AlarmItem copyWith({
    int? hour,
    int? minute,
    bool? enabled,
    WeekDays? days,
    String? label,
  }) {
    return AlarmItem(
      id: id,
      hour: hour ?? this.hour,
      minute: minute ?? this.minute,
      enabled: enabled ?? this.enabled,
      days: days ?? this.days,
      label: label ?? this.label,
    );
  }

  Map<String, dynamic> toJson() => {
        'id': id,
        'hour': hour,
        'minute': minute,
        'enabled': enabled,
        'days': days.mask,
        'label': label,
      };

  factory AlarmItem.fromJson(Map<String, dynamic> json) => AlarmItem(
        id: json['id'] as String,
        hour: (json['hour'] as num?)?.toInt() ?? 7,
        minute: (json['minute'] as num?)?.toInt() ?? 0,
        enabled: json['enabled'] as bool? ?? true,
        days: WeekDays((json['days'] as num?)?.toInt() ?? WeekDays.everyday.mask),
        label: json['label'] as String? ?? '',
      );
}

/// Shared shape for the band's interval reminders (drink water, move).
class IntervalReminder {
  const IntervalReminder({
    this.enabled = false,
    this.startHour = 9,
    this.endHour = 21,
    this.intervalMinutes = 60,
    this.days = WeekDays.everyday,
  });

  final bool enabled;
  final int startHour;
  final int endHour;
  final int intervalMinutes;
  final WeekDays days;

  IntervalReminder copyWith({
    bool? enabled,
    int? startHour,
    int? endHour,
    int? intervalMinutes,
    WeekDays? days,
  }) {
    return IntervalReminder(
      enabled: enabled ?? this.enabled,
      startHour: startHour ?? this.startHour,
      endHour: endHour ?? this.endHour,
      intervalMinutes: intervalMinutes ?? this.intervalMinutes,
      days: days ?? this.days,
    );
  }

  Map<String, dynamic> toJson() => {
        'enabled': enabled,
        'startHour': startHour,
        'endHour': endHour,
        'intervalMinutes': intervalMinutes,
        'days': days.mask,
      };

  factory IntervalReminder.fromJson(Map<String, dynamic> json) =>
      IntervalReminder(
        enabled: json['enabled'] as bool? ?? false,
        startHour: (json['startHour'] as num?)?.toInt() ?? 9,
        endHour: (json['endHour'] as num?)?.toInt() ?? 21,
        intervalMinutes: (json['intervalMinutes'] as num?)?.toInt() ?? 60,
        days: WeekDays((json['days'] as num?)?.toInt() ?? WeekDays.everyday.mask),
      );
}

/// Continuous-measurement and alerting toggles the band supports.
class HealthMonitoringSettings {
  const HealthMonitoringSettings({
    this.continuousHeartRate = true,
    this.heartRateIntervalMinutes = 10,
    this.continuousSpo2 = false,
    this.spo2IntervalMinutes = 60,
    this.autoStress = true,
    this.sciSleep = true,
    this.highHeartRateAlert = 0,
    this.lowHeartRateAlert = 0,
  });

  final bool continuousHeartRate;
  final int heartRateIntervalMinutes;
  final bool continuousSpo2;
  final int spo2IntervalMinutes;
  final bool autoStress;
  final bool sciSleep;

  /// 0 disables the alert.
  final int highHeartRateAlert;
  final int lowHeartRateAlert;

  HealthMonitoringSettings copyWith({
    bool? continuousHeartRate,
    int? heartRateIntervalMinutes,
    bool? continuousSpo2,
    int? spo2IntervalMinutes,
    bool? autoStress,
    bool? sciSleep,
    int? highHeartRateAlert,
    int? lowHeartRateAlert,
  }) {
    return HealthMonitoringSettings(
      continuousHeartRate: continuousHeartRate ?? this.continuousHeartRate,
      heartRateIntervalMinutes:
          heartRateIntervalMinutes ?? this.heartRateIntervalMinutes,
      continuousSpo2: continuousSpo2 ?? this.continuousSpo2,
      spo2IntervalMinutes: spo2IntervalMinutes ?? this.spo2IntervalMinutes,
      autoStress: autoStress ?? this.autoStress,
      sciSleep: sciSleep ?? this.sciSleep,
      highHeartRateAlert: highHeartRateAlert ?? this.highHeartRateAlert,
      lowHeartRateAlert: lowHeartRateAlert ?? this.lowHeartRateAlert,
    );
  }

  Map<String, dynamic> toJson() => {
        'continuousHeartRate': continuousHeartRate,
        'heartRateIntervalMinutes': heartRateIntervalMinutes,
        'continuousSpo2': continuousSpo2,
        'spo2IntervalMinutes': spo2IntervalMinutes,
        'autoStress': autoStress,
        'sciSleep': sciSleep,
        'highHeartRateAlert': highHeartRateAlert,
        'lowHeartRateAlert': lowHeartRateAlert,
      };

  factory HealthMonitoringSettings.fromJson(Map<String, dynamic> json) =>
      HealthMonitoringSettings(
        continuousHeartRate: json['continuousHeartRate'] as bool? ?? true,
        heartRateIntervalMinutes:
            (json['heartRateIntervalMinutes'] as num?)?.toInt() ?? 10,
        continuousSpo2: json['continuousSpo2'] as bool? ?? false,
        spo2IntervalMinutes: (json['spo2IntervalMinutes'] as num?)?.toInt() ?? 60,
        autoStress: json['autoStress'] as bool? ?? true,
        sciSleep: json['sciSleep'] as bool? ?? true,
        highHeartRateAlert: (json['highHeartRateAlert'] as num?)?.toInt() ?? 0,
        lowHeartRateAlert: (json['lowHeartRateAlert'] as num?)?.toInt() ?? 0,
      );
}

/// Which phone notifications get relayed to the band's buzzer.
class NotificationRelaySettings {
  const NotificationRelaySettings({
    this.calls = true,
    this.messages = true,
    this.apps = const <String>{},
    this.disconnectAlert = false,
    this.findPhoneEnabled = true,
  });

  final bool calls;
  final bool messages;
  final Set<String> apps;
  final bool disconnectAlert;
  final bool findPhoneEnabled;

  NotificationRelaySettings copyWith({
    bool? calls,
    bool? messages,
    Set<String>? apps,
    bool? disconnectAlert,
    bool? findPhoneEnabled,
  }) {
    return NotificationRelaySettings(
      calls: calls ?? this.calls,
      messages: messages ?? this.messages,
      apps: apps ?? this.apps,
      disconnectAlert: disconnectAlert ?? this.disconnectAlert,
      findPhoneEnabled: findPhoneEnabled ?? this.findPhoneEnabled,
    );
  }

  Map<String, dynamic> toJson() => {
        'calls': calls,
        'messages': messages,
        'apps': apps.toList(),
        'disconnectAlert': disconnectAlert,
        'findPhoneEnabled': findPhoneEnabled,
      };

  factory NotificationRelaySettings.fromJson(Map<String, dynamic> json) =>
      NotificationRelaySettings(
        calls: json['calls'] as bool? ?? true,
        messages: json['messages'] as bool? ?? true,
        apps: ((json['apps'] as List<dynamic>?) ?? const [])
            .map((e) => e.toString())
            .toSet(),
        disconnectAlert: json['disconnectAlert'] as bool? ?? false,
        findPhoneEnabled: json['findPhoneEnabled'] as bool? ?? true,
      );
}

/// Known relayable apps, shown as toggles in settings.
const kRelayableApps = <String, String>{
  'whatsapp': 'WhatsApp',
  'telegram': 'Telegram',
  'gmail': 'Gmail',
  'instagram': 'Instagram',
  'slack': 'Slack',
  'calendar': 'Calendar',
};
