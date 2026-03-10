import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../../../core/network/api/hospital_api.dart';
import '../../../core/network/dio_client.dart';
import '../models/hospital.dart';

// Hospital API Provider
final hospitalApiProvider = Provider<HospitalApi>((ref) {
  return HospitalApi(ref.watch(dioClientProvider));
});

// Hospital List State
final hospitalListProvider =
    StateNotifierProvider<HospitalListNotifier, AsyncValue<List<Hospital>>>(
  (ref) => HospitalListNotifier(ref.watch(hospitalApiProvider)),
);

class HospitalListNotifier extends StateNotifier<AsyncValue<List<Hospital>>> {
  final HospitalApi _api;

  HospitalListNotifier(this._api) : super(const AsyncValue.loading()) {
    loadHospitals();
  }

  Future<void> loadHospitals() async {
    state = const AsyncValue.loading();
    try {
      final response = await _api.getHospitals();
      state = AsyncValue.data(response.data);
    } catch (error, stackTrace) {
      state = AsyncValue.error(error, stackTrace);
    }
  }

  Future<void> searchHospitals(String keyword) async {
    state = const AsyncValue.loading();
    try {
      if (keyword.isEmpty) {
        await loadHospitals();
        return;
      }
      final response = await _api.searchHospitals(keyword);
      state = AsyncValue.data(response.data);
    } catch (error, stackTrace) {
      state = AsyncValue.error(error, stackTrace);
    }
  }

  Future<void> loadNearbyHospitals(
    double latitude,
    double longitude, {
    double radius = 10.0,
  }) async {
    state = const AsyncValue.loading();
    try {
      final response = await _api.getNearbyHospitals(
        latitude: latitude,
        longitude: longitude,
        radius: radius,
      );
      state = AsyncValue.data(response.data);
    } catch (error, stackTrace) {
      state = AsyncValue.error(error, stackTrace);
    }
  }
}

// Hospital Detail Provider
final hospitalDetailProvider =
    FutureProvider.family<Hospital, String>((ref, hospitalId) async {
  final api = ref.watch(hospitalApiProvider);
  final response = await api.getHospitalById(hospitalId);
  return response.data;
});
