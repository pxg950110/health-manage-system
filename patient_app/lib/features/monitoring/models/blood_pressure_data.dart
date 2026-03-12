import 'package:patient_app/features/monitoring/models/metric_type.dart';

/// 血压数据模�?class BloodPressureData {
  final String id;
  final int systolic; // 收缩�?  final int diastolic; // 舒张�?  final int? pulse; // 脉搏
  final DateTime recordedAt;
  final String? note;
  final String? arm; // 左臂/右臂
  final String? position; // 坐姿/卧姿
  final String trend; // 'up', 'down', 'stable'

  const BloodPressureData({
    required this.id,
    required this.systolic,
    required this.diastolic,
    this.pulse,
    required this.recordedAt,
    this.note,
    this.arm,
    this.position,
    this.trend = 'stable',
  });

  /// 是否正常
  bool get isNormal =>
      systolic >= 90 && systolic <= 140 && diastolic >= 60 && diastolic <= 90;

  /// 是否偏高
  bool get isHigh => systolic > 140 || diastolic > 90;

  /// 是否偏低
  bool get isLow => systolic < 90 || diastolic < 60;

  /// 获取状态描�?  String get statusDescription {
    if (isHigh) return '偏高';
    if (isLow) return '偏低';
    return '正常';
  }

  /// 格式化显示�?  String get displayValue => '$systolic/$diastolic';

  /// 从JSON创建
  factory BloodPressureData.fromJson(Map<String, dynamic> json) {
    return BloodPressureData(
      id: json['id'] as String,
      systolic: json['systolic'] as int,
      diastolic: json['diastolic'] as int,
      pulse: json['pulse'] as int?,
      recordedAt: DateTime.parse(json['recordedAt'] as String),
      note: json['note'] as String?,
      arm: json['arm'] as String?,
      position: json['position'] as String?,
      trend: json['trend'] as String? ?? 'stable',
    );
  }

  /// 转换为JSON
  Map<String, dynamic> toJson() {
    return {
      'id': id,
      'systolic': systolic,
      'diastolic': diastolic,
      'pulse': pulse,
      'recordedAt': recordedAt.toIso8601String(),
      'note': note,
      'arm': arm,
      'position': position,
      'trend': trend,
    };
  }

  /// 复制并修�?  BloodPressureData copyWith({
    String? id,
    int? systolic,
    int? diastolic,
    int? pulse,
    DateTime? recordedAt,
    String? note,
    String? arm,
    String? position,
    String? trend,
  }) {
    return BloodPressureData(
      id: id ?? this.id,
      systolic: systolic ?? this.systolic,
      diastolic: diastolic ?? this.diastolic,
      pulse: pulse ?? this.pulse,
      recordedAt: recordedAt ?? this.recordedAt,
      note: note ?? this.note,
      arm: arm ?? this.arm,
      position: position ?? this.position,
      trend: trend ?? this.trend,
    );
  }
}
