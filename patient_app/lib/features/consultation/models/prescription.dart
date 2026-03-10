import 'package:freezed_annotation/freezed_annotation.dart';

part 'prescription.freezed.dart';
part 'prescription.g.dart';

@freezed
class PrescriptionMedicine with _$PrescriptionMedicine {
  const factory PrescriptionMedicine({
    required String name,
    required String dosage,
    required String frequency,
    required int quantity,
    String? usage,
  }) = _PrescriptionMedicine;

  factory PrescriptionMedicine.fromJson(Map<String, dynamic> json) =>
      _$PrescriptionMedicineFromJson(json);
}

@freezed
class Prescription with _$Prescription {
  const factory Prescription({
    required String id,
    required String consultationId,
    required String doctorName,
    required String patientName,
    required String diagnosis,
    required List<PrescriptionMedicine> medicines,
    required String advice,
    required DateTime createdAt,
    DateTime? validUntil,
  }) = _Prescription;

  factory Prescription.fromJson(Map<String, dynamic> json) =>
      _$PrescriptionFromJson(json);
}
