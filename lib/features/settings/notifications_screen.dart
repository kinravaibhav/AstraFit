import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../../app/state/settings_controller.dart';
import '../../app/theme/tokens.dart';
import '../../data/models/reminders.dart';
import '../../shared/widgets/surfaces.dart';

/// Switches bound to `NotificationRelaySettings`, plus a per-app toggle for
/// everything in `kRelayableApps`.
class NotificationsScreen extends StatelessWidget {
  const NotificationsScreen({super.key});

  @override
  Widget build(BuildContext context) {
    final settings = context.watch<SettingsController>();
    final notifications = settings.notifications;

    void update(NotificationRelaySettings next) =>
        context.read<SettingsController>().updateNotifications(next);

    return Scaffold(
      backgroundColor: AppColors.background,
      appBar: AppBar(title: const Text('Notifications')),
      body: SafeArea(
        child: ListView(
          padding: const EdgeInsets.fromLTRB(
            AppSpacing.screenMargin,
            AppSpacing.md,
            AppSpacing.screenMargin,
            AppSpacing.xxl,
          ),
          children: [
            const SectionLabel('Relay to band'),
            const SizedBox(height: AppSpacing.md),
            SurfaceCard(
              padding: EdgeInsets.zero,
              child: Column(
                children: [
                  _SwitchRow(
                    icon: Icons.call_outlined,
                    label: 'Calls',
                    value: notifications.calls,
                    onChanged: (v) => update(notifications.copyWith(calls: v)),
                  ),
                  const Divider(height: 1, indent: AppSpacing.md, endIndent: AppSpacing.md),
                  _SwitchRow(
                    icon: Icons.sms_outlined,
                    label: 'Messages',
                    value: notifications.messages,
                    onChanged: (v) => update(notifications.copyWith(messages: v)),
                  ),
                ],
              ),
            ),
            const SizedBox(height: AppSpacing.lg),
            const SectionLabel('Apps'),
            const SizedBox(height: AppSpacing.md),
            SurfaceCard(
              padding: EdgeInsets.zero,
              child: Column(
                children: [
                  for (final entry in kRelayableApps.entries) ...[
                    if (entry.key != kRelayableApps.keys.first)
                      const Divider(height: 1, indent: AppSpacing.md, endIndent: AppSpacing.md),
                    _SwitchRow(
                      icon: Icons.apps_rounded,
                      label: entry.value,
                      value: notifications.apps.contains(entry.key),
                      onChanged: (v) {
                        final apps = {...notifications.apps};
                        v ? apps.add(entry.key) : apps.remove(entry.key);
                        update(notifications.copyWith(apps: apps));
                      },
                    ),
                  ],
                ],
              ),
            ),
            const SizedBox(height: AppSpacing.lg),
            const SectionLabel('Band alerts'),
            const SizedBox(height: AppSpacing.md),
            SurfaceCard(
              padding: EdgeInsets.zero,
              child: Column(
                children: [
                  _SwitchRow(
                    icon: Icons.link_off_rounded,
                    label: 'Alert when phone disconnects',
                    value: notifications.disconnectAlert,
                    onChanged: (v) => update(notifications.copyWith(disconnectAlert: v)),
                  ),
                  const Divider(height: 1, indent: AppSpacing.md, endIndent: AppSpacing.md),
                  _SwitchRow(
                    icon: Icons.phone_forwarded_outlined,
                    label: 'Find phone from band',
                    value: notifications.findPhoneEnabled,
                    onChanged: (v) => update(notifications.copyWith(findPhoneEnabled: v)),
                  ),
                ],
              ),
            ),
            const SizedBox(height: AppSpacing.lg),
            Text(
              'Android requires notification-access permission for relaying — '
              'grant it in system settings if alerts stop reaching the band.',
              style: AppTypography.bodySm.copyWith(color: AppColors.muted),
            ),
          ],
        ),
      ),
    );
  }
}

class _SwitchRow extends StatelessWidget {
  const _SwitchRow({
    required this.icon,
    required this.label,
    required this.value,
    required this.onChanged,
  });

  final IconData icon;
  final String label;
  final bool value;
  final ValueChanged<bool> onChanged;

  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: const EdgeInsets.symmetric(horizontal: AppSpacing.md, vertical: AppSpacing.xs),
      child: Row(
        children: [
          Icon(icon, size: 20, color: AppColors.onSurfaceVariant),
          const SizedBox(width: AppSpacing.sm),
          Expanded(
            child: Text(label, style: AppTypography.bodyMd.copyWith(color: AppColors.onSurface)),
          ),
          Switch(value: value, onChanged: onChanged),
        ],
      ),
    );
  }
}
