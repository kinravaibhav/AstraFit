/// Categories mirror the section headers in the Achievements design.
enum AchievementCategory { activity, recovery, consistency, social }

extension AchievementCategoryX on AchievementCategory {
  String get label => switch (this) {
        AchievementCategory.activity => 'Activity',
        AchievementCategory.recovery => 'Recovery & HRV',
        AchievementCategory.consistency => 'Consistency',
        AchievementCategory.social => 'Social',
      };
}

/// A badge definition plus the user's progress toward it.
///
/// [progress] is 0..1 and is recomputed from stored metrics on every sync —
/// only [earnedAt] is persisted, so changing a threshold never leaves a stale
/// badge behind.
class Achievement {
  const Achievement({
    required this.id,
    required this.title,
    required this.requirement,
    required this.category,
    required this.icon,
    this.progress = 0,
    this.earnedAt,
  });

  final String id;
  final String title;
  final String requirement;
  final AchievementCategory category;

  /// Icon key resolved by the UI to a Material icon.
  final String icon;

  final double progress;
  final DateTime? earnedAt;

  bool get isEarned => earnedAt != null;

  Achievement copyWith({double? progress, DateTime? earnedAt}) => Achievement(
        id: id,
        title: title,
        requirement: requirement,
        category: category,
        icon: icon,
        progress: progress ?? this.progress,
        earnedAt: earnedAt ?? this.earnedAt,
      );
}

enum FeedPostKind { text, achievement, workout }

/// A feed entry. Seeded entries ship with the app; the user's own posts are
/// appended locally and persisted.
class FeedPost {
  const FeedPost({
    required this.id,
    required this.authorName,
    required this.createdAt,
    required this.body,
    this.kind = FeedPostKind.text,
    this.authorInitials = '',
    this.authorIsMe = false,
    this.achievementTitle,
    this.achievementSubtitle,
    this.stats = const <String, String>{},
    this.likes = 0,
    this.comments = 0,
    this.likedByMe = false,
  });

  final String id;
  final String authorName;
  final DateTime createdAt;
  final String body;
  final FeedPostKind kind;
  final String authorInitials;
  final bool authorIsMe;

  final String? achievementTitle;
  final String? achievementSubtitle;

  /// Ordered label → value pairs rendered as the stat strip (distance, pace…).
  final Map<String, String> stats;

  final int likes;
  final int comments;
  final bool likedByMe;

  FeedPost copyWith({int? likes, bool? likedByMe, int? comments}) => FeedPost(
        id: id,
        authorName: authorName,
        createdAt: createdAt,
        body: body,
        kind: kind,
        authorInitials: authorInitials,
        authorIsMe: authorIsMe,
        achievementTitle: achievementTitle,
        achievementSubtitle: achievementSubtitle,
        stats: stats,
        likes: likes ?? this.likes,
        comments: comments ?? this.comments,
        likedByMe: likedByMe ?? this.likedByMe,
      );

  Map<String, dynamic> toJson() => {
        'id': id,
        'authorName': authorName,
        'createdAt': createdAt.millisecondsSinceEpoch,
        'body': body,
        'kind': kind.index,
        'authorInitials': authorInitials,
        'authorIsMe': authorIsMe,
        'achievementTitle': achievementTitle,
        'achievementSubtitle': achievementSubtitle,
        'stats': stats,
        'likes': likes,
        'comments': comments,
        'likedByMe': likedByMe,
      };

  factory FeedPost.fromJson(Map<String, dynamic> json) => FeedPost(
        id: json['id'] as String,
        authorName: json['authorName'] as String? ?? 'Someone',
        createdAt: DateTime.fromMillisecondsSinceEpoch(
          (json['createdAt'] as num?)?.toInt() ??
              DateTime.now().millisecondsSinceEpoch,
        ),
        body: json['body'] as String? ?? '',
        kind: FeedPostKind.values[(json['kind'] as num?)
                ?.toInt()
                .clamp(0, FeedPostKind.values.length - 1)
                .toInt() ??
            0],
        authorInitials: json['authorInitials'] as String? ?? '',
        authorIsMe: json['authorIsMe'] as bool? ?? false,
        achievementTitle: json['achievementTitle'] as String?,
        achievementSubtitle: json['achievementSubtitle'] as String?,
        stats: ((json['stats'] as Map<dynamic, dynamic>?) ?? const {})
            .map((k, v) => MapEntry(k.toString(), v.toString())),
        likes: (json['likes'] as num?)?.toInt() ?? 0,
        comments: (json['comments'] as num?)?.toInt() ?? 0,
        likedByMe: json['likedByMe'] as bool? ?? false,
      );
}

enum LeaderboardRange { day, week, month, year, allTime }

extension LeaderboardRangeX on LeaderboardRange {
  String get label => switch (this) {
        LeaderboardRange.day => 'Day',
        LeaderboardRange.week => 'Week',
        LeaderboardRange.month => 'Month',
        LeaderboardRange.year => 'Year',
        LeaderboardRange.allTime => 'All-Time',
      };
}

class LeaderboardEntry {
  const LeaderboardEntry({
    required this.rank,
    required this.name,
    required this.score,
    this.tier,
    this.initials = '',
    this.isMe = false,
  });

  final int rank;
  final String name;
  final int score;
  final String? tier;
  final String initials;
  final bool isMe;

  LeaderboardEntry copyWith({int? rank, int? score}) => LeaderboardEntry(
        rank: rank ?? this.rank,
        name: name,
        score: score ?? this.score,
        tier: tier,
        initials: initials,
        isMe: isMe,
      );
}
