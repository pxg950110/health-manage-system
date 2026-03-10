/// 心率数据模型
class HeartRateData {
  final String id;
  final int value; // 心率值 (bpm)
  final DateTime recordedAt;
  final String? activityState; // 静息/运动/睡眠
  final int? restingHeartRate; // 静息心率
  final int? maxHeartRate; // 最大心率
  final int? minHeartRate; // 最小心率
  final String? note;
  final String trend; // 'up', 'down', 'stable'

  const HeartRateData({
    required this.id,
    required this.value,
    required this.recordedAt,
    this.activityState,
    this.restingHeartRate,
    this.maxHeartRate,
    this.minHeartRate,
    this.note,
    this.trend = 'stable',
  });

  /// 是否正常（静息状态60-100）
  bool get isNormal {
    if (activityState == '静息') {
      return value >= 60 && value <= 100;
    }
    // 运动状态下心率会升高，根据年龄计算最大心率
    return value > 0 && value <= 220;
  }

  /// 是否偏高
  bool get isHigh {
    if (activityState == '静息') {
      return value > 100;
    }
    return false;
  }

  /// 是否偏低
  bool get isLow {
    if (activityState == '静息') {
      return value < 60;
    }
    return false;
  }

  /// 获取状态描述
  String get statusDescription {
    if (isHigh) return '偏高';
    if (isLow) return '偏低';
    return '正常';
  }

  /// 格式化显示值
  String get displayValue => value.toString();

  /// 从JSON创建
  factory HeartRateData.fromJson(Map<String, dynamic> json) {
    return HeartRateData(
      id: json['id'] as String,
      value: json['value'] as int,
      recordedAt: DateTime.parse(json['recordedAt'] as String),
      activityState: json['activityState'] as String?,
      restingHeartRate: json['restingHeartRate'] as int?,
      maxHeartRate: json['maxHeartRate'] as int?,
      minHeartRate: json['minHeartRate'] as int?,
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
      'activityState': activityState,
      'restingHeartRate': restingHeartRate,
      'maxHeartRate': maxHeartRate,
      'minHeartRate': minHeartRate,
      'note': note,
      'trend': trend,
    };
  }

  /// 复制并修改
  HeartRateData copyWith({
    String? id,
    int? value,
    DateTime? recordedAt,
    String? activityState,
    int? restingHeartRate,
    int? maxHeartRate,
    int? minHeartRate,
    String? note,
    String? trend,
  }) {
    return HeartRateData(
      id: id ?? this.id,
      value: value ?? this.value,
      recordedAt: recordedAt ?? this.recordedAt,
      activityState: activityState ?? this.activityState,
      restingHeartRate: restingHeartRate ?? this.restingHeartRate,
      maxHeartRate: maxHeartRate ?? this.maxHeartRate,
      minHeartRate: minHeartRate ?? this.minHeartRate,
      note: note ?? this.note,
      trend: trend ?? this.trend,
    );
  }
}
