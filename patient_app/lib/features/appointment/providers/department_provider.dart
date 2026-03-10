import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../../../core/network/api/department_api.dart';
import '../../../core/network/dio_client.dart';
import '../models/department.dart';

// Department API Provider
final departmentApiProvider = Provider<DepartmentApi>((ref) {
  return DepartmentApi(ref.watch(dioClientProvider));
});

// Department List by Hospital
final departmentListProvider = FutureProvider.family<List<Department>, String>(
  (ref, hospitalId) async {
    final api = ref.watch(departmentApiProvider);
    final response = await api.getDepartmentsByHospital(hospitalId);
    return response.data;
  },
);

// Department Detail Provider
final departmentDetailProvider =
    FutureProvider.family<Department, String>((ref, departmentId) async {
  final api = ref.watch(departmentApiProvider);
  final response = await api.getDepartmentById(departmentId);
  return response.data;
});

// Department Categories Provider
final departmentCategoriesProvider =
    FutureProvider.family<List<String>, String>((ref, hospitalId) async {
  final api = ref.watch(departmentApiProvider);
  final response = await api.getDepartmentCategories(hospitalId);
  return response.data;
});

// Filtered Department List Provider
final filteredDepartmentListProvider = Provider.family<List<Department>,
    ({String hospitalId, String? category})>((ref, params) {
  final departmentsAsync = ref.watch(departmentListProvider(params.hospitalId));

  return departmentsAsync.when(
    data: (departments) {
      if (params.category == null || params.category == '全部') {
        return departments;
      }
      return departments
          .where((d) => d.category == params.category)
          .toList();
    },
    loading: () => [],
    error: (_, __) => [],
  );
});
