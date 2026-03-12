import 'package:patient_app/features/monitoring/models/metric_type.dart';

/// 健康趋势数据模型
class HealthTrendData {
  final DateTime date;
  final double value;
  final double? secondaryValue; // 用于血压等双值指�?  final MetricType metricType;

  const HealthTrendData({
    required this.date,
    required this.value,
    this.secondaryValue,
    required this.metricType,
  });

  /// 获取日期显示字符�?  String get dateLabel {
    return '${date.month}/${date.day}';
  }

  /// 获取完整日期显示字符�?  String get fullDateLabel {
    return '${date.year}-${date.month.toString().padLeft(2, '0')}-${date.day.toString().padLeft(2, '0')}';
  }

  /// 从JSON创建
  factory HealthTrendData.fromJson(Map<String, dynamic> json) {
    return HealthTrendData(
      date: DateTime.parse(json['date'] as String),
      value: (json['value'] as num).toDouble(),
      secondaryValue: json['secondaryValue'] != null
          ? (json['secondaryValue'] as num).toDouble()
          : null,
      metricType: MetricType.values.firstWhere(
        (e) => e.name == json['metricType'],
        orElse: () => MetricType.bloodPressure,
      ),
    );
  }

  /// 转换为JSON
  Map<String, dynamic> toJson() {
    return {
      'date': date.toIso8601String(),
      'value': value,
      'secondaryValue': secondaryValue,
      'metricType': metricType.name,
    };
  }
}

/// 健康趋势数据集合
class HealthTrendDataSet {
  final List<HealthTrendData> data;
  final MetricType metricType;
  final DateTime startDate;
  final DateTime endDate;
  final double? minValue;
  final double? maxValue;
  final double? averageValue;

  const HealthTrendDataSet({
    required this.data,
    required this.metricType,
    required this.startDate,
    required this.endDate,
    this.minValue,
    this.maxValue,
    this.averageValue,
  });

  /// 是否有数�?  bool get hasData => data.isNotEmpty;

  /// 数据点数�?  int get length => data.length;

  /// 从JSON创建
  factory HealthTrendDataSet.fromJson(Map<String, dynamic> json) {
    final dataList = (json['data'] as List)
        .map((e) => HealthTrendData.fromJson(e as Map<String, dynamic>))
        .toList();

    return HealthTrendDataSet(
      data: dataList,
      metricType: MetricType.values.firstWhere(
        (e) => e.name == json['metricType'],
        orElse: () => MetricType.bloodPressure,
      ),
      startDate: DateTime.parse(json['startDate'] as String),
      endDate: DateTime.parse(json['endDate'] as String),
      minValue: json['minValue'] != null
          ? (json['minValue'] as num).toDouble()
          : null,
      maxValue: json['maxValue'] != null
          ? (json['maxValue'] as num).toDouble()
          : null,
      averageValue: json['averageValue'] != null
          ? (json['averageValue'] as num).toDouble()
          : null,
    );
  }

  /// 转换为JSON
  Map<String, dynamic> toJson() {
    return {
      'data': data.map((e) => e.toJson()).toList(),
      'metricType': metricType.name,
      'startDate': startDate.toIso8601String(),
      'endDate': endDate.toIso8601String(),
      'minValue': minValue,
      'maxValue': maxValue,
      'averageValue': averageValue,
    };
  }
}
