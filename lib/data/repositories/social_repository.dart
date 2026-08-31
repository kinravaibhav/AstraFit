import '../local/key_value_store.dart';
import '../models/health.dart';
import '../models/social.dart';

/// Feed and leaderboard.
///
/// There is no backend: the other athletes are seeded fixtures that ship with
/// the app, while the user's own posts, likes and score are computed from real
/// synced metrics and persisted locally. The seed is installed once so the
/// user's interactions with it survive restarts.
class SocialRepository {
  SocialRepository(this._store);

  final KeyValueStore _store;

  Future<void> ensureSeeded() async {
    if (_store.getBool(StorageKeys.seedInstalled) == true) return;
    await _store.setJsonList(
      StorageKeys.feedPosts,
      _seedPosts().map((p) => p.toJson()).toList(),
    );
    await _store.setBool(StorageKeys.seedInstalled, true);
  }

  List<FeedPost> posts() {
    final list = _store
        .getJsonList(StorageKeys.feedPosts)
        .map((e) {
          try {
            return FeedPost.fromJson(
              (e as Map).map((k, v) => MapEntry(k.toString(), v)),
            );
          } catch (_) {
            return null;
          }
        })
        .whereType<FeedPost>()
        .toList()
      ..sort((a, b) => b.createdAt.compareTo(a.createdAt));
    return list;
  }

  Future<void> _save(List<FeedPost> posts) => _store.setJsonList(
        StorageKeys.feedPosts,
        posts.map((p) => p.toJson()).toList(),
      );

  Future<FeedPost> addTextPost(String body, String authorName) async {
    final post = FeedPost(
      id: 'me-${DateTime.now().microsecondsSinceEpoch}',
      authorName: authorName,
      createdAt: DateTime.now(),
      body: body.trim(),
      authorIsMe: true,
      authorInitials: _initials(authorName),
    );
    await _save([post, ...posts()]);
    return post;
  }

  Future<FeedPost> addWorkoutPost(
    WorkoutRecord workout,
    String authorName, {
    String? note,
  }) async {
    final stats = <String, String>{
      if (workout.distanceMeters > 0)
        'DISTANCE': '${(workout.distanceMeters / 1000).toStringAsFixed(1)}km',
      'TIME': _duration(workout.duration),
      if (workout.averageHeartRate != null)
        'HR AVG': '${workout.averageHeartRate}bpm',
    };
    final post = FeedPost(
      id: 'me-workout-${workout.id}',
      authorName: authorName,
      createdAt: DateTime.now(),
      body: note?.trim().isNotEmpty == true
          ? note!.trim()
          : '${workoutTypeLabel(workout.typeCode)} logged.',
      kind: FeedPostKind.workout,
      authorIsMe: true,
      authorInitials: _initials(authorName),
      stats: stats,
    );
    await _save([post, ...posts().where((p) => p.id != post.id)]);
    return post;
  }

  Future<FeedPost> addAchievementPost(
    Achievement achievement,
    String authorName,
  ) async {
    final post = FeedPost(
      id: 'me-badge-${achievement.id}',
      authorName: authorName,
      createdAt: DateTime.now(),
      body: 'Unlocked a new badge.',
      kind: FeedPostKind.achievement,
      authorIsMe: true,
      authorInitials: _initials(authorName),
      achievementTitle: achievement.title,
      achievementSubtitle: achievement.requirement,
    );
    await _save([post, ...posts().where((p) => p.id != post.id)]);
    return post;
  }

  Future<void> toggleLike(String postId) async {
    final all = posts();
    final index = all.indexWhere((p) => p.id == postId);
    if (index == -1) return;
    final post = all[index];
    all[index] = post.copyWith(
      likedByMe: !post.likedByMe,
      likes: post.likedByMe ? post.likes - 1 : post.likes + 1,
    );
    await _save(all);
  }

  Future<void> deletePost(String postId) async {
    await _save(posts().where((p) => p.id != postId).toList());
  }

  /// Builds the leaderboard by dropping the user's real score into the seeded
  /// field and re-ranking. The rivals are fixed, so movement in the table is
  /// entirely driven by the user's own activity.
  List<LeaderboardEntry> leaderboard({
    required LeaderboardRange range,
    required List<DailyMetrics> days,
    required String displayName,
  }) {
    final myScore = _scoreFor(range, days);
    final entries = <LeaderboardEntry>[
      ..._rivals(range),
      LeaderboardEntry(
        rank: 0,
        name: 'You',
        score: myScore,
        initials: _initials(displayName),
        isMe: true,
      ),
    ]..sort((a, b) => b.score.compareTo(a.score));

    return [
      for (var i = 0; i < entries.length; i++) entries[i].copyWith(rank: i + 1),
    ];
  }

  /// Score is steps plus an activity bonus — a single number that is fair to
  /// compare across people with different goals.
  int _scoreFor(LeaderboardRange range, List<DailyMetrics> days) {
    final window = switch (range) {
      LeaderboardRange.day => 1,
      LeaderboardRange.week => 7,
      LeaderboardRange.month => 30,
      LeaderboardRange.year => 365,
      LeaderboardRange.allTime => days.length,
    };
    final slice = days.take(window);
    var score = 0;
    for (final day in slice) {
      score += day.steps + (day.activeMinutes * 20);
    }
    return score;
  }

  List<LeaderboardEntry> _rivals(LeaderboardRange range) {
    // Rival totals scale with the window so the table stays plausible when the
    // user switches range.
    final multiplier = switch (range) {
      LeaderboardRange.day => 1,
      LeaderboardRange.week => 6,
      LeaderboardRange.month => 26,
      LeaderboardRange.year => 300,
      LeaderboardRange.allTime => 640,
    };
    const base = [
      ('Marcus Vance', 12450, 'Elite Tier'),
      ('Sarah Jenkins', 11200, null),
      ('David Chen', 10850, null),
      ('Elena Rostova', 9940, null),
      ('James Doe', 9100, null),
      ('Priya Nair', 8760, null),
      ('Tom Alvarez', 8320, null),
    ];
    return [
      for (final (name, score, tier) in base)
        LeaderboardEntry(
          rank: 0,
          name: name,
          score: score * multiplier,
          tier: tier,
          initials: _initials(name),
        ),
    ];
  }

  List<FeedPost> _seedPosts() {
    final now = DateTime.now();
    return [
      FeedPost(
        id: 'seed-1',
        authorName: 'Elena Rostova',
        authorInitials: 'ER',
        createdAt: now.subtract(const Duration(hours: 2)),
        body: 'Finally hit my recovery metrics for the week. '
            'The new protocol is paying off.',
        kind: FeedPostKind.achievement,
        achievementTitle: 'Sleep Master',
        achievementSubtitle: '7 consecutive days of 90%+ sleep score',
        likes: 24,
        comments: 3,
      ),
      FeedPost(
        id: 'seed-2',
        authorName: 'Marcus Vance',
        authorInitials: 'MV',
        createdAt: now.subtract(const Duration(hours: 5)),
        body: 'Pushing the threshold today. Felt heavy but got it done.',
        kind: FeedPostKind.workout,
        stats: {
          'DISTANCE': '12.4km',
          'PACE': '4:30/km',
          'HR AVG': '165bpm',
        },
        likes: 18,
        comments: 5,
      ),
      FeedPost(
        id: 'seed-3',
        authorName: 'David Chen',
        authorInitials: 'DC',
        createdAt: now.subtract(const Duration(hours: 11)),
        body: 'Deload week. Sleeping nine hours and not apologising for it.',
        likes: 11,
        comments: 1,
      ),
    ];
  }

  static String _initials(String name) {
    final parts =
        name.trim().split(RegExp(r'\s+')).where((p) => p.isNotEmpty).toList();
    if (parts.isEmpty) return '?';
    if (parts.length == 1) {
      return parts.first.substring(0, 1).toUpperCase();
    }
    return (parts.first.substring(0, 1) + parts.last.substring(0, 1))
        .toUpperCase();
  }

  static String _duration(Duration d) {
    final h = d.inHours;
    final m = d.inMinutes.remainder(60);
    return h > 0 ? '${h}h ${m}m' : '${m}m';
  }
}
