import 'package:flutter/material.dart';

import '../../app/theme/tokens.dart';

/// Minimal selectable bar chart — the "TRENDS" block in the dashboard design.
///
/// Hand-drawn rather than pulled from a charting package: the design calls for
/// exactly one chart style, and a dependency-free implementation keeps the web
/// bundle small and the rendering identical on every platform.
class MiniBarChart extends StatelessWidget {
  const MiniBarChart({
    super.key,
    required this.values,
    required this.labels,
    this.selectedIndex,
    this.onSelect,
    this.height = 120,
    this.barColor = AppColors.surfaceContainerHigh,
    this.selectedColor = AppColors.primary,
  });

  final List<double> values;
  final List<String> labels;
  final int? selectedIndex;
  final ValueChanged<int>? onSelect;
  final double height;
  final Color barColor;
  final Color selectedColor;

  @override
  Widget build(BuildContext context) {
    if (values.isEmpty) {
      return SizedBox(
        height: height,
        child: const Center(
          child: Text(
            'No data yet',
            style: TextStyle(color: AppColors.muted, fontSize: 13),
          ),
        ),
      );
    }

    // Normalise against the largest bar, with a floor so an all-zero week
    // renders as flat stubs instead of dividing by zero.
    final maxValue = values.fold<double>(0, (m, v) => v > m ? v : m);
    final scale = maxValue <= 0 ? 1.0 : maxValue;

    return SizedBox(
      height: height,
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.end,
        children: [
          for (var i = 0; i < values.length; i++)
            Expanded(
              child: _Bar(
                fraction: (values[i] / scale).clamp(0.0, 1.0).toDouble(),
                label: i < labels.length ? labels[i] : '',
                selected: i == selectedIndex,
                color: barColor,
                selectedColor: selectedColor,
                onTap: onSelect == null ? null : () => onSelect!(i),
                dense: values.length > 10,
              ),
            ),
        ],
      ),
    );
  }
}

class _Bar extends StatelessWidget {
  const _Bar({
    required this.fraction,
    required this.label,
    required this.selected,
    required this.color,
    required this.selectedColor,
    required this.onTap,
    required this.dense,
  });

  final double fraction;
  final String label;
  final bool selected;
  final Color color;
  final Color selectedColor;
  final VoidCallback? onTap;
  final bool dense;

  @override
  Widget build(BuildContext context) {
    return GestureDetector(
      onTap: onTap,
      behavior: HitTestBehavior.opaque,
      child: Padding(
        padding: EdgeInsets.symmetric(horizontal: dense ? 1 : 3),
        child: Column(
          mainAxisAlignment: MainAxisAlignment.end,
          children: [
            Expanded(
              child: LayoutBuilder(
                builder: (context, constraints) {
                  // Keep a 2px stub for empty days so the axis stays readable.
                  final barHeight =
                      (constraints.maxHeight * fraction).clamp(2.0, constraints.maxHeight).toDouble();
                  return Align(
                    alignment: Alignment.bottomCenter,
                    child: AnimatedContainer(
                      duration: const Duration(milliseconds: 400),
                      curve: Curves.easeOutCubic,
                      height: barHeight,
                      decoration: BoxDecoration(
                        color: selected ? selectedColor : color,
                        borderRadius: BorderRadius.circular(2),
                      ),
                    ),
                  );
                },
              ),
            ),
            if (!dense || selected) ...[
              const SizedBox(height: AppSpacing.sm),
              Text(
                label,
                style: AppTypography.labelMd.copyWith(
                  color: selected ? AppColors.primary : AppColors.muted,
                ),
              ),
            ] else
              const SizedBox(height: AppSpacing.sm + 16),
          ],
        ),
      ),
    );
  }
}
