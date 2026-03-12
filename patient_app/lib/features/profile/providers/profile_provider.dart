import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:patient_app/core/network/api/profile_api.dart';
import '../models/profile.dart';
import '../models/user_settings.dart';

/// 个人中心API提供�?final profileApiProvider = Provider<ProfileApi>((ref) {
  return ProfileApi();
});

/// 个人信息状�?class ProfileState {
  final Profile? profile;
  final bool isLoading;
  final String? error;

  const ProfileState({
    this.profile,
    this.isLoading = false,
    this.error,
  });

  ProfileState copyWith({
    Profile? profile,
    bool? isLoading,
    String? error,
  }) {
    return ProfileState(
      profile: profile ?? this.profile,
      isLoading: isLoading ?? this.isLoading,
      error: error,
    );
  }

  T when<T>({
    required T Function() loading,
    required T Function(ProfileState state) data,
    required T Function(String error, StackTrace stack) error,
  }) {
    if (isLoading) {
      return loading();
    } else if (this.error != null) {
      return error(this.error!, StackTrace.empty);
    } else {
      return data(this);
    }
  }
}

/// 个人信息Notifier
class ProfileNotifier extends StateNotifier<ProfileState> {
  final ProfileApi _api;

  ProfileNotifier(this._api) : super(const ProfileState()) {
    // 初始化时自动加载个人信息
    loadProfile();
  }

  /// 加载个人信息
  Future<void> loadProfile() async {
    state = state.copyWith(isLoading: true, error: null);

    try {
      final profile = await _api.getProfile();
      state = state.copyWith(
        profile: profile,
        isLoading: false,
      );
    } catch (e) {
      state = state.copyWith(
        isLoading: false,
        error: e.toString(),
      );
    }
  }

  /// 更新个人信息
  Future<bool> updateProfile(Profile profile) async {
    state = state.copyWith(isLoading: true, error: null);

    try {
      final updatedProfile = await _api.updateProfile(profile);
      state = state.copyWith(
        profile: updatedProfile,
        isLoading: false,
      );
      return true;
    } catch (e) {
      state = state.copyWith(
        isLoading: false,
        error: e.toString(),
      );
      return false;
    }
  }

  /// 更新头像
  Future<String?> updateAvatar(String filePath) async {
    try {
      final avatarUrl = await _api.updateAvatar(filePath);
      if (state.profile != null) {
        state = state.copyWith(
          profile: state.profile!.copyWith(avatar: avatarUrl),
        );
      }
      return avatarUrl;
    } catch (e) {
      state = state.copyWith(error: e.toString());
      return null;
    }
  }
}

/// 个人信息Provider
final profileProvider =
    StateNotifierProvider<ProfileNotifier, ProfileState>((ref) {
  final api = ref.watch(profileApiProvider);
  return ProfileNotifier(api);
});

/// 用户设置状�?class UserSettingsState {
  final UserSettings? settings;
  final bool isLoading;
  final String? error;

  const UserSettingsState({
    this.settings,
    this.isLoading = false,
    this.error,
  });

  UserSettingsState copyWith({
    UserSettings? settings,
    bool? isLoading,
    String? error,
  }) {
    return UserSettingsState(
      settings: settings ?? this.settings,
      isLoading: isLoading ?? this.isLoading,
      error: error,
    );
  }

  T when<T>({
    required T Function() loading,
    required T Function(UserSettingsState state) data,
    required T Function(String error, StackTrace stack) error,
  }) {
    if (isLoading) {
      return loading();
    } else if (this.error != null) {
      return error(this.error!, StackTrace.empty);
    } else {
      return data(this);
    }
  }
}

/// 用户设置Notifier
class UserSettingsNotifier extends StateNotifier<UserSettingsState> {
  final ProfileApi _api;

  UserSettingsNotifier(this._api) : super(const UserSettingsState()) {
    // 初始化时自动加载用户设置
    loadSettings();
  }

  /// 加载用户设置
  Future<void> loadSettings() async {
    state = state.copyWith(isLoading: true, error: null);

    try {
      final settings = await _api.getUserSettings();
      state = state.copyWith(
        settings: settings,
        isLoading: false,
      );
    } catch (e) {
      state = state.copyWith(
        isLoading: false,
        error: e.toString(),
      );
    }
  }

  /// 更新用户设置
  Future<bool> updateSettings(UserSettings settings) async {
    state = state.copyWith(isLoading: true, error: null);

    try {
      final updatedSettings = await _api.updateUserSettings(settings);
      state = state.copyWith(
        settings: updatedSettings,
        isLoading: false,
      );
      return true;
    } catch (e) {
      state = state.copyWith(
        isLoading: false,
        error: e.toString(),
      );
      return false;
    }
  }

  /// 清除缓存
  Future<bool> clearCache() async {
    try {
      await _api.clearCache();
      // 更新缓存大小�?
      if (state.settings != null) {
        state = state.copyWith(
          settings: state.settings!.copyWith(cacheSize: 0),
        );
      }
      return true;
    } catch (e) {
      state = state.copyWith(error: e.toString());
      return false;
    }
  }
}

/// 用户设置Provider
final userSettingsProvider =
    StateNotifierProvider<UserSettingsNotifier, UserSettingsState>((ref) {
  final api = ref.watch(profileApiProvider);
  return UserSettingsNotifier(api);
});

/// 退出登录Provider
final logoutProvider = FutureProvider<bool>((ref) async {
  final api = ref.watch(profileApiProvider);
  try {
    await api.logout();
    return true;
  } catch (e) {
    return false;
  }
});
