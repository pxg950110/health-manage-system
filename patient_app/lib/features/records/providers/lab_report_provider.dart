import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../models/lab_report.dart';
import '../../../core/network/api/lab_report_api.dart';

/// 检验报告API提供�?final labReportApiProvider = Provider<LabReportApi>((ref) {
  return LabReportApi();
});

/// 检验报告列表状态提供�?final labReportListProvider = FutureProvider<List<LabReport>>((ref) async {
  final api = ref.watch(labReportApiProvider);
  return await api.getLabReports();
});

/// 检验报告详情状态提供�?final labReportDetailProvider = FutureProvider.family<LabReport, String>((ref, reportId) async {
  final api = ref.watch(labReportApiProvider);
  return await api.getLabReportById(reportId);
});

/// 检验报告列表状态管理器
final labReportListNotifierProvider =
    StateNotifierProvider<LabReportListNotifier, LabReportListState>((ref) {
  return LabReportListNotifier(ref);
});

/// 检验报告列表状�?class LabReportListState {
  final List<LabReport> reports;
  final bool isLoading;
  final String? error;
  final String filter; // 筛选条件：全部、血常规、尿常规、生化、免�?  
  LabReportListState({
    this.reports = const [],
    this.isLoading = false,
    this.error,
    this.filter = '全部',
  });
  
  LabReportListState copyWith({
    List<LabReport>? reports,
    bool? isLoading,
    String? error,
    String? filter,
  }) {
    return LabReportListState(
      reports: reports ?? this.reports,
      isLoading: isLoading ?? this.isLoading,
      error: error,
      filter: filter ?? this.filter,
    );
  }
  
  /// 获取筛选后的报�?  List<LabReport> get filteredReports {
    if (filter == '全部') return reports;
    return reports.where((report) => report.testName.contains(filter)).toList();
  }
}

class LabReportListNotifier extends StateNotifier<LabReportListState> {
  final Ref ref;
  
  LabReportListNotifier(this.ref) : super(LabReportListState()) {
    _loadReports();
  }
  
  /// 加载检验报告列�?  Future<void> _loadReports() async {
    state = state.copyWith(isLoading: true, error: null);
    try {
      final api = ref.read(labReportApiProvider);
      final reports = await api.getLabReports();
      state = state.copyWith(reports: reports, isLoading: false);
    } catch (error) {
      state = state.copyWith(isLoading: false, error: error.toString());
    }
  }
  
  /// 设置筛选条�?  void setFilter(String filter) {
    state = state.copyWith(filter: filter);
  }
  
  /// 刷新列表
  Future<void> refresh() async {
    await _loadReports();
  }
}
