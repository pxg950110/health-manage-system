import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../services/sync_service.dart';
import '../services/cache_service.dart';
import '../services/backup_service.dart';
import '../services/restore_service.dart';
import '../services/conflict_resolver.dart';

/// 缓存服务提供者
final cacheServiceProvider = Provider<CacheService>((ref) {
  final service = CacheService();
  
  ref.onDispose(() {
    service.dispose();
  });
  
  return service;
});

/// 同步服务提供者
final syncServiceProvider = Provider<SyncService>((ref) {
  final cacheService = ref.watch(cacheServiceProvider);
  final service = SyncService(ref, cacheService);
  
  ref.onDispose(() {
    service.dispose();
  });
  
  return service;
});

/// 同步状态提供者
final syncStatusProvider = StateNotifierProvider<SyncStatusNotifier, SyncStatus>((ref) {
  return SyncStatusNotifier(ref);
});

/// 同步状态通知器
class SyncStatusNotifier extends StateNotifier<SyncStatus> {
  final Ref _ref;
  
  SyncStatusNotifier(this._ref) : super(SyncStatus.idle);
  
  /// 更新同步状态
  void updateStatus(SyncStatus status) {
    state = status;
  }
  
  /// 执行同步
  Future<SyncResult> sync() async {
    state = SyncStatus.syncing;
    
    final syncService = _ref.read(syncServiceProvider);
    final result = await syncService.sync();
    
    state = result.status;
    return result;
  }
}

/// 上次同步时间提供者
final lastSyncTimeProvider = StateProvider<DateTime?>((ref) {
  return null;
});

/// 待同步数据数量提供者
final pendingSyncCountProvider = StateProvider<int>((ref) {
  return 0;
});

/// 同步进度提供者
final syncProgressProvider = StateProvider<double>((ref) {
  return 0.0;
});

/// 冲突解决器提供者
final conflictResolverProvider = Provider<ConflictResolver>((ref) {
  return ConflictResolver();
});

/// 备份服务提供者
final backupServiceProvider = Provider<BackupService>((ref) {
  return BackupService();
});

/// 恢复服务提供者
final restoreServiceProvider = Provider<RestoreService>((ref) {
  return RestoreService();
});

/// 备份文件列表提供者
final backupFilesProvider = FutureProvider<List<dynamic>>((ref) async {
  final backupService = ref.watch(backupServiceProvider);
  return await backupService.getBackupFiles();
});

/// 是否在线提供者
final isOnlineProvider = StateProvider<bool>((ref) {
  return true;
});

/// 同步设置提供者
final syncSettingsProvider = StateNotifierProvider<SyncSettingsNotifier, SyncSettings>((ref) {
  return SyncSettingsNotifier();
});

/// 同步设置
class SyncSettings {
  final bool autoSync;
  final Duration syncInterval;
  final bool syncOnWifiOnly;
  final bool syncOnChargeOnly;
  final ConflictStrategy defaultConflictStrategy;
  
  SyncSettings({
    this.autoSync = true,
    this.syncInterval = const Duration(minutes: 5),
    this.syncOnWifiOnly = false,
    this.syncOnChargeOnly = false,
    this.defaultConflictStrategy = ConflictStrategy.merge,
  });
  
  SyncSettings copyWith({
    bool? autoSync,
    Duration? syncInterval,
    bool? syncOnWifiOnly,
    bool? syncOnChargeOnly,
    ConflictStrategy? defaultConflictStrategy,
  }) {
    return SyncSettings(
      autoSync: autoSync ?? this.autoSync,
      syncInterval: syncInterval ?? this.syncInterval,
      syncOnWifiOnly: syncOnWifiOnly ?? this.syncOnWifiOnly,
      syncOnChargeOnly: syncOnChargeOnly ?? this.syncOnChargeOnly,
      defaultConflictStrategy: defaultConflictStrategy ?? this.defaultConflictStrategy,
    );
  }
}

/// 同步设置通知器
class SyncSettingsNotifier extends StateNotifier<SyncSettings> {
  SyncSettingsNotifier() : super(SyncSettings());
  
  /// 更新自动同步设置
  void setAutoSync(bool enabled) {
    state = state.copyWith(autoSync: enabled);
  }
  
  /// 更新同步间隔
  void setSyncInterval(Duration interval) {
    state = state.copyWith(syncInterval: interval);
  }
  
  /// 更新仅WiFi同步设置
  void setSyncOnWifiOnly(bool enabled) {
    state = state.copyWith(syncOnWifiOnly: enabled);
  }
  
  /// 更新仅充电时同步设置
  void setSyncOnChargeOnly(bool enabled) {
    state = state.copyWith(syncOnChargeOnly: enabled);
  }
  
  /// 更新默认冲突解决策略
  void setDefaultConflictStrategy(ConflictStrategy strategy) {
    state = state.copyWith(defaultConflictStrategy: strategy);
  }
  
  /// 重置为默认设置
  void reset() {
    state = SyncSettings();
  }
}

/// 缓存统计信息提供者
final cacheStatsProvider = Provider<Map<String, dynamic>>((ref) {
  final cacheService = ref.watch(cacheServiceProvider);
  return cacheService.getStats();
});
