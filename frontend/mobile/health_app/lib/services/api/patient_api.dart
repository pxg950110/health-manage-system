import '../api/api_client.dart';
import '../../models/patient.dart';

class PatientApi {
  // 获取患者列表
  static Future<List<Patient>> getPatients({
    int page = 0,
    int size = 20,
    String? keyword,
    String? riskLevel,
    List<String>? tags,
  }) async {
    final response = await ApiClient.get('/patients', queryParameters: {
      'page': page,
      'size': size,
      if (keyword != null) 'keyword': keyword,
      if (riskLevel != null) 'riskLevel': riskLevel,
      if (tags != null) 'tags': tags.join(','),
    });

    final List<dynamic> list = response['data']['records'];
    return list.map((json) => Patient.fromJson(json)).toList();
  }

  // 获取患者详情
  static Future<Patient> getPatient(String id) async {
    final response = await ApiClient.get('/patients/$id');
    return Patient.fromJson(response['data']);
  }

  // 创建患者
  static Future<Patient> createPatient(Map<String, dynamic> data) async {
    final response = await ApiClient.post('/patients', data: data);
    return Patient.fromJson(response['data']);
  }

  // 更新患者
  static Future<Patient> updatePatient(String id, Map<String, dynamic> data) async {
    final response = await ApiClient.put('/patients/$id', data: data);
    return Patient.fromJson(response['data']);
  }

  // 删除患者
  static Future<void> deletePatient(String id) async {
    await ApiClient.delete('/patients/$id');
  }

  // AI智能检索
  static Future<List<Patient>> aiSearch(String query) async {
    final response = await ApiClient.post('/patients/ai-search', data: {
      'query': query,
    });

    final List<dynamic> list = response['data'];
    return list.map((json) => Patient.fromJson(json)).toList();
  }

  // 获取患者健康记录
  static Future<Map<String, dynamic>> getPatientHealthRecords(String patientId) async {
    final response = await ApiClient.get('/patients/$patientId/health-records');
    return response['data'];
  }

  // 获取患者随访记录
  static Future<List<Map<String, dynamic>>> getPatientFollowUps(String patientId) async {
    final response = await ApiClient.get('/patients/$patientId/follow-ups');
    final List<dynamic> list = response['data'];
    return list.cast<Map<String, dynamic>>();
  }
}
