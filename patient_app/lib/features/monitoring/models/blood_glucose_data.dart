/// 血糖数据模�?class BloodGlucoseData {
  final String id;
  final double value; // 血糖�?(mmol/L)
  final DateTime recordedAt;
  final String? measurementType; // 空腹/餐后/随机
  final String? note;
  final String trend; // 'up', 'down', 'stable'

  const BloodGlucoseData({
    required this.id,
    required this.value,
    required this.recordedAt,
    this.measurementType,
    this.note,
    this.trend = 'stable',
  });

  /// 是否正常（空�?.9-6.1，餐�?h<7.8�?  bool get isNormal {
    if (measurementType == '空腹') {
      return value >= 3.9 && value <= 6.1;
    } else if (measurementType == '餐后2小时') {
      return value < 7.8;
    }
    return value >= 3.9 && value <= 11.1;
  }

  /// 是否偏高
  bool get isHigh {
    if (measurementType == '空腹') {
      return value > 6.1;
    } else if (measurementType == '餐后2小时') {
      return value >= 7.8;
    }
    return value > 11.1;
  }

  /// 是否偏低
  bool get isLow => value < 3.9;

  /// 获取状态描�?  String get statusDescription {
    if (isHigh) return '偏高';
    if (isLow) return '偏低';
    return '正常';
  }

  /// 格式化显示�?  String get displayValue => value.toStringAsFixed(1);

  /// 从JSON创建
  factory BloodGlucoseData.fromJson(Map<String, dynamic> json) {
    return BloodGlucoseData(
      id: json['id'] as String,
      value: (json['value'] as num).toDouble(),
      recordedAt: DateTime.parse(json['recordedAt'] as String),
      measurementType: json['measurementType'] as String?,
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
      'measurementType': measurementType,
      'note': note,
      'trend': trend,
    };
  }

  /// 复制并修�?  BloodGlucoseData copyWith({
    String? id,
    double? value,
    DateTime? recordedAt,
    String? measurementType,
    String? note,
    String? trend,
  }) {
    return BloodGlucoseData(
      id: id ?? this.id,
      value: value ?? this.value,
      recordedAt: recordedAt ?? this.recordedAt,
      measurementType: measurementType ?? this.measurementType,
      note: note ?? this.note,
      trend: trend ?? this.trend,
    );
  }
}
