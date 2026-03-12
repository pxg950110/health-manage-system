import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:patient_app/features/monitoring/services/iot_device_service.dart';
import 'package:patient_app/features/monitoring/models/health_data.dart';

/// IoT设备状�?class IoTDeviceState {
  final List<IoTDevice> discoveredDevices;
  final IoTDevice? connectedDevice;
  final IoTDeviceStatus connectionStatus;
  final bool isScanning;
  final String? error;

  const IoTDeviceState({
    this.discoveredDevices = const [],
    this.connectedDevice,
    this.connectionStatus = IoTDeviceStatus.disconnected,
    this.isScanning = false,
    this.error,
  });

  IoTDeviceState copyWith({
    List<IoTDevice>? discoveredDevices,
    IoTDevice? connectedDevice,
    IoTDeviceStatus? connectionStatus,
    bool? isScanning,
    String? error,
  }) {
    return IoTDeviceState(
      discoveredDevices: discoveredDevices ?? this.discoveredDevices,
      connectedDevice: connectedDevice ?? this.connectedDevice,
      connectionStatus: connectionStatus ?? this.connectionStatus,
      isScanning: isScanning ?? this.isScanning,
      error: error,
    );
  }
}

/// IoT设备Notifier
class IoTDeviceNotifier extends StateNotifier<IoTDeviceState> {
  final IoTDeviceService _service;

  IoTDeviceNotifier(this._service) : super(const IoTDeviceState());

  /// 扫描设备
  Future<void> scanDevices() async {
    state = state.copyWith(isScanning: true, error: null);
    
    try {
      final devices = await _service.scanDevices();
      state = state.copyWith(
        discoveredDevices: devices,
        isScanning: false,
      );
    } catch (e) {
      state = state.copyWith(
        isScanning: false,
        error: e.toString(),
      );
    }
  }

  /// 连接设备
  Future<bool> connectDevice(String deviceId) async {
    state = state.copyWith(
      connectionStatus: IoTDeviceStatus.connecting,
      error: null,
    );
    
    try {
      final success = await _service.connectDevice(deviceId);
      
      if (success) {
        // 从已发现设备列表中找到设�?        final device = state.discoveredDevices.firstWhere(
          (d) => d.id == deviceId,
          orElse: () => IoTDevice(
            id: deviceId,
            name: 'Unknown Device',
            type: 'Unknown',
          ),
        );
        
        state = state.copyWith(
          connectedDevice: device.copyWith(
            status: IoTDeviceStatus.connected,
          ),
          connectionStatus: IoTDeviceStatus.connected,
        );
        return true;
      } else {
        state = state.copyWith(
          connectionStatus: IoTDeviceStatus.error,
          error: '连接失败',
        );
        return false;
      }
    } catch (e) {
      state = state.copyWith(
        connectionStatus: IoTDeviceStatus.error,
        error: e.toString(),
      );
      return false;
    }
  }

  /// 断开连接
  Future<void> disconnect() async {
    await _service.disconnectDevice();
    state = state.copyWith(
      connectedDevice: null,
      connectionStatus: IoTDeviceStatus.disconnected,
    );
  }

  /// 同步数据
  Future<HealthData?> syncData() async {
    if (state.connectionStatus != IoTDeviceStatus.connected) {
      return null;
    }
    
    try {
      return await _service.syncData();
    } catch (e) {
      state = state.copyWith(error: e.toString());
      return null;
    }
  }

  /// 清除错误
  void clearError() {
    state = state.copyWith(error: null);
  }
}

/// IoT设备Provider
final iotDeviceProvider = StateNotifierProvider<IoTDeviceNotifier, IoTDeviceState>((ref) {
  return IoTDeviceNotifier(IoTDeviceService());
});

/// IoT设备连接状态Provider
final iotConnectionStatusProvider = Provider<IoTDeviceStatus>((ref) {
  return ref.watch(iotDeviceProvider).connectionStatus;
});

/// 是否已连接IoT设备
final isIoTConnectedProvider = Provider<bool>((ref) {
  return ref.watch(iotConnectionStatusProvider) == IoTDeviceStatus.connected;
});
