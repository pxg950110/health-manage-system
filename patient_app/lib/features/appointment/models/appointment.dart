import 'package:freezed_annotation/freezed_annotation.dart';

part 'appointment.freezed.dart';
part 'appointment.g.dart';

enum AppointmentStatus {
  pending('待就诊', 'pending'),
  completed('已完成', 'completed'),
  cancelled('已取消', 'cancelled'),
  expired('已过期', 'expired');

  final String label;
  final String value;

  const AppointmentStatus(this.label, this.value);
}

@freezed
class Appointment with _$Appointment {
  const factory Appointment({
    required String id,
    required String patientId,
    required String doctorId,
    required String hospitalId,
    required String departmentId,
    required DateTime appointmentDate,
    required String timeSlot,
    required AppointmentStatus status,
    String? patientName,
    String? patientPhone,
    String? description,
    String? doctorName,
    String? doctorTitle,
    String? hospitalName,
    String? departmentName,
    @Default(0) double consultationFee,
    DateTime? createdAt,
    DateTime? updatedAt,
    String? cancelReason,
  }) = _Appointment;

  factory Appointment.fromJson(Map<String, dynamic> json) =>
      _$AppointmentFromJson(json);
}
