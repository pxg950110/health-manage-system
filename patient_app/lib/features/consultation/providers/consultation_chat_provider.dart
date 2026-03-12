import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../models/consultation_state.dart';
import '../models/chat_message.dart';
import '../models/consultation_doctor.dart';
import '../models/consultation.dart';
import '../../../core/services/websocket_service.dart';
import '../../../core/network/api/chat_api.dart';
import '../../auth/providers/auth_provider.dart';

final consultationChatProvider = StateNotifierProvider.family<ConsultationChatNotifier, ConsultationState, String>((ref, doctorId) {
  return ConsultationChatNotifier(ref, doctorId);
});

class ConsultationChatNotifier extends StateNotifier<ConsultationState> {
  final Ref ref;
  final String doctorId;
  final ChatApi _chatApi = ChatApi();
  final WebSocketService _webSocket;
  
  ConsultationChatNotifier(this.ref, this.doctorId) : _webSocket = ref.read(webSocketServiceProvider), super(const ConsultationState()) {
    _loadInitialData();
    _connectWebSocket();
  }
  
  Future<void> _loadInitialData() async {
    state = state.copyWith(isLoading: true);
    
    try {
      // 加载医生信息和历史消�?      final doctor = await _chatApi.getDoctorInfo(doctorId);
      final messages = await _chatApi.getMessages(doctorId);
      
      state = state.copyWith(
        doctor: doctor,
        messages: messages,
        isLoading: false,
      );
    } catch (e) {
      state = state.copyWith(
        isLoading: false,
        error: e.toString(),
      );
    }
  }
  
  void _connectWebSocket() {
    final user = ref.read(authProvider).user;
    if (user == null) return;
    
    _webSocket.connect(user.token);
    _webSocket.stream.listen(_handleWebSocketMessage);
    state = state.copyWith(isConnected: true);
  }
  
  void _handleWebSocketMessage(dynamic data) {
    // 处理WebSocket消息
    // TODO: 解析并更新消息列�?  }
  
  Future<void> sendMessage(String text) async {
    final user = ref.read(authProvider).user;
    if (user == null) return;
    
    final message = ChatMessage(
      id: DateTime.now().millisecondsSinceEpoch.toString(),
      consultationId: state.consultation?.id ?? '',
      senderId: user.id,
      senderName: user.name,
      senderAvatar: user.avatar,
      type: MessageType.text,
      content: text,
      createdAt: DateTime.now(),
    );
    
    state = state.copyWith(
      messages: [...state.messages, message],
    );
    
    try {
      await _chatApi.sendMessage(message);
    } catch (e) {
      state = state.copyWith(error: e.toString());
    }
  }
  
  Future<void> sendImage(String imagePath) async {
    final user = ref.read(authProvider).user;
    if (user == null) return;
    
    try {
      final imageUrl = await _chatApi.uploadImage(imagePath);
      
      final message = ChatMessage(
        id: DateTime.now().millisecondsSinceEpoch.toString(),
        consultationId: state.consultation?.id ?? '',
        senderId: user.id,
        senderName: user.name,
        senderAvatar: user.avatar,
        type: MessageType.image,
        content: imageUrl,
        createdAt: DateTime.now(),
      );
      
      state = state.copyWith(
        messages: [...state.messages, message],
      );
    } catch (e) {
      state = state.copyWith(error: e.toString());
    }
  }
  
  Future<void> sendVoice(String voicePath, int duration) async {
    final user = ref.read(authProvider).user;
    if (user == null) return;
    
    try {
      final voiceUrl = await _chatApi.uploadVoice(voicePath);
      
      final message = ChatMessage(
        id: DateTime.now().millisecondsSinceEpoch.toString(),
        consultationId: state.consultation?.id ?? '',
        senderId: user.id,
        senderName: user.name,
        senderAvatar: user.avatar,
        type: MessageType.voice,
        content: voiceUrl,
        duration: duration,
        createdAt: DateTime.now(),
      );
      
      state = state.copyWith(
        messages: [...state.messages, message],
      );
    } catch (e) {
      state = state.copyWith(error: e.toString());
    }
  }
  
  void receiveMessage(ChatMessage message) {
    state = state.copyWith(
      messages: [...state.messages, message],
    );
  }
  
  @override
  void dispose() {
    _webSocket.disconnect();
    super.dispose();
  }
}
