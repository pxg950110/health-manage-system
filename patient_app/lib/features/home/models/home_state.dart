import 'package:patient_app/core/models/health_overview.dart';
import 'package:patient_app/core/models/health_record.dart';

/// 首页状态
class HomeState {
  final HomeStatus status;
  final HealthOverview? healthOverview;
  final List<HealthRecord> recentRecords;
  final String? errorMessage;
  final bool isLoadingOverview;
  final bool isLoadingRecords;

  const HomeState({
    this.status = HomeStatus.initial,
    this.healthOverview,
    this.recentRecords = const [],
    this.errorMessage,
    this.isLoadingOverview = false,
    this.isLoadingRecords = false,
  });

  /// 初始状态
  factory HomeState.initial() => const HomeState();

  /// 加载中状态
  factory HomeState.loading() => const HomeState(
        status: HomeStatus.loading,
        isLoadingOverview: true,
      );

  /// 加载成功状态
  factory HomeState.loaded(HealthOverview data) => HomeState(
        status: HomeStatus.loaded,
        healthOverview: data,
      );

  /// 错误状态
  factory HomeState.error(String message) => HomeState(
        status: HomeStatus.error,
        errorMessage: message,
      );

  /// 复制并更新部分字段
  HomeState copyWith({
    HomeStatus? status,
    HealthOverview? healthOverview,
    List<HealthRecord>? recentRecords,
    String? errorMessage,
    bool? isLoadingOverview,
    bool? isLoadingRecords,
    bool clearError = false,
    bool clearHealthOverview = false,
    bool clearRecentRecords = false,
  }) {
    return HomeState(
      status: status ?? this.status,
      healthOverview: clearHealthOverview ? null : (healthOverview ?? this.healthOverview),
      recentRecords: clearRecentRecords ? [] : (recentRecords ?? this.recentRecords),
      errorMessage: clearError ? null : (errorMessage ?? this.errorMessage),
      isLoadingOverview: isLoadingOverview ?? this.isLoadingOverview,
      isLoadingRecords: isLoadingRecords ?? this.isLoadingRecords,
    );
  }

  /// 是否有健康概览数据
  bool get hasHealthOverview => healthOverview != null;

  /// 是否有最近记录
  bool get hasRecentRecords => recentRecords.isNotEmpty;

  /// 是否正在加载任何数据
  bool get isLoading => isLoadingOverview || isLoadingRecords;

  /// 是否有错误
  bool get hasError => errorMessage != null && errorMessage!.isNotEmpty;

  @override
  String toString() {
    return 'HomeState(status: $status, healthOverview: $healthOverview, recentRecords: ${recentRecords.length} items, errorMessage: $errorMessage)';
  }
}

/// 首页状态枚举
enum HomeStatus {
  initial,  // 初始
  loading,  // 加载中
  loaded,   // 已加载
  error,    // 错误
}
