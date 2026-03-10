import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../models/prescription.dart';
import '../../../core/network/api/prescription_api.dart';

final prescriptionProvider = FutureProvider.family<Prescription, String>((ref, prescriptionId) async {
  final api = PrescriptionApi();
  return await api.getPrescription(prescriptionId);
});

final prescriptionsByConsultationProvider = FutureProvider.family<List<Prescription>, String>((ref, consultationId) async {
  final api = PrescriptionApi();
  return await api.getPrescriptionsByConsultation(consultationId);
});
