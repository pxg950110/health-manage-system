import '../dio_client.dart';
import '../../features/records/models/lab_report.dart';

/// 检验报告API
class LabReportApi {
  final DioClient _dioClient;
  
  LabReportApi({DioClient? dioClient})
      : _dioClient = dioClient ?? DioClient();
  
  /// 获取检验报告列表
  Future<List<LabReport>> getLabReports({
    String? testName,
    String? status,
    int? page,
    int? pageSize,
  }) async {
    try {
      final queryParams = <String, dynamic>{};
      if (testName != null) queryParams['test_name'] = testName;
      if (status != null) queryParams['status'] = status;
      if (page != null) queryParams['page'] = page;
      if (pageSize != null) queryParams['page_size'] = pageSize;
      
      final response = await _dioClient.get(
        '/patient/lab-reports',
        queryParameters: queryParams,
      );
      
      final List<dynamic> data = response.data['items'] ?? response.data;
      return data.map((json) => LabReport.fromJson(json)).toList();
    } catch (e) {
      rethrow;
    }
  }
  
  /// 获取检验报告详情
  Future<LabReport> getLabReportById(String reportId) async {
    try {
      final response = await _dioClient.get('/patient/lab-reports/$reportId');
      return LabReport.fromJson(response.data);
    } catch (e) {
      rethrow;
    }
  }
  
  /// 下载检验报告
  Future<String> downloadLabReport(String reportId) async {
    try {
      final response = await _dioClient.get(
        '/patient/lab-reports/$reportId/download',
      );
      return response.data['download_url'];
    } catch (e) {
      rethrow;
    }
  }
}
