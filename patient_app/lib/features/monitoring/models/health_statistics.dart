import 'package:patient_app/features/monitoring/models/metric_type.dart';

/// 健康统计数据模型
class HealthStatistics {
  final MetricType metricType;
  final double average;
  final double max;
  final double min;
  final int recordCount;
  final DateTime startDate;
  final DateTime endDate;
  final double? standardDeviation; // 标准�?  final double? median; // 中位�?  final double? trendPercentage; // 趋势变化百分�?
  const HealthStatistics({
    required this.metricType,
    required this.average,
    required this.max,
    required this.min,
    required this.recordCount,
    required this.startDate,
    required this.endDate,
    this.standardDeviation,
    this.median,
    this.trendPercentage,
  });

  /// 时间范围天数
  int get daysRange {
    return endDate.difference(startDate).inDays + 1;
  }

  /// 平均每天记录次数
  double get averageRecordsPerDay {
    if (daysRange == 0) return 0;
    return recordCount / daysRange;
  }

  /// 获取趋势描述
  String get trendDescription {
    if (trendPercentage == null) return '稳定';
    if (trendPercentage! > 5) return '上升';
    if (trendPercentage! < -5) return '下降';
    return '稳定';
  }

  /// 格式化平均�?  String get averageDisplay => average.toStringAsFixed(1);

  /// 格式化最大�?  String get maxDisplay => max.toStringAsFixed(1);

  /// 格式化最小�?  String get minDisplay => min.toStringAsFixed(1);

  /// 从JSON创建
  factory HealthStatistics.fromJson(Map<String, dynamic> json) {
    return HealthStatistics(
      metricType: MetricType.values.firstWhere(
        (e) => e.name == json['metricType'],
        orElse: () => MetricType.bloodPressure,
      ),
      average: (json['average'] as num).toDouble(),
      max: (json['max'] as num).toDouble(),
      min: (json['min'] as num).toDouble(),
      recordCount: json['recordCount'] as int,
      startDate: DateTime.parse(json['startDate'] as String),
      endDate: DateTime.parse(json['endDate'] as String),
      standardDeviation: json['standardDeviation'] != null
          ? (json['standardDeviation'] as num).toDouble()
          : null,
      median: json['median'] != null
          ? (json['median'] as num).toDouble()
          : null,
      trendPercentage: json['trendPercentage'] != null
          ? (json['trendPercentage'] as num).toDouble()
          : null,
    );
  }

  /// 转换为JSON
  Map<String, dynamic> toJson() {
    return {
      'metricType': metricType.name,
      'average': average,
      'max': max,
      'min': min,
      'recordCount': recordCount,
      'startDate': startDate.toIso8601String(),
      'endDate': endDate.toIso8601String(),
      'standardDeviation': standardDeviation,
      'median': median,
      'trendPercentage': trendPercentage,
    };
  }
}

/// 血压专用统计数�?class BloodPressureStatistics {
  final double systolicAverage;
  final double diastolicAverage;
  final int systolicMax;
  final int diastolicMax;
  final int systolicMin;
  final int diastolicMin;
  final int recordCount;
  final DateTime startDate;
  final DateTime endDate;

  const BloodPressureStatistics({
    required this.systolicAverage,
    required this.diastolicAverage,
    required this.systolicMax,
    required this.diastolicMax,
    required this.systolicMin,
    required this.diastolicMin,
    required this.recordCount,
    required this.startDate,
    required this.endDate,
  });

  String get systolicAverageDisplay => systolicAverage.toStringAsFixed(0);
  String get diastolicAverageDisplay => diastolicAverage.toStringAsFixed(0);

  factory BloodPressureStatistics.fromJson(Map<String, dynamic> json) {
    return BloodPressureStatistics(
      systolicAverage: (json['systolicAverage'] as num).toDouble(),
      diastolicAverage: (json['diastolicAverage'] as num).toDouble(),
      systolicMax: json['systolicMax'] as int,
      diastolicMax: json['diastolicMax'] as int,
      systolicMin: json['systolicMin'] as int,
      diastolicMin: json['diastolicMin'] as int,
      recordCount: json['recordCount'] as int,
      startDate: DateTime.parse(json['startDate'] as String),
      endDate: DateTime.parse(json['endDate'] as String),
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'systolicAverage': systolicAverage,
      'diastolicAverage': diastolicAverage,
      'systolicMax': systolicMax,
      'diastolicMax': diastolicMax,
      'systolicMin': systolicMin,
      'diastolicMin': diastolicMin,
      'recordCount': recordCount,
      'startDate': startDate.toIso8601String(),
      'endDate': endDate.toIso8601String(),
    };
  }
}
