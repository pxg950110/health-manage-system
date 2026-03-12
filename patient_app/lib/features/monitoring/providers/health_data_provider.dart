import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:patient_app/features/monitoring/models/health_data.dart';
import 'package:patient_app/features/monitoring/models/health_trend_data.dart';
import 'package:patient_app/features/monitoring/models/metric_type.dart';
import 'package:patient_app/core/network/api/health_data_api.dart';

/// 健康数据状�?class HealthDataState {
  final HealthData todayData;
  final List<HealthTrendData> weeklyTrend;
  final bool isLoading;
  final String? error;

  const HealthDataState({
    this.todayData = HealthData.empty,
    this.weeklyTrend = const [],
    this.isLoading = false,
    this.error,
  });

  HealthDataState copyWith({
    HealthData? todayData,
    List<HealthTrendData>? weeklyTrend,
    bool? isLoading,
    String? error,
  }) {
    return HealthDataState(
      todayData: todayData ?? this.todayData,
      weeklyTrend: weeklyTrend ?? this.weeklyTrend,
      isLoading: isLoading ?? this.isLoading,
      error: error,
    );
  }
}

/// 健康数据Notifier
class HealthDataNotifier extends StateNotifier<AsyncValue<HealthDataState>> {
  final HealthDataApi _api;

  HealthDataNotifier(this._api) : super(const AsyncValue.loading()) {
    loadHealthData();
  }

  /// 加载健康数据
  Future<void> loadHealthData() async {
    state = const AsyncValue.loading();
    
    try {
      final data = await _api.getTodayHealthData();
      final trend = await _api.getWeeklyTrend();
      
      state = AsyncValue.data(HealthDataState(
        todayData: data,
        weeklyTrend: trend,
      ));
    } catch (e, st) {
      state = AsyncValue.error(e, st);
    }
  }

  /// 刷新数据
  Future<void> refresh() async {
    await loadHealthData();
  }

  /// 记录血压数�?  Future<bool> recordBloodPressure({
    required int systolic,
    required int diastolic,
    int? pulse,
    String? note,
    String? arm,
    String? position,
  }) async {
    try {
      await _api.recordBloodPressure(
        systolic: systolic,
        diastolic: diastolic,
        pulse: pulse,
        note: note,
        arm: arm,
        position: position,
      );
      await refresh();
      return true;
    } catch (e) {
      return false;
    }
  }

  /// 记录血糖数�?  Future<bool> recordBloodGlucose({
    required double value,
    String? measurementType,
    String? note,
  }) async {
    try {
      await _api.recordBloodGlucose(
        value: value,
        measurementType: measurementType,
        note: note,
      );
      await refresh();
      return true;
    } catch (e) {
      return false;
    }
  }

  /// 记录体重数据
  Future<bool> recordWeight({
    required double value,
    double? height,
    double? bodyFat,
    double? muscleMass,
    String? note,
  }) async {
    try {
      await _api.recordWeight(
        value: value,
        height: height,
        bodyFat: bodyFat,
        muscleMass: muscleMass,
        note: note,
      );
      await refresh();
      return true;
    } catch (e) {
      return false;
    }
  }

  /// 记录心率数据
  Future<bool> recordHeartRate({
    required int value,
    String? activityState,
    String? note,
  }) async {
    try {
      await _api.recordHeartRate(
        value: value,
        activityState: activityState,
        note: note,
      );
      await refresh();
      return true;
    } catch (e) {
      return false;
    }
  }

  /// 获取指定指标的趋势数�?  Future<List<HealthTrendData>> getTrendData(
    MetricType metricType, {
    int days = 7,
  }) async {
    try {
      return await _api.getTrendData(metricType, days: days);
    } catch (e) {
      return [];
    }
  }
}

/// 健康数据Provider
final healthDataProvider = StateNotifierProvider<HealthDataNotifier, AsyncValue<HealthDataState>>((ref) {
  return HealthDataNotifier(HealthDataApi());
});

/// 血压趋势Provider
final bloodPressureTrendProvider = FutureProvider.family<List<HealthTrendData>, int>((ref, days) async {
  final api = HealthDataApi();
  return api.getTrendData(MetricType.bloodPressure, days: days);
});

/// 血糖趋势Provider
final bloodGlucoseTrendProvider = FutureProvider.family<List<HealthTrendData>, int>((ref, days) async {
  final api = HealthDataApi();
  return api.getTrendData(MetricType.bloodGlucose, days: days);
});

/// 心率趋势Provider
final heartRateTrendProvider = FutureProvider.family<List<HealthTrendData>, int>((ref, days) async {
  final api = HealthDataApi();
  return api.getTrendData(MetricType.heartRate, days: days);
});

/// 体重趋势Provider
final weightTrendProvider = FutureProvider.family<List<HealthTrendData>, int>((ref, days) async {
  final api = HealthDataApi();
  return api.getTrendData(MetricType.weight, days: days);
});
