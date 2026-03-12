import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../models/medical_record.dart';
import '../../../core/network/api/medical_record_api.dart';

/// 病历记录API提供�?final medicalRecordApiProvider = Provider<MedicalRecordApi>((ref) {
  return MedicalRecordApi();
});

/// 病历列表状态提供�?final medicalRecordListProvider = FutureProvider<List<MedicalRecord>>((ref) async {
  final api = ref.watch(medicalRecordApiProvider);
  return await api.getMedicalRecords();
});

/// 病历详情状态提供�?final medicalRecordDetailProvider = FutureProvider.family<MedicalRecord, String>((ref, recordId) async {
  final api = ref.watch(medicalRecordApiProvider);
  return await api.getMedicalRecordById(recordId);
});

/// 病历列表状态管理器
final medicalRecordListNotifierProvider =
    StateNotifierProvider<MedicalRecordListNotifier, MedicalRecordListState>((ref) {
  return MedicalRecordListNotifier(ref);
});

/// 病历列表状�?class MedicalRecordListState {
  final List<MedicalRecord> records;
  final bool isLoading;
  final String? error;
  final String filter; // 筛选条件：全部、门诊、住院、急诊
  
  MedicalRecordListState({
    this.records = const [],
    this.isLoading = false,
    this.error,
    this.filter = '全部',
  });
  
  MedicalRecordListState copyWith({
    List<MedicalRecord>? records,
    bool? isLoading,
    String? error,
    String? filter,
  }) {
    return MedicalRecordListState(
      records: records ?? this.records,
      isLoading: isLoading ?? this.isLoading,
      error: error,
      filter: filter ?? this.filter,
    );
  }
  
  /// 获取筛选后的记�?  List<MedicalRecord> get filteredRecords {
    if (filter == '全部') return records;
    return records.where((record) => record.visitType == filter).toList();
  }
}

class MedicalRecordListNotifier extends StateNotifier<MedicalRecordListState> {
  final Ref ref;
  
  MedicalRecordListNotifier(this.ref) : super(MedicalRecordListState()) {
    _loadRecords();
  }
  
  /// 加载病历列表
  Future<void> _loadRecords() async {
    state = state.copyWith(isLoading: true, error: null);
    try {
      final api = ref.read(medicalRecordApiProvider);
      final records = await api.getMedicalRecords();
      state = state.copyWith(records: records, isLoading: false);
    } catch (error) {
      state = state.copyWith(isLoading: false, error: error.toString());
    }
  }
  
  /// 设置筛选条�?  void setFilter(String filter) {
    state = state.copyWith(filter: filter);
  }
  
  /// 搜索病历
  Future<void> searchRecords(String keyword) async {
    state = state.copyWith(isLoading: true, error: null);
    try {
      final api = ref.read(medicalRecordApiProvider);
      final records = await api.searchMedicalRecords(keyword);
      state = state.copyWith(records: records, isLoading: false);
    } catch (error) {
      state = state.copyWith(isLoading: false, error: error.toString());
    }
  }
  
  /// 刷新列表
  Future<void> refresh() async {
    await _loadRecords();
  }
}
