import 'package:flutter/material.dart';

class MessageInput extends StatefulWidget {
  final Function(String) onSend;
  final VoidCallback onSendImage;
  final VoidCallback onSendVoice;
  
  const MessageInput({
    super.key,
    required this.onSend,
    required this.onSendImage,
    required this.onSendVoice,
  });
  
  @override
  State<MessageInput> createState() => _MessageInputState();
}

class _MessageInputState extends State<MessageInput> {
  final TextEditingController _controller = TextEditingController();
  final FocusNode _focusNode = FocusNode();
  bool _isComposing = false;
  
  @override
  void initState() {
    super.initState();
    _controller.addListener(_onTextChanged);
  }
  
  void _onTextChanged() {
    setState(() {
      _isComposing = _controller.text.isNotEmpty;
    });
  }
  
  @override
  Widget build(BuildContext context) {
    return Container(
      padding: const EdgeInsets.all(8),
      decoration: BoxDecoration(
        color: Colors.white,
        boxShadow: [
          BoxShadow(
            color: Colors.grey.shade300,
            blurRadius: 4,
            offset: const Offset(0, -2),
          ),
        ],
      ),
      child: SafeArea(
        child: Row(
          crossAxisAlignment: CrossAxisAlignment.end,
          children: [
            // 图片按钮
            IconButton(
              icon: const Icon(Icons.image_outlined),
              onPressed: widget.onSendImage,
              color: Colors.grey.shade600,
            ),
            
            // 语音按钮
            IconButton(
              icon: const Icon(Icons.mic_none),
              onPressed: widget.onSendVoice,
              color: Colors.grey.shade600,
            ),
            
            // 输入框
            Expanded(
              child: Container(
                decoration: BoxDecoration(
                  color: Colors.grey.shade100,
                  borderRadius: BorderRadius.circular(24),
                ),
                child: TextField(
                  controller: _controller,
                  focusNode: _focusNode,
                  decoration: const InputDecoration(
                    hintText: '输入消息',
                    border: InputBorder.none,
                    contentPadding: EdgeInsets.symmetric(
                      horizontal: 16,
                      vertical: 8,
                    ),
                  ),
                  maxLines: 5,
                  minLines: 1,
                  textInputAction: TextInputAction.send,
                  onSubmitted: _sendMessage,
                ),
              ),
            ),
            
            const SizedBox(width: 8),
            
            // 发送按钮
            AnimatedContainer(
              duration: const Duration(milliseconds: 200),
              child: IconButton(
                icon: Icon(
                  _isComposing ? Icons.send : Icons.send_outlined,
                ),
                color: _isComposing 
                    ? Theme.of(context).primaryColor 
                    : Colors.grey.shade400,
                onPressed: _isComposing 
                    ? () => _sendMessage(_controller.text)
                    : null,
              ),
            ),
          ],
        ),
      ),
    );
  }
  
  void _sendMessage(String text) {
    if (text.trim().isEmpty) return;
    
    widget.onSend(text);
    _controller.clear();
    _focusNode.unfocus();
  }
  
  @override
  void dispose() {
    _controller.removeListener(_onTextChanged);
    _controller.dispose();
    _focusNode.dispose();
    super.dispose();
  }
}
