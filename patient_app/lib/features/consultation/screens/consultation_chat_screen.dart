import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../providers/consultation_chat_provider.dart';
import '../widgets/message_bubble.dart';
import '../widgets/message_input.dart';
import '../models/consultation.dart';
import '../../../features/auth/providers/auth_provider.dart';

class ConsultationChatScreen extends ConsumerStatefulWidget {
  final String doctorId;
  final String? consultationId;
  
  const ConsultationChatScreen({
    super.key,
    required this.doctorId,
    this.consultationId,
  });
  
  @override
  ConsumerState<ConsultationChatScreen> createState() => _ConsultationChatScreenState();
}

class _ConsultationChatScreenState extends ConsumerState<ConsultationChatScreen> {
  final ScrollController _scrollController = ScrollController();
  
  @override
  Widget build(BuildContext context) {
    final chatState = ref.watch(consultationChatProvider(widget.doctorId));
    final currentUser = ref.read(authProvider).user;
    
    return Scaffold(
      appBar: AppBar(
        title: Row(
          children: [
            CircleAvatar(
              radius: 18,
              backgroundImage: chatState.doctor?.avatar != null
                  ? NetworkImage(chatState.doctor!.avatar!)
                  : null,
              child: chatState.doctor?.avatar == null
                  ? const Icon(Icons.person, size: 20)
                  : null,
            ),
            const SizedBox(width: 8),
            Expanded(
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(
                    chatState.doctor?.name ?? '医生',
                    style: const TextStyle(fontSize: 16),
                  ),
                  Row(
                    children: [
                      Container(
                        width: 6,
                        height: 6,
                        decoration: BoxDecoration(
                          shape: BoxShape.circle,
                          color: chatState.doctor?.isOnline == true 
                              ? Colors.green 
                              : Colors.grey,
                        ),
                      ),
                      const SizedBox(width: 4),
                      Text(
                        chatState.doctor?.isOnline == true ? '在线' : '离线',
                        style: TextStyle(
                          fontSize: 12,
                          color: chatState.doctor?.isOnline == true 
                              ? Colors.green 
                              : Colors.grey,
                        ),
                      ),
                    ],
                  ),
                ],
              ),
            ),
          ],
        ),
        actions: [
          IconButton(
            icon: const Icon(Icons.more_vert),
            onPressed: () {
              _showMoreOptions();
            },
          ),
        ],
      ),
      body: Column(
        children: [
          // 问诊状态提示
          if (chatState.consultation?.status == ConsultationStatus.waiting)
            Container(
              color: Colors.orange.shade50,
              padding: const EdgeInsets.all(8),
              child: Row(
                children: [
                  Icon(Icons.info, color: Colors.orange, size: 16),
                  const SizedBox(width: 8),
                  Expanded(
                    child: Text(
                      '等待医生回复中...',
                      style: TextStyle(fontSize: 12, color: Colors.orange),
                    ),
                  ),
                ],
              ),
            ),
          
          // 连接状态提示
          if (!chatState.isConnected)
            Container(
              color: Colors.red.shade50,
              padding: const EdgeInsets.all(8),
              child: Row(
                children: [
                  Icon(Icons.wifi_off, color: Colors.red, size: 16),
                  const SizedBox(width: 8),
                  Expanded(
                    child: Text(
                      '网络连接已断开，正在重连...',
                      style: TextStyle(fontSize: 12, color: Colors.red),
                    ),
                  ),
                ],
              ),
            ),
          
          // 消息列表
          Expanded(
            child: chatState.isLoading
                ? const Center(child: CircularProgressIndicator())
                : chatState.error != null
                    ? Center(
                        child: Column(
                          mainAxisAlignment: MainAxisAlignment.center,
                          children: [
                            const Icon(Icons.error_outline, size: 48, color: Colors.grey),
                            const SizedBox(height: 16),
                            Text('加载失败: ${chatState.error}'),
                            const SizedBox(height: 16),
                            ElevatedButton(
                              onPressed: () {
                                ref.invalidate(consultationChatProvider(widget.doctorId));
                              },
                              child: const Text('重试'),
                            ),
                          ],
                        ),
                      )
                    : ListView.builder(
                        controller: _scrollController,
                        padding: const EdgeInsets.all(16),
                        itemCount: chatState.messages.length,
                        itemBuilder: (context, index) {
                          final message = chatState.messages[index];
                          return MessageBubble(
                            message: message,
                            isMe: message.senderId == currentUser?.id,
                          );
                        },
                      ),
          ),
          
          // 消息输入框
          MessageInput(
            onSend: (text) {
              ref.read(consultationChatProvider(widget.doctorId).notifier).sendMessage(text);
              _scrollToBottom();
            },
            onSendImage: () {
              _sendImage();
            },
            onSendVoice: () {
              _sendVoice();
            },
          ),
        ],
      ),
    );
  }
  
  void _scrollToBottom() {
    WidgetsBinding.instance.addPostFrameCallback((_) {
      if (_scrollController.hasClients) {
        _scrollController.animateTo(
          _scrollController.position.maxScrollExtent,
          duration: const Duration(milliseconds: 300),
          curve: Curves.easeOut,
        );
      }
    });
  }
  
  void _sendImage() async {
    // TODO: 实现图片选择和发送
    // final picker = ImagePicker();
    // final image = await picker.pickImage(source: ImageSource.gallery);
    // if (image != null) {
    //   ref.read(consultationChatProvider(widget.doctorId).notifier).sendImage(image.path);
    // }
  }
  
  void _sendVoice() async {
    // TODO: 实现语音录制和发送
  }
  
  void _showMoreOptions() {
    showModalBottomSheet(
      context: context,
      builder: (context) => SafeArea(
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            ListTile(
              leading: const Icon(Icons.description),
              title: const Text('查看处方'),
              onTap: () {
                Navigator.pop(context);
                // TODO: 跳转到处方页面
              },
            ),
            ListTile(
              leading: const Icon(Icons.history),
              title: const Text('问诊记录'),
              onTap: () {
                Navigator.pop(context);
                // TODO: 跳转到问诊记录页面
              },
            ),
            ListTile(
              leading: const Icon(Icons.cancel),
              title: const Text('结束问诊'),
              onTap: () {
                Navigator.pop(context);
                _showEndConsultationDialog();
              },
            ),
          ],
        ),
      ),
    );
  }
  
  void _showEndConsultationDialog() {
    showDialog(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('结束问诊'),
        content: const Text('确定要结束本次问诊吗？'),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(context),
            child: const Text('取消'),
          ),
          ElevatedButton(
            onPressed: () {
              Navigator.pop(context);
              // TODO: 结束问诊
              Navigator.pop(context);
            },
            child: const Text('确定'),
          ),
        ],
      ),
    );
  }
  
  @override
  void dispose() {
    _scrollController.dispose();
    super.dispose();
  }
}
