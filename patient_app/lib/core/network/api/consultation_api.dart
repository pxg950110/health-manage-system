import 'package:dio/dio.dart';
import '../../features/consultation/models/consultation_doctor.dart';
import '../../features/consultation/models/consultation.dart';
import '../dio_client.dart';

class ConsultationApi {
  final Dio _dio = DioClient().dio;
  
  /// 获取问诊医生列表
  Future<List<ConsultationDoctor>> getConsultationDoctors({
    String? departmentId,
    bool? isOnline,
    String? sortBy,
  }) async {
    try {
      final response = await _dio.get(
        '/consultation/doctors',
        queryParameters: {
          if (departmentId != null) 'departmentId': departmentId,
          if (isOnline != null) 'isOnline': isOnline,
          if (sortBy != null) 'sortBy': sortBy,
        },
      );
      
      final List<dynamic> data = response.data['data'];
      return data.map((json) => ConsultationDoctor.fromJson(json)).toList();
    } catch (e) {
      print('Failed to get consultation doctors: $e');
      rethrow;
    }
  }
  
  /// 获取问诊医生详情
  Future<ConsultationDoctor> getConsultationDoctorDetail(String doctorId) async {
    try {
      final response = await _dio.get('/consultation/doctors/$doctorId');
      return ConsultationDoctor.fromJson(response.data['data']);
    } catch (e) {
      print('Failed to get consultation doctor detail: $e');
      rethrow;
    }
  }
  
  /// 获取问诊历史
  Future<List<Consultation>> getConsultationHistory({
    ConsultationStatus? status,
    int? page,
    int? pageSize,
  }) async {
    try {
      final response = await _dio.get(
        '/consultation/history',
        queryParameters: {
          if (status != null) 'status': status.name,
          if (page != null) 'page': page,
          if (pageSize != null) 'pageSize': pageSize,
        },
      );
      
      final List<dynamic> data = response.data['data'];
      return data.map((json) => Consultation.fromJson(json)).toList();
    } catch (e) {
      print('Failed to get consultation history: $e');
      rethrow;
    }
  }
  
  /// 获取问诊详情
  Future<Consultation> getConsultationDetail(String consultationId) async {
    try {
      final response = await _dio.get('/consultation/$consultationId');
      return Consultation.fromJson(response.data['data']);
    } catch (e) {
      print('Failed to get consultation detail: $e');
      rethrow;
    }
  }
  
  /// 创建问诊
  Future<Consultation> createConsultation({
    required String doctorId,
    String? description,
  }) async {
    try {
      final response = await _dio.post(
        '/consultation',
        data: {
          'doctorId': doctorId,
          if (description != null) 'description': description,
        },
      );
      return Consultation.fromJson(response.data['data']);
    } catch (e) {
      print('Failed to create consultation: $e');
      rethrow;
    }
  }
  
  /// 结束问诊
  Future<void> endConsultation(String consultationId) async {
    try {
      await _dio.put('/consultation/$consultationId/end');
    } catch (e) {
      print('Failed to end consultation: $e');
      rethrow;
    }
  }
  
  /// 取消问诊
  Future<void> cancelConsultation(String consultationId, {String? reason}) async {
    try {
      await _dio.put(
        '/consultation/$consultationId/cancel',
        data: {
          if (reason != null) 'reason': reason,
        },
      );
    } catch (e) {
      print('Failed to cancel consultation: $e');
      rethrow;
    }
  }
}
