import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../../app/state/settings_controller.dart';
import '../../app/theme/tokens.dart';
import '../../data/models/profile.dart';
import '../../shared/format.dart';
import '../../shared/widgets/surfaces.dart';

/// Edits `DailyGoals` with sliders, saving live via `updateGoals`.
class GoalsScreen extends StatefulWidget {
  const GoalsScreen({super.key});

  @override
  State<GoalsScreen> createState() => _GoalsScreenState();
}

class _GoalsScreenState extends State<GoalsScreen> {
  late DailyGoals _goals;

  @override
  void initState() {
    super.initState();
    _goals = context.read<SettingsController>().goals;
  }

  void _save(DailyGoals next) {
    setState(() => _goals = next);
    context.read<SettingsController>().updateGoals(next);
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: AppColors.background,
      appBar: AppBar(title: const Text('Daily goals')),
      body: SafeArea(
        child: ListView(
          padding: const EdgeInsets.fromLTRB(
            AppSpacing.screenMargin,
            AppSpacing.md,
            AppSpacing.screenMargin,
            AppSpacing.xxl,
          ),
          children: [
            _GoalSlider(
              label: 'Steps',
              valueText: Fmt.count(_goals.steps),
              value: _goals.steps.toDouble(),
              min: 1000,
              max: 30000,
              divisions: (30000 - 1000) ~/ 500,
              onChanged: (v) => _save(_goals.copyWith(steps: v.round())),
            ),
            const SizedBox(height: AppSpacing.xl),
            _GoalSlider(
              label: 'Calories',
              valueText: '${_goals.calories} kcal',
              value: _goals.calories.toDouble(),
              min: 100,
              max: 2000,
              divisions: (2000 - 100) ~/ 25,
              onChanged: (v) => _save(_goals.copyWith(calories: v.round())),
            ),
            const SizedBox(height: AppSpacing.xl),
            _GoalSlider(
              label: 'Distance',
              valueText: Fmt.distance(_goals.distanceMeters, imperial: false),
              value: _goals.distanceMeters.toDouble(),
              min: 1000,
              max: 30000,
              divisions: (30000 - 1000) ~/ 500,
              onChanged: (v) => _save(_goals.copyWith(distanceMeters: v.round())),
            ),
            const SizedBox(height: AppSpacing.xl),
            _GoalSlider(
              label: 'Sleep',
              valueText: '${_goals.sleepMinutes ~/ 60}h',
              value: _goals.sleepMinutes.toDouble(),
              min: 4 * 60,
              max: 12 * 60,
              divisions: 8,
              onChanged: (v) {
                // Snap to whole-hour steps so the slider label always reads
                // as a clean number of hours.
                final hours = (v / 60).round();
                _save(_goals.copyWith(sleepMinutes: hours * 60));
              },
            ),
            const SizedBox(height: AppSpacing.xl),
            _GoalSlider(
              label: 'Active minutes',
              valueText: '${_goals.activeMinutes} min',
              value: _goals.activeMinutes.toDouble(),
              min: 10,
              max: 180,
              divisions: (180 - 10) ~/ 5,
              onChanged: (v) => _save(_goals.copyWith(activeMinutes: v.round())),
            ),
          ],
        ),
      ),
    );
  }
}

class _GoalSlider extends StatelessWidget {
  const _GoalSlider({
    required this.label,
    required this.valueText,
    required this.value,
    required this.min,
    required this.max,
    required this.divisions,
    required this.onChanged,
  });

  final String label;
  final String valueText;
  final double value;
  final double min;
  final double max;
  final int divisions;
  final ValueChanged<double> onChanged;

  @override
  Widget build(BuildContext context) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        SectionLabel(label),
        const SizedBox(height: AppSpacing.xs),
        Text(
          valueText,
          style: AppTypography.metricXl.copyWith(color: AppColors.primary),
        ),
        Slider(
          value: value.clamp(min, max).toDouble(),
          min: min,
          max: max,
          divisions: divisions,
          activeColor: AppColors.primary,
          inactiveColor: AppColors.track,
          label: valueText,
          onChanged: onChanged,
        ),
      ],
    );
  }
}
