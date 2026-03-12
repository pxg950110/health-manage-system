import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../models/personal_info.dart';
import '../../../core/network/api/personal_info_api.dart';

/// 个人信息API提供�?final personalInfoApiProvider = Provider<PersonalInfoApi>((ref) {
  return PersonalInfoApi();
});

/// 个人信息状态提供�?final personalInfoProvider = FutureProvider<PersonalInfo>((ref) async {
  final api = ref.watch(personalInfoApiProvider);
  return await api.getPersonalInfo();
});

/// 个人信息状态管理器
final personalInfoNotifierProvider =
    StateNotifierProvider<PersonalInfoNotifier, AsyncValue<PersonalInfo>>((ref) {
  return PersonalInfoNotifier(ref);
});

class PersonalInfoNotifier extends StateNotifier<AsyncValue<PersonalInfo>> {
  final Ref ref;
  
  PersonalInfoNotifier(this.ref) : super(const AsyncValue.loading()) {
    _loadPersonalInfo();
  }
  
  /// 加载个人信息
  Future<void> _loadPersonalInfo() async {
    state = const AsyncValue.loading();
    try {
      final api = ref.read(personalInfoApiProvider);
      final info = await api.getPersonalInfo();
      state = AsyncValue.data(info);
    } catch (error, stack) {
      state = AsyncValue.error(error, stack);
    }
  }
  
  /// 更新个人信息
  Future<void> updatePersonalInfo(PersonalInfo info) async {
    try {
      final api = ref.read(personalInfoApiProvider);
      await api.updatePersonalInfo(info);
      state = AsyncValue.data(info);
    } catch (error, stack) {
      state = AsyncValue.error(error, stack);
    }
  }
  
  /// 更新头像
  Future<void> updateAvatar(String avatarUrl) async {
    final currentState = state;
    if (currentState is AsyncData<PersonalInfo>) {
      final updatedInfo = currentState.value.copyWith(avatar: avatarUrl);
      await updatePersonalInfo(updatedInfo);
    }
  }
  
  /// 刷新个人信息
  Future<void> refresh() async {
    await _loadPersonalInfo();
  }
}
