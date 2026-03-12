import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:patient_app/core/network/api/api_client.dart';
import 'package:patient_app/core/network/api/medication_api.dart';
import '../models/medication.dart';
import '../models/create_medication_request.dart';
import '../models/check_in_request.dart';
import '../services/medication_notification_service.dart';
import 'package:flutter_local_notifications/flutter_local_notifications.dart';

/// 用药提醒API提供�?final medicationApiProvider = Provider<MedicationApi>((ref) {
  return MedicationApi(ApiClient.dio);
});

/// 通知服务提供�?final notificationServiceProvider = Provider<MedicationNotificationService>((ref) {
  final notifications = FlutterLocalNotificationsPlugin();
  return MedicationNotificationService(notifications);
});

/// 用药提醒列表状�?class MedicationListState {
  final List<Medication> medications;
  final bool isLoading;
  final String? error;

  const MedicationListState({
    this.medications = const [],
    this.isLoading = false,
    this.error,
  });

  MedicationListState copyWith({
    List<Medication>? medications,
    bool? isLoading,
    String? error,
  }) {
    return MedicationListState(
      medications: medications ?? this.medications,
      isLoading: isLoading ?? this.isLoading,
      error: error,
    );
  }
}

/// 用药提醒列表Notifier
class MedicationListNotifier extends StateNotifier<MedicationListState> {
  final MedicationApi _api;
  final MedicationNotificationService _notificationService;

  MedicationListNotifier(this._api, this._notificationService)
      : super(const MedicationListState());

  /// 加载用药提醒列表
  Future<void> loadMedications({String? patientId}) async {
    state = state.copyWith(isLoading: true, error: null);

    try {
      final response = await _api.getMedications(patientId: patientId);
      state = state.copyWith(
        medications: response.data,
        isLoading: false,
      );
    } catch (e) {
      state = state.copyWith(
        isLoading: false,
        error: e.toString(),
      );
    }
  }

  /// 刷新列表
  Future<void> refresh({String? patientId}) async {
    await loadMedications(patientId: patientId);
  }

  /// 删除用药提醒
  Future<bool> deleteMedication(String medicationId) async {
    try {
      await _api.deleteMedication(medicationId);
      state = state.copyWith(
        medications: state.medications
            .where((m) => m.id != medicationId)
            .toList(),
      );
      return true;
    } catch (e) {
      state = state.copyWith(error: e.toString());
      return false;
    }
  }

  /// 切换提醒状�?  Future<bool> toggleMedicationActive(String medicationId) async {
    try {
      final medication = state.medications.firstWhere((m) => m.id == medicationId);
      final updated = await _api.updateMedication(
        medicationId,
        UpdateMedicationRequest(isActive: !medication.isActive),
      );
      
      state = state.copyWith(
        medications: state.medications
            .map((m) => m.id == medicationId ? updated.data : m)
            .toList(),
      );
      
      // 更新通知
      if (updated.data.isActive) {
        await _notificationService.scheduleMedicationReminder(updated.data);
      } else {
        await _notificationService.cancelMedicationReminder(updated.data);
      }
      
      return true;
    } catch (e) {
      state = state.copyWith(error: e.toString());
      return false;
    }
  }
}

/// 用药提醒列表Provider
final medicationListProvider =
    StateNotifierProvider<MedicationListNotifier, MedicationListState>((ref) {
  final api = ref.watch(medicationApiProvider);
  final notificationService = ref.watch(notificationServiceProvider);
  return MedicationListNotifier(api, notificationService);
});

/// 单个用药提醒详情Provider
final medicationDetailProvider =
    FutureProvider.family<Medication?, String>((ref, medicationId) async {
  final api = ref.watch(medicationApiProvider);
  try {
    final response = await api.getMedicationById(medicationId);
    return response.data;
  } catch (e) {
    return null;
  }
});

/// 用药提醒操作Notifier
class MedicationActionNotifier extends StateNotifier<AsyncValue<void>> {
  final MedicationApi _api;
  final MedicationNotificationService _notificationService;

  MedicationActionNotifier(this._api, this._notificationService)
      : super(const AsyncValue.data(null));

  /// 创建用药提醒
  Future<Medication?> createMedication(CreateMedicationRequest request) async {
    state = const AsyncValue.loading();
    try {
      final response = await _api.createMedication(request);
      
      // 调度通知
      await _notificationService.scheduleMedicationReminder(response.data);
      
      state = const AsyncValue.data(null);
      return response.data;
    } catch (e, st) {
      state = AsyncValue.error(e, st);
      return null;
    }
  }

  /// 更新用药提醒
  Future<Medication?> updateMedication(
    String medicationId,
    UpdateMedicationRequest request,
  ) async {
    state = const AsyncValue.loading();
    try {
      final response = await _api.updateMedication(medicationId, request);
      
      // 重新调度通知
      await _notificationService.cancelMedicationReminder(response.data);
      if (response.data.isActive) {
        await _notificationService.scheduleMedicationReminder(response.data);
      }
      
      state = const AsyncValue.data(null);
      return response.data;
    } catch (e, st) {
      state = AsyncValue.error(e, st);
      return null;
    }
  }

  /// 打卡
  Future<bool> checkIn(CheckInRequest request) async {
    state = const AsyncValue.loading();
    try {
      await _api.checkIn(request);
      state = const AsyncValue.data(null);
      return true;
    } catch (e, st) {
      state = AsyncValue.error(e, st);
      return false;
    }
  }
}

/// 用药提醒操作Provider
final medicationActionProvider =
    StateNotifierProvider<MedicationActionNotifier, AsyncValue<void>>((ref) {
  final api = ref.watch(medicationApiProvider);
  final notificationService = ref.watch(notificationServiceProvider);
  return MedicationActionNotifier(api, notificationService);
});

/// 今日打卡统计Provider
final todayCheckInStatsProvider = Provider<Map<String, dynamic>>((ref) {
  final state = ref.watch(medicationListProvider);
  final now = DateTime.now();
  
  int total = 0;
  int checked = 0;
  
  for (final medication in state.medications) {
    if (medication.isActive) {
      total += medication.reminderTimes.length;
      if (medication.isCheckedToday(now)) {
        checked++;
      }
    }
  }
  
  return {
    'total': total,
    'checked': checked,
    'percentage': total > 0 ? (checked / total * 100).toStringAsFixed(0) : '0',
  };
});
