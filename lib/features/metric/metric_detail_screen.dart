import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../../app/state/metrics_controller.dart';
import '../../app/theme/tokens.dart';
import '../../data/models/health.dart';
import '../../shared/format.dart';
import '../../shared/widgets/bar_chart.dart';
import '../../shared/widgets/progress_ring.dart';
import '../../shared/widgets/surfaces.dart';

/// Drill-down for a single [MetricKind] — pushed from the dashboard, so it
/// carries its own [AppBar] rather than the tab shell's custom header.
class MetricDetailScreen extends StatefulWidget {
  const MetricDetailScreen({super.key, required this.kind});

  final MetricKind kind;

  @override
  State<MetricDetailScreen> createState() => _MetricDetailScreenState();
}

class _MetricDetailScreenState extends State<MetricDetailScreen> {
  bool _isMonth = false;
  int? _selectedIndex;

  @override
  Widget build(BuildContext context) {
    final controller = context.watch<MetricsController>();
    final kind = widget.kind;
    final days = _isMonth ? controller.month : controller.week;
    final values = controller.seriesFor(kind, monthly: _isMonth);
    final labels = controller.labelsFor(monthly: _isMonth);
    final average = controller.averageOf(kind, monthly: _isMonth);

    // Default to the most recent day whenever the range changes or first
    // builds, so the chart always opens with something selected.
    final selected = (_selectedIndex != null && _selectedIndex! < days.length)
        ? _selectedIndex!
        : (days.isEmpty ? null : days.length - 1);

    final todayValue = controller.todayValueOf(kind);

    return Scaffold(
      backgroundColor: AppColors.background,
      // Background/elevation/title style all come from the app-wide
      // AppBarTheme (see app/theme/app_theme.dart) — nothing to override here.
      appBar: AppBar(title: Text(kind.label)),
      body: SafeArea(
        child: SingleChildScrollView(
          // Only vertical padding here — `SegmentedChips` carries its own
          // horizontal inset (it self-scrolls edge-to-edge), so every other
          // block gets `screenMargin` applied individually below instead of
          // wrapping the whole column and double-indenting the chips.
          padding: const EdgeInsets.symmetric(vertical: AppSpacing.md),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Padding(
                padding: const EdgeInsets.symmetric(horizontal: AppSpacing.screenMargin),
                child: _CurrentValue(kind: kind, value: todayValue),
              ),
              const SizedBox(height: AppSpacing.lg),
              SegmentedChips<bool>(
                values: const [false, true],
                labelOf: (v) => v ? 'Month' : 'Week',
                selected: _isMonth,
                onChanged: (v) {
                  setState(() {
                    _isMonth = v;
                    _selectedIndex = null;
                  });
                },
              ),
              const SizedBox(height: AppSpacing.lg),
              Padding(
                padding: const EdgeInsets.symmetric(horizontal: AppSpacing.screenMargin),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    const SectionLabel('Trends'),
                    const SizedBox(height: AppSpacing.md),
                    _TrendSummary(
                      kind: kind,
                      day: selected == null ? null : days[selected],
                      value: selected == null ? 0 : values[selected],
                      average: average,
                    ),
                    const SizedBox(height: AppSpacing.md),
                    SurfaceCard(
                      child: MiniBarChart(
                        values: values,
                        labels: labels,
                        selectedIndex: selected,
                        onSelect: (i) => setState(() => _selectedIndex = i),
                      ),
                    ),
                    const SizedBox(height: AppSpacing.xl),
                    const SectionLabel('Detail'),
                    const SizedBox(height: AppSpacing.md),
                    if (kind == MetricKind.sleep)
                      _SleepBreakdown(today: controller.today)
                    else
                      _StatList(kind: kind, controller: controller, rangeSeries: values),
                    const SizedBox(height: AppSpacing.xl),
                  ],
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}

/// Big headline number — copper per the design system's "live value" rule.
class _CurrentValue extends StatelessWidget {
  const _CurrentValue({required this.kind, required this.value});

  final MetricKind kind;
  final double value;

  @override
  Widget build(BuildContext context) {
    final hasReading = value > 0;
    // Text.rich (not raw RichText) so the span still inherits DefaultTextStyle
    // — that's what pulls in the Hanken Grotesk font family from the theme.
    return Text.rich(
      TextSpan(
        children: [
          TextSpan(
            text: hasReading ? Fmt.decimal(value, kind.decimals) : '—',
            style: AppTypography.metricXl.copyWith(color: AppColors.primary),
          ),
          if (hasReading && kind.unit.isNotEmpty)
            TextSpan(
              text: ' ${kind.unit}',
              style: AppTypography.headlineMd.copyWith(color: AppColors.muted),
            ),
        ],
      ),
    );
  }
}

class _TrendSummary extends StatelessWidget {
  const _TrendSummary({
    required this.kind,
    required this.day,
    required this.value,
    required this.average,
  });

  final MetricKind kind;
  final DailyMetrics? day;
  final double value;
  final double average;

  @override
  Widget build(BuildContext context) {
    return Row(
      children: [
        Expanded(
          child: _Stat(
            label: day == null ? 'Selected' : 'Selected · ${Fmt.monthDayUpper(day!.date)}',
            value: _format(value),
            valueColor: AppColors.onSurface,
          ),
        ),
        Expanded(
          child: _Stat(
            label: 'Avg',
            value: _format(average),
            valueColor: AppColors.onSurface,
          ),
        ),
      ],
    );
  }

  String _format(double v) {
    if (v <= 0) return '—';
    final unit = kind.unit.isEmpty ? '' : ' ${kind.unit}';
    return '${Fmt.decimal(v, kind.decimals)}$unit';
  }
}

class _Stat extends StatelessWidget {
  const _Stat({required this.label, required this.value, required this.valueColor});

  final String label;
  final String value;
  final Color valueColor;

  @override
  Widget build(BuildContext context) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Text(
          label.toUpperCase(),
          style: AppTypography.labelMd.copyWith(color: AppColors.muted),
        ),
        const SizedBox(height: 2),
        Text(
          value,
          style: AppTypography.headlineMd.copyWith(color: valueColor),
        ),
      ],
    );
  }
}

/// Sleep gets a bespoke breakdown instead of the generic stat list, since its
/// data is a stage split rather than a single scalar.
class _SleepBreakdown extends StatelessWidget {
  const _SleepBreakdown({required this.today});

  final DailyMetrics today;

  static const _stages = [
    (SleepStage.deep, 'Deep', AppColors.primary),
    (SleepStage.rem, 'REM', AppColors.secondary),
    (SleepStage.light, 'Light', AppColors.success),
    (SleepStage.awake, 'Awake', AppColors.warning),
  ];

  @override
  Widget build(BuildContext context) {
    final total = today.totalSleepMinutes;
    return SurfaceCard(
      child: Column(
        children: [
          for (var i = 0; i < _stages.length; i++) ...[
            if (i > 0) const SizedBox(height: AppSpacing.md),
            _SleepStageRow(
              label: _stages[i].$2,
              minutes: today.sleepMinutesIn(_stages[i].$1),
              totalMinutes: total,
              color: _stages[i].$3,
            ),
          ],
        ],
      ),
    );
  }
}

class _SleepStageRow extends StatelessWidget {
  const _SleepStageRow({
    required this.label,
    required this.minutes,
    required this.totalMinutes,
    required this.color,
  });

  final String label;
  final int minutes;
  final int totalMinutes;
  final Color color;

  @override
  Widget build(BuildContext context) {
    final share = totalMinutes > 0 ? (minutes / totalMinutes).clamp(0.0, 1.0).toDouble() : 0.0;
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Row(
          mainAxisAlignment: MainAxisAlignment.spaceBetween,
          children: [
            Text(label, style: AppTypography.bodyMd.copyWith(color: AppColors.onSurface)),
            Text(
              minutes > 0 ? Fmt.minutesHm(minutes) : '—',
              style: AppTypography.bodyMd.copyWith(color: AppColors.muted),
            ),
          ],
        ),
        const SizedBox(height: AppSpacing.xs),
        ProgressBar(progress: share, color: color),
      ],
    );
  }
}

/// Today / 7-day average / best-in-range rows for every non-sleep metric.
class _StatList extends StatelessWidget {
  const _StatList({
    required this.kind,
    required this.controller,
    required this.rangeSeries,
  });

  final MetricKind kind;
  final MetricsController controller;
  final List<double> rangeSeries;

  @override
  Widget build(BuildContext context) {
    final today = controller.todayValueOf(kind);
    final weekAvg = controller.averageOf(kind, monthly: false);
    final positiveInRange = rangeSeries.where((v) => v > 0);
    final best = positiveInRange.isEmpty
        ? 0.0
        : positiveInRange.reduce((a, b) => a > b ? a : b);

    return SurfaceCard(
      child: Column(
        children: [
          _StatRow(label: 'Today', value: today, kind: kind, highlight: true),
          const Padding(
            padding: EdgeInsets.symmetric(vertical: AppSpacing.sm),
            child: Divider(height: 1, color: AppColors.outlineVariant),
          ),
          _StatRow(label: '7-Day Average', value: weekAvg, kind: kind),
          const Padding(
            padding: EdgeInsets.symmetric(vertical: AppSpacing.sm),
            child: Divider(height: 1, color: AppColors.outlineVariant),
          ),
          _StatRow(label: 'Best in Range', value: best, kind: kind),
        ],
      ),
    );
  }
}

class _StatRow extends StatelessWidget {
  const _StatRow({
    required this.label,
    required this.value,
    required this.kind,
    this.highlight = false,
  });

  final String label;
  final double value;
  final MetricKind kind;
  final bool highlight;

  @override
  Widget build(BuildContext context) {
    final text = value > 0
        ? '${Fmt.decimal(value, kind.decimals)}${kind.unit.isEmpty ? '' : ' ${kind.unit}'}'
        : '—';
    return Row(
      mainAxisAlignment: MainAxisAlignment.spaceBetween,
      children: [
        Text(label, style: AppTypography.bodyMd.copyWith(color: AppColors.onSurfaceVariant)),
        Text(
          text,
          style: AppTypography.bodyMd.copyWith(
            color: highlight ? AppColors.primary : AppColors.onSurface,
            fontWeight: FontWeight.w600,
          ),
        ),
      ],
    );
  }
}
