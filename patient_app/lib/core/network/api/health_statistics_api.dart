import 'package:patient_app/features/monitoring/models/health_statistics.dart';
import 'package:patient_app/features/monitoring/models/metric_type.dart';
import 'package:patient_app/core/network/api_client.dart';

/// 健康统计数据API
class HealthStatisticsApi {
  final ApiClient _client;

  HealthStatisticsApi({ApiClient? client}) : _client = client ?? ApiClient();

  /// 获取统计数据
  Future<HealthStatistics> getStatistics(
    MetricType metricType, {
    int days = 7,
  }) async {
    try {
      final response = await _client.get('/health-statistics', queryParameters: {
        'metricType': metricType.name,
        'days': days,
      });
      return HealthStatistics.fromJson(response.data as Map<String, dynamic>);
    } catch (e) {
      // 返回模拟数据用于开�?      return _getMockStatistics(metricType, days);
    }
  }

  /// 获取血压统计数�?  Future<BloodPressureStatistics?> getBloodPressureStatistics({
    int days = 7,
  }) async {
    try {
      final response = await _client.get('/health-statistics/blood-pressure', queryParameters: {
        'days': days,
      });
      return BloodPressureStatistics.fromJson(response.data as Map<String, dynamic>);
    } catch (e) {
      // 返回模拟数据用于开�?      return _getMockBloodPressureStatistics(days);
    }
  }

  /// 获取趋势分析
  Future<Map<String, dynamic>> getTrendAnalysis(
    MetricType metricType, {
    int days = 30,
  }) async {
    try {
      final response = await _client.get('/health-statistics/trend-analysis', queryParameters: {
        'metricType': metricType.name,
        'days': days,
      });
      return response.data as Map<String, dynamic>;
    } catch (e) {
      // 返回模拟数据
      return {
        'trend': 'stable',
        'changePercentage': 0.0,
        'prediction': null,
      };
    }
  }

  /// 获取异常记录
  Future<List<Map<String, dynamic>>> getAbnormalRecords({
    MetricType? metricType,
    int days = 30,
  }) async {
    try {
      final response = await _client.get('/health-statistics/abnormal', queryParameters: {
        'metricType': metricType?.name,
        'days': days,
      });
      return (response.data as List).cast<Map<String, dynamic>>();
    } catch (e) {
      // 返回空列�?      return [];
    }
  }

  /// 获取健康报告
  Future<Map<String, dynamic>> getHealthReport({
    DateTime? startDate,
    DateTime? endDate,
  }) async {
    try {
      final response = await _client.get('/health-statistics/report', queryParameters: {
        'startDate': startDate?.toIso8601String(),
        'endDate': endDate?.toIso8601String(),
      });
      return response.data as Map<String, dynamic>;
    } catch (e) {
      // 返回模拟报告
      return {
        'summary': '健康数据报告',
        'score': 85,
        'recommendations': [
          '保持规律作息',
          '适量运动',
          '注意饮食均衡',
        ],
      };
    }
  }

  /// 导出数据
  Future<String> exportData({
    MetricType? metricType,
    DateTime? startDate,
    DateTime? endDate,
    String format = 'csv',
  }) async {
    try {
      final response = await _client.get('/health-statistics/export', queryParameters: {
        'metricType': metricType?.name,
        'startDate': startDate?.toIso8601String(),
        'endDate': endDate?.toIso8601String(),
        'format': format,
      });
      return response.data['url'] as String;
    } catch (e) {
      // 返回空字符串
      return '';
    }
  }

  // ============== 模拟数据 ==============

  HealthStatistics _getMockStatistics(MetricType metricType, int days) {
    final now = DateTime.now();
    final startDate = now.subtract(Duration(days: days));
    
    double average;
    double max;
    double min;
    
    switch (metricType) {
      case MetricType.bloodGlucose:
        average = 5.5;
        max = 7.2;
        min = 4.1;
        break;
      case MetricType.heartRate:
        average = 72.0;
        max = 95.0;
        min = 58.0;
        break;
      case MetricType.weight:
        average = 65.5;
        max = 66.2;
        min = 64.8;
        break;
      default:
        average = 100.0;
        max = 120.0;
        min = 80.0;
    }
    
    return HealthStatistics(
      metricType: metricType,
      average: average,
      max: max,
      min: min,
      recordCount: days,
      startDate: startDate,
      endDate: now,
      standardDeviation: 5.0,
      median: average,
      trendPercentage: 2.5,
    );
  }

  BloodPressureStatistics _getMockBloodPressureStatistics(int days) {
    final now = DateTime.now();
    final startDate = now.subtract(Duration(days: days));
    
    return BloodPressureStatistics(
      systolicAverage: 125.0,
      diastolicAverage: 82.0,
      systolicMax: 145,
      diastolicMax: 95,
      systolicMin: 110,
      diastolicMin: 70,
      recordCount: days,
      startDate: startDate,
      endDate: now,
    );
  }
}
