import 'dart:developer' as developer;
import 'package:flutter/foundation.dart';
import 'package:flutter/material.dart';

/// 内存管理服务
/// 
/// 提供缓存管理、内存压力监听和内存使用统计功能�?/// 帮助应用在内存受限的设备上稳定运行�?class MemoryManager {
  static final MemoryManager _instance = MemoryManager._internal();
  factory MemoryManager() => _instance;
  MemoryManager._internal();

  /// 缓存存储
  final Map<String, _CacheEntry> _cache = {};

  /// 图片缓存引用计数
  final Map<String, int> _imageCacheRefs = {};

  /// 最大缓存条目数
  static const int _maxCacheSize = 100;

  /// 最大缓存内存（字节�?  static const int _maxCacheMemory = 50 * 1024 * 1024; // 50MB

  /// 当前缓存内存使用
  int _currentCacheMemory = 0;

  /// 内存压力观察�?  _MemoryPressureObserver? _observer;

  /// 是否已初始化
  bool _initialized = false;

  /// 初始化内存管理器
  void initialize() {
    if (_initialized) return;
    _initialized = true;

    // 监听内存压力
    listenToMemoryPressure();

    // 定期清理过期缓存
    _startPeriodicCleanup();
  }

  /// 添加缓存
  /// 
  /// [key] 缓存�?  /// [value] 缓存�?  /// [expiry] 过期时间（可选）
  /// [size] 数据大小（字节，可选）
  void addToCache(
    String key,
    dynamic value, {
    Duration? expiry,
    int? size,
  }) {
    // 检查是否需要清理缓�?    if (_cache.length >= _maxCacheSize || 
        (size != null && _currentCacheMemory + size > _maxCacheMemory)) {
      _evictLRU();
    }

    // 移除旧缓存（如果存在�?    if (_cache.containsKey(key)) {
      final oldEntry = _cache[key];
      if (oldEntry?.size != null) {
        _currentCacheMemory -= oldEntry!.size!;
      }
    }

    _cache[key] = _CacheEntry(
      value: value,
      timestamp: DateTime.now(),
      expiry: expiry,
      size: size,
    );

    if (size != null) {
      _currentCacheMemory += size;
    }
  }

  /// 获取缓存
  /// 
  /// 如果缓存不存在或已过期，返回null
  dynamic getFromCache(String key) {
    final entry = _cache[key];
    if (entry == null) return null;

    // 更新访问时间（LRU�?    entry.lastAccessed = DateTime.now();

    // 检查过�?    if (entry.expiry != null &&
        DateTime.now().difference(entry.timestamp) > entry.expiry!) {
      _removeCacheEntry(key);
      return null;
    }

    return entry.value;
  }

  /// 获取缓存并转换为指定类型
  T? getFromCacheAs<T>(String key) {
    final value = getFromCache(key);
    if (value is T) {
      return value;
    }
    return null;
  }

  /// 检查缓存是否存�?  bool hasCache(String key) {
    final entry = _cache[key];
    if (entry == null) return false;

    // 检查过�?    if (entry.expiry != null &&
        DateTime.now().difference(entry.timestamp) > entry.expiry!) {
      _removeCacheEntry(key);
      return false;
    }

    return true;
  }

  /// 移除缓存
  void removeCache(String key) {
    _removeCacheEntry(key);
  }

  /// 清除过期缓存
  void clearExpiredCache() {
    final now = DateTime.now();
    final keysToRemove = <String>[];

    _cache.forEach((key, entry) {
      if (entry.expiry != null &&
          now.difference(entry.timestamp) > entry.expiry!) {
        keysToRemove.add(key);
      }
    });

    for (final key in keysToRemove) {
      _removeCacheEntry(key);
    }
  }

  /// 清除所有缓�?  void clearAllCache() {
    _cache.clear();
    _imageCacheRefs.clear();
    _currentCacheMemory = 0;

    // 清除Flutter图片缓存
    PaintingBinding.instance.imageCache.clear();
  }

  /// 移除缓存条目
  void _removeCacheEntry(String key) {
    final entry = _cache[key];
    if (entry?.size != null) {
      _currentCacheMemory -= entry!.size!;
    }
    _cache.remove(key);
  }

  /// 驱逐最近最少使用的缓存（LRU�?  void _evictLRU() {
    if (_cache.isEmpty) return;

    String? lruKey;
    DateTime? lruTime;

    for (final entry in _cache.entries) {
      final accessTime = entry.value.lastAccessed ?? entry.value.timestamp;
      if (lruTime == null || accessTime.isBefore(lruTime)) {
        lruTime = accessTime;
        lruKey = entry.key;
      }
    }

    if (lruKey != null) {
      _removeCacheEntry(lruKey);
    }
  }

  /// 驱逐最旧的缓存（FIFO�?  void _evictOldest() {
    if (_cache.isEmpty) return;

    String? oldestKey;
    DateTime? oldestTime;

    for (final entry in _cache.entries) {
      if (oldestTime == null || entry.value.timestamp.isBefore(oldestTime)) {
        oldestTime = entry.value.timestamp;
        oldestKey = entry.key;
      }
    }

    if (oldestKey != null) {
      _removeCacheEntry(oldestKey);
    }
  }

  /// 获取内存使用情况
  Map<String, dynamic> getMemoryStats() {
    return {
      'cache_size': _cache.length,
      'cache_keys': _cache.keys.toList(),
      'cache_memory_bytes': _currentCacheMemory,
      'cache_memory_mb': (_currentCacheMemory / (1024 * 1024)).toStringAsFixed(2),
      'max_cache_size': _maxCacheSize,
      'max_cache_memory_bytes': _maxCacheMemory,
      'image_cache_count': PaintingBinding.instance.imageCache.pendingImageCount,
      'image_cache_bytes': PaintingBinding.instance.imageCache.currentSizeBytes,
    };
  }

  /// 监听内存压力
  void listenToMemoryPressure() {
    _observer = _MemoryPressureObserver(this);
    WidgetsBinding.instance.addObserver(_observer!);
  }

  /// 处理内存压力
  void handleMemoryPressure() {
    debugPrint('Memory pressure detected, clearing caches...');

    // 清除过期缓存
    clearExpiredCache();

    // 如果仍然有压力，清除更多缓存
    if (_cache.length > _maxCacheSize ~/ 2) {
      // 清除一半的缓存
      final keysToRemove = _cache.keys.take(_cache.length ~/ 2).toList();
      for (final key in keysToRemove) {
        _removeCacheEntry(key);
      }
    }

    // 清除Flutter图片缓存
    PaintingBinding.instance.imageCache.clear();

    // 建议GC
    _suggestGC();
  }

  /// 建议垃圾回收
  void _suggestGC() {
    if (kDebugMode) {
      developer.Timeline.instantSync('MemoryManager.suggestGC');
    }
  }

  /// 启动定期清理
  void _startPeriodicCleanup() {
    // �?分钟清理一次过期缓�?    Future.delayed(const Duration(minutes: 5), () {
      if (_initialized) {
        clearExpiredCache();
        _startPeriodicCleanup();
      }
    });
  }

  /// 销毁内存管理器
  void dispose() {
    _initialized = false;
    if (_observer != null) {
      WidgetsBinding.instance.removeObserver(_observer!);
      _observer = null;
    }
    clearAllCache();
  }

  /// 记录内存使用快照
  void recordMemorySnapshot(String label) {
    if (kDebugMode) {
      developer.Timeline.instantSync(
        'MemoryManager.snapshot',
        arguments: {
          'label': label,
          'cache_size': _cache.length,
          'cache_memory': _currentCacheMemory,
        },
      );
    }
  }
}

/// 缓存条目
class _CacheEntry {
  final dynamic value;
  final DateTime timestamp;
  final Duration? expiry;
  final int? size;
  DateTime? lastAccessed;

  _CacheEntry({
    required this.value,
    required this.timestamp,
    this.expiry,
    this.size,
  });
}

/// 内存压力观察�?class _MemoryPressureObserver extends WidgetsBindingObserver {
  final MemoryManager _manager;

  _MemoryPressureObserver(this._manager);

  @override
  void didHaveMemoryPressure() {
    _manager.handleMemoryPressure();
  }
}

/// 内存感知Widget基类
/// 
/// 继承此类的Widget会自动响应内存压力事�?mixin MemoryAware<T extends StatefulWidget> on State<T> {
  @override
  void initState() {
    super.initState();
    MemoryManager().initialize();
  }

  /// 当内存压力时调用，子类可重写以释放资�?  @protected
  void onMemoryPressure() {
    // 默认实现：空
  }
}
