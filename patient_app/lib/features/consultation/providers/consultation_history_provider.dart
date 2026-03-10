import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../models/consultation.dart';
import '../../../core/network/api/consultation_api.dart';

final consultationHistoryProvider = FutureProvider<List<Consultation>>((ref) async {
  final api = ConsultationApi();
  return await api.getConsultationHistory();
});

final consultationDetailProvider = FutureProvider.family<Consultation, String>((ref, consultationId) async {
  final api = ConsultationApi();
  return await api.getConsultationDetail(consultationId);
});
