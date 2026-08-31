import 'package:flutter/material.dart';

import '../features/achievements/achievements_screen.dart';
import '../features/dashboard/dashboard_screen.dart';
import '../features/feed/feed_screen.dart';
import '../features/leaderboard/leaderboard_screen.dart';
import '../features/settings/settings_screen.dart';
import 'theme/tokens.dart';

/// Five-tab shell matching the designs' bottom navigation.
///
/// Tabs are kept alive with an [IndexedStack] so scroll position and in-flight
/// state survive switching — the dashboard in particular is expensive to
/// rebuild and re-animate.
class HomeShell extends StatefulWidget {
  const HomeShell({super.key});

  @override
  State<HomeShell> createState() => _HomeShellState();
}

class _HomeShellState extends State<HomeShell> {
  int _index = 0;

  static const _tabs = <_TabSpec>[
    _TabSpec('Home', Icons.dashboard_outlined, Icons.dashboard_rounded),
    _TabSpec('Feed', Icons.explore_outlined, Icons.explore_rounded),
    _TabSpec('Badges', Icons.military_tech_outlined, Icons.military_tech_rounded),
    _TabSpec('Social', Icons.bar_chart_outlined, Icons.bar_chart_rounded),
    _TabSpec('Settings', Icons.settings_outlined, Icons.settings_rounded),
  ];

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: AppColors.background,
      body: IndexedStack(
        index: _index,
        children: const [
          DashboardScreen(),
          FeedScreen(),
          AchievementsScreen(),
          LeaderboardScreen(),
          SettingsScreen(),
        ],
      ),
      bottomNavigationBar: Container(
        decoration: const BoxDecoration(
          color: AppColors.surfaceContainerLowest,
          border: Border(
            top: BorderSide(color: AppColors.surfaceContainerHigh, width: 1),
          ),
        ),
        child: SafeArea(
          top: false,
          child: SizedBox(
            height: 64,
            child: Row(
              children: [
                for (var i = 0; i < _tabs.length; i++)
                  Expanded(
                    child: _TabButton(
                      spec: _tabs[i],
                      selected: i == _index,
                      onTap: () => setState(() => _index = i),
                    ),
                  ),
              ],
            ),
          ),
        ),
      ),
    );
  }
}

class _TabSpec {
  const _TabSpec(this.label, this.icon, this.activeIcon);

  final String label;
  final IconData icon;
  final IconData activeIcon;
}

class _TabButton extends StatelessWidget {
  const _TabButton({
    required this.spec,
    required this.selected,
    required this.onTap,
  });

  final _TabSpec spec;
  final bool selected;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final color = selected ? AppColors.primary : AppColors.onSurface;
    return InkWell(
      onTap: onTap,
      child: Column(
        mainAxisAlignment: MainAxisAlignment.center,
        children: [
          Icon(selected ? spec.activeIcon : spec.icon, size: 22, color: color),
          const SizedBox(height: 4),
          Text(
            spec.label,
            style: AppTypography.bodySm.copyWith(
              color: color,
              fontSize: 12,
              fontWeight: selected ? FontWeight.w600 : FontWeight.w400,
            ),
          ),
        ],
      ),
    );
  }
}
