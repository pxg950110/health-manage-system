import 'package:dio/dio.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_secure_storage/flutter_secure_storage.dart';

// Dio Client Provider
final dioClientProvider = Provider<Dio>((ref) {
  final dio = Dio(
    BaseOptions(
      baseUrl: const String.fromEnvironment(
        'API_BASE_URL',
        defaultValue: 'http://localhost:8080/api/v1',
      ),
      connectTimeout: const Duration(seconds: 30),
      receiveTimeout: const Duration(seconds: 30),
      headers: {
        'Content-Type': 'application/json',
        'Accept': 'application/json',
      },
    ),
  );

  // 添加拦截器
  dio.interceptors.addAll([
    // 认证拦截器
    InterceptorsWrapper(
      onRequest: (options, handler) async {
        // 从安全存储中获取 token
        const storage = FlutterSecureStorage();
        final token = await storage.read(key: 'auth_token');
        
        if (token != null) {
          options.headers['Authorization'] = 'Bearer $token';
        }
        
        return handler.next(options);
      },
      onError: (error, handler) async {
        // 处理 401 未授权错误
        if (error.response?.statusCode == 401) {
          // TODO: 刷新 token 或跳转到登录页面
        }
        return handler.next(error);
      },
    ),
    
    // 日志拦截器（仅在调试模式）
    LogInterceptor(
      requestBody: true,
      responseBody: true,
      error: true,
    ),
  ]);

  return dio;
});
