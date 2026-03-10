import 'package:freezed_annotation/freezed_annotation.dart';
import 'doctor_schedule.dart';

part 'doctor.freezed.dart';
part 'doctor.g.dart';

@freezed
class Doctor with _$Doctor {
  const factory Doctor({
    required String id,
    required String name,
    required String title,
    required String departmentId,
    required String hospitalId,
    String? avatar,
    @Default(0.0) double rating,
    @Default(0) int patientCount,
    @Default([]) List<String> specialties,
    String? introduction,
    String? education,
    @Default([]) List<String> achievements,
    DoctorSchedule? schedule,
    @Default(0) double consultationFee,
  }) = _Doctor;

  factory Doctor.fromJson(Map<String, dynamic> json) =>
      _$DoctorFromJson(json);
}
