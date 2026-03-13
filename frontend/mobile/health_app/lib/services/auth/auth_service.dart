import '../api/api_client.dart';
import '../storage/local_storage.dart';
import '../../models/user.dart';

class AuthService {
  // 登录
  static Future<User> login(String username, String password) async {
    final response = await ApiClient.post('/auth/login', data: {
      'username': username,
      'password': password,
    });

    final token = response['data']['token'];
    final userJson = response['data']['user'];

    // 保存token和用户信息
    await LocalStorage.saveToken(token);
    await LocalStorage.saveUser(userJson);

    return User.fromJson(userJson);
  }

  // 退出登录
  static Future<void> logout() async {
    try {
      await ApiClient.post('/auth/logout');
    } catch (e) {
      // 忽略错误
    } finally {
      await LocalStorage.clearToken();
      await LocalStorage.clearUser();
    }
  }

  // 获取当前用户
  static Future<User?> getCurrentUser() async {
    final userJson = await LocalStorage.getUser();
    if (userJson != null) {
      return User.fromJson(userJson);
    }
    return null;
  }

  // 验证token
  static Future<bool> validateToken() async {
    try {
      await ApiClient.post('/auth/validate');
      return true;
    } catch (e) {
      return false;
    }
  }

  // 刷新token
  static Future<String> refreshToken() async {
    final response = await ApiClient.post('/auth/refresh');
    final token = response['data']['token'];
    await LocalStorage.saveToken(token);
    return token;
  }
}
