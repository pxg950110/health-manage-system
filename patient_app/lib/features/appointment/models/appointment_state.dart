import 'package:freezed_annotation/freezed_annotation.dart';
import 'appointment.dart';

part 'appointment_state.freezed.dart';

@freezed
class AppointmentState with _$AppointmentState {
  const factory AppointmentState({
    @Default(false) bool isLoading,
    @Default([]) List<Appointment> appointments,
    Appointment? selectedAppointment,
    String? errorMessage,
    @Default(AppointmentFilter.all) AppointmentFilter currentFilter,
  }) = _AppointmentState;
}

enum AppointmentFilter {
  all,
  pending,
  completed,
  cancelled,
}
