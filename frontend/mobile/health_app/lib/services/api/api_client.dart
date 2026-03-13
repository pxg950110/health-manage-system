import 'package:dio/dio.dart';
import '../storage/local_storage.dart';

class ApiClient {
  static const String baseUrl = 'https://api.health.com/api';
  
  static final Dio _dio = Dio(BaseOptions(
    baseUrl: baseUrl,
    connectTimeout: const Duration(seconds: 30),
    receiveTimeout: const Duration(seconds: 30),
    headers: {
      'Content-Type': 'application/json',
    },
  ))..interceptors.add(InterceptorsWrapper(
    onRequest: (options, handler) async {
      // 添加token
      final token = await LocalStorage.getToken();
      if (token != null) {
        options.headers['Authorization'] = 'Bearer $token';
      }
      return handler.next(options);
    },
    
    onResponse: (response, handler) {
      // 统一处理响应
      if (response.data['code'] == 200) {
        return handler.next(response);
      } else {
        throw DioException(
          requestOptions: response.requestOptions,
          response: response,
          message: response.data['message'] ?? '请求失败',
        );
      }
    },
    
    onError: (error, handler) {
      // 统一错误处理
      if (error.response?.statusCode == 401) {
        // Token过期，清除登录状态
        LocalStorage.clearToken();
      }
      return handler.next(error);
    },
  ));

  // GET请求
  static Future<Map<String, dynamic>> get(
    String path, {
    Map<String, dynamic>? queryParameters,
  }) async {
    final response = await _dio.get(path, queryParameters: queryParameters);
    return response.data;
  }

  // POST请求
  static Future<Map<String, dynamic>> post(
    String path, {
    dynamic data,
  }) async {
    final response = await _dio.post(path, data: data);
    return response.data;
  }

  // PUT请求
  static Future<Map<String, dynamic>> put(
    String path, {
    dynamic data,
  }) async {
    final response = await _dio.put(path, data: data);
    return response.data;
  }

  // DELETE请求
  static Future<Map<String, dynamic>> delete(
    String path, {
    Map<String, dynamic>? queryParameters,
  }) async {
    final response = await _dio.delete(path, queryParameters: queryParameters);
    return response.data;
  }

  // 上传文件
  static Future<Map<String, dynamic>> upload(
    String path,
    String filePath, {
    String fieldName = 'file',
  }) async {
    final formData = FormData.fromMap({
      fieldName: await MultipartFile.fromFile(filePath),
    });
    final response = await _dio.post(path, data: formData);
    return response.data;
  }
}
