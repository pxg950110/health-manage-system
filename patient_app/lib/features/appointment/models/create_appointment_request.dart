import 'package:freezed_annotation/freezed_annotation.dart';

part 'create_appointment_request.freezed.dart';
part 'create_appointment_request.g.dart';

@freezed
class CreateAppointmentRequest with _$CreateAppointmentRequest {
  const factory CreateAppointmentRequest({
    required String doctorId,
    required DateTime appointmentDate,
    required String timeSlotId,
    required String patientName,
    required String patientPhone,
    String? description,
  }) = _CreateAppointmentRequest;

  factory CreateAppointmentRequest.fromJson(Map<String, dynamic> json) =>
      _$CreateAppointmentRequestFromJson(json);
}

@freezed
class CancelAppointmentRequest with _$CancelAppointmentRequest {
  const factory CancelAppointmentRequest({
    required String appointmentId,
    String? cancelReason,
  }) = _CancelAppointmentRequest;

  factory CancelAppointmentRequest.fromJson(Map<String, dynamic> json) =>
      _$CancelAppointmentRequestFromJson(json);
}
