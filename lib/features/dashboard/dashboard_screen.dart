import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../../app/state/band_controller.dart';
import '../../app/state/metrics_controller.dart';
import '../../app/state/settings_controller.dart';
import '../../app/theme/tokens.dart';
import '../../data/models/device.dart';
import '../../data/models/profile.dart';
import '../../shared/app_icons.dart';
import '../../shared/format.dart';
import '../../shared/widgets/bar_chart.dart';
import '../../shared/widgets/progress_ring.dart';
import '../../shared/widgets/surfaces.dart';
import '../band/band_bind_screen.dart';
import '../metric/metric_detail_screen.dart';

/// The Home tab. Combines both dashboard mockups: readiness at the top
/// (recovery / strain / sleep), then the daily activity ring, trends, and the
/// full key-metric list.
class DashboardScreen extends StatefulWidget {
  const DashboardScreen({super.key});

  @override
  State<DashboardScreen> createState() => _DashboardScreenState();
}

class _DashboardScreenState extends State<DashboardScreen> {
  bool _monthlyTrend = false;
  int? _selectedBar;

  @override
  Widget build(BuildContext context) {
    final metrics = context.watch<MetricsController>();
    final band = context.watch<BandController>();
    final profile = context.watch<SettingsController>().profile;

    return Scaffold(
      backgroundColor: AppColors.background,
      body: SafeArea(
        bottom: false,
        child: RefreshIndicator(
          color: AppColors.primary,
          backgroundColor: AppColors.surfaceContainer,
          onRefresh: () async {
            if (band.hasBoundBand) {
              await band.syncNow();
            } else {
              await metrics.load();
            }
          },
          child: ListView(
            physics: const AlwaysScrollableScrollPhysics(),
            padding: const EdgeInsets.only(bottom: AppSpacing.xxl),
            children: [
              _Header(profile: profile),
              const SizedBox(height: AppSpacing.lg),
              _TodayIntro(metrics: metrics),
              const SizedBox(height: AppSpacing.lg),
              if (band.error != null) ...[
                _ErrorBanner(
                  message: band.error!,
                  onDismiss: band.dismissError,
                ),
                const SizedBox(height: AppSpacing.md),
              ],
              _BandStrip(band: band),
              const SizedBox(height: AppSpacing.md),
              _RecoveryCard(metrics: metrics),
              const SizedBox(height: AppSpacing.md),
              _StrainSleepRow(metrics: metrics),
              const SizedBox(height: AppSpacing.lg),
              _ActivityCard(metrics: metrics, profile: profile),
              const SizedBox(height: AppSpacing.lg),
              _TrendsCard(
                metrics: metrics,
                monthly: _monthlyTrend,
                selectedIndex: _selectedBar,
                onRangeChanged: (monthly) => setState(() {
                  _monthlyTrend = monthly;
                  _selectedBar = null;
                }),
                onBarSelected: (i) => setState(() => _selectedBar = i),
              ),
              const SizedBox(height: AppSpacing.lg),
              const Padding(
                padding:
                    EdgeInsets.symmetric(horizontal: AppSpacing.screenMargin),
                child: SectionLabel('Key metrics'),
              ),
              const SizedBox(height: AppSpacing.md),
              _KeyMetrics(metrics: metrics, profile: profile),
            ],
          ),
        ),
      ),
    );
  }
}

class _Header extends StatelessWidget {
  const _Header({required this.profile});

  final UserProfile profile;

  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: const EdgeInsets.fromLTRB(
        AppSpacing.screenMargin,
        AppSpacing.md,
        AppSpacing.screenMargin,
        0,
      ),
      child: Row(
        children: [
          Container(
            width: 40,
            height: 40,
            alignment: Alignment.center,
            decoration: BoxDecoration(
              color: AppColors.primary.withOpacity(0.16),
              borderRadius: BorderRadius.circular(AppRadius.lg),
              border: Border.all(color: AppColors.outlineVariant),
            ),
            child: const Icon(
              Icons.bolt_rounded,
              size: 20,
              color: AppColors.primary,
            ),
          ),
          const SizedBox(width: AppSpacing.md),
          Expanded(
            child: Text(
              'Dashboard',
              style: AppTypography.headlineLgMobile.copyWith(
                fontWeight: FontWeight.w700,
              ),
            ),
          ),
          InitialsAvatar(
            initials: Fmt.initials(profile.displayName),
            size: 40,
          ),
        ],
      ),
    );
  }
}

class _TodayIntro extends StatelessWidget {
  const _TodayIntro({required this.metrics});

  final MetricsController metrics;

  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: const EdgeInsets.symmetric(horizontal: AppSpacing.screenMargin),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Row(
            crossAxisAlignment: CrossAxisAlignment.end,
            children: [
              Expanded(
                child: Text(
                  'Today',
                  style: AppTypography.display.copyWith(
                    color: Colors.white,
                    fontSize: 52,
                  ),
                ),
              ),
              Padding(
                padding: const EdgeInsets.only(bottom: AppSpacing.sm),
                child: Text(
                  Fmt.monthDayUpper(DateTime.now()),
                  style: AppTypography.labelLg.copyWith(
                    color: AppColors.primary,
                  ),
                ),
              ),
            ],
          ),
          const SizedBox(height: AppSpacing.sm),
          Text(
            metrics.readiness.guidance,
            style: AppTypography.bodyLg.copyWith(
              color: AppColors.onSurfaceVariant,
            ),
          ),
        ],
      ),
    );
  }
}

/// Persistent band status. This is the only always-visible entry point to
/// binding, which matters for a screenless device: if the band is not
/// connected the whole dashboard is stale, and the user needs to know.
class _BandStrip extends StatelessWidget {
  const _BandStrip({required this.band});

  final BandController band;

  @override
  Widget build(BuildContext context) {
    final bound = band.boundBand;

    if (bound == null) {
      return Padding(
        padding: const EdgeInsets.symmetric(horizontal: AppSpacing.screenMargin),
        child: SurfaceCard(
          onTap: () => Navigator.of(context).push(
            MaterialPageRoute(builder: (_) => const BandBindScreen()),
          ),
          child: Row(
            children: [
              const Icon(Icons.watch_outlined, color: AppColors.primary),
              const SizedBox(width: AppSpacing.md),
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      'No band connected',
                      style: AppTypography.bodyMd.copyWith(
                        fontWeight: FontWeight.w600,
                      ),
                    ),
                    Text(
                      'Bind your band to start tracking',
                      style:
                          AppTypography.bodySm.copyWith(color: AppColors.muted),
                    ),
                  ],
                ),
              ),
              const Icon(Icons.chevron_right, color: AppColors.muted),
            ],
          ),
        ),
      );
    }

    final syncing = band.isSyncing;
    final connected = band.state.isUsable;
    final lastSync = band.lastSyncedAt;

    return Padding(
      padding: const EdgeInsets.symmetric(horizontal: AppSpacing.screenMargin),
      child: SurfaceCard(
        padding: const EdgeInsets.symmetric(
          horizontal: AppSpacing.md,
          vertical: AppSpacing.sm + 4,
        ),
        child: Row(
          children: [
            Container(
              width: 8,
              height: 8,
              decoration: BoxDecoration(
                color: connected ? AppColors.primary : AppColors.outlineVariant,
                shape: BoxShape.circle,
              ),
            ),
            const SizedBox(width: AppSpacing.sm + 2),
            Expanded(
              child: Text(
                syncing
                    ? 'Syncing…'
                    : connected
                        ? (lastSync == null
                            ? bound.name
                            : 'Synced ${Fmt.relative(lastSync)}')
                        : band.state.label,
                style: AppTypography.bodySm.copyWith(
                  color: AppColors.onSurfaceVariant,
                ),
                overflow: TextOverflow.ellipsis,
              ),
            ),
            if (bound.batteryPercent != null) ...[
              Icon(
                bound.batteryCharging
                    ? Icons.battery_charging_full_rounded
                    : Icons.battery_std_rounded,
                size: 16,
                color: (bound.batteryPercent ?? 100) <= 20
                    ? AppColors.error
                    : AppColors.muted,
              ),
              const SizedBox(width: 4),
              Text(
                '${bound.batteryPercent}%',
                style: AppTypography.labelMd.copyWith(color: AppColors.muted),
              ),
              const SizedBox(width: AppSpacing.md),
            ],
            if (syncing)
              const SizedBox(
                width: 16,
                height: 16,
                child: CircularProgressIndicator(strokeWidth: 2),
              )
            else
              InkWell(
                onTap: band.syncNow,
                borderRadius: BorderRadius.circular(AppRadius.base),
                child: const Padding(
                  padding: EdgeInsets.all(4),
                  child: Icon(
                    Icons.refresh_rounded,
                    size: 18,
                    color: AppColors.primary,
                  ),
                ),
              ),
          ],
        ),
      ),
    );
  }
}

class _RecoveryCard extends StatelessWidget {
  const _RecoveryCard({required this.metrics});

  final MetricsController metrics;

  @override
  Widget build(BuildContext context) {
    final readiness = metrics.readiness;
    final hasData = readiness.hasEnoughData;

    return Padding(
      padding: const EdgeInsets.symmetric(horizontal: AppSpacing.screenMargin),
      child: SurfaceCard(
        padding: const EdgeInsets.all(AppSpacing.lg),
        child: Row(
          children: [
            Expanded(
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(
                    'RECOVERY',
                    style: AppTypography.labelLg
                        .copyWith(color: AppColors.onSurfaceVariant),
                  ),
                  const SizedBox(height: AppSpacing.md),
                  Row(
                    crossAxisAlignment: CrossAxisAlignment.end,
                    children: [
                      Text(
                        hasData ? '${readiness.recovery}' : '—',
                        style: AppTypography.metricXl.copyWith(
                          color: Colors.white,
                          fontSize: 46,
                        ),
                      ),
                      if (hasData)
                        Padding(
                          padding: const EdgeInsets.only(
                            left: 4,
                            bottom: 6,
                          ),
                          child: Text(
                            '%',
                            style: AppTypography.bodyLg
                                .copyWith(color: AppColors.onSurfaceVariant),
                          ),
                        ),
                    ],
                  ),
                  const SizedBox(height: AppSpacing.sm),
                  Text(
                    hasData ? readiness.recoveryLabel : 'Building baseline',
                    style: AppTypography.bodyMd
                        .copyWith(color: AppColors.onSurfaceVariant),
                  ),
                ],
              ),
            ),
            ProgressRing(
              progress: hasData ? readiness.recovery / 100 : 0,
              size: 116,
              strokeWidth: 5,
              glow: true,
            ),
          ],
        ),
      ),
    );
  }
}

class _StrainSleepRow extends StatelessWidget {
  const _StrainSleepRow({required this.metrics});

  final MetricsController metrics;

  @override
  Widget build(BuildContext context) {
    final strain = metrics.readiness.strain;
    final sleepMinutes = metrics.today.totalSleepMinutes;
    final sleepGoal = metrics.goals.sleepMinutes;

    return Padding(
      padding: const EdgeInsets.symmetric(horizontal: AppSpacing.screenMargin),
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          Expanded(
            child: _MiniMetricCard(
              label: 'STRAIN',
              icon: Icons.show_chart_rounded,
              value: strain <= 0 ? '—' : strain.toStringAsFixed(1),
              progress: strain / 21,
              footnote: 'Target: 18.0',
            ),
          ),
          const SizedBox(width: AppSpacing.gutter),
          Expanded(
            child: _MiniMetricCard(
              label: 'SLEEP',
              icon: Icons.nightlight_round,
              value: sleepMinutes <= 0 ? '—' : Fmt.minutesHm(sleepMinutes),
              progress: sleepGoal <= 0 ? 0 : sleepMinutes / sleepGoal,
              footnote: 'Target: ${(sleepGoal / 60).round()}h',
              onTap: () => Navigator.of(context).push(
                MaterialPageRoute(
                  builder: (_) =>
                      const MetricDetailScreen(kind: MetricKind.sleep),
                ),
              ),
            ),
          ),
        ],
      ),
    );
  }
}

class _MiniMetricCard extends StatelessWidget {
  const _MiniMetricCard({
    required this.label,
    required this.icon,
    required this.value,
    required this.progress,
    required this.footnote,
    this.onTap,
  });

  final String label;
  final IconData icon;
  final String value;
  final double progress;
  final String footnote;
  final VoidCallback? onTap;

  @override
  Widget build(BuildContext context) {
    return SurfaceCard(
      onTap: onTap,
      padding: const EdgeInsets.all(AppSpacing.md),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Row(
            children: [
              Expanded(
                child: Text(
                  label,
                  style: AppTypography.labelLg
                      .copyWith(color: AppColors.onSurfaceVariant),
                ),
              ),
              Icon(icon, size: 18, color: AppColors.onSurfaceVariant),
            ],
          ),
          const SizedBox(height: AppSpacing.lg),
          FittedBox(
            fit: BoxFit.scaleDown,
            alignment: Alignment.centerLeft,
            child: Text(
              value,
              style: AppTypography.metricXl.copyWith(
                color: Colors.white,
                fontSize: 32,
              ),
            ),
          ),
          const SizedBox(height: AppSpacing.md),
          ProgressBar(progress: progress),
          const SizedBox(height: AppSpacing.sm),
          Align(
            alignment: Alignment.centerRight,
            child: Text(
              footnote,
              style: AppTypography.bodySm.copyWith(color: AppColors.muted),
            ),
          ),
        ],
      ),
    );
  }
}

class _ActivityCard extends StatelessWidget {
  const _ActivityCard({required this.metrics, required this.profile});

  final MetricsController metrics;
  final UserProfile profile;

  @override
  Widget build(BuildContext context) {
    final today = metrics.today;
    final goals = metrics.goals;
    final progress = goals.steps <= 0 ? 0.0 : today.steps / goals.steps;
    final imperial = profile.lengthUnit == LengthUnit.imperial;

    return Padding(
      padding: const EdgeInsets.symmetric(horizontal: AppSpacing.screenMargin),
      child: SurfaceCard(
        onTap: () => Navigator.of(context).push(
          MaterialPageRoute(
            builder: (_) => const MetricDetailScreen(kind: MetricKind.steps),
          ),
        ),
        padding: const EdgeInsets.all(AppSpacing.lg),
        child: Column(
          children: [
            Row(
              children: [
                Expanded(
                  child: Text(
                    'DAILY ACTIVITY',
                    style: AppTypography.labelLg
                        .copyWith(color: AppColors.onSurfaceVariant),
                  ),
                ),
                Container(
                  padding: const EdgeInsets.symmetric(
                    horizontal: AppSpacing.sm + 2,
                    vertical: 4,
                  ),
                  decoration: BoxDecoration(
                    color: AppColors.primary.withOpacity(0.14),
                    borderRadius: BorderRadius.circular(AppRadius.full),
                    border: Border.all(color: AppColors.outlineVariant),
                  ),
                  child: Row(
                    mainAxisSize: MainAxisSize.min,
                    children: [
                      const Icon(
                        Icons.star_border_rounded,
                        size: 14,
                        color: AppColors.primary,
                      ),
                      const SizedBox(width: 4),
                      Text(
                        'Goal: ${_compactGoal(goals.steps)}',
                        style: AppTypography.labelMd
                            .copyWith(color: AppColors.primary),
                      ),
                    ],
                  ),
                ),
              ],
            ),
            const SizedBox(height: AppSpacing.lg),
            ProgressRing(
              progress: progress,
              size: 184,
              strokeWidth: 10,
              glow: true,
              child: Column(
                mainAxisSize: MainAxisSize.min,
                children: [
                  Text(
                    Fmt.count(today.steps),
                    style: AppTypography.metricXl.copyWith(
                      color: Colors.white,
                      fontSize: 44,
                    ),
                  ),
                  const SizedBox(height: 4),
                  Text(
                    'STEPS TAKEN',
                    style: AppTypography.labelMd
                        .copyWith(color: AppColors.onSurfaceVariant),
                  ),
                ],
              ),
            ),
            const SizedBox(height: AppSpacing.lg),
            const Divider(),
            const SizedBox(height: AppSpacing.md),
            Row(
              children: [
                Expanded(
                  child: _InlineStat(
                    icon: Icons.place_outlined,
                    label: 'DISTANCE',
                    value: Fmt.distance(
                      today.distanceMeters,
                      imperial: imperial,
                    ),
                  ),
                ),
                Container(width: 1, height: 36, color: AppColors.track),
                Expanded(
                  child: _InlineStat(
                    icon: Icons.local_fire_department_outlined,
                    label: 'CALORIES',
                    value: '${Fmt.count(today.calories)} kcal',
                  ),
                ),
              ],
            ),
          ],
        ),
      ),
    );
  }

  /// `10000` → `10k`, matching the design's compact goal chip.
  static String _compactGoal(int steps) =>
      steps >= 1000 ? '${(steps / 1000).round()}k' : '$steps';
}

class _InlineStat extends StatelessWidget {
  const _InlineStat({
    required this.icon,
    required this.label,
    required this.value,
  });

  final IconData icon;
  final String label;
  final String value;

  @override
  Widget build(BuildContext context) {
    return Column(
      children: [
        Row(
          mainAxisAlignment: MainAxisAlignment.center,
          children: [
            Icon(icon, size: 14, color: AppColors.onSurfaceVariant),
            const SizedBox(width: 4),
            Text(
              label,
              style: AppTypography.labelMd
                  .copyWith(color: AppColors.onSurfaceVariant),
            ),
          ],
        ),
        const SizedBox(height: 6),
        Text(
          value,
          style: AppTypography.headlineMd.copyWith(color: Colors.white),
        ),
      ],
    );
  }
}

class _TrendsCard extends StatelessWidget {
  const _TrendsCard({
    required this.metrics,
    required this.monthly,
    required this.selectedIndex,
    required this.onRangeChanged,
    required this.onBarSelected,
  });

  final MetricsController metrics;
  final bool monthly;
  final int? selectedIndex;
  final ValueChanged<bool> onRangeChanged;
  final ValueChanged<int> onBarSelected;

  @override
  Widget build(BuildContext context) {
    final values = metrics.seriesFor(MetricKind.steps, monthly: monthly);
    final labels = metrics.labelsFor(monthly: monthly);
    final average = metrics.averageOf(MetricKind.steps, monthly: monthly);
    final selected = selectedIndex != null && selectedIndex! < values.length
        ? values[selectedIndex!]
        : null;

    return Padding(
      padding: const EdgeInsets.symmetric(horizontal: AppSpacing.screenMargin),
      child: SurfaceCard(
        padding: const EdgeInsets.all(AppSpacing.md),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Row(
              children: [
                Expanded(
                  child: Text(
                    'TRENDS',
                    style: AppTypography.labelLg
                        .copyWith(color: AppColors.onSurfaceVariant),
                  ),
                ),
                if (selected != null) ...[
                  Text(
                    'Selected: ${_compact(selected)}',
                    style:
                        AppTypography.labelMd.copyWith(color: AppColors.primary),
                  ),
                  const SizedBox(width: AppSpacing.md),
                ],
                Text(
                  'Avg: ${_compact(average)}',
                  style: AppTypography.labelMd
                      .copyWith(color: AppColors.onSurfaceVariant),
                ),
              ],
            ),
            const SizedBox(height: AppSpacing.md),
            Row(
              children: [
                _RangeToggle(
                  label: 'Week',
                  selected: !monthly,
                  onTap: () => onRangeChanged(false),
                ),
                const SizedBox(width: AppSpacing.sm),
                _RangeToggle(
                  label: 'Month',
                  selected: monthly,
                  onTap: () => onRangeChanged(true),
                ),
              ],
            ),
            const SizedBox(height: AppSpacing.md),
            MiniBarChart(
              values: values,
              labels: labels,
              selectedIndex: selectedIndex,
              onSelect: onBarSelected,
              height: 130,
            ),
          ],
        ),
      ),
    );
  }

  static String _compact(double value) {
    if (value >= 1000) return '${(value / 1000).toStringAsFixed(1)}k';
    return value.round().toString();
  }
}

class _RangeToggle extends StatelessWidget {
  const _RangeToggle({
    required this.label,
    required this.selected,
    required this.onTap,
  });

  final String label;
  final bool selected;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    return Material(
      color: selected ? AppColors.primary : AppColors.surfaceContainerHigh,
      borderRadius: BorderRadius.circular(AppRadius.lg),
      child: InkWell(
        onTap: onTap,
        borderRadius: BorderRadius.circular(AppRadius.lg),
        child: Padding(
          padding: const EdgeInsets.symmetric(
            horizontal: AppSpacing.md,
            vertical: 6,
          ),
          child: Text(
            label,
            style: AppTypography.bodySm.copyWith(
              color: selected ? AppColors.onPrimary : AppColors.onSurface,
              fontWeight: selected ? FontWeight.w600 : FontWeight.w400,
            ),
          ),
        ),
      ),
    );
  }
}

/// The full metric list from the second dashboard mockup. Every row drills
/// into the same detail screen, which is why they share one spec type.
class _KeyMetrics extends StatelessWidget {
  const _KeyMetrics({required this.metrics, required this.profile});

  final MetricsController metrics;
  final UserProfile profile;

  @override
  Widget build(BuildContext context) {
    final today = metrics.today;
    final fahrenheit = profile.temperatureUnit == TemperatureUnit.fahrenheit;

    final rows = <_MetricRowSpec>[
      _MetricRowSpec(
        kind: MetricKind.restingHeartRate,
        value: today.restingHeartRate == null
            ? '—'
            : '${today.restingHeartRate}',
        subtitle: today.averageHeartRate == null
            ? 'No reading yet'
            : 'Avg. ${today.averageHeartRate} bpm',
      ),
      _MetricRowSpec(
        kind: MetricKind.hrv,
        value: today.hrvMs == null ? '—' : '${today.hrvMs}',
        subtitle: 'Measured during sleep',
      ),
      _MetricRowSpec(
        kind: MetricKind.stress,
        value: today.stress == null ? '—' : _stressLabel(today.stress!),
        subtitle: 'Measured during rest',
      ),
      _MetricRowSpec(
        kind: MetricKind.spo2,
        value: today.spo2 == null ? '—' : '${today.spo2}%',
        subtitle: 'Blood oxygen',
      ),
      _MetricRowSpec(
        kind: MetricKind.bodyTemp,
        value: today.bodyTempC == null
            ? '—'
            : Fmt.temperature(today.bodyTempC!, fahrenheit: fahrenheit),
        subtitle: 'Skin temperature',
      ),
      _MetricRowSpec(
        kind: MetricKind.calories,
        value: Fmt.count(today.calories),
        subtitle: 'Active burn',
      ),
      _MetricRowSpec(
        kind: MetricKind.distance,
        value: Fmt.distance(
          today.distanceMeters,
          imperial: profile.lengthUnit == LengthUnit.imperial,
        ),
        subtitle: 'Today',
      ),
    ];

    return Padding(
      padding: const EdgeInsets.symmetric(horizontal: AppSpacing.screenMargin),
      child: SurfaceCard(
        padding: EdgeInsets.zero,
        child: Column(
          children: [
            for (var i = 0; i < rows.length; i++) ...[
              _MetricRow(spec: rows[i]),
              if (i != rows.length - 1)
                const Padding(
                  padding: EdgeInsets.symmetric(horizontal: AppSpacing.md),
                  child: Divider(height: 1),
                ),
            ],
          ],
        ),
      ),
    );
  }

  static String _stressLabel(int value) {
    if (value < 30) return 'Low';
    if (value < 60) return 'Medium';
    return 'High';
  }
}

class _MetricRowSpec {
  const _MetricRowSpec({
    required this.kind,
    required this.value,
    required this.subtitle,
  });

  final MetricKind kind;
  final String value;
  final String subtitle;
}

class _MetricRow extends StatelessWidget {
  const _MetricRow({required this.spec});

  final _MetricRowSpec spec;

  @override
  Widget build(BuildContext context) {
    return InkWell(
      onTap: () => Navigator.of(context).push(
        MaterialPageRoute(
          builder: (_) => MetricDetailScreen(kind: spec.kind),
        ),
      ),
      child: Padding(
        padding: const EdgeInsets.all(AppSpacing.md),
        child: Row(
          children: [
            Container(
              width: 44,
              height: 44,
              alignment: Alignment.center,
              decoration: BoxDecoration(
                color: AppColors.surfaceContainerLowest,
                borderRadius: BorderRadius.circular(AppRadius.base),
              ),
              child: Icon(
                iconFor(spec.kind.icon),
                size: 20,
                color: AppColors.primary,
              ),
            ),
            const SizedBox(width: AppSpacing.md),
            Expanded(
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(
                    spec.kind.label,
                    style: AppTypography.bodyLg.copyWith(color: Colors.white),
                  ),
                  Text(
                    spec.subtitle,
                    style:
                        AppTypography.bodySm.copyWith(color: AppColors.muted),
                    maxLines: 1,
                    overflow: TextOverflow.ellipsis,
                  ),
                ],
              ),
            ),
            const SizedBox(width: AppSpacing.sm),
            Text(
              spec.value,
              style: AppTypography.headlineMd.copyWith(
                color: AppColors.primary,
              ),
            ),
            const SizedBox(width: 4),
            const Icon(
              Icons.chevron_right,
              size: 20,
              color: AppColors.muted,
            ),
          ],
        ),
      ),
    );
  }
}

class _ErrorBanner extends StatelessWidget {
  const _ErrorBanner({required this.message, required this.onDismiss});

  final String message;
  final VoidCallback onDismiss;

  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: const EdgeInsets.symmetric(horizontal: AppSpacing.screenMargin),
      child: SurfaceCard(
        color: AppColors.errorContainer.withOpacity(0.22),
        borderColor: AppColors.error.withOpacity(0.5),
        child: Row(
          children: [
            const Icon(Icons.error_outline, size: 18, color: AppColors.error),
            const SizedBox(width: AppSpacing.sm + 2),
            Expanded(
              child: Text(
                message,
                style: AppTypography.bodySm
                    .copyWith(color: AppColors.onErrorContainer),
              ),
            ),
            IconButton(
              onPressed: onDismiss,
              icon: const Icon(Icons.close, size: 16),
              color: AppColors.onErrorContainer,
              visualDensity: VisualDensity.compact,
            ),
          ],
        ),
      ),
    );
  }
}
