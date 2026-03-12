import 'package:dio/dio.dart';
import '../../features/consultation/models/prescription.dart';
import '../dio_client.dart';

class PrescriptionApi {
  final Dio _dio = DioClient().dio;
  
  /// 获取处方详情
  Future<Prescription> getPrescription(String prescriptionId) async {
    try {
      final response = await _dio.get('/prescription/$prescriptionId');
      return Prescription.fromJson(response.data['data']);
    } catch (e) {
      print('Failed to get prescription: $e');
      rethrow;
    }
  }
  
  /// 获取问诊的处方列�?  Future<List<Prescription>> getPrescriptionsByConsultation(String consultationId) async {
    try {
      final response = await _dio.get(
        '/prescription/consultation/$consultationId',
      );
      
      final List<dynamic> data = response.data['data'];
      return data.map((json) => Prescription.fromJson(json)).toList();
    } catch (e) {
      print('Failed to get prescriptions by consultation: $e');
      rethrow;
    }
  }
  
  /// 获取患者的处方列表
  Future<List<Prescription>> getPrescriptions({
    int? page,
    int? pageSize,
  }) async {
    try {
      final response = await _dio.get(
        '/prescription',
        queryParameters: {
          if (page != null) 'page': page,
          if (pageSize != null) 'pageSize': pageSize,
        },
      );
      
      final List<dynamic> data = response.data['data'];
      return data.map((json) => Prescription.fromJson(json)).toList();
    } catch (e) {
      print('Failed to get prescriptions: $e');
      rethrow;
    }
  }
  
  /// 下载处方PDF
  Future<String> downloadPrescriptionPdf(String prescriptionId) async {
    try {
      final response = await _dio.get(
        '/prescription/$prescriptionId/pdf',
        options: Options(responseType: ResponseType.bytes),
      );
      
      // TODO: 保存PDF文件并返回路�?      return '';
    } catch (e) {
      print('Failed to download prescription PDF: $e');
      rethrow;
    }
  }
  
  /// 分享处方
  Future<String> sharePrescription(String prescriptionId) async {
    try {
      final response = await _dio.post(
        '/prescription/$prescriptionId/share',
      );
      
      return response.data['data']['shareUrl'];
    } catch (e) {
      print('Failed to share prescription: $e');
      rethrow;
    }
  }
  
  /// 获取处方二维�?  Future<String> getPrescriptionQrCode(String prescriptionId) async {
    try {
      final response = await _dio.get(
        '/prescription/$prescriptionId/qrcode',
      );
      
      return response.data['data']['qrCodeUrl'];
    } catch (e) {
      print('Failed to get prescription QR code: $e');
      rethrow;
    }
  }
  
  /// 验证处方
  Future<bool> verifyPrescription(String prescriptionId) async {
    try {
      final response = await _dio.get(
        '/prescription/$prescriptionId/verify',
      );
      
      return response.data['data']['valid'] ?? false;
    } catch (e) {
      print('Failed to verify prescription: $e');
      rethrow;
    }
  }
}
