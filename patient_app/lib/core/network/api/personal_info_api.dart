import '../dio_client.dart';
import '../../../features/records/models/personal_info.dart';

/// 个人信息API
class PersonalInfoApi {
  final DioClient _dioClient;
  
  PersonalInfoApi({DioClient? dioClient})
      : _dioClient = dioClient ?? DioClient();
  
  /// 获取个人信息
  Future<PersonalInfo> getPersonalInfo() async {
    try {
      final response = await _dioClient.get('/patient/profile');
      return PersonalInfo.fromJson(response.data);
    } catch (e) {
      rethrow;
    }
  }
  
  /// 更新个人信息
  Future<PersonalInfo> updatePersonalInfo(PersonalInfo info) async {
    try {
      final response = await _dioClient.put(
        '/patient/profile',
        data: info.toJson(),
      );
      return PersonalInfo.fromJson(response.data);
    } catch (e) {
      rethrow;
    }
  }
  
  /// 更新头像
  Future<String> updateAvatar(String filePath) async {
    try {
      final response = await _dioClient.upload(
        '/patient/profile/avatar',
        filePath: filePath,
      );
      return response.data['avatar_url'];
    } catch (e) {
      rethrow;
    }
  }
}
