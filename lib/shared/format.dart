import 'package:intl/intl.dart';

/// Formatting helpers shared across every screen, so a step count looks the
/// same on the dashboard, in a badge and in the feed.
class Fmt {
  const Fmt._();

  static final NumberFormat _grouped = NumberFormat('#,###');

  static String count(num value) => _grouped.format(value.round());

  static String decimal(num value, int places) => value.toStringAsFixed(places);

  /// `7h 12m`, or `48m` when under an hour.
  static String durationHm(Duration d) {
    final h = d.inHours;
    final m = d.inMinutes.remainder(60);
    if (h == 0) return '${m}m';
    return '${h}h ${m}m';
  }

  static String minutesHm(int minutes) =>
      durationHm(Duration(minutes: minutes));

  /// `4:30/km` from seconds-per-kilometre.
  static String pace(double secondsPerKm) {
    final total = secondsPerKm.round();
    final m = total ~/ 60;
    final s = total % 60;
    return '$m:${s.toString().padLeft(2, '0')}';
  }

  /// `OCT 24` — the dashboard's date chip.
  static String monthDayUpper(DateTime date) =>
      DateFormat('MMM d').format(date).toUpperCase();

  static String dayMonth(DateTime date) => DateFormat('d MMM').format(date);

  static String weekdayShort(DateTime date) => DateFormat('E').format(date);

  static String timeOfDay(DateTime date) => DateFormat('HH:mm').format(date);

  /// Relative age used by the feed: `2 hours ago`.
  static String relative(DateTime when) {
    final diff = DateTime.now().difference(when);
    if (diff.inMinutes < 1) return 'just now';
    if (diff.inMinutes < 60) {
      final m = diff.inMinutes;
      return '$m minute${m == 1 ? '' : 's'} ago';
    }
    if (diff.inHours < 24) {
      final h = diff.inHours;
      return '$h hour${h == 1 ? '' : 's'} ago';
    }
    if (diff.inDays < 7) {
      final d = diff.inDays;
      return '$d day${d == 1 ? '' : 's'} ago';
    }
    return DateFormat('d MMM').format(when);
  }

  /// Distances respect the user's unit preference.
  static String distance(int meters, {required bool imperial}) {
    if (imperial) {
      final miles = meters / 1609.344;
      return '${miles.toStringAsFixed(1)} mi';
    }
    return '${(meters / 1000).toStringAsFixed(1)} km';
  }

  /// `Elena Rostova` → `ER`. Used by every avatar in the app.
  static String initials(String name) {
    final parts =
        name.trim().split(RegExp(r'\s+')).where((p) => p.isNotEmpty).toList();
    if (parts.isEmpty) return '?';
    if (parts.length == 1) return parts.first.substring(0, 1).toUpperCase();
    return (parts.first.substring(0, 1) + parts.last.substring(0, 1))
        .toUpperCase();
  }

  static String temperature(double celsius, {required bool fahrenheit}) {
    if (fahrenheit) {
      return '${(celsius * 9 / 5 + 32).toStringAsFixed(1)} °F';
    }
    return '${celsius.toStringAsFixed(1)} °C';
  }
}
