import 'package:freezed_annotation/freezed_annotation.dart';

part 'doctor_schedule.freezed.dart';
part 'doctor_schedule.g.dart';

@freezed
class DoctorSchedule with _$DoctorSchedule {
  const factory DoctorSchedule({
    required String doctorId,
    @Default([]) List<ScheduleDay> availableDays,
    @Default([]) List<TimeSlot> timeSlots,
  }) = _DoctorSchedule;

  factory DoctorSchedule.fromJson(Map<String, dynamic> json) =>
      _$DoctorScheduleFromJson(json);
}

@freezed
class ScheduleDay with _$ScheduleDay {
  const factory ScheduleDay({
    required DateTime date,
    @Default(false) bool isAvailable,
    @Default(0) int availableSlots,
    @Default(0) int totalSlots,
  }) = _ScheduleDay;

  factory ScheduleDay.fromJson(Map<String, dynamic> json) =>
      _$ScheduleDayFromJson(json);
}

@freezed
class TimeSlot with _$TimeSlot {
  const factory TimeSlot({
    required String id,
    required DateTime startTime,
    required DateTime endTime,
    @Default(false) bool isAvailable,
    @Default(0) int maxPatients,
    @Default(0) int bookedPatients,
  }) = _TimeSlot;

  factory TimeSlot.fromJson(Map<String, dynamic> json) =>
      _$TimeSlotFromJson(json);
}
