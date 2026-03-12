import 'package:equatable/equatable.dart';

/// 用药频率枚举
enum MedicationFrequency {
  once,        // 每天一�?  twice,       // 每天两次
  threeTimes,  // 每天三次
  custom,      // 自定�?}

/// 用药提醒模型
class Medication extends Equatable {
  final String id;
  final String name;           // 药品名称
  final String dosage;         // 剂量
  final MedicationFrequency frequency;  // 用药频率
  final List<ReminderTime> reminderTimes;  // 提醒时间列表
  final DateTime startDate;    // 开始日�?  final DateTime? endDate;     // 结束日期
  final String? notes;         // 备注
  final bool isActive;         // 是否启用
  final List<CheckInRecord> checkInRecords;  // 打卡记录
  final DateTime createdAt;
  final DateTime? updatedAt;

  const Medication({
    required this.id,
    required this.name,
    required this.dosage,
    required this.frequency,
    required this.reminderTimes,
    required this.startDate,
    this.endDate,
    this.notes,
    this.isActive = true,
    this.checkInRecords = const [],
    required this.createdAt,
    this.updatedAt,
  });

  /// 检查今天是否已打卡
  bool isCheckedToday(DateTime date) {
    final today = DateTime(date.year, date.month, date.day);
    return checkInRecords.any((record) {
      final recordDate = DateTime(
        record.checkedAt.year,
        record.checkedAt.month,
        record.checkedAt.day,
      );
      return recordDate == today;
    });
  }

  /// 获取下次提醒时间
  String get nextReminderTime {
    if (reminderTimes.isEmpty) return '无提�?;
    
    final now = DateTime.now();
    for (final time in reminderTimes) {
      final scheduledTime = DateTime(
        now.year,
        now.month,
        now.day,
        time.hour,
        time.minute,
      );
      if (scheduledTime.isAfter(now)) {
        return '${time.hour.toString().padLeft(2, '0')}:${time.minute.toString().padLeft(2, '0')}';
      }
    }
    
    // 如果今天的提醒时间都过了，返回明天的第一个提�?    return '明天 ${reminderTimes.first.hour.toString().padLeft(2, '0')}:${reminderTimes.first.minute.toString().padLeft(2, '0')}';
  }

  /// 获取频率显示文本
  String get frequencyText {
    switch (frequency) {
      case MedicationFrequency.once:
        return '每天一�?;
      case MedicationFrequency.twice:
        return '每天两次';
      case MedicationFrequency.threeTimes:
        return '每天三次';
      case MedicationFrequency.custom:
        return '自定�?;
    }
  }

  Medication copyWith({
    String? id,
    String? name,
    String? dosage,
    MedicationFrequency? frequency,
    List<ReminderTime>? reminderTimes,
    DateTime? startDate,
    DateTime? endDate,
    String? notes,
    bool? isActive,
    List<CheckInRecord>? checkInRecords,
    DateTime? createdAt,
    DateTime? updatedAt,
  }) {
    return Medication(
      id: id ?? this.id,
      name: name ?? this.name,
      dosage: dosage ?? this.dosage,
      frequency: frequency ?? this.frequency,
      reminderTimes: reminderTimes ?? this.reminderTimes,
      startDate: startDate ?? this.startDate,
      endDate: endDate ?? this.endDate,
      notes: notes ?? this.notes,
      isActive: isActive ?? this.isActive,
      checkInRecords: checkInRecords ?? this.checkInRecords,
      createdAt: createdAt ?? this.createdAt,
      updatedAt: updatedAt ?? this.updatedAt,
    );
  }

  factory Medication.fromJson(Map<String, dynamic> json) {
    return Medication(
      id: json['id'] as String,
      name: json['name'] as String,
      dosage: json['dosage'] as String,
      frequency: MedicationFrequency.values.firstWhere(
        (e) => e.name == json['frequency'],
        orElse: () => MedicationFrequency.once,
      ),
      reminderTimes: (json['reminderTimes'] as List<dynamic>?)
              ?.map((e) => ReminderTime.fromJson(e as Map<String, dynamic>))
              .toList() ??
          [],
      startDate: DateTime.parse(json['startDate'] as String),
      endDate: json['endDate'] != null
          ? DateTime.parse(json['endDate'] as String)
          : null,
      notes: json['notes'] as String?,
      isActive: json['isActive'] as bool? ?? true,
      checkInRecords: (json['checkInRecords'] as List<dynamic>?)
              ?.map((e) => CheckInRecord.fromJson(e as Map<String, dynamic>))
              .toList() ??
          [],
      createdAt: DateTime.parse(json['createdAt'] as String),
      updatedAt: json['updatedAt'] != null
          ? DateTime.parse(json['updatedAt'] as String)
          : null,
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'id': id,
      'name': name,
      'dosage': dosage,
      'frequency': frequency.name,
      'reminderTimes': reminderTimes.map((e) => e.toJson()).toList(),
      'startDate': startDate.toIso8601String(),
      'endDate': endDate?.toIso8601String(),
      'notes': notes,
      'isActive': isActive,
      'checkInRecords': checkInRecords.map((e) => e.toJson()).toList(),
      'createdAt': createdAt.toIso8601String(),
      'updatedAt': updatedAt?.toIso8601String(),
    };
  }

  @override
  List<Object?> get props => [
        id,
        name,
        dosage,
        frequency,
        reminderTimes,
        startDate,
        endDate,
        notes,
        isActive,
        checkInRecords,
        createdAt,
        updatedAt,
      ];
}

/// 提醒时间模型
class ReminderTime extends Equatable {
  final int hour;
  final int minute;

  const ReminderTime({
    required this.hour,
    required this.minute,
  });

  String get formatted =>
      '${hour.toString().padLeft(2, '0')}:${minute.toString().padLeft(2, '0')}';

  factory ReminderTime.fromJson(Map<String, dynamic> json) {
    return ReminderTime(
      hour: json['hour'] as int,
      minute: json['minute'] as int,
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'hour': hour,
      'minute': minute,
    };
  }

  @override
  List<Object?> get props => [hour, minute];
}

/// 打卡记录模型
class CheckInRecord extends Equatable {
  final String id;
  final DateTime checkedAt;
  final String? notes;

  const CheckInRecord({
    required this.id,
    required this.checkedAt,
    this.notes,
  });

  factory CheckInRecord.fromJson(Map<String, dynamic> json) {
    return CheckInRecord(
      id: json['id'] as String,
      checkedAt: DateTime.parse(json['checkedAt'] as String),
      notes: json['notes'] as String?,
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'id': id,
      'checkedAt': checkedAt.toIso8601String(),
      'notes': notes,
    };
  }

  @override
  List<Object?> get props => [id, checkedAt, notes];
}
