import '../dio_client.dart';
import '../../features/records/models/exam_report.dart';

/// 检查报告API
class ExamReportApi {
  final DioClient _dioClient;
  
  ExamReportApi({DioClient? dioClient})
      : _dioClient = dioClient ?? DioClient();
  
  /// 获取检查报告列�?  Future<List<ExamReport>> getExamReports({
    String? examName,
    String? status,
    int? page,
    int? pageSize,
  }) async {
    try {
      final queryParams = <String, dynamic>{};
      if (examName != null) queryParams['exam_name'] = examName;
      if (status != null) queryParams['status'] = status;
      if (page != null) queryParams['page'] = page;
      if (pageSize != null) queryParams['page_size'] = pageSize;
      
      final response = await _dioClient.get(
        '/patient/exam-reports',
        queryParameters: queryParams,
      );
      
      final List<dynamic> data = response.data['items'] ?? response.data;
      return data.map((json) => ExamReport.fromJson(json)).toList();
    } catch (e) {
      rethrow;
    }
  }
  
  /// 获取检查报告详�?  Future<ExamReport> getExamReportById(String reportId) async {
    try {
      final response = await _dioClient.get('/patient/exam-reports/$reportId');
      return ExamReport.fromJson(response.data);
    } catch (e) {
      rethrow;
    }
  }
  
  /// 下载检查报�?  Future<String> downloadExamReport(String reportId) async {
    try {
      final response = await _dioClient.get(
        '/patient/exam-reports/$reportId/download',
      );
      return response.data['download_url'];
    } catch (e) {
      rethrow;
    }
  }
  
  /// 获取检查报告影像图�?  Future<List<String>> getExamReportImages(String reportId) async {
    try {
      final response = await _dioClient.get(
        '/patient/exam-reports/$reportId/images',
      );
      
      final List<dynamic> data = response.data['images'];
      return data.cast<String>();
    } catch (e) {
      rethrow;
    }
  }
}
