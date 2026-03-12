import '../dio_client.dart';
import '../../../features/records/models/medical_record.dart';

/// 病历记录API
class MedicalRecordApi {
  final DioClient _dioClient;
  
  MedicalRecordApi({DioClient? dioClient})
      : _dioClient = dioClient ?? DioClient();
  
  /// 获取病历列表
  Future<List<MedicalRecord>> getMedicalRecords({
    String? visitType,
    int? page,
    int? pageSize,
  }) async {
    try {
      final queryParams = <String, dynamic>{};
      if (visitType != null) queryParams['visit_type'] = visitType;
      if (page != null) queryParams['page'] = page;
      if (pageSize != null) queryParams['page_size'] = pageSize;
      
      final response = await _dioClient.get(
        '/patient/medical-records',
        queryParameters: queryParams,
      );
      
      final List<dynamic> data = response.data['items'] ?? response.data;
      return data.map((json) => MedicalRecord.fromJson(json)).toList();
    } catch (e) {
      rethrow;
    }
  }
  
  /// 获取病历详情
  Future<MedicalRecord> getMedicalRecordById(String recordId) async {
    try {
      final response = await _dioClient.get('/patient/medical-records/$recordId');
      return MedicalRecord.fromJson(response.data);
    } catch (e) {
      rethrow;
    }
  }
  
  /// 搜索病历
  Future<List<MedicalRecord>> searchMedicalRecords(String keyword) async {
    try {
      final response = await _dioClient.get(
        '/patient/medical-records/search',
        queryParameters: {'keyword': keyword},
      );
      
      final List<dynamic> data = response.data['items'] ?? response.data;
      return data.map((json) => MedicalRecord.fromJson(json)).toList();
    } catch (e) {
      rethrow;
    }
  }
  
  /// 下载病历
  Future<String> downloadMedicalRecord(String recordId) async {
    try {
      final response = await _dioClient.get(
        '/patient/medical-records/$recordId/download',
      );
      return response.data['download_url'];
    } catch (e) {
      rethrow;
    }
  }
}
