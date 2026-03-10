import 'package:freezed_annotation/freezed_annotation.dart';
import 'consultation.dart';
import 'consultation_doctor.dart';
import 'chat_message.dart';

part 'consultation_state.freezed.dart';

@freezed
class ConsultationState with _$ConsultationState {
  const factory ConsultationState({
    Consultation? consultation,
    ConsultationDoctor? doctor,
    @Default([]) List<ChatMessage> messages,
    @Default(false) bool isLoading,
    String? error,
    @Default(false) bool isConnected,
  }) = _ConsultationState;
}
