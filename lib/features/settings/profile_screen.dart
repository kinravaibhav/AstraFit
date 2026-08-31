import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../../app/state/settings_controller.dart';
import '../../app/theme/tokens.dart';
import '../../data/models/profile.dart';
import '../../shared/format.dart';
import '../../shared/widgets/surfaces.dart';

/// Edits `UserProfile`. Every field saves live via `updateProfile` so the
/// screen never needs its own dirty/save state.
class ProfileScreen extends StatefulWidget {
  const ProfileScreen({super.key});

  @override
  State<ProfileScreen> createState() => _ProfileScreenState();
}

class _ProfileScreenState extends State<ProfileScreen> {
  late UserProfile _profile;
  late final TextEditingController _nameController;

  @override
  void initState() {
    super.initState();
    _profile = context.read<SettingsController>().profile;
    _nameController = TextEditingController(text: _profile.displayName);
  }

  @override
  void dispose() {
    _nameController.dispose();
    super.dispose();
  }

  void _save(UserProfile next) {
    setState(() => _profile = next);
    context.read<SettingsController>().updateProfile(next);
  }

  Future<void> _pickBirthday() async {
    final now = DateTime.now();
    final picked = await showDatePicker(
      context: context,
      initialDate: _profile.birthday ?? DateTime(now.year - 30, now.month, now.day),
      firstDate: DateTime(now.year - 100),
      lastDate: now,
    );
    if (picked != null) _save(_profile.copyWith(birthday: picked));
  }

  static const _inset = EdgeInsets.symmetric(horizontal: AppSpacing.screenMargin);

  @override
  Widget build(BuildContext context) {
    final birthday = _profile.birthday;

    return Scaffold(
      backgroundColor: AppColors.background,
      appBar: AppBar(title: const Text('Profile')),
      body: SafeArea(
        // SegmentedChips carries its own horizontal inset (it self-scrolls
        // edge-to-edge), so the vertical padding lives on the ListView and
        // every other block gets `_inset` applied individually instead of
        // wrapping the whole column and double-indenting the chips.
        child: ListView(
          padding: const EdgeInsets.symmetric(vertical: AppSpacing.md),
          children: [
            Padding(
              padding: _inset,
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  const SectionLabel('Name'),
                  const SizedBox(height: AppSpacing.sm),
                  TextField(
                    controller: _nameController,
                    style: AppTypography.bodyMd.copyWith(color: AppColors.onSurface),
                    decoration: const InputDecoration(hintText: 'Your name'),
                    onSubmitted: (value) {
                      final trimmed = value.trim();
                      if (trimmed.isNotEmpty) _save(_profile.copyWith(displayName: trimmed));
                    },
                    onEditingComplete: () {
                      final trimmed = _nameController.text.trim();
                      if (trimmed.isNotEmpty) _save(_profile.copyWith(displayName: trimmed));
                      FocusScope.of(context).unfocus();
                    },
                  ),
                  const SizedBox(height: AppSpacing.lg),
                  const SectionLabel('Gender'),
                  const SizedBox(height: AppSpacing.sm),
                ],
              ),
            ),
            SegmentedChips<Gender>(
              values: Gender.values,
              labelOf: (g) => switch (g) {
                Gender.male => 'Male',
                Gender.female => 'Female',
                Gender.other => 'Other',
              },
              selected: _profile.gender,
              onChanged: (g) => _save(_profile.copyWith(gender: g)),
            ),
            Padding(
              padding: _inset,
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  const SizedBox(height: AppSpacing.lg),
                  const SectionLabel('Birthday'),
                  const SizedBox(height: AppSpacing.sm),
                  SurfaceCard(
                    onTap: _pickBirthday,
                    child: Row(
                      children: [
                        const Icon(Icons.cake_outlined,
                            size: 20, color: AppColors.onSurfaceVariant),
                        const SizedBox(width: AppSpacing.sm),
                        Expanded(
                          child: Text(
                            birthday == null
                                ? 'Not set'
                                : '${Fmt.dayMonth(birthday)} ${birthday.year}',
                            style:
                                AppTypography.bodyMd.copyWith(color: AppColors.onSurface),
                          ),
                        ),
                        const Icon(Icons.chevron_right_rounded, color: AppColors.muted),
                      ],
                    ),
                  ),
                  const SizedBox(height: AppSpacing.lg),
                  SectionLabel(
                    'Height',
                    trailing: Text(
                      '${_profile.heightCm} cm',
                      style: AppTypography.bodyMd.copyWith(
                        color: AppColors.primary,
                        fontWeight: FontWeight.w700,
                      ),
                    ),
                  ),
                  Slider(
                    value: _profile.heightCm.toDouble().clamp(120, 220).toDouble(),
                    min: 120,
                    max: 220,
                    divisions: 100,
                    activeColor: AppColors.primary,
                    inactiveColor: AppColors.track,
                    label: '${_profile.heightCm} cm',
                    onChanged: (v) => _save(_profile.copyWith(heightCm: v.round())),
                  ),
                  const SizedBox(height: AppSpacing.sm),
                  SectionLabel(
                    'Weight',
                    trailing: Text(
                      '${_profile.weightKg} kg',
                      style: AppTypography.bodyMd.copyWith(
                        color: AppColors.primary,
                        fontWeight: FontWeight.w700,
                      ),
                    ),
                  ),
                  Slider(
                    value: _profile.weightKg.toDouble().clamp(30, 200).toDouble(),
                    min: 30,
                    max: 200,
                    divisions: 170,
                    activeColor: AppColors.primary,
                    inactiveColor: AppColors.track,
                    label: '${_profile.weightKg} kg',
                    onChanged: (v) => _save(_profile.copyWith(weightKg: v.round())),
                  ),
                  const SizedBox(height: AppSpacing.lg),
                  const SectionLabel('Length unit'),
                  const SizedBox(height: AppSpacing.sm),
                ],
              ),
            ),
            SegmentedChips<LengthUnit>(
              values: LengthUnit.values,
              labelOf: (u) => u == LengthUnit.metric ? 'Metric' : 'Imperial',
              selected: _profile.lengthUnit,
              onChanged: (u) => _save(_profile.copyWith(lengthUnit: u)),
            ),
            Padding(
              padding: _inset,
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  const SizedBox(height: AppSpacing.lg),
                  const SectionLabel('Temperature unit'),
                  const SizedBox(height: AppSpacing.sm),
                ],
              ),
            ),
            SegmentedChips<TemperatureUnit>(
              values: TemperatureUnit.values,
              labelOf: (u) => u == TemperatureUnit.celsius ? '°C' : '°F',
              selected: _profile.temperatureUnit,
              onChanged: (u) => _save(_profile.copyWith(temperatureUnit: u)),
            ),
            Padding(
              padding: const EdgeInsets.fromLTRB(
                AppSpacing.screenMargin,
                AppSpacing.xl,
                AppSpacing.screenMargin,
                0,
              ),
              child: Text(
                'These values are pushed to your band so its calorie and distance '
                'maths matches the app.',
                style: AppTypography.bodySm.copyWith(color: AppColors.muted),
              ),
            ),
          ],
        ),
      ),
    );
  }
}
