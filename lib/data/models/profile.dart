enum Gender { male, female, other }

enum LengthUnit { metric, imperial }

enum TemperatureUnit { celsius, fahrenheit }

/// Physical profile. Pushed to the band via `setUserPhysicalInfo` so its
/// on-device calorie and distance maths matches the app's.
class UserProfile {
  const UserProfile({
    this.displayName = 'Athlete',
    this.gender = Gender.other,
    this.birthday,
    this.heightCm = 175,
    this.weightKg = 70,
    this.lengthUnit = LengthUnit.metric,
    this.temperatureUnit = TemperatureUnit.celsius,
  });

  final String displayName;
  final Gender gender;
  final DateTime? birthday;
  final int heightCm;
  final int weightKg;
  final LengthUnit lengthUnit;
  final TemperatureUnit temperatureUnit;

  int get age {
    final b = birthday;
    if (b == null) return 30;
    final now = DateTime.now();
    var years = now.year - b.year;
    if (now.month < b.month || (now.month == b.month && now.day < b.day)) {
      years--;
    }
    return years.clamp(1, 120).toInt();
  }

  /// Rough stride estimates, the same heuristic the demo app pushes.
  int get walkStepLengthCm => (heightCm * 0.415).round();
  int get runStepLengthCm => (heightCm * 0.55).round();

  UserProfile copyWith({
    String? displayName,
    Gender? gender,
    DateTime? birthday,
    int? heightCm,
    int? weightKg,
    LengthUnit? lengthUnit,
    TemperatureUnit? temperatureUnit,
  }) {
    return UserProfile(
      displayName: displayName ?? this.displayName,
      gender: gender ?? this.gender,
      birthday: birthday ?? this.birthday,
      heightCm: heightCm ?? this.heightCm,
      weightKg: weightKg ?? this.weightKg,
      lengthUnit: lengthUnit ?? this.lengthUnit,
      temperatureUnit: temperatureUnit ?? this.temperatureUnit,
    );
  }

  Map<String, dynamic> toJson() => {
        'displayName': displayName,
        'gender': gender.index,
        'birthday': birthday?.millisecondsSinceEpoch,
        'heightCm': heightCm,
        'weightKg': weightKg,
        'lengthUnit': lengthUnit.index,
        'temperatureUnit': temperatureUnit.index,
      };

  factory UserProfile.fromJson(Map<String, dynamic> json) => UserProfile(
        displayName: json['displayName'] as String? ?? 'Athlete',
        gender: Gender.values[
            (json['gender'] as num?)?.toInt().clamp(0, Gender.values.length - 1).toInt() ??
                Gender.other.index],
        birthday: json['birthday'] == null
            ? null
            : DateTime.fromMillisecondsSinceEpoch(
                (json['birthday'] as num).toInt()),
        heightCm: (json['heightCm'] as num?)?.toInt() ?? 175,
        weightKg: (json['weightKg'] as num?)?.toInt() ?? 70,
        lengthUnit: LengthUnit.values[(json['lengthUnit'] as num?)
                ?.toInt()
                .clamp(0, LengthUnit.values.length - 1)
                .toInt() ??
            0],
        temperatureUnit: TemperatureUnit.values[(json['temperatureUnit'] as num?)
                ?.toInt()
                .clamp(0, TemperatureUnit.values.length - 1)
                .toInt() ??
            0],
      );
}

/// Daily targets. Mirrored onto the band with `setMotionGoal`.
class DailyGoals {
  const DailyGoals({
    this.steps = 10000,
    this.calories = 500,
    this.distanceMeters = 5000,
    this.sleepMinutes = 480,
    this.activeMinutes = 45,
  });

  final int steps;
  final int calories;
  final int distanceMeters;
  final int sleepMinutes;
  final int activeMinutes;

  DailyGoals copyWith({
    int? steps,
    int? calories,
    int? distanceMeters,
    int? sleepMinutes,
    int? activeMinutes,
  }) {
    return DailyGoals(
      steps: steps ?? this.steps,
      calories: calories ?? this.calories,
      distanceMeters: distanceMeters ?? this.distanceMeters,
      sleepMinutes: sleepMinutes ?? this.sleepMinutes,
      activeMinutes: activeMinutes ?? this.activeMinutes,
    );
  }

  Map<String, dynamic> toJson() => {
        'steps': steps,
        'calories': calories,
        'distanceMeters': distanceMeters,
        'sleepMinutes': sleepMinutes,
        'activeMinutes': activeMinutes,
      };

  factory DailyGoals.fromJson(Map<String, dynamic> json) => DailyGoals(
        steps: (json['steps'] as num?)?.toInt() ?? 10000,
        calories: (json['calories'] as num?)?.toInt() ?? 500,
        distanceMeters: (json['distanceMeters'] as num?)?.toInt() ?? 5000,
        sleepMinutes: (json['sleepMinutes'] as num?)?.toInt() ?? 480,
        activeMinutes: (json['activeMinutes'] as num?)?.toInt() ?? 45,
      );
}
