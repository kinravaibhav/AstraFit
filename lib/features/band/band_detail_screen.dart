import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../../app/state/band_controller.dart';
import '../../app/theme/tokens.dart';
// Needed for the BandConnectionStateX extension (.label / .isUsable) — Dart
// only brings an extension into scope when its defining library is imported.
import '../../data/models/device.dart';
import '../../shared/format.dart';
import '../../shared/widgets/surfaces.dart';

/// Pushed from Settings when a band is bound. Shows connection/battery state
/// and every device action the controller exposes.
class BandDetailScreen extends StatelessWidget {
  const BandDetailScreen({super.key});

  @override
  Widget build(BuildContext context) {
    final band = context.watch<BandController>();
    final bound = band.boundBand;

    return Scaffold(
      backgroundColor: AppColors.background,
      appBar: AppBar(title: const Text('Band')),
      body: bound == null
          ? const Center(
              child: EmptyState(
                icon: Icons.watch_outlined,
                title: 'No band bound',
                message: 'Go back and bind a band from Settings.',
              ),
            )
          : SafeArea(
              child: ListView(
                padding: const EdgeInsets.fromLTRB(
                  AppSpacing.screenMargin,
                  AppSpacing.md,
                  AppSpacing.screenMargin,
                  AppSpacing.xxl,
                ),
                children: [
                  if (band.error != null) ...[
                    _ErrorCard(
                      message: band.error!,
                      onDismiss: () => context.read<BandController>().dismissError(),
                    ),
                    const SizedBox(height: AppSpacing.md),
                  ],
                  _HeaderCard(band: band),
                  const SizedBox(height: AppSpacing.lg),
                  const SectionLabel('Actions'),
                  const SizedBox(height: AppSpacing.md),
                  _Actions(band: band),
                  const SizedBox(height: AppSpacing.lg),
                  const SectionLabel('Danger zone'),
                  const SizedBox(height: AppSpacing.md),
                  _DangerZone(band: band),
                ],
              ),
            ),
    );
  }
}

class _HeaderCard extends StatelessWidget {
  const _HeaderCard({required this.band});

  final BandController band;

  @override
  Widget build(BuildContext context) {
    final bound = band.boundBand!;
    final usable = band.state.isUsable;
    final lastSynced = band.lastSyncedAt;

    return SurfaceCard(
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Row(
            children: [
              Expanded(
                child: Text(
                  bound.name,
                  style: AppTypography.headlineMd.copyWith(color: AppColors.onSurface),
                  maxLines: 1,
                  overflow: TextOverflow.ellipsis,
                ),
              ),
              if (bound.batteryPercent != null) ...[
                Icon(
                  bound.batteryCharging
                      ? Icons.battery_charging_full_rounded
                      : Icons.battery_std_rounded,
                  size: 18,
                  color: bound.batteryPercent! <= 20
                      ? AppColors.error
                      : AppColors.onSurfaceVariant,
                ),
                const SizedBox(width: 4),
                Text(
                  '${bound.batteryPercent}%',
                  style: AppTypography.bodyMd.copyWith(
                    color: bound.batteryPercent! <= 20
                        ? AppColors.error
                        : AppColors.onSurfaceVariant,
                    fontWeight: FontWeight.w600,
                  ),
                ),
              ],
            ],
          ),
          const SizedBox(height: AppSpacing.xs),
          Row(
            children: [
              Container(
                width: 8,
                height: 8,
                decoration: BoxDecoration(
                  color: usable ? AppColors.primary : AppColors.muted,
                  borderRadius: BorderRadius.circular(2),
                ),
              ),
              const SizedBox(width: AppSpacing.xs),
              Text(
                band.state.label,
                style: AppTypography.bodySm.copyWith(color: AppColors.onSurfaceVariant),
              ),
            ],
          ),
          const SizedBox(height: AppSpacing.md),
          Container(height: 1, color: AppColors.outlineVariant),
          const SizedBox(height: AppSpacing.md),
          if (bound.model != null) _InfoRow(label: 'Model', value: bound.model!),
          if (bound.firmwareVersion != null)
            _InfoRow(label: 'Firmware', value: bound.firmwareVersion!),
          if (bound.serialNumber != null)
            _InfoRow(label: 'Serial', value: bound.serialNumber!),
          _InfoRow(
            label: 'Last synced',
            value: lastSynced == null ? 'Never synced' : Fmt.relative(lastSynced),
          ),
        ],
      ),
    );
  }
}

class _InfoRow extends StatelessWidget {
  const _InfoRow({required this.label, required this.value});

  final String label;
  final String value;

  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: const EdgeInsets.symmetric(vertical: 4),
      child: Row(
        children: [
          Text(
            label,
            style: AppTypography.bodySm.copyWith(color: AppColors.muted),
          ),
          const Spacer(),
          Text(
            value,
            style: AppTypography.bodySm.copyWith(color: AppColors.onSurface),
          ),
        ],
      ),
    );
  }
}

class _Actions extends StatelessWidget {
  const _Actions({required this.band});

  final BandController band;

  @override
  Widget build(BuildContext context) {
    final controller = context.read<BandController>();
    return Column(
      children: [
        SizedBox(
          width: double.infinity,
          child: FilledButton.icon(
            onPressed: band.isSyncing ? null : controller.syncNow,
            icon: band.isSyncing
                ? const SizedBox(
                    width: 16,
                    height: 16,
                    child: CircularProgressIndicator(
                      strokeWidth: 2,
                      color: AppColors.onPrimary,
                    ),
                  )
                : const Icon(Icons.sync_rounded, size: 18),
            label: Text(band.isSyncing ? 'Syncing…' : 'Sync now'),
          ),
        ),
        const SizedBox(height: AppSpacing.sm),
        _ActionRow(
          icon: Icons.vibration_rounded,
          label: 'Find my band',
          onTap: () async {
            await controller.findBand();
            if (context.mounted) {
              ScaffoldMessenger.of(context).showSnackBar(
                const SnackBar(content: Text('Your band is buzzing')),
              );
            }
          },
        ),
        _ActionRow(
          icon: Icons.favorite_border_rounded,
          label: 'Measure now',
          onTap: () async {
            await controller.measureNow();
            if (context.mounted) {
              ScaffoldMessenger.of(context).showSnackBar(
                const SnackBar(content: Text('Measurement started')),
              );
            }
          },
        ),
        if (!band.state.isUsable)
          _ActionRow(
            icon: Icons.link_rounded,
            label: 'Reconnect',
            onTap: controller.reconnect,
          ),
        _ActionRow(
          icon: Icons.link_off_rounded,
          label: 'Disconnect',
          onTap: controller.disconnect,
        ),
      ],
    );
  }
}

class _ActionRow extends StatelessWidget {
  const _ActionRow({
    required this.icon,
    required this.label,
    required this.onTap,
    this.destructive = false,
  });

  final IconData icon;
  final String label;
  final VoidCallback onTap;
  final bool destructive;

  @override
  Widget build(BuildContext context) {
    final color = destructive ? AppColors.error : AppColors.onSurface;
    return Padding(
      padding: const EdgeInsets.only(bottom: AppSpacing.sm),
      child: SurfaceCard(
        padding: EdgeInsets.zero,
        onTap: onTap,
        child: Padding(
          padding: const EdgeInsets.all(AppSpacing.md),
          child: Row(
            children: [
              Icon(icon, size: 20, color: color),
              const SizedBox(width: AppSpacing.sm),
              Text(
                label,
                style: AppTypography.bodyMd.copyWith(color: color, fontWeight: FontWeight.w600),
              ),
            ],
          ),
        ),
      ),
    );
  }
}

class _DangerZone extends StatelessWidget {
  const _DangerZone({required this.band});

  final BandController band;

  Future<void> _unbind(BuildContext context) async {
    final confirmed = await showDialog<bool>(
      context: context,
      builder: (dialogContext) => AlertDialog(
        title: const Text('Unbind this band?'),
        content: const Text(
          'The app will stop syncing with this band. You can bind it again later.',
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.of(dialogContext).pop(false),
            child: const Text('Cancel'),
          ),
          TextButton(
            onPressed: () => Navigator.of(dialogContext).pop(true),
            child: const Text('Unbind', style: TextStyle(color: AppColors.error)),
          ),
        ],
      ),
    );
    if (confirmed != true || !context.mounted) return;
    await context.read<BandController>().unbind();
    if (context.mounted) Navigator.of(context).pop();
  }

  Future<void> _factoryReset(BuildContext context) async {
    final confirmed = await showDialog<bool>(
      context: context,
      builder: (dialogContext) => AlertDialog(
        title: const Text('Factory reset band?'),
        content: const Text(
          'This erases all data stored on the band, including history not yet '
          'synced to this phone. This cannot be undone.',
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.of(dialogContext).pop(false),
            child: const Text('Cancel'),
          ),
          TextButton(
            onPressed: () => Navigator.of(dialogContext).pop(true),
            child: const Text('Factory reset', style: TextStyle(color: AppColors.error)),
          ),
        ],
      ),
    );
    if (confirmed != true || !context.mounted) return;
    await context.read<BandController>().factoryReset();
    if (context.mounted) Navigator.of(context).pop();
  }

  @override
  Widget build(BuildContext context) {
    return Column(
      children: [
        _ActionRow(
          icon: Icons.link_off_rounded,
          label: 'Unbind',
          destructive: true,
          onTap: () => _unbind(context),
        ),
        _ActionRow(
          icon: Icons.restart_alt_rounded,
          label: 'Factory reset',
          destructive: true,
          onTap: () => _factoryReset(context),
        ),
      ],
    );
  }
}

class _ErrorCard extends StatelessWidget {
  const _ErrorCard({required this.message, required this.onDismiss});

  final String message;
  final VoidCallback onDismiss;

  @override
  Widget build(BuildContext context) {
    return SurfaceCard(
      color: AppColors.errorContainer,
      borderColor: AppColors.errorContainer,
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          const Icon(Icons.error_outline_rounded, color: AppColors.onErrorContainer, size: 20),
          const SizedBox(width: AppSpacing.sm),
          Expanded(
            child: Text(
              message,
              style: AppTypography.bodySm.copyWith(color: AppColors.onErrorContainer),
            ),
          ),
          InkWell(
            onTap: onDismiss,
            child: const Icon(Icons.close_rounded, color: AppColors.onErrorContainer, size: 18),
          ),
        ],
      ),
    );
  }
}
