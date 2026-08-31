import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../../app/state/settings_controller.dart';
import '../../app/state/social_controller.dart';
import '../../app/theme/tokens.dart';
import '../../data/models/social.dart';
import '../../shared/app_icons.dart';
import '../../shared/format.dart';
import '../../shared/widgets/progress_ring.dart';
import '../../shared/widgets/surfaces.dart';

/// "Trophy Room" — every badge, grouped by category, with progress toward
/// the ones still locked.
class AchievementsScreen extends StatelessWidget {
  const AchievementsScreen({super.key});

  @override
  Widget build(BuildContext context) {
    final social = context.watch<SocialController>();
    final displayName = context.watch<SettingsController>().profile.displayName;

    return Scaffold(
      backgroundColor: AppColors.background,
      body: SafeArea(
        child: Column(
          children: [
            _Header(initials: _initialsOf(displayName)),
            Expanded(
              child: social.achievements.isEmpty
                  ? const Center(
                      child: EmptyState(
                        icon: Icons.military_tech_outlined,
                        title: 'No Achievements Yet',
                        message:
                            'Sync your band and keep moving — badges will '
                            'appear here as you earn them.',
                      ),
                    )
                  : SingleChildScrollView(
                      padding: const EdgeInsets.only(
                        left: AppSpacing.screenMargin,
                        right: AppSpacing.screenMargin,
                        bottom: AppSpacing.xxl,
                      ),
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          _TrophyHero(earnedCount: social.earnedCount),
                          const SizedBox(height: AppSpacing.lg),
                          Container(height: 1, color: AppColors.outlineVariant),
                          const SizedBox(height: AppSpacing.lg),
                          for (final category in social.populatedCategories)
                            _CategorySection(
                              category: category,
                              achievements: social.inCategory(category),
                            ),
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

/// Custom header row — this tab has no AppBar, so the title/avatar row is
/// hand-built to match the other top-level screens.
class _Header extends StatelessWidget {
  const _Header({required this.initials});

  final String initials;

  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: const EdgeInsets.fromLTRB(
        AppSpacing.screenMargin,
        AppSpacing.md,
        AppSpacing.screenMargin,
        AppSpacing.md,
      ),
      child: Row(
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
              'Achievements',
              style: AppTypography.headlineMd.copyWith(color: AppColors.onSurface),
              maxLines: 1,
              overflow: TextOverflow.ellipsis,
            ),
          ),
          InitialsAvatar(initials: initials),
        ],
      ),
    );
  }
}

class _TrophyHero extends StatelessWidget {
  const _TrophyHero({required this.earnedCount});

  final int earnedCount;

  @override
  Widget build(BuildContext context) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Row(
          crossAxisAlignment: CrossAxisAlignment.end,
          children: [
            Expanded(
              child: Text(
                'Trophy Room',
                style: AppTypography.headlineLg.copyWith(color: AppColors.onSurface),
                maxLines: 1,
                overflow: TextOverflow.ellipsis,
              ),
            ),
            const SizedBox(width: AppSpacing.sm),
            Text(
              '$earnedCount Earned',
              style: AppTypography.bodyLg.copyWith(
                color: AppColors.primary,
                fontWeight: FontWeight.w600,
              ),
            ),
          ],
        ),
        const SizedBox(height: AppSpacing.sm),
        Text(
          'Your journey, immortalized in cyber-bronze. Push harder to unlock the rest.',
          style: AppTypography.bodyMd.copyWith(color: AppColors.onSurfaceVariant),
        ),
      ],
    );
  }
}

class _CategorySection extends StatelessWidget {
  const _CategorySection({required this.category, required this.achievements});

  final AchievementCategory category;
  final List<Achievement> achievements;

  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: const EdgeInsets.only(bottom: AppSpacing.lg),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          SectionLabel(category.label, icon: _iconFor(category)),
          const SizedBox(height: AppSpacing.md),
          GridView.builder(
            shrinkWrap: true,
            physics: const NeverScrollableScrollPhysics(),
            itemCount: achievements.length,
            gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(
              crossAxisCount: 2,
              crossAxisSpacing: AppSpacing.md,
              mainAxisSpacing: AppSpacing.md,
              // Tuned well below the nominal 0.95 from the design spec: at
              // 1.3x text scale on a narrow phone the tile + two lines of
              // text + status pill need more vertical room than a near-square
              // cell provides, so the cards run taller instead of overflowing.
              childAspectRatio: 0.74,
            ),
            itemBuilder: (context, index) => _BadgeCard(achievement: achievements[index]),
          ),
        ],
      ),
    );
  }

  static IconData _iconFor(AchievementCategory category) => switch (category) {
        AchievementCategory.activity => Icons.directions_run_rounded,
        AchievementCategory.recovery => Icons.favorite_border_rounded,
        AchievementCategory.consistency => Icons.calendar_today_outlined,
        AchievementCategory.social => Icons.group_outlined,
      };
}

class _BadgeCard extends StatelessWidget {
  const _BadgeCard({required this.achievement});

  final Achievement achievement;

  @override
  Widget build(BuildContext context) {
    final earned = achievement.isEarned;

    return SurfaceCard(
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.center,
        children: [
          _IconTile(iconKey: achievement.icon, earned: earned),
          const SizedBox(height: AppSpacing.sm),
          Text(
            achievement.title,
            textAlign: TextAlign.center,
            maxLines: 1,
            overflow: TextOverflow.ellipsis,
            style: AppTypography.bodyMd.copyWith(
              color: earned ? AppColors.onSurface : AppColors.muted,
              fontWeight: FontWeight.w600,
            ),
          ),
          const SizedBox(height: AppSpacing.xs),
          Text(
            achievement.requirement,
            textAlign: TextAlign.center,
            maxLines: 1,
            overflow: TextOverflow.ellipsis,
            style: AppTypography.bodySm.copyWith(color: AppColors.muted),
          ),
          const Spacer(),
          const SizedBox(height: AppSpacing.sm),
          if (earned)
            _EarnedPill(date: achievement.earnedAt!)
          else
            SizedBox(
              width: double.infinity,
              child: ProgressBar(progress: achievement.progress, height: 3),
            ),
        ],
      ),
    );
  }
}

class _IconTile extends StatelessWidget {
  const _IconTile({required this.iconKey, required this.earned});

  final String iconKey;
  final bool earned;

  @override
  Widget build(BuildContext context) {
    return Container(
      width: 40,
      height: 40,
      alignment: Alignment.center,
      decoration: BoxDecoration(
        color: earned ? Colors.transparent : AppColors.surfaceContainerHigh,
        borderRadius: BorderRadius.circular(AppRadius.base),
        border: earned ? Border.all(color: AppColors.primary) : null,
        boxShadow: earned
            ? [
                BoxShadow(
                  color: AppColors.primary.withOpacity(0.28),
                  blurRadius: 14,
                ),
              ]
            : null,
      ),
      child: Icon(
        iconFor(iconKey),
        size: 20,
        color: earned ? AppColors.primary : AppColors.outlineVariant,
      ),
    );
  }
}

class _EarnedPill extends StatelessWidget {
  const _EarnedPill({required this.date});

  final DateTime date;

  @override
  Widget build(BuildContext context) {
    return Container(
      padding: const EdgeInsets.symmetric(horizontal: AppSpacing.sm, vertical: 4),
      decoration: BoxDecoration(
        color: AppColors.primary.withOpacity(0.14),
        borderRadius: BorderRadius.circular(AppRadius.md),
      ),
      child: Text(
        'Earned ${Fmt.dayMonth(date)}',
        style: AppTypography.labelMd.copyWith(color: AppColors.primary),
      ),
    );
  }
}

/// Mirrors the private helper in `SocialRepository` — kept local since that
/// one isn't exposed for reuse.
String _initialsOf(String name) {
  final parts = name.trim().split(RegExp(r'\s+')).where((p) => p.isNotEmpty).toList();
  if (parts.isEmpty) return '?';
  if (parts.length == 1) return parts.first.substring(0, 1).toUpperCase();
  return (parts.first.substring(0, 1) + parts.last.substring(0, 1)).toUpperCase();
}
