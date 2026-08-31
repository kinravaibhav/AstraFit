import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../../app/state/settings_controller.dart';
import '../../app/theme/tokens.dart';
import '../../data/models/reminders.dart';
import '../../shared/widgets/surfaces.dart';

/// Alarms, interval reminders (hydration/move) and health-monitoring toggles,
/// all bound to `SettingsController`.
class RemindersScreen extends StatelessWidget {
  const RemindersScreen({super.key});

  @override
  Widget build(BuildContext context) {
    final settings = context.watch<SettingsController>();

    return Scaffold(
      backgroundColor: AppColors.background,
      appBar: AppBar(title: const Text('Reminders')),
      floatingActionButton: FloatingActionButton.extended(
        onPressed: () => showModalBottomSheet<void>(
          context: context,
          isScrollControlled: true,
          builder: (_) => _AlarmEditorSheet(
            onSave: context.read<SettingsController>().upsertAlarm,
          ),
        ),
        // Flat depth per the design system — no shadows.
        elevation: 0,
        focusElevation: 0,
        hoverElevation: 0,
        highlightElevation: 0,
        backgroundColor: AppColors.primaryContainer,
        foregroundColor: AppColors.onPrimary,
        shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(AppRadius.lg)),
        icon: const Icon(Icons.add_rounded),
        label: const Text('Add alarm'),
      ),
      body: SafeArea(
        child: ListView(
          padding: const EdgeInsets.fromLTRB(
            AppSpacing.screenMargin,
            AppSpacing.md,
            AppSpacing.screenMargin,
            AppSpacing.xxl,
          ),
          children: [
            SectionLabel('Alarms · ${settings.alarms.length}'),
            const SizedBox(height: AppSpacing.md),
            if (settings.alarms.isEmpty)
              const EmptyState(
                icon: Icons.alarm_outlined,
                title: 'No alarms yet',
                message: 'Add an alarm to wake up with a gentle vibration.',
              )
            else
              for (final alarm in settings.alarms) ...[
                _AlarmRow(alarm: alarm),
                const SizedBox(height: AppSpacing.sm),
              ],
            const SizedBox(height: AppSpacing.lg),
            const SectionLabel('Hydration'),
            const SizedBox(height: AppSpacing.md),
            _IntervalReminderEditor(
              reminder: settings.drinkWater,
              icon: Icons.water_drop_outlined,
              enabledLabel: 'Remind me to drink water',
              onChanged: (r) => context.read<SettingsController>().updateDrinkWater(r),
            ),
            const SizedBox(height: AppSpacing.lg),
            const SectionLabel('Move'),
            const SizedBox(height: AppSpacing.md),
            _IntervalReminderEditor(
              reminder: settings.sedentary,
              icon: Icons.directions_walk_rounded,
              enabledLabel: 'Remind me to move',
              onChanged: (r) => context.read<SettingsController>().updateSedentary(r),
            ),
            const SizedBox(height: AppSpacing.lg),
            const SectionLabel('Health monitoring'),
            const SizedBox(height: AppSpacing.md),
            _HealthMonitoringEditor(
              settings: settings.monitoring,
              onChanged: (m) => context.read<SettingsController>().updateMonitoring(m),
            ),
          ],
        ),
      ),
    );
  }
}

class _AlarmRow extends StatelessWidget {
  const _AlarmRow({required this.alarm});

  final AlarmItem alarm;

  @override
  Widget build(BuildContext context) {
    return Dismissible(
      key: ValueKey(alarm.id),
      direction: DismissDirection.endToStart,
      background: Container(
        alignment: Alignment.centerRight,
        padding: const EdgeInsets.symmetric(horizontal: AppSpacing.md),
        decoration: BoxDecoration(color: AppColors.errorContainer, borderRadius: AppRadius.cardRadius),
        child: const Icon(Icons.delete_outline_rounded, color: AppColors.onErrorContainer),
      ),
      onDismissed: (_) => context.read<SettingsController>().removeAlarm(alarm.id),
      child: SurfaceCard(
        child: Row(
          children: [
            Expanded(
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(
                    alarm.timeLabel,
                    style: AppTypography.metricXl.copyWith(
                      fontSize: 28,
                      color: alarm.enabled ? AppColors.onSurface : AppColors.muted,
                    ),
                  ),
                  Text(alarm.days.summary, style: AppTypography.bodySm.copyWith(color: AppColors.muted)),
                ],
              ),
            ),
            Switch(
              value: alarm.enabled,
              onChanged: (v) => context.read<SettingsController>().toggleAlarm(alarm.id, v),
            ),
          ],
        ),
      ),
    );
  }
}

/// Reusable editor for the hydration and move interval reminders — same
/// shape, different copy and callback.
class _IntervalReminderEditor extends StatelessWidget {
  const _IntervalReminderEditor({
    required this.reminder,
    required this.icon,
    required this.enabledLabel,
    required this.onChanged,
  });

  final IntervalReminder reminder;
  final IconData icon;
  final String enabledLabel;
  final ValueChanged<IntervalReminder> onChanged;

  static const _intervals = [30, 45, 60, 90, 120];

  static String _minLabel(int m) => m < 60 ? '${m}m' : '${m ~/ 60}h';

  @override
  Widget build(BuildContext context) {
    return SurfaceCard(
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Row(
            children: [
              Icon(icon, size: 20, color: AppColors.onSurfaceVariant),
              const SizedBox(width: AppSpacing.sm),
              Expanded(
                child: Text(enabledLabel, style: AppTypography.bodyMd.copyWith(color: AppColors.onSurface)),
              ),
              Switch(value: reminder.enabled, onChanged: (v) => onChanged(reminder.copyWith(enabled: v))),
            ],
          ),
          if (reminder.enabled) ...[
            const SizedBox(height: AppSpacing.md),
            Container(height: 1, color: AppColors.outlineVariant),
            const SizedBox(height: AppSpacing.md),
            Row(
              children: [
                Expanded(
                  child: _HourField(
                    label: 'Start',
                    hour: reminder.startHour,
                    onChanged: (h) => onChanged(reminder.copyWith(startHour: h)),
                  ),
                ),
                const SizedBox(width: AppSpacing.md),
                Expanded(
                  child: _HourField(
                    label: 'End',
                    hour: reminder.endHour,
                    onChanged: (h) => onChanged(reminder.copyWith(endHour: h)),
                  ),
                ),
              ],
            ),
            const SizedBox(height: AppSpacing.md),
            Text('EVERY', style: AppTypography.labelMd.copyWith(color: AppColors.muted)),
            const SizedBox(height: AppSpacing.sm),
            Wrap(
              spacing: AppSpacing.sm,
              runSpacing: AppSpacing.sm,
              children: [
                for (final m in _intervals)
                  _Chip(
                    label: _minLabel(m),
                    selected: reminder.intervalMinutes == m,
                    onTap: () => onChanged(reminder.copyWith(intervalMinutes: m)),
                  ),
              ],
            ),
            const SizedBox(height: AppSpacing.md),
            Text('DAYS', style: AppTypography.labelMd.copyWith(color: AppColors.muted)),
            const SizedBox(height: AppSpacing.sm),
            _DayToggleRow(days: reminder.days, onChanged: (d) => onChanged(reminder.copyWith(days: d))),
          ],
        ],
      ),
    );
  }
}

class _HourField extends StatelessWidget {
  const _HourField({required this.label, required this.hour, required this.onChanged});

  final String label;
  final int hour;
  final ValueChanged<int> onChanged;

  Future<void> _pick(BuildContext context) async {
    final picked = await showTimePicker(context: context, initialTime: TimeOfDay(hour: hour, minute: 0));
    if (picked != null) onChanged(picked.hour);
  }

  @override
  Widget build(BuildContext context) {
    return InkWell(
      borderRadius: BorderRadius.circular(AppRadius.base),
      onTap: () => _pick(context),
      child: Container(
        padding: const EdgeInsets.all(AppSpacing.sm),
        decoration: BoxDecoration(
          color: AppColors.surfaceContainerLow,
          borderRadius: BorderRadius.circular(AppRadius.base),
          border: Border.all(color: AppColors.surfaceContainerHighest),
        ),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text(label.toUpperCase(), style: AppTypography.labelMd.copyWith(color: AppColors.muted)),
            Text('${hour.toString().padLeft(2, '0')}:00', style: AppTypography.bodyLg.copyWith(color: AppColors.onSurface)),
          ],
        ),
      ),
    );
  }
}

/// Small selectable pill shared by interval chips and day toggles. [expand]
/// stretches it to fill an [Expanded] parent (used for the 7 day dots).
class _Chip extends StatelessWidget {
  const _Chip({required this.label, required this.selected, required this.onTap, this.expand = false});

  final String label;
  final bool selected;
  final VoidCallback onTap;
  final bool expand;

  @override
  Widget build(BuildContext context) {
    final text = Text(
      label,
      style: AppTypography.bodySm.copyWith(
        color: selected ? AppColors.onPrimary : AppColors.onSurfaceVariant,
        fontWeight: FontWeight.w700,
      ),
    );
    return Material(
      color: selected ? AppColors.primary : AppColors.surfaceContainerHigh,
      borderRadius: BorderRadius.circular(AppRadius.base),
      child: InkWell(
        borderRadius: BorderRadius.circular(AppRadius.base),
        onTap: onTap,
        child: expand
            ? Container(height: 36, alignment: Alignment.center, child: text)
            : Padding(
                padding: const EdgeInsets.symmetric(horizontal: AppSpacing.sm, vertical: 6),
                child: text,
              ),
      ),
    );
  }
}

class _DayToggleRow extends StatelessWidget {
  const _DayToggleRow({required this.days, required this.onChanged});

  final WeekDays days;
  final ValueChanged<WeekDays> onChanged;

  @override
  Widget build(BuildContext context) {
    return Row(
      children: [
        for (var i = 0; i < 7; i++) ...[
          if (i > 0) const SizedBox(width: 6),
          Expanded(
            child: _Chip(
              label: WeekDays.labels[i],
              selected: days.contains(i),
              onTap: () => onChanged(days.toggle(i)),
              expand: true,
            ),
          ),
        ],
      ],
    );
  }
}

class _HealthMonitoringEditor extends StatelessWidget {
  const _HealthMonitoringEditor({required this.settings, required this.onChanged});

  final HealthMonitoringSettings settings;
  final ValueChanged<HealthMonitoringSettings> onChanged;

  static const _hrIntervals = [5, 10, 15, 30];
  static const _spo2Intervals = [30, 60, 120];

  static String _minLabel(int m) => m < 60 ? '${m}m' : '${m ~/ 60}h';

  @override
  Widget build(BuildContext context) {
    return SurfaceCard(
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          _ToggleTile(
            label: 'Continuous heart rate',
            value: settings.continuousHeartRate,
            onChanged: (v) => onChanged(settings.copyWith(continuousHeartRate: v)),
          ),
          if (settings.continuousHeartRate) ...[
            const SizedBox(height: AppSpacing.sm),
            Wrap(
              spacing: AppSpacing.sm,
              children: [
                for (final m in _hrIntervals)
                  _Chip(
                    label: '${m}m',
                    selected: settings.heartRateIntervalMinutes == m,
                    onTap: () => onChanged(settings.copyWith(heartRateIntervalMinutes: m)),
                  ),
              ],
            ),
          ],
          const SizedBox(height: AppSpacing.md),
          Container(height: 1, color: AppColors.outlineVariant),
          const SizedBox(height: AppSpacing.md),
          _ToggleTile(
            label: 'Continuous SpO2',
            value: settings.continuousSpo2,
            onChanged: (v) => onChanged(settings.copyWith(continuousSpo2: v)),
          ),
          if (settings.continuousSpo2) ...[
            const SizedBox(height: AppSpacing.sm),
            Wrap(
              spacing: AppSpacing.sm,
              children: [
                for (final m in _spo2Intervals)
                  _Chip(
                    label: _minLabel(m),
                    selected: settings.spo2IntervalMinutes == m,
                    onTap: () => onChanged(settings.copyWith(spo2IntervalMinutes: m)),
                  ),
              ],
            ),
          ],
          const SizedBox(height: AppSpacing.md),
          Container(height: 1, color: AppColors.outlineVariant),
          const SizedBox(height: AppSpacing.md),
          _ToggleTile(
            label: 'Automatic stress tracking',
            value: settings.autoStress,
            onChanged: (v) => onChanged(settings.copyWith(autoStress: v)),
          ),
          const SizedBox(height: AppSpacing.sm),
          _ToggleTile(
            label: 'Scientific sleep tracking',
            value: settings.sciSleep,
            onChanged: (v) => onChanged(settings.copyWith(sciSleep: v)),
          ),
          const SizedBox(height: AppSpacing.md),
          Container(height: 1, color: AppColors.outlineVariant),
          const SizedBox(height: AppSpacing.md),
          _AlertThresholdField(
            label: 'High heart rate alert',
            value: settings.highHeartRateAlert,
            onChanged: (v) => onChanged(settings.copyWith(highHeartRateAlert: v)),
          ),
          const SizedBox(height: AppSpacing.sm),
          _AlertThresholdField(
            label: 'Low heart rate alert',
            value: settings.lowHeartRateAlert,
            onChanged: (v) => onChanged(settings.copyWith(lowHeartRateAlert: v)),
          ),
        ],
      ),
    );
  }
}

class _ToggleTile extends StatelessWidget {
  const _ToggleTile({required this.label, required this.value, required this.onChanged});

  final String label;
  final bool value;
  final ValueChanged<bool> onChanged;

  @override
  Widget build(BuildContext context) {
    return Row(
      children: [
        Expanded(child: Text(label, style: AppTypography.bodyMd.copyWith(color: AppColors.onSurface))),
        Switch(value: value, onChanged: onChanged),
      ],
    );
  }
}

/// 0 = off. Stepped with +/- controls in 5 bpm increments.
class _AlertThresholdField extends StatelessWidget {
  const _AlertThresholdField({required this.label, required this.value, required this.onChanged});

  final String label;
  final int value;
  final ValueChanged<int> onChanged;

  @override
  Widget build(BuildContext context) {
    final isOff = value == 0;
    return Row(
      children: [
        Expanded(child: Text(label, style: AppTypography.bodyMd.copyWith(color: AppColors.onSurface))),
        IconButton(
          onPressed: isOff ? null : () => onChanged((value - 5).clamp(0, 220).toInt()),
          icon: const Icon(Icons.remove_circle_outline_rounded),
          color: AppColors.onSurfaceVariant,
          visualDensity: VisualDensity.compact,
        ),
        SizedBox(
          width: 52,
          child: Text(
            isOff ? 'Off' : '$value bpm',
            textAlign: TextAlign.center,
            style: AppTypography.bodyMd.copyWith(
              color: isOff ? AppColors.muted : AppColors.primary,
              fontWeight: FontWeight.w700,
            ),
          ),
        ),
        IconButton(
          onPressed: () => onChanged((value == 0 ? 100 : value + 5).clamp(0, 220).toInt()),
          icon: const Icon(Icons.add_circle_outline_rounded),
          color: AppColors.onSurfaceVariant,
          visualDensity: VisualDensity.compact,
        ),
      ],
    );
  }
}

/// Bottom sheet for creating a new alarm: time picker + day-of-week toggles.
class _AlarmEditorSheet extends StatefulWidget {
  const _AlarmEditorSheet({required this.onSave});

  final ValueChanged<AlarmItem> onSave;

  @override
  State<_AlarmEditorSheet> createState() => _AlarmEditorSheetState();
}

class _AlarmEditorSheetState extends State<_AlarmEditorSheet> {
  TimeOfDay _time = TimeOfDay.now();
  WeekDays _days = WeekDays.everyday;

  Future<void> _pickTime() async {
    final picked = await showTimePicker(context: context, initialTime: _time);
    if (picked != null) setState(() => _time = picked);
  }

  void _save() {
    widget.onSave(AlarmItem(
      id: DateTime.now().microsecondsSinceEpoch.toString(),
      hour: _time.hour,
      minute: _time.minute,
      days: _days,
    ));
    Navigator.of(context).pop();
  }

  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: EdgeInsets.fromLTRB(
        AppSpacing.screenMargin,
        AppSpacing.lg,
        AppSpacing.screenMargin,
        AppSpacing.lg + MediaQuery.of(context).viewInsets.bottom,
      ),
      child: Column(
        mainAxisSize: MainAxisSize.min,
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text('New alarm', style: AppTypography.headlineMd.copyWith(color: AppColors.onSurface)),
          const SizedBox(height: AppSpacing.lg),
          Center(
            child: InkWell(
              borderRadius: BorderRadius.circular(AppRadius.base),
              onTap: _pickTime,
              child: Padding(
                padding: const EdgeInsets.symmetric(vertical: AppSpacing.md),
                child: Text(_time.format(context), style: AppTypography.display.copyWith(color: AppColors.primary)),
              ),
            ),
          ),
          const SizedBox(height: AppSpacing.md),
          Text('REPEAT', style: AppTypography.labelMd.copyWith(color: AppColors.muted)),
          const SizedBox(height: AppSpacing.sm),
          _DayToggleRow(days: _days, onChanged: (d) => setState(() => _days = d)),
          const SizedBox(height: AppSpacing.lg),
          SizedBox(
            width: double.infinity,
            child: FilledButton(onPressed: _save, child: const Text('Save alarm')),
          ),
        ],
      ),
    );
  }
}
