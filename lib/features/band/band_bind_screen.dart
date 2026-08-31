import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../../app/state/band_controller.dart';
import '../../app/theme/tokens.dart';
import '../../data/models/device.dart';
import '../../shared/widgets/brand.dart';
import '../../shared/widgets/surfaces.dart';

/// Pushed from Settings when no band is bound yet. Starts a scan on entry and
/// lets the user bind any discovered device.
class BandBindScreen extends StatefulWidget {
  const BandBindScreen({super.key});

  @override
  State<BandBindScreen> createState() => _BandBindScreenState();
}

class _BandBindScreenState extends State<BandBindScreen> {
  bool _isBinding = false;

  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addPostFrameCallback((_) {
      if (mounted) context.read<BandController>().startScan();
    });
  }

  @override
  void dispose() {
    // Fire-and-forget: the controller outlives this screen.
    context.read<BandController>().stopScan();
    super.dispose();
  }

  Future<void> _bind(DiscoveredBand band) async {
    setState(() => _isBinding = true);
    final ok = await context.read<BandController>().bind(band);
    if (!mounted) return;
    setState(() => _isBinding = false);
    if (ok) Navigator.of(context).pop();
  }

  @override
  Widget build(BuildContext context) {
    final band = context.watch<BandController>();

    return Scaffold(
      backgroundColor: AppColors.background,
      appBar: AppBar(title: const Text('Bind your band')),
      body: SafeArea(
        child: Stack(
          children: [
            Column(
              children: [
                // Binding is the first thing a new user does, and the one
                // screen with room to introduce the brand properly.
                const Padding(
                  padding: EdgeInsets.only(
                    top: AppSpacing.lg,
                    bottom: AppSpacing.md,
                  ),
                  child: AstraFitLockup(size: 150),
                ),
                Padding(
                  padding: const EdgeInsets.fromLTRB(
                    AppSpacing.screenMargin,
                    0,
                    AppSpacing.screenMargin,
                    AppSpacing.sm,
                  ),
                  child: Text(
                    'Put your band close to the phone. Screenless bands appear '
                    'by their model name.',
                    style: AppTypography.bodySm.copyWith(color: AppColors.muted),
                    textAlign: TextAlign.center,
                  ),
                ),
                if (band.error != null)
                  Padding(
                    padding: const EdgeInsets.fromLTRB(
                      AppSpacing.screenMargin,
                      0,
                      AppSpacing.screenMargin,
                      AppSpacing.sm,
                    ),
                    child: _ErrorCard(
                      message: band.error!,
                      onDismiss: () => context.read<BandController>().dismissError(),
                    ),
                  ),
                Expanded(child: _Body(band: band, onBind: _bind)),
                Padding(
                  padding: const EdgeInsets.fromLTRB(
                    AppSpacing.screenMargin,
                    AppSpacing.sm,
                    AppSpacing.screenMargin,
                    AppSpacing.md,
                  ),
                  child: SizedBox(
                    width: double.infinity,
                    child: OutlinedButton(
                      onPressed: band.isScanning
                          ? null
                          : () => context.read<BandController>().startScan(),
                      child: const Text('Rescan'),
                    ),
                  ),
                ),
              ],
            ),
            if (_isBinding)
              Positioned.fill(
                child: ColoredBox(
                  color: AppColors.background.withOpacity(0.72),
                  child: const Center(
                    child: CircularProgressIndicator(color: AppColors.primary),
                  ),
                ),
              ),
          ],
        ),
      ),
    );
  }
}

class _Body extends StatelessWidget {
  const _Body({required this.band, required this.onBind});

  final BandController band;
  final Future<void> Function(DiscoveredBand band) onBind;

  @override
  Widget build(BuildContext context) {
    if (band.isScanning && band.discovered.isEmpty) {
      return const Center(
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            CircularProgressIndicator(color: AppColors.primary),
            SizedBox(height: AppSpacing.md),
            Text(
              'Scanning…',
              style: TextStyle(color: AppColors.muted, fontFamily: AppTypography.family),
            ),
          ],
        ),
      );
    }

    if (band.discovered.isEmpty) {
      return Center(
        child: EmptyState(
          icon: Icons.bluetooth_searching_rounded,
          title: 'No bands found',
          message: 'Make sure your band is charged and nearby, then try again.',
          action: OutlinedButton(
            onPressed: () => context.read<BandController>().startScan(),
            child: const Text('Scan again'),
          ),
        ),
      );
    }

    return ListView.separated(
      padding: const EdgeInsets.fromLTRB(
        AppSpacing.screenMargin,
        0,
        AppSpacing.screenMargin,
        AppSpacing.md,
      ),
      itemCount: band.discovered.length,
      separatorBuilder: (_, __) => const SizedBox(height: AppSpacing.sm),
      itemBuilder: (context, index) {
        final discovered = band.discovered[index];
        return SurfaceCard(
          onTap: () => onBind(discovered),
          child: Row(
            children: [
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      discovered.name,
                      style: AppTypography.bodyLg.copyWith(
                        color: AppColors.onSurface,
                        fontWeight: FontWeight.w600,
                      ),
                      maxLines: 1,
                      overflow: TextOverflow.ellipsis,
                    ),
                    const SizedBox(height: 2),
                    Text(
                      discovered.address,
                      style: AppTypography.bodySm.copyWith(
                        color: AppColors.muted,
                        fontFeatures: const [FontFeature.tabularFigures()],
                      ),
                    ),
                  ],
                ),
              ),
              const SizedBox(width: AppSpacing.sm),
              _SignalBars(bars: discovered.signalBars),
              const SizedBox(width: AppSpacing.sm),
              TextButton(
                onPressed: () => onBind(discovered),
                child: const Text('Bind'),
              ),
            ],
          ),
        );
      },
    );
  }
}

class _SignalBars extends StatelessWidget {
  const _SignalBars({required this.bars});

  final int bars;

  @override
  Widget build(BuildContext context) {
    return Row(
      mainAxisSize: MainAxisSize.min,
      crossAxisAlignment: CrossAxisAlignment.end,
      children: [
        for (var i = 0; i < 4; i++) ...[
          if (i > 0) const SizedBox(width: 2),
          Container(
            width: 3,
            height: 6.0 + i * 3,
            decoration: BoxDecoration(
              color: i < bars ? AppColors.primary : AppColors.surfaceContainerHigh,
              borderRadius: BorderRadius.circular(1),
            ),
          ),
        ],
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
