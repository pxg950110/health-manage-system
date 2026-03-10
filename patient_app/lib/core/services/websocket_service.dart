import 'dart:async';
import 'dart:convert';
import 'package:web_socket_channel/web_socket_channel.dart';
import 'package:web_socket_channel/status.dart' as status;
import 'package:flutter_riverpod/flutter_riverpod.dart';

class WebSocketService {
  WebSocketChannel? _channel;
  final String baseUrl;
  Timer? _reconnectTimer;
  Timer? _heartbeatTimer;
  String? _token;
  bool _isConnecting = false;
  
  final _messageController = StreamController<dynamic>.broadcast();
  final _connectionController = StreamController<bool>.broadcast();
  
  WebSocketService({required this.baseUrl});
  
  Stream<dynamic> get stream => _messageController.stream;
  Stream<bool> get connectionStream => _connectionController.stream;
  bool get isConnected => _channel != null && !_isConnecting;
  
  void connect(String token) {
    if (_isConnecting || _channel != null) return;
    
    _token = token;
    _isConnecting = true;
    
    try {
      _channel = WebSocketChannel.connect(
        Uri.parse('ws://$baseUrl/ws?token=$token'),
      );
      
      _channel!.ready.then((_) {
        _isConnecting = false;
        _connectionController.add(true);
        _startHeartbeat();
        
        _channel!.stream.listen(
          _handleMessage,
          onError: _handleError,
          onDone: _handleDisconnect,
        );
      }).catchError((error) {
        _isConnecting = false;
        _handleError(error);
      });
    } catch (e) {
      _isConnecting = false;
      _handleError(e);
    }
  }
  
  void _handleMessage(dynamic data) {
    try {
      final message = jsonDecode(data);
      _messageController.add(message);
    } catch (e) {
      _messageController.add(data);
    }
  }
  
  void _handleError(dynamic error) {
    print('WebSocket error: $error');
    _connectionController.add(false);
    _scheduleReconnect();
  }
  
  void _handleDisconnect() {
    print('WebSocket disconnected');
    _connectionController.add(false);
    _stopHeartbeat();
    _scheduleReconnect();
  }
  
  void _scheduleReconnect() {
    _reconnectTimer?.cancel();
    _reconnectTimer = Timer(const Duration(seconds: 5), () {
      if (_token != null) {
        disconnect();
        connect(_token!);
      }
    });
  }
  
  void _startHeartbeat() {
    _heartbeatTimer?.cancel();
    _heartbeatTimer = Timer.periodic(const Duration(seconds: 30), (_) {
      send({'type': 'ping'});
    });
  }
  
  void _stopHeartbeat() {
    _heartbeatTimer?.cancel();
    _heartbeatTimer = null;
  }
  
  void send(dynamic data) {
    if (_channel == null) return;
    
    try {
      final jsonData = data is String ? data : jsonEncode(data);
      _channel!.sink.add(jsonData);
    } catch (e) {
      print('Failed to send message: $e');
    }
  }
  
  void disconnect() {
    _reconnectTimer?.cancel();
    _stopHeartbeat();
    
    try {
      _channel?.sink.close(status.goingAway);
    } catch (e) {
      print('Error closing WebSocket: $e');
    }
    
    _channel = null;
    _isConnecting = false;
    _connectionController.add(false);
  }
  
  void dispose() {
    disconnect();
    _messageController.close();
    _connectionController.close();
  }
}

final webSocketServiceProvider = Provider<WebSocketService>((ref) {
  final service = WebSocketService(baseUrl: 'localhost:8080');
  
  ref.onDispose(() {
    service.dispose();
  });
  
  return service;
});
