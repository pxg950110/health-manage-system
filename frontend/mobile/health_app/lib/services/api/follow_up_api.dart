import '../api/api_client.dart';
import '../../models/follow_up.dart';

class FollowUpApi {
  // 获取随访列表
  static Future<List<FollowUp>> getFollowUps({
    String? status,
    String? patientId,
  }) async {
    final response = await ApiClient.get('/follow-ups', queryParameters: {
      if (status != null) 'status': status,
      if (patientId != null) 'patientId': patientId,
    });

    final List<dynamic> list = response['data']['records'];
    return list.map((json) => FollowUp.fromJson(json)).toList();
  }

  // 获取待办随访
  static Future<List<FollowUp>> getTodoList() async {
    final response = await ApiClient.get('/follow-ups/todo');
    final List<dynamic> list = response['data'];
    return list.map((json) => FollowUp.fromJson(json)).toList();
  }

  // 获取随访详情
  static Future<FollowUp> getFollowUp(String id) async {
    final response = await ApiClient.get('/follow-ups/$id');
    return FollowUp.fromJson(response['data']);
  }

  // 完成随访
  static Future<void> completeFollowUp(String id, Map<String, dynamic> data) async {
    await ApiClient.post('/follow-ups/$id/complete', data: data);
  }

  // 获取随访记录
  static Future<List<FollowUp>> getFollowUpRecords(String patientId) async {
    final response = await ApiClient.get('/follow-ups/records', queryParameters: {
      'patientId': patientId,
    });
    final List<dynamic> list = response['data'];
    return list.map((json) => FollowUp.fromJson(json)).toList();
  }
}
