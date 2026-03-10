import 'package:dio/dio.dart';
import 'package:patient_app/core/models/health_overview.dart';
import 'package:patient_app/core/models/health_record.dart';
import 'package:patient_app/core/models/create_record_request.dart';
import 'package:patient_app/core/network/api/api_client.dart';

/// 健康API服务
class HealthApi {
  final Dio _dio;

  HealthApi({Dio? dio}) : _dio = dio ?? ApiClient.dio;

  /// 获取健康概览
  Future<ApiResponse<HealthOverview>> getHealthOverview() async {
    try {
      final response = await _dio.get('/health/overview');
      return ApiResponse<HealthOverview>(
        success: true,
        data: HealthOverview.fromJson(response.data['data']),
        message: response.data['message'] ?? '获取成功',
      );
    } on DioException catch (e) {
      return ApiResponse<HealthOverview>(
        success: false,
        message: e.message ?? '网络请求失败',
        errorCode: e.response?.statusCode?.toString(),
      );
    } catch (e) {
      return ApiResponse<HealthOverview>(
        success: false,
        message: e.toString(),
      );
    }
  }

  /// 获取最近健康记录
  Future<ApiResponse<List<HealthRecord>>> getRecentRecords({
    int limit = 10,
  }) async {
    try {
      final response = await _dio.get(
        '/health/records/recent',
        queryParameters: {'limit': limit},
      );
      final records = (response.data['data'] as List)
          .map((e) => HealthRecord.fromJson(e))
          .toList();
      return ApiResponse<List<HealthRecord>>(
        success: true,
        data: records,
        message: response.data['message'] ?? '获取成功',
      );
    } on DioException catch (e) {
      return ApiResponse<List<HealthRecord>>(
        success: false,
        message: e.message ?? '网络请求失败',
        errorCode: e.response?.statusCode?.toString(),
      );
    } catch (e) {
      return ApiResponse<List<HealthRecord>>(
        success: false,
        message: e.toString(),
      );
    }
  }

  /// 获取单个健康记录
  Future<ApiResponse<HealthRecord>> getHealthRecord(String id) async {
    try {
      final response = await _dio.get('/health/records/$id');
      return ApiResponse<HealthRecord>(
        success: true,
        data: HealthRecord.fromJson(response.data['data']),
        message: response.data['message'] ?? '获取成功',
      );
    } on DioException catch (e) {
      return ApiResponse<HealthRecord>(
        success: false,
        message: e.message ?? '网络请求失败',
        errorCode: e.response?.statusCode?.toString(),
      );
    } catch (e) {
      return ApiResponse<HealthRecord>(
        success: false,
        message: e.toString(),
      );
    }
  }

  /// 创建健康记录
  Future<ApiResponse<HealthRecord>> createHealthRecord(
    CreateRecordRequest request,
  ) async {
    try {
      final response = await _dio.post(
        '/health/records',
        data: request.toJson(),
      );
      return ApiResponse<HealthRecord>(
        success: true,
        data: HealthRecord.fromJson(response.data['data']),
        message: response.data['message'] ?? '创建成功',
      );
    } on DioException catch (e) {
      return ApiResponse<HealthRecord>(
        success: false,
        message: e.message ?? '网络请求失败',
        errorCode: e.response?.statusCode?.toString(),
      );
    } catch (e) {
      return ApiResponse<HealthRecord>(
        success: false,
        message: e.toString(),
      );
    }
  }

  /// 更新健康记录
  Future<ApiResponse<HealthRecord>> updateHealthRecord(
    String id,
    UpdateRecordRequest request,
  ) async {
    try {
      final response = await _dio.put(
        '/health/records/$id',
        data: request.toJson(),
      );
      return ApiResponse<HealthRecord>(
        success: true,
        data: HealthRecord.fromJson(response.data['data']),
        message: response.data['message'] ?? '更新成功',
      );
    } on DioException catch (e) {
      return ApiResponse<HealthRecord>(
        success: false,
        message: e.message ?? '网络请求失败',
        errorCode: e.response?.statusCode?.toString(),
      );
    } catch (e) {
      return ApiResponse<HealthRecord>(
        success: false,
        message: e.toString(),
      );
    }
  }

  /// 删除健康记录
  Future<ApiResponse<void>> deleteHealthRecord(String id) async {
    try {
      final response = await _dio.delete('/health/records/$id');
      return ApiResponse<void>(
        success: true,
        message: response.data['message'] ?? '删除成功',
      );
    } on DioException catch (e) {
      return ApiResponse<void>(
        success: false,
        message: e.message ?? '网络请求失败',
        errorCode: e.response?.statusCode?.toString(),
      );
    } catch (e) {
      return ApiResponse<void>(
        success: false,
        message: e.toString(),
      );
    }
  }
}

/// 通用API响应模型
class ApiResponse<T> {
  final bool success;
  final T? data;
  final String message;
  final String? errorCode;

  const ApiResponse({
    required this.success,
    this.data,
    this.message = '',
    this.errorCode,
  });

  bool get hasData => data != null;
  bool get hasError => !success;
}
