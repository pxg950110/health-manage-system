import 'package:patient_app/features/monitoring/models/health_data.dart';
import 'package:patient_app/features/monitoring/models/health_trend_data.dart';
import 'package:patient_app/features/monitoring/models/metric_type.dart';
import 'package:patient_app/core/network/api_client.dart';

/// 健康数据API
class HealthDataApi {
  final ApiClient _client;

  HealthDataApi({ApiClient? client}) : _client = client ?? ApiClient();

  /// 获取今日健康数据
  Future<HealthData> getTodayHealthData() async {
    try {
      final response = await _client.get('/health-data/today');
      return HealthData.fromJson(response.data as Map<String, dynamic>);
    } catch (e) {
      // 返回模拟数据用于开�?      return _getMockTodayData();
    }
  }

  /// 获取周趋势数�?  Future<List<HealthTrendData>> getWeeklyTrend() async {
    try {
      final response = await _client.get('/health-data/trend', queryParameters: {
        'days': 7,
      });
      return (response.data as List)
          .map((e) => HealthTrendData.fromJson(e as Map<String, dynamic>))
          .toList();
    } catch (e) {
      // 返回模拟数据用于开�?      return _getMockTrendData();
    }
  }

  /// 获取指定指标的趋势数�?  Future<List<HealthTrendData>> getTrendData(
    MetricType metricType, {
    int days = 7,
  }) async {
    try {
      final response = await _client.get('/health-data/trend', queryParameters: {
        'metricType': metricType.name,
        'days': days,
      });
      return (response.data as List)
          .map((e) => HealthTrendData.fromJson(e as Map<String, dynamic>))
          .toList();
    } catch (e) {
      // 返回模拟数据用于开�?      return _getMockTrendData(metricType: metricType);
    }
  }

  /// 记录血压数�?  Future<void> recordBloodPressure({
    required int systolic,
    required int diastolic,
    int? pulse,
    String? note,
    String? arm,
    String? position,
  }) async {
    try {
      await _client.post('/health-data/blood-pressure', data: {
        'systolic': systolic,
        'diastolic': diastolic,
        'pulse': pulse,
        'note': note,
        'arm': arm,
        'position': position,
        'recordedAt': DateTime.now().toIso8601String(),
      });
    } catch (e) {
      // 模拟成功
      await Future.delayed(const Duration(milliseconds: 500));
    }
  }

  /// 记录血糖数�?  Future<void> recordBloodGlucose({
    required double value,
    String? measurementType,
    String? note,
  }) async {
    try {
      await _client.post('/health-data/blood-glucose', data: {
        'value': value,
        'measurementType': measurementType,
        'note': note,
        'recordedAt': DateTime.now().toIso8601String(),
      });
    } catch (e) {
      // 模拟成功
      await Future.delayed(const Duration(milliseconds: 500));
    }
  }

  /// 记录体重数据
  Future<void> recordWeight({
    required double value,
    double? height,
    double? bodyFat,
    double? muscleMass,
    String? note,
  }) async {
    try {
      await _client.post('/health-data/weight', data: {
        'value': value,
        'height': height,
        'bodyFat': bodyFat,
        'muscleMass': muscleMass,
        'note': note,
        'recordedAt': DateTime.now().toIso8601String(),
      });
    } catch (e) {
      // 模拟成功
      await Future.delayed(const Duration(milliseconds: 500));
    }
  }

  /// 记录心率数据
  Future<void> recordHeartRate({
    required int value,
    String? activityState,
    String? note,
  }) async {
    try {
      await _client.post('/health-data/heart-rate', data: {
        'value': value,
        'activityState': activityState,
        'note': note,
        'recordedAt': DateTime.now().toIso8601String(),
      });
    } catch (e) {
      // 模拟成功
      await Future.delayed(const Duration(milliseconds: 500));
    }
  }

  /// 删除健康数据记录
  Future<void> deleteRecord(String recordId) async {
    try {
      await _client.delete('/health-data/$recordId');
    } catch (e) {
      // 模拟成功
      await Future.delayed(const Duration(milliseconds: 300));
    }
  }

  /// 获取历史记录
  Future<List<Map<String, dynamic>>> getHistory({
    MetricType? metricType,
    DateTime? startDate,
    DateTime? endDate,
    int page = 1,
    int pageSize = 20,
  }) async {
    try {
      final response = await _client.get('/health-data/history', queryParameters: {
        'metricType': metricType?.name,
        'startDate': startDate?.toIso8601String(),
        'endDate': endDate?.toIso8601String(),
        'page': page,
        'pageSize': pageSize,
      });
      return (response.data as List).cast<Map<String, dynamic>>();
    } catch (e) {
      // 返回空列�?      return [];
    }
  }

  // ============== 模拟数据 ==============

  HealthData _getMockTodayData() {
    final now = DateTime.now();
    return HealthData(
      lastUpdated: now,
      // 可以添加模拟数据
    );
  }

  List<HealthTrendData> _getMockTrendData({MetricType? metricType}) {
    final now = DateTime.now();
    final type = metricType ?? MetricType.bloodPressure;
    
    return List.generate(7, (index) {
      final date = now.subtract(Duration(days: 6 - index));
      double value;
      
      switch (type) {
        case MetricType.bloodPressure:
          value = 120 + (index % 3) * 5;
          break;
        case MetricType.bloodGlucose:
          value = 5.0 + (index % 4) * 0.5;
          break;
        case MetricType.heartRate:
          value = 70 + (index % 5) * 3;
          break;
        case MetricType.weight:
          value = 65.0 + (index % 3) * 0.5;
          break;
        default:
          value = 100;
      }
      
      return HealthTrendData(
        date: date,
        value: value,
        metricType: type,
      );
    });
  }
}
