import 'package:patient_app/features/monitoring/models/blood_pressure_data.dart';
import 'package:patient_app/features/monitoring/models/blood_glucose_data.dart';
import 'package:patient_app/features/monitoring/models/weight_data.dart';
import 'package:patient_app/features/monitoring/models/heart_rate_data.dart';
import 'package:patient_app/features/monitoring/models/health_trend_data.dart';

/// 综合健康数据模型
class HealthData {
  final BloodPressureData? bloodPressure;
  final BloodGlucoseData? bloodGlucose;
  final WeightData? weight;
  final HeartRateData? heartRate;
  final List<HealthTrendData> trendData;
  final DateTime lastUpdated;

  const HealthData({
    this.bloodPressure,
    this.bloodGlucose,
    this.weight,
    this.heartRate,
    this.trendData = const [],
    required this.lastUpdated,
  });

  /// 是否有任何数�?  bool get hasAnyData =>
      bloodPressure != null ||
      bloodGlucose != null ||
      weight != null ||
      heartRate != null;

  /// 是否有任何异常数�?  bool get hasAbnormalData {
    if (bloodPressure != null && (bloodPressure!.isHigh || bloodPressure!.isLow)) {
      return true;
    }
    if (bloodGlucose != null && (bloodGlucose!.isHigh || bloodGlucose!.isLow)) {
      return true;
    }
    if (heartRate != null && (heartRate!.isHigh || heartRate!.isLow)) {
      return true;
    }
    return false;
  }

  /// 获取异常数据列表
  List<String> get abnormalDataDescriptions {
    final descriptions = <String>[];
    
    if (bloodPressure != null) {
      if (bloodPressure!.isHigh || bloodPressure!.isLow) {
        descriptions.add('血�?{bloodPressure!.statusDescription}');
      }
    }
    
    if (bloodGlucose != null) {
      if (bloodGlucose!.isHigh || bloodGlucose!.isLow) {
        descriptions.add('血�?{bloodGlucose!.statusDescription}');
      }
    }
    
    if (heartRate != null) {
      if (heartRate!.isHigh || heartRate!.isLow) {
        descriptions.add('心率${heartRate!.statusDescription}');
      }
    }
    
    return descriptions;
  }

  /// 从JSON创建
  factory HealthData.fromJson(Map<String, dynamic> json) {
    return HealthData(
      bloodPressure: json['bloodPressure'] != null
          ? BloodPressureData.fromJson(
              json['bloodPressure'] as Map<String, dynamic>)
          : null,
      bloodGlucose: json['bloodGlucose'] != null
          ? BloodGlucoseData.fromJson(
              json['bloodGlucose'] as Map<String, dynamic>)
          : null,
      weight: json['weight'] != null
          ? WeightData.fromJson(json['weight'] as Map<String, dynamic>)
          : null,
      heartRate: json['heartRate'] != null
          ? HeartRateData.fromJson(json['heartRate'] as Map<String, dynamic>)
          : null,
      trendData: json['trendData'] != null
          ? (json['trendData'] as List)
              .map((e) =>
                  HealthTrendData.fromJson(e as Map<String, dynamic>))
              .toList()
          : [],
      lastUpdated: json['lastUpdated'] != null
          ? DateTime.parse(json['lastUpdated'] as String)
          : DateTime.now(),
    );
  }

  /// 转换为JSON
  Map<String, dynamic> toJson() {
    return {
      'bloodPressure': bloodPressure?.toJson(),
      'bloodGlucose': bloodGlucose?.toJson(),
      'weight': weight?.toJson(),
      'heartRate': heartRate?.toJson(),
      'trendData': trendData.map((e) => e.toJson()).toList(),
      'lastUpdated': lastUpdated.toIso8601String(),
    };
  }

  /// 复制并修�?  HealthData copyWith({
    BloodPressureData? bloodPressure,
    BloodGlucoseData? bloodGlucose,
    WeightData? weight,
    HeartRateData? heartRate,
    List<HealthTrendData>? trendData,
    DateTime? lastUpdated,
  }) {
    return HealthData(
      bloodPressure: bloodPressure ?? this.bloodPressure,
      bloodGlucose: bloodGlucose ?? this.bloodGlucose,
      weight: weight ?? this.weight,
      heartRate: heartRate ?? this.heartRate,
      trendData: trendData ?? this.trendData,
      lastUpdated: lastUpdated ?? this.lastUpdated,
    );
  }

  /// 空数�?  static const empty = HealthData(lastUpdated: DateTime(1970));
}
