import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../../../core/network/api/appointment_api.dart';
import '../../../core/network/dio_client.dart';
import '../models/appointment.dart';
import '../models/create_appointment_request.dart';
import '../models/appointment_state.dart';

// Appointment API Provider
final appointmentApiProvider = Provider<AppointmentApi>((ref) {
  return AppointmentApi(ref.watch(dioClientProvider));
});

// Appointment State Notifier
final appointmentProvider =
    StateNotifierProvider<AppointmentNotifier, AppointmentState>(
  (ref) => AppointmentNotifier(ref.watch(appointmentApiProvider)),
);

class AppointmentNotifier extends StateNotifier<AppointmentState> {
  final AppointmentApi _api;

  AppointmentNotifier(this._api) : super(const AppointmentState()) {
    loadAppointments();
  }

  Future<void> loadAppointments() async {
    state = state.copyWith(isLoading: true, errorMessage: null);

    try {
      final response = await _api.getAppointments();
      state = state.copyWith(
        isLoading: false,
        appointments: response.data,
      );
    } catch (error) {
      state = state.copyWith(
        isLoading: false,
        errorMessage: error.toString(),
      );
    }
  }

  Future<void> filterAppointments(AppointmentFilter filter) async {
    state = state.copyWith(currentFilter: filter, isLoading: true);

    try {
      String? status;
      switch (filter) {
        case AppointmentFilter.pending:
          status = 'pending';
          break;
        case AppointmentFilter.completed:
          status = 'completed';
          break;
        case AppointmentFilter.cancelled:
          status = 'cancelled';
          break;
        case AppointmentFilter.all:
          status = null;
          break;
      }

      final response = await _api.getAppointments(status: status);
      state = state.copyWith(
        isLoading: false,
        appointments: response.data,
      );
    } catch (error) {
      state = state.copyWith(
        isLoading: false,
        errorMessage: error.toString(),
      );
    }
  }

  Future<bool> createAppointment(CreateAppointmentRequest request) async {
    try {
      final response = await _api.createAppointment(request);
      await loadAppointments();
      return true;
    } catch (error) {
      state = state.copyWith(errorMessage: error.toString());
      return false;
    }
  }

  Future<bool> cancelAppointment(String appointmentId, {String? reason}) async {
    try {
      await _api.cancelAppointment(
        appointmentId,
        CancelAppointmentRequest(
          appointmentId: appointmentId,
          cancelReason: reason,
        ),
      );
      await loadAppointments();
      return true;
    } catch (error) {
      state = state.copyWith(errorMessage: error.toString());
      return false;
    }
  }

  void selectAppointment(Appointment? appointment) {
    state = state.copyWith(selectedAppointment: appointment);
  }

  void clearError() {
    state = state.copyWith(errorMessage: null);
  }
}

// Appointment Detail Provider
final appointmentDetailProvider =
    FutureProvider.family<Appointment, String>((ref, appointmentId) async {
  final api = ref.watch(appointmentApiProvider);
  final response = await api.getAppointmentById(appointmentId);
  return response.data;
});

// Filtered Appointments Provider
final filteredAppointmentsProvider = Provider<List<Appointment>>((ref) {
  final state = ref.watch(appointmentProvider);
  final appointments = state.appointments;
  final filter = state.currentFilter;

  switch (filter) {
    case AppointmentFilter.pending:
      return appointments
          .where((a) => a.status == AppointmentStatus.pending)
          .toList();
    case AppointmentFilter.completed:
      return appointments
          .where((a) => a.status == AppointmentStatus.completed)
          .toList();
    case AppointmentFilter.cancelled:
      return appointments
          .where((a) => a.status == AppointmentStatus.cancelled)
          .toList();
    case AppointmentFilter.all:
      return appointments;
  }
});
