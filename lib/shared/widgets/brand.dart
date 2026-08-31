import 'package:flutter/material.dart';

import '../../app/theme/tokens.dart';

/// The AstraFit monogram.
///
/// The asset is an untouched square crop of the supplied logo — original
/// pixels, original colours, including the artwork's own dark background. So
/// this widget only clips and sizes it; it never tints or recolours. Every tab
/// header uses this, which is what keeps the five headers identical.
class AstraFitMark extends StatelessWidget {
  const AstraFitMark({super.key, this.size = 40, this.outlined = true});

  final double size;

  /// Adds the hairline border used in the headers to seat the mark against the
  /// app surface. The logo's own background is a shade cooler than the app's,
  /// and the outline makes that read as a deliberate tile rather than a seam.
  final bool outlined;

  @override
  Widget build(BuildContext context) {
    return Container(
      width: size,
      height: size,
      decoration: BoxDecoration(
        borderRadius: BorderRadius.circular(AppRadius.lg),
        border: outlined
            ? Border.all(color: AppColors.outlineVariant)
            : null,
      ),
      clipBehavior: Clip.antiAlias,
      child: Image.asset(
        'assets/brand/astrafit_mark.png',
        fit: BoxFit.cover,
        filterQuality: FilterQuality.medium,
        // A missing asset should degrade to something recognisable rather
        // than throwing an exception box into every header.
        errorBuilder: (context, error, stack) => ColoredBox(
          color: AppColors.surfaceContainerHigh,
          child: Icon(
            Icons.bolt_rounded,
            size: size * 0.5,
            color: AppColors.primary,
          ),
        ),
      ),
    );
  }
}

/// The full square logo — monogram over the ASTRAFIT wordmark.
///
/// Also an untouched crop of the supplied artwork, square as delivered. Use it
/// wherever there is room to show the brand; at the ~36px of a tab header the
/// wordmark would be unreadable, which is why the headers use [AstraFitMark].
class AstraFitLockup extends StatelessWidget {
  const AstraFitLockup({super.key, this.size = 160});

  /// Edge length. The asset is 1:1, so this is both width and height.
  final double size;

  @override
  Widget build(BuildContext context) {
    return ClipRRect(
      borderRadius: BorderRadius.circular(AppRadius.lg),
      child: Image.asset(
        'assets/brand/astrafit_logo.png',
        width: size,
        height: size,
        fit: BoxFit.cover,
        filterQuality: FilterQuality.medium,
        errorBuilder: (context, error, stack) => SizedBox(
          width: size,
          height: size,
          child: Center(
            child: Text(
              'ASTRAFIT',
              style: AppTypography.labelLg.copyWith(
                color: AppColors.onSurface,
                letterSpacing: 6,
              ),
            ),
          ),
        ),
      ),
    );
  }
}
