import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../models/exam_report.dart';
import '../../../core/network/api/exam_report_api.dart';

/// 检查报告API提供�?final examReportApiProvider = Provider<ExamReportApi>((ref) {
  return ExamReportApi();
});

/// 检查报告列表状态提供�?final examReportListProvider = FutureProvider<List<ExamReport>>((ref) async {
  final api = ref.watch(examReportApiProvider);
  return await api.getExamReports();
});

/// 检查报告详情状态提供�?final examReportDetailProvider = FutureProvider.family<ExamReport, String>((ref, reportId) async {
  final api = ref.watch(examReportApiProvider);
  return await api.getExamReportById(reportId);
});

/// 检查报告列表状态管理器
final examReportListNotifierProvider =
    StateNotifierProvider<ExamReportListNotifier, ExamReportListState>((ref) {
  return ExamReportListNotifier(ref);
});

/// 检查报告列表状�?class ExamReportListState {
  final List<ExamReport> reports;
  final bool isLoading;
  final String? error;
  final String filter; // 筛选条件：全部、X光、CT、MRI、超声、心电图、内�?  
  ExamReportListState({
    this.reports = const [],
    this.isLoading = false,
    this.error,
    this.filter = '全部',
  });
  
  ExamReportListState copyWith({
    List<ExamReport>? reports,
    bool? isLoading,
    String? error,
    String? filter,
  }) {
    return ExamReportListState(
      reports: reports ?? this.reports,
      isLoading: isLoading ?? this.isLoading,
      error: error,
      filter: filter ?? this.filter,
    );
  }
  
  /// 获取筛选后的报�?  List<ExamReport> get filteredReports {
    if (filter == '全部') return reports;
    return reports.where((report) => report.examName.contains(filter)).toList();
  }
}

class ExamReportListNotifier extends StateNotifier<ExamReportListState> {
  final Ref ref;
  
  ExamReportListNotifier(this.ref) : super(ExamReportListState()) {
    _loadReports();
  }
  
  /// 加载检查报告列�?  Future<void> _loadReports() async {
    state = state.copyWith(isLoading: true, error: null);
    try {
      final api = ref.read(examReportApiProvider);
      final reports = await api.getExamReports();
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
