import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../../../core/network/api/doctor_api.dart';
import '../../../core/network/dio_client.dart';
import '../models/doctor.dart';
import '../models/doctor_schedule.dart';

// Doctor API Provider
final doctorApiProvider = Provider<DoctorApi>((ref) {
  return DoctorApi(ref.watch(dioClientProvider));
});

// Doctor List by Department
final doctorListProvider = FutureProvider.family<List<Doctor>, String>(
  (ref, departmentId) async {
    final api = ref.watch(doctorApiProvider);
    final response = await api.getDoctorsByDepartment(departmentId);
    return response.data;
  },
);

// Doctor Detail Provider
final doctorDetailProvider =
    FutureProvider.family<Doctor, String>((ref, doctorId) async {
  final api = ref.watch(doctorApiProvider);
  final response = await api.getDoctorById(doctorId);
  return response.data;
});

// Doctor Schedule Provider
final doctorScheduleProvider =
    FutureProvider.family<DoctorSchedule, String>((ref, doctorId) async {
  final api = ref.watch(doctorApiProvider);
  final response = await api.getDoctorSchedule(doctorId);
  return response.data;
});

// Doctor Search Provider
final doctorSearchProvider =
    StateNotifierProvider<DoctorSearchNotifier, AsyncValue<List<Doctor>>>(
  (ref) => DoctorSearchNotifier(ref.watch(doctorApiProvider)),
);

class DoctorSearchNotifier extends StateNotifier<AsyncValue<List<Doctor>>> {
  final DoctorApi _api;

  DoctorSearchNotifier(this._api) : super(const AsyncValue.data([]));

  Future<void> search(String keyword) async {
    if (keyword.isEmpty) {
      state = const AsyncValue.data([]);
      return;
    }

    state = const AsyncValue.loading();
    try {
      final response = await _api.searchDoctors(keyword);
      state = AsyncValue.data(response.data);
    } catch (error, stackTrace) {
      state = AsyncValue.error(error, stackTrace);
    }
  }
}
