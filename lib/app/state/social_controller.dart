import 'package:flutter/foundation.dart';

import '../../data/models/health.dart';
import '../../data/models/social.dart';
import '../../data/repositories/achievements_repository.dart';
import '../../data/repositories/metrics_repository.dart';
import '../../data/repositories/settings_repository.dart';
import '../../data/repositories/social_repository.dart';

/// Feed, leaderboard and badges.
///
/// Badge progress is recomputed from stored metrics on every [refresh], so a
/// sync that backfills a week of data immediately unlocks anything it earned.
class SocialController extends ChangeNotifier {
  SocialController({
    required SocialRepository social,
    required AchievementsRepository achievements,
    required MetricsRepository metrics,
    required SettingsRepository settings,
  })  : _social = social,
        _achievements = achievements,
        _metrics = metrics,
        _settings = settings;

  final SocialRepository _social;
  final AchievementsRepository _achievements;
  final MetricsRepository _metrics;
  final SettingsRepository _settings;

  List<FeedPost> _posts = const [];
  AchievementUpdate _badges =
      const AchievementUpdate(all: [], newlyEarned: []);
  LeaderboardRange _range = LeaderboardRange.day;
  List<LeaderboardEntry> _leaderboard = const [];
  int _leaderboardVisible = 6;

  List<FeedPost> get posts => _posts;
  List<Achievement> get achievements => _badges.all;
  int get earnedCount => _badges.earnedCount;
  LeaderboardRange get range => _range;
  List<LeaderboardEntry> get leaderboard => _leaderboard;

  /// The leaderboard reveals rows progressively via "Load more".
  List<LeaderboardEntry> get visibleLeaderboard =>
      _leaderboard.take(_leaderboardVisible).toList();

  bool get hasMoreLeaderboard => _leaderboardVisible < _leaderboard.length;

  List<Achievement> inCategory(AchievementCategory category) =>
      _badges.inCategory(category);

  /// Categories that actually contain badges, in display order.
  List<AchievementCategory> get populatedCategories => AchievementCategory.values
      .where((c) => _badges.inCategory(c).isNotEmpty)
      .toList();

  Future<void> load() async {
    await _social.ensureSeeded();
    await refresh();
  }

  Future<void> refresh() async {
    _posts = _social.posts();
    _badges = await _achievements.refresh(_settings.goals());
    _rebuildLeaderboard();
    notifyListeners();
  }

  /// Auto-posts any badge earned since the last refresh, so the feed reflects
  /// real accomplishments rather than staying empty.
  Future<void> announceNewBadges() async {
    if (_badges.newlyEarned.isEmpty) return;
    final name = _settings.profile().displayName;
    for (final badge in _badges.newlyEarned) {
      await _social.addAchievementPost(badge, name);
    }
    _posts = _social.posts();
    notifyListeners();
  }

  void setRange(LeaderboardRange range) {
    _range = range;
    _leaderboardVisible = 6;
    _rebuildLeaderboard();
    notifyListeners();
  }

  void showMoreLeaderboard() {
    _leaderboardVisible =
        (_leaderboardVisible + 6).clamp(0, _leaderboard.length).toInt();
    notifyListeners();
  }

  Future<void> post(String body) async {
    if (body.trim().isEmpty) return;
    await _social.addTextPost(body, _settings.profile().displayName);
    await _achievements.grant('first_post');
    await refresh();
  }

  Future<void> shareWorkout(WorkoutRecord workout, {String? note}) async {
    await _social.addWorkoutPost(
      workout,
      _settings.profile().displayName,
      note: note,
    );
    await _achievements.grant('first_post');
    await refresh();
  }

  Future<void> toggleLike(String postId) async {
    await _social.toggleLike(postId);
    _posts = _social.posts();
    notifyListeners();
  }

  Future<void> deletePost(String postId) async {
    await _social.deletePost(postId);
    _posts = _social.posts();
    notifyListeners();
  }

  void _rebuildLeaderboard() {
    _leaderboard = _social.leaderboard(
      range: _range,
      days: _metrics.denseSeries(365).reversed.toList(),
      displayName: _settings.profile().displayName,
    );
  }
}
