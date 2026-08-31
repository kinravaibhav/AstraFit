import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../../app/state/settings_controller.dart';
import '../../app/state/social_controller.dart';
import '../../app/theme/tokens.dart';
import '../../data/models/social.dart';
import '../../shared/app_icons.dart';
import '../../shared/format.dart';
import '../../shared/widgets/surfaces.dart';

/// Activity feed: a composer at the top, then every [FeedPost] rendered per
/// its [FeedPostKind]. No AppBar — [HomeShell] hosts tabs bare, so the header
/// is drawn inline and scrolls away with the rest of the content.
class FeedScreen extends StatelessWidget {
  const FeedScreen({super.key});

  @override
  Widget build(BuildContext context) {
    final controller = context.watch<SocialController>();
    final myName = context.watch<SettingsController>().profile.displayName;
    final myInitials = Fmt.initials(myName);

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
                AppSpacing.sm,
              ),
              child: _FeedHeader(),
            ),
            Expanded(
              child: RefreshIndicator(
                onRefresh: controller.refresh,
                color: AppColors.primary,
                backgroundColor: AppColors.surfaceContainerHigh,
                child: ListView(
                  physics: const AlwaysScrollableScrollPhysics(),
                  padding: const EdgeInsets.fromLTRB(
                    AppSpacing.screenMargin,
                    AppSpacing.sm,
                    AppSpacing.screenMargin,
                    AppSpacing.xl,
                  ),
                  children: [
                    _Composer(
                      authorInitials: myInitials,
                      onSubmit: (text) => context.read<SocialController>().post(text),
                    ),
                    const SizedBox(height: AppSpacing.md),
                    if (controller.posts.isEmpty)
                      const EmptyState(
                        icon: Icons.forum_outlined,
                        title: 'No activity yet',
                        message:
                            'Post an update or complete a workout to get the feed started.',
                      )
                    else
                      for (final post in controller.posts) ...[
                        _FeedPostCard(post: post),
                        const SizedBox(height: AppSpacing.md),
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
class _FeedHeader extends StatelessWidget {
  const _FeedHeader();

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
            'Activity Feed',
            style: AppTypography.headlineLgMobile.copyWith(color: AppColors.onSurface),
          ),
        ),
        InitialsAvatar(initials: myInitials, size: 40),
      ],
    );
  }
}

/// Stateful only for the [TextEditingController] lifecycle; posting itself is
/// delegated back to [SocialController] via [onSubmit].
class _Composer extends StatefulWidget {
  const _Composer({required this.authorInitials, required this.onSubmit});

  final String authorInitials;
  final Future<void> Function(String text) onSubmit;

  @override
  State<_Composer> createState() => _ComposerState();
}

class _ComposerState extends State<_Composer> {
  late final TextEditingController _controller;
  bool _hasText = false;

  @override
  void initState() {
    super.initState();
    _controller = TextEditingController()..addListener(_handleTextChanged);
  }

  void _handleTextChanged() {
    final hasText = _controller.text.trim().isNotEmpty;
    if (hasText != _hasText) setState(() => _hasText = hasText);
  }

  @override
  void dispose() {
    _controller.removeListener(_handleTextChanged);
    _controller.dispose();
    super.dispose();
  }

  Future<void> _submit() async {
    final text = _controller.text.trim();
    if (text.isEmpty) return;
    await widget.onSubmit(text);
    _controller.clear();
    setState(() => _hasText = false);
    if (mounted) FocusScope.of(context).unfocus();
  }

  @override
  Widget build(BuildContext context) {
    return SurfaceCard(
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          Row(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              InitialsAvatar(initials: widget.authorInitials, size: 40),
              const SizedBox(width: AppSpacing.sm),
              Expanded(
                child: TextField(
                  controller: _controller,
                  minLines: 1,
                  maxLines: 4,
                  style: AppTypography.bodyMd.copyWith(color: AppColors.onSurface),
                  decoration: const InputDecoration(
                    hintText: 'Log an activity or milestone…',
                    isDense: true,
                  ),
                ),
              ),
            ],
          ),
          const SizedBox(height: AppSpacing.sm),
          Align(
            alignment: Alignment.centerRight,
            child: FilledButton(
              onPressed: _hasText ? _submit : null,
              child: const Text('Post'),
            ),
          ),
        ],
      ),
    );
  }
}

class _FeedPostCard extends StatelessWidget {
  const _FeedPostCard({required this.post});

  final FeedPost post;

  @override
  Widget build(BuildContext context) {
    return SurfaceCard(
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          _AuthorRow(post: post),
          const SizedBox(height: AppSpacing.sm),
          Text(
            post.body,
            style: AppTypography.bodyMd.copyWith(color: AppColors.onSurface),
          ),
          if (post.kind == FeedPostKind.achievement) ...[
            const SizedBox(height: AppSpacing.md),
            _AchievementInset(post: post),
          ],
          if (post.kind == FeedPostKind.workout && post.stats.isNotEmpty) ...[
            const SizedBox(height: AppSpacing.md),
            _StatsRow(stats: post.stats),
          ],
          const SizedBox(height: AppSpacing.md),
          _FooterRow(post: post),
        ],
      ),
    );
  }
}

class _AuthorRow extends StatelessWidget {
  const _AuthorRow({required this.post});

  final FeedPost post;

  void _handleOverflow(BuildContext context) {
    if (!post.authorIsMe) {
      ScaffoldMessenger.of(context)
          .showSnackBar(const SnackBar(content: Text('Coming soon')));
      return;
    }
    showModalBottomSheet<void>(
      context: context,
      builder: (sheetContext) => SafeArea(
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            ListTile(
              leading: const Icon(Icons.delete_outline_rounded, color: AppColors.error),
              title: const Text('Delete post', style: TextStyle(color: AppColors.error)),
              onTap: () {
                Navigator.of(sheetContext).pop();
                context.read<SocialController>().deletePost(post.id);
              },
            ),
          ],
        ),
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    return Row(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        InitialsAvatar(initials: post.authorInitials),
        const SizedBox(width: AppSpacing.sm),
        Expanded(
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Text(
                post.authorName,
                style: AppTypography.bodyMd.copyWith(
                  color: AppColors.onSurface,
                  fontWeight: FontWeight.w600,
                ),
              ),
              Text(
                Fmt.relative(post.createdAt),
                style: AppTypography.bodySm.copyWith(color: AppColors.muted),
              ),
            ],
          ),
        ),
        IconButton(
          icon: const Icon(Icons.more_vert_rounded, color: AppColors.muted),
          visualDensity: VisualDensity.compact,
          onPressed: () => _handleOverflow(context),
        ),
      ],
    );
  }
}

class _AchievementInset extends StatelessWidget {
  const _AchievementInset({required this.post});

  final FeedPost post;

  @override
  Widget build(BuildContext context) {
    final subtitle = post.achievementSubtitle ?? '';
    return Container(
      padding: const EdgeInsets.all(AppSpacing.sm),
      decoration: BoxDecoration(
        color: AppColors.surfaceContainerHigh,
        borderRadius: BorderRadius.circular(AppRadius.md),
      ),
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Container(
            width: 48,
            height: 48,
            alignment: Alignment.center,
            decoration: BoxDecoration(
              color: AppColors.surfaceContainer,
              borderRadius: BorderRadius.circular(AppRadius.base),
              border: Border.all(color: AppColors.outlineVariant),
            ),
            // Model carries no icon key for achievements, so the badge icon
            // mirrors the "Badges" tab in the bottom nav.
            child: const Icon(Icons.military_tech_rounded, color: AppColors.primary),
          ),
          const SizedBox(width: AppSpacing.sm),
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(
                  'ACHIEVEMENT UNLOCKED',
                  style: AppTypography.labelMd.copyWith(color: AppColors.primary),
                ),
                const SizedBox(height: 2),
                Text(
                  post.achievementTitle ?? '',
                  style: AppTypography.bodyLg.copyWith(
                    color: AppColors.onSurface,
                    fontWeight: FontWeight.w600,
                  ),
                ),
                if (subtitle.isNotEmpty)
                  Text(
                    subtitle,
                    style: AppTypography.bodySm.copyWith(color: AppColors.muted),
                  ),
              ],
            ),
          ),
        ],
      ),
    );
  }
}

class _StatsRow extends StatelessWidget {
  const _StatsRow({required this.stats});

  final Map<String, String> stats;

  @override
  Widget build(BuildContext context) {
    final entries = stats.entries.toList();
    return Row(
      children: [
        for (var i = 0; i < entries.length; i++) ...[
          if (i > 0) const SizedBox(width: AppSpacing.sm),
          Expanded(child: _StatTile(label: entries[i].key, value: entries[i].value)),
        ],
      ],
    );
  }
}

class _StatTile extends StatelessWidget {
  const _StatTile({required this.label, required this.value});

  final String label;
  final String value;

  @override
  Widget build(BuildContext context) {
    return Container(
      padding: const EdgeInsets.symmetric(
        horizontal: AppSpacing.sm,
        vertical: AppSpacing.sm,
      ),
      decoration: BoxDecoration(
        color: AppColors.surfaceContainerHigh,
        borderRadius: BorderRadius.circular(AppRadius.base),
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text(
            label.toUpperCase(),
            style: AppTypography.labelMd.copyWith(color: AppColors.muted),
          ),
          const SizedBox(height: 2),
          Text(
            value,
            style: AppTypography.bodyLg.copyWith(
              color: AppColors.primary,
              fontWeight: FontWeight.w700,
            ),
          ),
        ],
      ),
    );
  }
}

class _FooterRow extends StatelessWidget {
  const _FooterRow({required this.post});

  final FeedPost post;

  void _comingSoon(BuildContext context) {
    ScaffoldMessenger.of(context)
        .showSnackBar(const SnackBar(content: Text('Coming soon')));
  }

  @override
  Widget build(BuildContext context) {
    return Row(
      children: [
        _FooterAction(
          icon: post.likedByMe ? Icons.favorite_rounded : Icons.favorite_border_rounded,
          label: Fmt.count(post.likes),
          color: post.likedByMe ? AppColors.primary : AppColors.onSurfaceVariant,
          onTap: () => context.read<SocialController>().toggleLike(post.id),
        ),
        const SizedBox(width: AppSpacing.lg),
        _FooterAction(
          icon: Icons.mode_comment_outlined,
          label: Fmt.count(post.comments),
          color: AppColors.onSurfaceVariant,
          onTap: () => _comingSoon(context),
        ),
        const Spacer(),
        InkWell(
          borderRadius: BorderRadius.circular(AppRadius.base),
          onTap: () => _comingSoon(context),
          child: Padding(
            padding: const EdgeInsets.all(4),
            child: Icon(iconFor('share'), size: 20, color: AppColors.onSurfaceVariant),
          ),
        ),
      ],
    );
  }
}

class _FooterAction extends StatelessWidget {
  const _FooterAction({
    required this.icon,
    required this.label,
    required this.color,
    required this.onTap,
  });

  final IconData icon;
  final String label;
  final Color color;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    return InkWell(
      borderRadius: BorderRadius.circular(AppRadius.base),
      onTap: onTap,
      child: Padding(
        padding: const EdgeInsets.all(4),
        child: Row(
          mainAxisSize: MainAxisSize.min,
          children: [
            Icon(icon, size: 20, color: color),
            const SizedBox(width: 4),
            Text(label, style: AppTypography.bodySm.copyWith(color: color)),
          ],
        ),
      ),
    );
  }
}
