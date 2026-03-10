/// 健康记录数据模型
class HealthRecord {
  final String id;
  final String type;
  final String title;
  final String value;
  final String unit;
  final DateTime recordedAt;
  final String? notes;
  final RecordStatus status;

  const HealthRecord({
    required this.id,
    required this.type,
    required this.title,
    required this.value,
    required this.unit,
    required this.recordedAt,
    this.notes,
    this.status = RecordStatus.normal,
  });

  factory HealthRecord.fromJson(Map<String, dynamic> json) {
    return HealthRecord(
      id: json['id'] as String? ?? '',
      type: json['type'] as String? ?? '',
      title: json['title'] as String? ?? '',
      value: json['value'] as String? ?? '',
      unit: json['unit'] as String? ?? '',
      recordedAt: json['recordedAt'] != null
          ? DateTime.parse(json['recordedAt'] as String)
          : DateTime.now(),
      notes: json['notes'] as String?,
      status: RecordStatus.values.firstWhere(
        (e) => e.name == json['status'],
        orElse: () => RecordStatus.normal,
      ),
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'id': id,
      'type': type,
      'title': title,
      'value': value,
      'unit': unit,
      'recordedAt': recordedAt.toIso8601String(),
      'notes': notes,
      'status': status.name,
    };
  }

  /// 获取显示值（带单位）
  String get displayValue => '$value $unit';

  /// 获取默认的最近记录（用于演示）
  static List<HealthRecord> getDefaultRecords() {
    return [
      HealthRecord(
        id: '1',
        type: 'blood_pressure',
        title: '血压记录',
        value: '120/80',
        unit: 'mmHg',
        recordedAt: DateTime.now().subtract(const Duration(hours: 2)),
        status: RecordStatus.normal,
      ),
      HealthRecord(
        id: '2',
        type: 'blood_sugar',
        title: '血糖记录',
        value: '5.6',
        unit: 'mmol/L',
        recordedAt: DateTime.now().subtract(const Duration(hours: 5)),
        status: RecordStatus.normal,
      ),
      HealthRecord(
        id: '3',
        type: 'heart_rate',
        title: '心率记录',
        value: '72',
        unit: 'bpm',
        recordedAt: DateTime.now().subtract(const Duration(hours: 8)),
        status: RecordStatus.normal,
      ),
    ];
  }
}

/// 记录状态枚举
enum RecordStatus {
  normal,    // 正常
  warning,   // 警告
  danger,    // 危险
}

extension RecordStatusExtension on RecordStatus {
  String get label {
    switch (this) {
      case RecordStatus.normal:
        return '正常';
      case RecordStatus.warning:
        return '偏高';
      case RecordStatus.danger:
        return '异常';
    }
  }
}

/// 记录类型枚举
enum RecordType {
  bloodPressure,  // 血压
  bloodSugar,     // 血糖
  heartRate,      // 心率
  weight,         // 体重
  temperature,    // 体温
  oxygenSaturation, // 血氧
}

extension RecordTypeExtension on RecordType {
  String get label {
    switch (this) {
      case RecordType.bloodPressure:
        return '血压';
      case RecordType.bloodSugar:
        return '血糖';
      case RecordType.heartRate:
        return '心率';
      case RecordType.weight:
        return '体重';
      case RecordType.temperature:
        return '体温';
      case RecordType.oxygenSaturation:
        return '血氧';
    }
  }

  String get value {
    return toString().split('.').last;
  }
}
