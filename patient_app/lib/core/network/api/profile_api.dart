import '../dio_client.dart';
import '../../../features/profile/models/profile.dart';
import '../../../features/profile/models/user_settings.dart';

/// 个人中心API
class ProfileApi {
  final DioClient _dioClient;
  
  ProfileApi({DioClient? dioClient})
      : _dioClient = dioClient ?? DioClient();
  
  /// 获取个人信息
  Future<Profile> getProfile() async {
    try {
      final response = await _dioClient.get('/patient/profile');
      return Profile.fromJson(response.data);
    } catch (e) {
      rethrow;
    }
  }
  
  /// 更新个人信息
  Future<Profile> updateProfile(Profile profile) async {
    try {
      final response = await _dioClient.put(
        '/patient/profile',
        data: profile.toJson(),
      );
      return Profile.fromJson(response.data);
    } catch (e) {
      rethrow;
    }
  }
  
  /// 更新头像
  Future<String> updateAvatar(String filePath) async {
    try {
      final response = await _dioClient.upload(
        '/patient/profile/avatar',
        filePath: filePath,
      );
      return response.data['avatar_url'];
    } catch (e) {
      rethrow;
    }
  }
  
  /// 获取用户设置
  Future<UserSettings> getUserSettings() async {
    try {
      final response = await _dioClient.get('/patient/settings');
      return UserSettings.fromJson(response.data);
    } catch (e) {
      rethrow;
    }
  }
  
  /// 更新用户设置
  Future<UserSettings> updateUserSettings(UserSettings settings) async {
    try {
      final response = await _dioClient.put(
        '/patient/settings',
        data: settings.toJson(),
      );
      return UserSettings.fromJson(response.data);
    } catch (e) {
      rethrow;
    }
  }
  
  /// 清除缓存
  Future<void> clearCache() async {
    try {
      await _dioClient.post('/patient/cache/clear');
    } catch (e) {
      rethrow;
    }
  }
  
  /// 退出登录
  Future<void> logout() async {
    try {
      await _dioClient.post('/auth/logout');
    } catch (e) {
      rethrow;
    }
  }
}
