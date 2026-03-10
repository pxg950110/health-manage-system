import 'package:freezed_annotation/freezed_annotation.dart';

part 'consultation.freezed.dart';
part 'consultation.g.dart';

enum ConsultationStatus {
  @JsonValue('waiting')
  waiting,
  @JsonValue('ongoing')
  ongoing,
  @JsonValue('completed')
  completed,
  @JsonValue('cancelled')
  cancelled,
}

@freezed
class Consultation with _$Consultation {
  const factory Consultation({
    required String id,
    required String patientId,
    required String doctorId,
    required String doctorName,
    String? doctorAvatar,
    required String department,
    required ConsultationStatus status,
    double? price,
    String? diagnosis,
    String? prescriptionId,
    required DateTime createdAt,
    DateTime? updatedAt,
    DateTime? completedAt,
    int? messageCount,
    String? lastMessage,
    DateTime? lastMessageTime,
  }) = _Consultation;

  factory Consultation.fromJson(Map<String, dynamic> json) =>
      _$ConsultationFromJson(json);
}
