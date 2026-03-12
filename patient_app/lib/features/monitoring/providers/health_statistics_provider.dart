import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:patient_app/features/monitoring/models/health_statistics.dart';
import 'package:patient_app/features/monitoring/models/metric_type.dart';
import 'package:patient_app/core/network/api/health_statistics_api.dart';

/// 统计时间范围
enum StatisticsRange {
  week(7, '7�?),
  month(30, '30�?),
  quarter(90, '90�?);

  final int days;
  final String label;
  const StatisticsRange(this.days, this.label);
}

/// 健康统计数据状�?class HealthStatisticsState {
  final Map<String, HealthStatistics> statistics;
  final BloodPressureStatistics? bloodPressureStats;
  final StatisticsRange selectedRange;
  final bool isLoading;
  final String? error;

  const HealthStatisticsState({
    this.statistics = const {},
    this.bloodPressureStats,
    this.selectedRange = StatisticsRange.week,
    this.isLoading = false,
    this.error,
  });

  HealthStatisticsState copyWith({
    Map<String, HealthStatistics>? statistics,
    BloodPressureStatistics? bloodPressureStats,
    StatisticsRange? selectedRange,
    bool? isLoading,
    String? error,
  }) {
    return HealthStatisticsState(
      statistics: statistics ?? this.statistics,
      bloodPressureStats: bloodPressureStats ?? this.bloodPressureStats,
      selectedRange: selectedRange ?? this.selectedRange,
      isLoading: isLoading ?? this.isLoading,
      error: error,
    );
  }
}

/// 健康统计Notifier
class HealthStatisticsNotifier extends StateNotifier<HealthStatisticsState> {
  final HealthStatisticsApi _api;

  HealthStatisticsNotifier(this._api) : super(const HealthStatisticsState()) {
    loadAllStatistics();
  }

  /// 加载所有统计数�?  Future<void> loadAllStatistics() async {
    state = state.copyWith(isLoading: true, error: null);
    
    try {
      final days = state.selectedRange.days;
      
      // 加载各指标的统计数据
      final statistics = <String, HealthStatistics>{};
      
      for (final type in [
        MetricType.bloodGlucose,
        MetricType.heartRate,
        MetricType.weight,
      ]) {
        final stats = await _api.getStatistics(type, days: days);
        statistics[type.name] = stats;
      }
      
      // 加载血压专项统�?      final bpStats = await _api.getBloodPressureStatistics(days: days);
      
      state = state.copyWith(
        statistics: statistics,
        bloodPressureStats: bpStats,
        isLoading: false,
      );
    } catch (e) {
      state = state.copyWith(
        isLoading: false,
        error: e.toString(),
      );
    }
  }

  /// 更改时间范围
  Future<void> changeRange(StatisticsRange range) async {
    state = state.copyWith(selectedRange: range);
    await loadAllStatistics();
  }

  /// 刷新数据
  Future<void> refresh() async {
    await loadAllStatistics();
  }
}

/// 健康统计Provider
final healthStatisticsProvider = StateNotifierProvider<HealthStatisticsNotifier, HealthStatisticsState>((ref) {
  return HealthStatisticsNotifier(HealthStatisticsApi());
});

/// 单个指标统计Provider
final metricStatisticsProvider = FutureProvider.family<HealthStatistics, (MetricType, int)>((ref, params) async {
  final (metricType, days) = params;
  final api = HealthStatisticsApi();
  return api.getStatistics(metricType, days: days);
});

/// 血压统计Provider
final bloodPressureStatisticsProvider = FutureProvider.family<BloodPressureStatistics?, int>((ref, days) async {
  final api = HealthStatisticsApi();
  return api.getBloodPressureStatistics(days: days);
});
