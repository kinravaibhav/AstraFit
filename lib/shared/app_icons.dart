import 'package:flutter/material.dart';

/// Maps the string icon keys used by models to Material icons.
///
/// Models carry keys rather than `IconData` so the data layer stays free of
/// Flutter widget imports and remains serialisable.
IconData iconFor(String key) => switch (key) {
      'footprint' => Icons.directions_walk_rounded,
      'flame' => Icons.local_fire_department_outlined,
      'route' => Icons.route_outlined,
      'moon' => Icons.nightlight_round,
      'heart' => Icons.favorite_border_rounded,
      'pulse' => Icons.monitor_heart_outlined,
      'droplet' => Icons.water_drop_outlined,
      'brain' => Icons.psychology_outlined,
      'thermometer' => Icons.thermostat_outlined,
      'battery' => Icons.battery_charging_full_rounded,
      'mountain' => Icons.landscape_outlined,
      'calendar' => Icons.calendar_today_outlined,
      'shield' => Icons.shield_outlined,
      'watch' => Icons.watch_outlined,
      'share' => Icons.ios_share_rounded,
      'strain' => Icons.show_chart_rounded,
      _ => Icons.circle_outlined,
    };
