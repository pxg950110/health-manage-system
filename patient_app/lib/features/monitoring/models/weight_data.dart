/// 体重数据模型
class WeightData {
  final String id;
  final double value; // 体重值 (kg)
  final DateTime recordedAt;
  final double? height; // 身高 (cm)，用于计算BMI
  final double? bodyFat; // 体脂率 (%)
  final double? muscleMass; // 肌肉量 (kg)
  final String? note;
  final String trend; // 'up', 'down', 'stable'

  const WeightData({
    required this.id,
    required this.value,
    required this.recordedAt,
    this.height,
    this.bodyFat,
    this.muscleMass,
    this.note,
    this.trend = 'stable',
  });

  /// 计算BMI
  double? get bmi {
    if (height == null || height! <= 0) return null;
    final heightInMeters = height! / 100;
    return value / (heightInMeters * heightInMeters);
  }

  /// BMI是否正常 (18.5-24)
  bool? get isBmiNormal {
    final bmiValue = bmi;
    if (bmiValue == null) return null;
    return bmiValue >= 18.5 && bmiValue < 24;
  }

  /// 获取BMI状态描述
  String? get bmiStatusDescription {
    final bmiValue = bmi;
    if (bmiValue == null) return null;
    if (bmiValue < 18.5) return '偏瘦';
    if (bmiValue < 24) return '正常';
    if (bmiValue < 28) return '超重';
    return '肥胖';
  }

  /// 格式化显示值
  String get displayValue => value.toStringAsFixed(1);

  /// 从JSON创建
  factory WeightData.fromJson(Map<String, dynamic> json) {
    return WeightData(
      id: json['id'] as String,
      value: (json['value'] as num).toDouble(),
      recordedAt: DateTime.parse(json['recordedAt'] as String),
      height: json['height'] != null ? (json['height'] as num).toDouble() : null,
      bodyFat: json['bodyFat'] != null ? (json['bodyFat'] as num).toDouble() : null,
      muscleMass: json['muscleMass'] != null ? (json['muscleMass'] as num).toDouble() : null,
      note: json['note'] as String?,
      trend: json['trend'] as String? ?? 'stable',
    );
  }

  /// 转换为JSON
  Map<String, dynamic> toJson() {
    return {
      'id': id,
      'value': value,
      'recordedAt': recordedAt.toIso8601String(),
      'height': height,
      'bodyFat': bodyFat,
      'muscleMass': muscleMass,
      'note': note,
      'trend': trend,
    };
  }

  /// 复制并修改
  WeightData copyWith({
    String? id,
    double? value,
    DateTime? recordedAt,
    double? height,
    double? bodyFat,
    double? muscleMass,
    String? note,
    String? trend,
  }) {
    return WeightData(
      id: id ?? this.id,
      value: value ?? this.value,
      recordedAt: recordedAt ?? this.recordedAt,
      height: height ?? this.height,
      bodyFat: bodyFat ?? this.bodyFat,
      muscleMass: muscleMass ?? this.muscleMass,
      note: note ?? this.note,
      trend: trend ?? this.trend,
    );
  }
}
