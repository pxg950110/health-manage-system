import 'package:equatable/equatable.dart';
import 'medication.dart';

/// 创建用药提醒请求
class CreateMedicationRequest extends Equatable {
  final String name;
  final String dosage;
  final MedicationFrequency frequency;
  final List<ReminderTimeInput> reminderTimes;
  final DateTime startDate;
  final DateTime? endDate;
  final String? notes;

  const CreateMedicationRequest({
    required this.name,
    required this.dosage,
    required this.frequency,
    required this.reminderTimes,
    required this.startDate,
    this.endDate,
    this.notes,
  });

  Map<String, dynamic> toJson() {
    return {
      'name': name,
      'dosage': dosage,
      'frequency': frequency.name,
      'reminderTimes': reminderTimes.map((e) => e.toJson()).toList(),
      'startDate': startDate.toIso8601String(),
      'endDate': endDate?.toIso8601String(),
      'notes': notes,
    };
  }

  @override
  List<Object?> get props => [
        name,
        dosage,
        frequency,
        reminderTimes,
        startDate,
        endDate,
        notes,
      ];
}

/// 更新用药提醒请求
class UpdateMedicationRequest extends Equatable {
  final String? name;
  final String? dosage;
  final MedicationFrequency? frequency;
  final List<ReminderTimeInput>? reminderTimes;
  final DateTime? startDate;
  final DateTime? endDate;
  final String? notes;
  final bool? isActive;

  const UpdateMedicationRequest({
    this.name,
    this.dosage,
    this.frequency,
    this.reminderTimes,
    this.startDate,
    this.endDate,
    this.notes,
    this.isActive,
  });

  Map<String, dynamic> toJson() {
    return {
      if (name != null) 'name': name,
      if (dosage != null) 'dosage': dosage,
      if (frequency != null) 'frequency': frequency!.name,
      if (reminderTimes != null)
        'reminderTimes': reminderTimes!.map((e) => e.toJson()).toList(),
      if (startDate != null) 'startDate': startDate!.toIso8601String(),
      if (endDate != null) 'endDate': endDate!.toIso8601String(),
      if (notes != null) 'notes': notes,
      if (isActive != null) 'isActive': isActive,
    };
  }

  @override
  List<Object?> get props => [
        name,
        dosage,
        frequency,
        reminderTimes,
        startDate,
        endDate,
        notes,
        isActive,
      ];
}

/// 提醒时间输入
class ReminderTimeInput extends Equatable {
  final int hour;
  final int minute;

  const ReminderTimeInput({
    required this.hour,
    required this.minute,
  });

  Map<String, dynamic> toJson() {
    return {
      'hour': hour,
      'minute': minute,
    };
  }

  @override
  List<Object?> get props => [hour, minute];
}
