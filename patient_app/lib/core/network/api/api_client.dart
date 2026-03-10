import 'package:dio/dio.dart';
import 'package:patient_app/core/interceptors/auth_interceptor.dart';
import 'package:patient_app/core/interceptors/log_interceptor.dart';

class ApiClient {
  static Dio? _dio;
  
  static Dio get dio {
    _dio ??= _createDio();
    return _dio!;
  }
  
  static Dio _createDio() {
    final dio = Dio(BaseOptions(
      connectTimeout: const Duration(seconds: 30),
      receiveTimeout: const Duration(seconds: 30),
      sendTimeout: const Duration(seconds: 30),
    ));
    
    dio.interceptors.addAll([
      AuthInterceptor(),
      CustomLogInterceptor(),
    ]);
    
    return dio;
  }
  
  static void updateBaseUrl(String baseUrl) {
    dio.options.baseUrl = baseUrl;
  }
  
  static void setToken(String token) {
    dio.options.headers['Authorization'] = 'Bearer $token';
  }
  
  static void clearToken() {
    dio.options.headers.remove('Authorization');
  }
}
