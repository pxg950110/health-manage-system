import 'dart:async';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:connectivity_plus/connectivity_plus.dart';
import 'cache_service.dart';
import 'conflict_resolver.dart';

/// 同步状态枚举
enum SyncStatus {
  idle,     // 空闲
  syncing,  // 同步中
  success,  // 成功
  error,    // 错误
  offline,  // 离线
}

/// 同步项
class SyncItem {
  final String id;
  final String type;
  final Map<String, dynamic> data;
  final DateTime timestamp;
  final String operation; // 'create', 'update', 'delete'
  
  SyncItem({
    required this.id,
    required this.type,
    required this.data,
    required this.timestamp,
    this.operation = 'update',
  });
  
  Map<String, dynamic> toJson() => {
    'id': id,
    'type': type,
    'data': data,
    'timestamp': timestamp.toIso8601String(),
    'operation': operation,
  };
  
  factory SyncItem.fromJson(Map<String, dynamic> json) => SyncItem(
    id: json['id'],
    type: json['type'],
    data: json['data'],
    timestamp: DateTime.parse(json['timestamp']),
    operation: json['operation'] ?? 'update',
  );
}

/// 同步冲突
class SyncConflict {
  final SyncItem local;
  final SyncItem server;
  
  SyncConflict({
    required this.local,
    required this.server,
  });
}

/// 同步结果
class SyncResult {
  final SyncStatus status;
  final String message;
  final int syncedItems;
  final int conflicts;
  final List<String> errors;
  
  SyncResult({
    required this.status,
    required this.message,
    this.syncedItems = 0,
    this.conflicts = 0,
    this.errors = const [],
  });
  
  bool get isSuccess => status == SyncStatus.success;
  bool get hasConflicts => conflicts > 0;
}

/// 数据同步服务
class SyncService {
  final Ref _ref;
  final CacheService _cacheService;
  final ConflictResolver _conflictResolver;
  
  Timer? _syncTimer;
  Timer? _networkCheckTimer;
  bool _isOnline = true;
  DateTime? _lastSyncTime;
  SyncStatus _currentStatus = SyncStatus.idle;
  
  final _statusController = StreamController<SyncStatus>.broadcast();
  final _progressController = StreamController<double>.broadcast();
  
  Stream<SyncStatus> get statusStream => _statusController.stream;
  Stream<double> get progressStream => _progressController.stream;
  SyncStatus get currentStatus => _currentStatus;
  DateTime? get lastSyncTime => _lastSyncTime;
  bool get isOnline => _isOnline;
  
  SyncService(this._ref, this._cacheService)
      : _conflictResolver = ConflictResolver();
  
  /// 初始化同步服务
  Future<void> init() async {
    await _checkNetworkStatus();
    _startNetworkMonitoring();
    
    // 从缓存恢复上次同步时间
    final lastSync = _cacheService.get<int>('last_sync_timestamp');
    if (lastSync != null) {
      _lastSyncTime = DateTime.fromMillisecondsSinceEpoch(lastSync);
    }
  }
  
  /// 开始自动同步
  void startAutoSync({Duration interval = const Duration(minutes: 5)}) {
    _syncTimer?.cancel();
    _syncTimer = Timer.periodic(interval, (_) {
      sync();
    });
    
    // 立即执行一次同步
    sync();
  }
  
  /// 停止自动同步
  void stopAutoSync() {
    _syncTimer?.cancel();
    _syncTimer = null;
  }
  
  /// 开始网络状态监控
  void _startNetworkMonitoring() {
    _networkCheckTimer?.cancel();
    _networkCheckTimer = Timer.periodic(
      const Duration(seconds: 30),
      (_) => _checkNetworkStatus(),
    );
  }
  
  /// 检查网络状态
  Future<bool> _checkNetworkStatus() async {
    try {
      final connectivityResult = await Connectivity().checkConnectivity();
      final wasOffline = !_isOnline;
      _isOnline = connectivityResult != ConnectivityResult.none;
      
      if (wasOffline && _isOnline) {
        // 网络恢复，触发同步
        await sync();
      } else if (!_isOnline && _currentStatus != SyncStatus.offline) {
        _updateStatus(SyncStatus.offline);
      }
      
      return _isOnline;
    } catch (e) {
      _isOnline = false;
      return false;
    }
  }
  
  /// 手动同步
  Future<SyncResult> sync() async {
    if (_currentStatus == SyncStatus.syncing) {
      return SyncResult(
        status: SyncStatus.error,
        message: '同步正在进行中',
      );
    }
    
    try {
      _updateStatus(SyncStatus.syncing);
      _progressController.add(0.0);
      
      // 1. 检查网络连接
      if (!await _checkNetworkStatus()) {
        _updateStatus(SyncStatus.offline);
        return SyncResult(
          status: SyncStatus.offline,
          message: '网络不可用',
        );
      }
      
      _progressController.add(0.1);
      
      // 2. 获取待同步数据
      final pendingData = await _getPendingData();
      _progressController.add(0.2);
      
      // 3. 上传本地变更
      var uploadedCount = 0;
      for (var i = 0; i < pendingData.length; i++) {
        await _uploadData(pendingData[i]);
        uploadedCount++;
        _progressController.add(0.2 + (0.3 * (i + 1) / pendingData.length));
      }
      
      _progressController.add(0.5);
      
      // 4. 下载服务器变更
      final serverData = await _downloadData();
      _progressController.add(0.6);
      
      // 5. 检测冲突
      final conflicts = _detectConflicts(pendingData, serverData);
      _progressController.add(0.7);
      
      // 6. 解决冲突
      var conflictCount = 0;
      for (final conflict in conflicts) {
        await _resolveConflict(conflict);
        conflictCount++;
        _progressController.add(0.7 + (0.1 * conflictCount / (conflicts.length + 1)));
      }
      
      _progressController.add(0.8);
      
      // 7. 应用变更
      await _applyChanges(serverData);
      _progressController.add(0.9);
      
      // 8. 清理已同步的待处理数据
      await _clearPendingData(pendingData);
      
      // 9. 更新同步时间
      _lastSyncTime = DateTime.now();
      await _cacheService.set(
        'last_sync_timestamp',
        _lastSyncTime!.millisecondsSinceEpoch,
      );
      
      _progressController.add(1.0);
      _updateStatus(SyncStatus.success);
      
      return SyncResult(
        status: SyncStatus.success,
        message: '同步成功',
        syncedItems: uploadedCount,
        conflicts: conflictCount,
      );
    } catch (e) {
      _updateStatus(SyncStatus.error);
      return SyncResult(
        status: SyncStatus.error,
        message: '同步失败: $e',
        errors: [e.toString()],
      );
    }
  }
  
  /// 更新同步状态
  void _updateStatus(SyncStatus status) {
    _currentStatus = status;
    _statusController.add(status);
  }
  
  /// 添加待同步数据
  Future<void> addPendingData(SyncItem item) async {
    final pendingList = _cacheService.get<List<dynamic>>('pending_sync') ?? [];
    pendingList.add(item.toJson());
    await _cacheService.set('pending_sync', pendingList);
  }
  
  /// 获取待同步数据
  Future<List<SyncItem>> _getPendingData() async {
    final pendingList = _cacheService.get<List<dynamic>>('pending_sync');
    if (pendingList == null) return [];
    
    return pendingList
        .map((item) => SyncItem.fromJson(item as Map<String, dynamic>))
        .toList();
  }
  
  /// 清理已同步的待处理数据
  Future<void> _clearPendingData(List<SyncItem> syncedItems) async {
    final pendingList = _cacheService.get<List<dynamic>>('pending_sync') ?? [];
    final syncedIds = syncedItems.map((item) => item.id).toSet();
    
    final remainingItems = pendingList.where((item) {
      final syncItem = SyncItem.fromJson(item as Map<String, dynamic>);
      return !syncedIds.contains(syncItem.id);
    }).toList();
    
    await _cacheService.set('pending_sync', remainingItems);
  }
  
  /// 上传数据到服务器
  Future<void> _uploadData(SyncItem item) async {
    // TODO: 实现实际的数据上传逻辑
    // 这里应该调用API服务上传数据
    await Future.delayed(const Duration(milliseconds: 100)); // 模拟网络延迟
  }
  
  /// 从服务器下载数据
  Future<List<SyncItem>> _downloadData() async {
    // TODO: 实现实际的数据下载逻辑
    // 这里应该调用API服务获取服务器数据
    await Future.delayed(const Duration(milliseconds: 100)); // 模拟网络延迟
    return [];
  }
  
  /// 检测冲突
  List<SyncConflict> _detectConflicts(
    List<SyncItem> local,
    List<SyncItem> server,
  ) {
    final conflicts = <SyncConflict>[];
    final localMap = {for (var item in local) item.id: item};
    final serverMap = {for (var item in server) item.id: item};
    
    // 检查两边都修改的项目
    for (final entry in localMap.entries) {
      final serverItem = serverMap[entry.key];
      if (serverItem != null) {
        // 两边都有修改，检查时间戳
        if (serverItem.timestamp.isAfter(entry.value.timestamp)) {
          // 服务器版本更新，可能存在冲突
          conflicts.add(SyncConflict(
            local: entry.value,
            server: serverItem,
          ));
        }
      }
    }
    
    return conflicts;
  }
  
  /// 解决冲突
  Future<void> _resolveConflict(SyncConflict conflict) async {
    final resolved = await _conflictResolver.resolve(
      conflict,
      ConflictStrategy.merge,
    );
    
    // 应用解决后的数据
    await _uploadData(resolved);
  }
  
  /// 应用服务器变更
  Future<void> _applyChanges(List<SyncItem> changes) async {
    for (final item in changes) {
      // TODO: 根据item.type更新对应的本地数据
      switch (item.type) {
        case 'health_record':
          // 更新健康记录
          break;
        case 'medication':
          // 更新用药记录
          break;
        case 'appointment':
          // 更新预约记录
          break;
        default:
          // 其他类型
          break;
      }
    }
  }
  
  /// 强制同步（忽略当前状态）
  Future<SyncResult> forceSync() async {
    _currentStatus = SyncStatus.idle;
    return sync();
  }
  
  /// 获取同步统计信息
  Map<String, dynamic> getSyncStats() {
    return {
      'status': _currentStatus.name,
      'isOnline': _isOnline,
      'lastSyncTime': _lastSyncTime?.toIso8601String(),
      'pendingCount': (_cacheService.get<List<dynamic>>('pending_sync') ?? []).length,
    };
  }
  
  /// 释放资源
  void dispose() {
    stopAutoSync();
    _networkCheckTimer?.cancel();
    _statusController.close();
    _progressController.close();
  }
}
