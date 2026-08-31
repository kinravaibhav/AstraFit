import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../../app/state/band_controller.dart';
import '../../app/state/settings_controller.dart';
import '../../app/theme/tokens.dart';
// Needed for the BandConnectionStateX extension (.label) — Dart only brings an
// extension into scope when its defining library is imported.
import '../../data/models/device.dart';
import '../../shared/format.dart';
import '../../shared/widgets/surfaces.dart';
import '../band/band_bind_screen.dart';
import '../band/band_detail_screen.dart';
import 'goals_screen.dart';
import 'notifications_screen.dart';
import 'profile_screen.dart';
import 'reminders_screen.dart';

/// Settings tab: a custom header (no AppBar, mirrors the other tabs) followed
/// by grouped `SurfaceCard`s that drill into the dedicated settings screens.
class SettingsScreen extends StatelessWidget {
  const SettingsScreen({super.key});

  @override
  Widget build(BuildContext context) {
    final settings = context.watch<SettingsController>();
    final band = context.watch<BandController>();
    final initials = Fmt.initials(settings.profile.displayName);

    return ColoredBox(
      color: AppColors.background,
      child: SafeArea(
        child: Column(
          children: [
            Padding(
              padding: const EdgeInsets.fromLTRB(
                AppSpacing.screenMargin,
                AppSpacing.md,
                AppSpacing.screenMargin,
                AppSpacing.md,
              ),
              child: _Header(initials: initials),
            ),
            Expanded(
              child: ListView(
                padding: const EdgeInsets.fromLTRB(
                  AppSpacing.screenMargin,
                  0,
                  AppSpacing.screenMargin,
                  AppSpacing.xxl,
                ),
                children: [
                  const SectionLabel('My band'),
                  const SizedBox(height: AppSpacing.md),
                  _BandCard(band: band),
                  const SizedBox(height: AppSpacing.lg),
                  const SectionLabel('Profile'),
                  const SizedBox(height: AppSpacing.md),
                  SurfaceCard(
                    padding: EdgeInsets.zero,
                    child: _SettingsRow(
                      icon: Icons.person_outline_rounded,
                      title: 'Profile',
                      value: settings.profile.displayName,
                      onTap: () => Navigator.of(context).push(
                        MaterialPageRoute(builder: (_) => const ProfileScreen()),
                      ),
                    ),
                  ),
                  const SizedBox(height: AppSpacing.lg),
                  const SectionLabel('Goals'),
                  const SizedBox(height: AppSpacing.md),
                  SurfaceCard(
                    padding: EdgeInsets.zero,
                    child: _SettingsRow(
                      icon: Icons.flag_outlined,
                      title: 'Daily goals',
                      value: '${Fmt.count(settings.goals.steps)} steps',
                      onTap: () => Navigator.of(context).push(
                        MaterialPageRoute(builder: (_) => const GoalsScreen()),
                      ),
                    ),
                  ),
                  const SizedBox(height: AppSpacing.lg),
                  const SectionLabel('Reminders'),
                  const SizedBox(height: AppSpacing.md),
                  SurfaceCard(
                    padding: EdgeInsets.zero,
                    child: _SettingsRow(
                      icon: Icons.alarm_outlined,
                      title: 'Reminders',
                      value: _enabledReminderCount(settings).toString(),
                      onTap: () => Navigator.of(context).push(
                        MaterialPageRoute(builder: (_) => const RemindersScreen()),
                      ),
                    ),
                  ),
                  const SizedBox(height: AppSpacing.lg),
                  const SectionLabel('Notifications'),
                  const SizedBox(height: AppSpacing.md),
                  SurfaceCard(
                    padding: EdgeInsets.zero,
                    child: _SettingsRow(
                      icon: Icons.notifications_outlined,
                      title: 'Notifications',
                      onTap: () => Navigator.of(context).push(
                        MaterialPageRoute(builder: (_) => const NotificationsScreen()),
                      ),
                    ),
                  ),
                  const SizedBox(height: AppSpacing.lg),
                  const SectionLabel('About'),
                  const SizedBox(height: AppSpacing.md),
                  SurfaceCard(
                    padding: EdgeInsets.zero,
                    child: Column(
                      children: const [
                        _SettingsRow(
                          icon: Icons.info_outline_rounded,
                          title: 'App version',
                          value: '0.1.0',
                        ),
                        Divider(height: 1, indent: AppSpacing.md, endIndent: AppSpacing.md),
                        _SettingsRow(
                          icon: Icons.lock_outline_rounded,
                          title: 'Data is stored on this device only',
                        ),
                      ],
                    ),
                  ),
                ],
              ),
            ),
          ],
        ),
      ),
    );
  }

  static int _enabledReminderCount(SettingsController settings) {
    var count = settings.alarms.where((a) => a.enabled).length;
    if (settings.drinkWater.enabled) count++;
    if (settings.sedentary.enabled) count++;
    return count;
  }
}

/// Logo mark + title + avatar — same shape as the other top-level tabs.
class _Header extends StatelessWidget {
  const _Header({required this.initials});

  final String initials;

  @override
  Widget build(BuildContext context) {
    return Row(
      children: [
        Container(
          width: 36,
          height: 36,
          alignment: Alignment.center,
          decoration: BoxDecoration(
            color: AppColors.primary.withOpacity(0.14),
            borderRadius: BorderRadius.circular(AppRadius.base),
            border: Border.all(color: AppColors.primary.withOpacity(0.4)),
          ),
          child: const Icon(Icons.bolt_rounded, size: 20, color: AppColors.primary),
        ),
        const SizedBox(width: AppSpacing.sm),
        Expanded(
          child: Text(
            'Settings',
            style: AppTypography.headlineMd.copyWith(color: AppColors.onSurface),
            maxLines: 1,
            overflow: TextOverflow.ellipsis,
          ),
        ),
        InitialsAvatar(initials: initials),
      ],
    );
  }
}

class _BandCard extends StatelessWidget {
  const _BandCard({required this.band});

  final BandController band;

  @override
  Widget build(BuildContext context) {
    final preview = !band.canUseRealBand;

    if (!band.hasBoundBand) {
      return SurfaceCard(
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Row(
              children: [
                Container(
                  width: 40,
                  height: 40,
                  alignment: Alignment.center,
                  decoration: BoxDecoration(
                    color: AppColors.surfaceContainerHigh,
                    borderRadius: BorderRadius.circular(AppRadius.base),
                  ),
                  child: const Icon(Icons.watch_outlined, color: AppColors.muted),
                ),
                const SizedBox(width: AppSpacing.sm),
                Expanded(
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text(
                        'No band connected',
                        style: AppTypography.bodyLg.copyWith(
                          color: AppColors.onSurface,
                          fontWeight: FontWeight.w600,
                        ),
                      ),
                      Text(
                        'Bind a band to sync steps, sleep and heart rate.',
                        style: AppTypography.bodySm.copyWith(color: AppColors.muted),
                      ),
                    ],
                  ),
                ),
              ],
            ),
            const SizedBox(height: AppSpacing.md),
            SizedBox(
              width: double.infinity,
              child: FilledButton(
                onPressed: () => Navigator.of(context).push(
                  MaterialPageRoute(builder: (_) => const BandBindScreen()),
                ),
                child: const Text('Bind a band'),
              ),
            ),
            if (preview) ...[
              const SizedBox(height: AppSpacing.sm),
              Text(
                'Running in preview mode — band pairing needs the Android app.',
                style: AppTypography.bodySm.copyWith(color: AppColors.muted),
              ),
            ],
          ],
        ),
      );
    }

    final bound = band.boundBand!;
    final battery = bound.batteryPercent;
    final lowBattery = battery != null && battery <= 20;

    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        SurfaceCard(
          padding: EdgeInsets.zero,
          onTap: () => Navigator.of(context).push(
            MaterialPageRoute(builder: (_) => const BandDetailScreen()),
          ),
          child: Padding(
            padding: const EdgeInsets.all(AppSpacing.md),
            child: Row(
              children: [
                Container(
                  width: 40,
                  height: 40,
                  alignment: Alignment.center,
                  decoration: BoxDecoration(
                    color: AppColors.primary.withOpacity(0.14),
                    borderRadius: BorderRadius.circular(AppRadius.base),
                  ),
                  child: const Icon(Icons.watch_rounded, color: AppColors.primary),
                ),
                const SizedBox(width: AppSpacing.sm),
                Expanded(
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text(
                        bound.name,
                        style: AppTypography.bodyLg.copyWith(
                          color: AppColors.onSurface,
                          fontWeight: FontWeight.w600,
                        ),
                        maxLines: 1,
                        overflow: TextOverflow.ellipsis,
                      ),
                      Text(
                        band.state.label,
                        style: AppTypography.bodySm.copyWith(color: AppColors.muted),
                      ),
                    ],
                  ),
                ),
                if (battery != null) ...[
                  Icon(
                    Icons.battery_std_rounded,
                    size: 18,
                    color: lowBattery ? AppColors.error : AppColors.onSurfaceVariant,
                  ),
                  const SizedBox(width: 4),
                  Text(
                    '$battery%',
                    style: AppTypography.bodySm.copyWith(
                      color: lowBattery ? AppColors.error : AppColors.onSurfaceVariant,
                      fontWeight: FontWeight.w600,
                    ),
                  ),
                  const SizedBox(width: AppSpacing.xs),
                ],
                const Icon(Icons.chevron_right_rounded, color: AppColors.muted),
              ],
            ),
          ),
        ),
        if (preview) ...[
          const SizedBox(height: AppSpacing.sm),
          Text(
            'Running in preview mode — band pairing needs the Android app.',
            style: AppTypography.bodySm.copyWith(color: AppColors.muted),
          ),
        ],
      ],
    );
  }
}

/// Reusable settings row: leading icon, title, optional trailing value and
/// chevron. Used by every group on this screen.
class _SettingsRow extends StatelessWidget {
  const _SettingsRow({
    required this.icon,
    required this.title,
    this.value,
    this.onTap,
  });

  final IconData icon;
  final String title;
  final String? value;
  final VoidCallback? onTap;

  @override
  Widget build(BuildContext context) {
    final row = Padding(
      padding: const EdgeInsets.symmetric(
        horizontal: AppSpacing.md,
        vertical: AppSpacing.md,
      ),
      child: Row(
        children: [
          Icon(icon, size: 20, color: AppColors.onSurfaceVariant),
          const SizedBox(width: AppSpacing.sm),
          Expanded(
            child: Text(
              title,
              style: AppTypography.bodyMd.copyWith(color: AppColors.onSurface),
            ),
          ),
          if (value != null) ...[
            Text(
              value!,
              style: AppTypography.bodyMd.copyWith(color: AppColors.muted),
            ),
            const SizedBox(width: AppSpacing.xs),
          ],
          if (onTap != null)
            const Icon(Icons.chevron_right_rounded, color: AppColors.muted),
        ],
      ),
    );

    if (onTap == null) return row;
    return Material(
      color: Colors.transparent,
      child: InkWell(borderRadius: AppRadius.cardRadius, onTap: onTap, child: row),
    );
  }
}
