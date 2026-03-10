import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../models/consultation_doctor.dart';
import '../../../core/network/api/consultation_api.dart';

final consultationDoctorListProvider = FutureProvider.family<List<ConsultationDoctor>, String?>((ref, departmentId) async {
  final api = ConsultationApi();
  return await api.getConsultationDoctors(departmentId: departmentId);
});

final consultationDoctorDetailProvider = FutureProvider.family<ConsultationDoctor, String>((ref, doctorId) async {
  final api = ConsultationApi();
  return await api.getConsultationDoctorDetail(doctorId);
});
