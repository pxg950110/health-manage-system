import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:patient_app/core/models/health_overview.dart';
import 'package:patient_app/core/models/health_record.dart';
import 'package:patient_app/core/network/api/health_api.dart';
import 'package:patient_app/features/home/models/home_state.dart';

/// 健康API提供者
final healthApiProvider = Provider<HealthApi>((ref) {
  return HealthApi();
});

/// 首页状态提供者
final homeStateProvider =
    StateNotifierProvider<HomeNotifier, HomeState>((ref) {
  return HomeNotifier(ref);
});

/// 首页状态管理器
class HomeNotifier extends StateNotifier<HomeState> {
  final Ref ref;

  HomeNotifier(this.ref) : super(HomeState.initial()) {
    // 初始化时加载数据
    loadInitialData();
  }

  /// 加载初始数据
  Future<void> loadInitialData() async {
    await Future.wait([
      loadHealthOverview(),
      loadRecentRecords(),
    ]);
  }

  /// 刷新所有数据
  Future<void> refresh() async {
    state = state.copyWith(
      isLoadingOverview: true,
      isLoadingRecords: true,
      clearError: true,
    );
    await loadInitialData();
  }

  /// 加载健康概览数据
  Future<void> loadHealthOverview() async {
    state = state.copyWith(isLoadingOverview: true, clearError: true);

    try {
      final api = ref.read(healthApiProvider);
      final response = await api.getHealthOverview();

      if (response.success && response.data != null) {
        state = state.copyWith(
          status: HomeStatus.loaded,
          healthOverview: response.data,
          isLoadingOverview: false,
        );
      } else {
        // 使用默认数据（用于演示）
        state = state.copyWith(
          status: HomeStatus.loaded,
          healthOverview: HealthOverview.defaultData(),
          isLoadingOverview: false,
        );
      }
    } catch (e) {
      // 出错时也使用默认数据
      state = state.copyWith(
        status: HomeStatus.loaded,
        healthOverview: HealthOverview.defaultData(),
        isLoadingOverview: false,
        errorMessage: e.toString(),
      );
    }
  }

  /// 加载最近健康记录
  Future<void> loadRecentRecords() async {
    state = state.copyWith(isLoadingRecords: true);

    try {
      final api = ref.read(healthApiProvider);
      final response = await api.getRecentRecords(limit: 5);

      if (response.success && response.data != null) {
        state = state.copyWith(
          recentRecords: response.data!,
          isLoadingRecords: false,
        );
      } else {
        // 使用默认数据（用于演示）
        state = state.copyWith(
          recentRecords: HealthRecord.getDefaultRecords(),
          isLoadingRecords: false,
        );
      }
    } catch (e) {
      // 出错时也使用默认数据
      state = state.copyWith(
        recentRecords: HealthRecord.getDefaultRecords(),
        isLoadingRecords: false,
      );
    }
  }

  /// 添加新的健康记录
  Future<bool> addHealthRecord(HealthRecord record) async {
    try {
      final newRecords = [record, ...state.recentRecords];
      // 保持最多5条记录
      if (newRecords.length > 5) {
        newRecords.removeRange(5, newRecords.length);
      }
      state = state.copyWith(recentRecords: newRecords);
      return true;
    } catch (e) {
      state = state.copyWith(errorMessage: e.toString());
      return false;
    }
  }

  /// 清除错误信息
  void clearError() {
    state = state.copyWith(clearError: true);
  }
}

/// 健康评分提供者（便捷访问）
final healthScoreProvider = Provider<int>((ref) {
  final homeState = ref.watch(homeStateProvider);
  return homeState.healthOverview?.score ?? 0;
});

/// 最近记录提供者（便捷访问）
final recentRecordsProvider = Provider<List<HealthRecord>>((ref) {
  final homeState = ref.watch(homeStateProvider);
  return homeState.recentRecords;
});

/// 是否正在加载提供者
final isHomeLoadingProvider = Provider<bool>((ref) {
  final homeState = ref.watch(homeStateProvider);
  return homeState.isLoading;
});
