import 'package:dio/dio.dart';
import '../../features/consultation/models/chat_message.dart';
import '../../features/consultation/models/consultation_doctor.dart';
import '../dio_client.dart';

class ChatApi {
  final Dio _dio = DioClient().dio;
  
  /// 获取医生信息
  Future<ConsultationDoctor> getDoctorInfo(String doctorId) async {
    try {
      final response = await _dio.get('/chat/doctor/$doctorId');
      return ConsultationDoctor.fromJson(response.data['data']);
    } catch (e) {
      print('Failed to get doctor info: $e');
      rethrow;
    }
  }
  
  /// 获取聊天消息
  Future<List<ChatMessage>> getMessages(
    String doctorId, {
    String? consultationId,
    int? page,
    int? pageSize,
  }) async {
    try {
      final response = await _dio.get(
        '/chat/messages',
        queryParameters: {
          'doctorId': doctorId,
          if (consultationId != null) 'consultationId': consultationId,
          if (page != null) 'page': page,
          if (pageSize != null) 'pageSize': pageSize,
        },
      );
      
      final List<dynamic> data = response.data['data'];
      return data.map((json) => ChatMessage.fromJson(json)).toList();
    } catch (e) {
      print('Failed to get messages: $e');
      rethrow;
    }
  }
  
  /// 发送消�?  Future<void> sendMessage(ChatMessage message) async {
    try {
      await _dio.post(
        '/chat/message',
        data: message.toJson(),
      );
    } catch (e) {
      print('Failed to send message: $e');
      rethrow;
    }
  }
  
  /// 上传图片
  Future<String> uploadImage(String imagePath) async {
    try {
      final formData = FormData.fromMap({
        'file': await MultipartFile.fromFile(imagePath),
        'type': 'image',
      });
      
      final response = await _dio.post(
        '/chat/upload',
        data: formData,
      );
      
      return response.data['data']['url'];
    } catch (e) {
      print('Failed to upload image: $e');
      rethrow;
    }
  }
  
  /// 上传语音
  Future<String> uploadVoice(String voicePath) async {
    try {
      final formData = FormData.fromMap({
        'file': await MultipartFile.fromFile(voicePath),
        'type': 'voice',
      });
      
      final response = await _dio.post(
        '/chat/upload',
        data: formData,
      );
      
      return response.data['data']['url'];
    } catch (e) {
      print('Failed to upload voice: $e');
      rethrow;
    }
  }
  
  /// 上传文件
  Future<String> uploadFile(String filePath) async {
    try {
      final formData = FormData.fromMap({
        'file': await MultipartFile.fromFile(filePath),
        'type': 'file',
      });
      
      final response = await _dio.post(
        '/chat/upload',
        data: formData,
      );
      
      return response.data['data']['url'];
    } catch (e) {
      print('Failed to upload file: $e');
      rethrow;
    }
  }
  
  /// 标记消息已读
  Future<void> markAsRead(String messageId) async {
    try {
      await _dio.put('/chat/message/$messageId/read');
    } catch (e) {
      print('Failed to mark message as read: $e');
      rethrow;
    }
  }
  
  /// 撤回消息
  Future<void> recallMessage(String messageId) async {
    try {
      await _dio.delete('/chat/message/$messageId');
    } catch (e) {
      print('Failed to recall message: $e');
      rethrow;
    }
  }
}
