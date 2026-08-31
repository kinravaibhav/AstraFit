import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../../app/state/settings_controller.dart';
import '../../app/state/social_controller.dart';
import '../../app/theme/tokens.dart';
import '../../data/models/social.dart';
import '../../shared/format.dart';
import '../../shared/widgets/surfaces.dart';

/// Ranked leaderboard for the active [LeaderboardRange]. No AppBar — the
/// header is drawn inline the same way [FeedScreen] does.
class LeaderboardScreen extends StatelessWidget {
  const LeaderboardScreen({super.key});

  @override
  Widget build(BuildContext context) {
    final controller = context.watch<SocialController>();

    return ColoredBox(
      color: AppColors.background,
      child: SafeArea(
        child: Column(
          children: [
            const Padding(
              padding: EdgeInsets.fromLTRB(
                AppSpacing.screenMargin,
                AppSpacing.md,
                AppSpacing.screenMargin,
                AppSpacing.md,
              ),
              child: _LeaderboardHeader(),
            ),
            Padding(
              padding: const EdgeInsets.only(bottom: AppSpacing.md),
              child: SegmentedChips<LeaderboardRange>(
                values: LeaderboardRange.values,
                labelOf: (range) => range.label,
                selected: controller.range,
                onChanged: controller.setRange,
              ),
            ),
            Expanded(
              child: SingleChildScrollView(
                padding: const EdgeInsets.fromLTRB(
                  AppSpacing.screenMargin,
                  0,
                  AppSpacing.screenMargin,
                  AppSpacing.xl,
                ),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    if (controller.visibleLeaderboard.isEmpty)
                      const EmptyState(
                        icon: Icons.leaderboard_outlined,
                        title: 'No rankings yet',
                        message: 'Log activity to appear on the leaderboard.',
                      )
                    else
                      _LeaderboardCard(entries: controller.visibleLeaderboard),
                    if (controller.hasMoreLeaderboard) ...[
                      const SizedBox(height: AppSpacing.md),
                      _LoadMoreButton(onTap: controller.showMoreLeaderboard),
                    ],
                  ],
                ),
              ),
            ),
          ],
        ),
      ),
    );
  }
}

/// Logo mark + title + the current user's avatar.
class _LeaderboardHeader extends StatelessWidget {
  const _LeaderboardHeader();

  @override
  Widget build(BuildContext context) {
    final myInitials = Fmt.initials(context.watch<SettingsController>().profile.displayName);
    return Row(
      children: [
        Container(
          width: 36,
          height: 36,
          alignment: Alignment.center,
          decoration: BoxDecoration(
            color: AppColors.primary.withOpacity(0.16),
            borderRadius: BorderRadius.circular(AppRadius.base),
            border: Border.all(color: AppColors.outlineVariant),
          ),
          child: const Icon(Icons.bolt_rounded, size: 20, color: AppColors.primary),
        ),
        const SizedBox(width: AppSpacing.sm),
        Expanded(
          child: Text(
            'Leaderboard',
            style: AppTypography.headlineLgMobile.copyWith(color: AppColors.onSurface),
          ),
        ),
        InitialsAvatar(initials: myInitials, size: 40),
      ],
    );
  }
}

class _LeaderboardCard extends StatelessWidget {
  const _LeaderboardCard({required this.entries});

  final List<LeaderboardEntry> entries;

  @override
  Widget build(BuildContext context) {
    return SurfaceCard(
      padding: const EdgeInsets.all(AppSpacing.sm),
      child: Column(
        children: [
          for (var i = 0; i < entries.length; i++) ...[
            _LeaderboardRow(entry: entries[i]),
            // The design separates the top-3 podium from the rest with a
            // divider — only meaningful once there's a "rest" to separate.
            if (i == 2 && entries.length > 3) ...[
              const SizedBox(height: AppSpacing.xs),
              const Divider(),
              const SizedBox(height: AppSpacing.xs),
            ] else if (i != entries.length - 1)
              const SizedBox(height: AppSpacing.xs),
          ],
        ],
      ),
    );
  }
}

class _LeaderboardRow extends StatelessWidget {
  const _LeaderboardRow({required this.entry});

  final LeaderboardEntry entry;

  @override
  Widget build(BuildContext context) {
    final isTop3 = entry.rank <= 3;
    final isFirst = entry.rank == 1;
    // Rank 1 gets a raised tone + copper accent bar; "You" is called out with
    // the same raised tone regardless of rank.
    final background =
        entry.isMe || isFirst ? AppColors.surfaceContainerHigh : Colors.transparent;

    return Container(
      decoration: BoxDecoration(
        color: background,
        borderRadius: BorderRadius.circular(AppRadius.base),
      ),
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          Container(width: 3, color: isFirst ? AppColors.primary : Colors.transparent),
          Expanded(
            child: Padding(
              padding: const EdgeInsets.symmetric(
                horizontal: AppSpacing.sm,
                vertical: AppSpacing.sm,
              ),
              child: Row(
                children: [
                  SizedBox(
                    width: 24,
                    child: Text(
                      '${entry.rank}',
                      style: AppTypography.bodyMd.copyWith(
                        color: isTop3 ? AppColors.primary : AppColors.muted,
                        fontWeight: FontWeight.w600,
                      ),
                    ),
                  ),
                  const SizedBox(width: AppSpacing.sm),
                  InitialsAvatar(initials: entry.initials, size: 40),
                  const SizedBox(width: AppSpacing.sm),
                  Expanded(
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Text(
                          entry.name,
                          style: AppTypography.bodyMd.copyWith(
                            color: AppColors.onSurface,
                            fontWeight: FontWeight.w600,
                          ),
                        ),
                        if (entry.tier != null)
                          Text(
                            entry.tier!,
                            style: AppTypography.bodySm.copyWith(color: AppColors.primary),
                          ),
                      ],
                    ),
                  ),
                  Text(
                    Fmt.count(entry.score),
                    style: AppTypography.bodyMd.copyWith(
                      color: AppColors.onSurface,
                      fontWeight: FontWeight.w600,
                    ),
                  ),
                ],
              ),
            ),
          ),
        ],
      ),
    );
  }
}

class _LoadMoreButton extends StatelessWidget {
  const _LoadMoreButton({required this.onTap});

  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    return SizedBox(
      width: double.infinity,
      child: OutlinedButton(
        onPressed: onTap,
        child: Row(
          mainAxisAlignment: MainAxisAlignment.center,
          children: [
            Text('LOAD MORE', style: AppTypography.labelLg.copyWith(color: AppColors.onSurface)),
            const SizedBox(width: AppSpacing.xs),
            const Icon(Icons.keyboard_arrow_down_rounded, size: 18, color: AppColors.onSurface),
          ],
        ),
      ),
    );
  }
}
