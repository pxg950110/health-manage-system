import 'package:hive_flutter/hive_flutter.dart';
import 'dart:convert';

class LocalStorage {
  static const String _tokenKey = 'token';
  static const String _userKey = 'user';
  static const String _boxName = 'health_app';

  static Box get _box => Hive.box(_boxName);

  // 保存token
  static Future<void> saveToken(String token) async {
    await _box.put(_tokenKey, token);
  }

  // 获取token
  static Future<String?> getToken() async {
    return _box.get(_tokenKey);
  }

  // 清除token
  static Future<void> clearToken() async {
    await _box.delete(_tokenKey);
  }

  // 保存用户信息
  static Future<void> saveUser(Map<String, dynamic> user) async {
    await _box.put(_userKey, jsonEncode(user));
  }

  // 获取用户信息
  static Future<Map<String, dynamic>?> getUser() async {
    final userStr = _box.get(_userKey);
    if (userStr != null) {
      return jsonDecode(userStr);
    }
    return null;
  }

  // 清除用户信息
  static Future<void> clearUser() async {
    await _box.delete(_userKey);
  }

  // 清除所有数据
  static Future<void> clearAll() async {
    await _box.clear();
  }

  // 检查是否登录
  static Future<bool> isLoggedIn() async {
    final token = await getToken();
    return token != null && token.isNotEmpty;
  }
}
