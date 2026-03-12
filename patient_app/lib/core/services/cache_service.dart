import 'package:hive_flutter/hive_flutter.dart';

/// 缓存服务
/// 提供离线数据缓存功能
class CacheService {
  static const String _cacheBox = 'app_cache';
  static const int _maxCacheSize = 100 * 1024 * 1024; // 100MB
  
  late Box<dynamic> _box;
  bool _isInitialized = false;
  
  /// 初始化缓存服�?  Future<void> init() async {
    if (_isInitialized) return;
    
    await Hive.initFlutter();
    _box = await Hive.openBox(_cacheBox);
    _isInitialized = true;
    
    // 启动时清理过期缓�?    await clearExpired();
  }
  
  /// 确保已初始化
  Future<void> _ensureInitialized() async {
    if (!_isInitialized) {
      await init();
    }
  }
  
  /// 缓存数据
  /// 
  /// [key] 缓存�?  /// [value] 缓存�?  /// [expiry] 过期时间（可选）
  Future<void> set(String key, dynamic value, {Duration? expiry}) async {
    await _ensureInitialized();
    
    final data = {
      'value': value,
      'timestamp': DateTime.now().millisecondsSinceEpoch,
      'expiry': expiry?.inMilliseconds,
    };
    await _box.put(key, data);
  }
  
  /// 获取缓存
  /// 
  /// [key] 缓存�?  /// 返回缓存值，如果不存在或已过期则返回null
  T? get<T>(String key) {
    if (!_isInitialized) return null;
    
    final data = _box.get(key);
    if (data == null) return null;
    
    // 检查过期时�?    final expiry = data['expiry'] as int?;
    if (expiry != null) {
      final timestamp = data['timestamp'] as int;
      final now = DateTime.now().millisecondsSinceEpoch;
      if (now - timestamp > expiry) {
        _box.delete(key);
        return null;
      }
    }
    
    return data['value'] as T;
  }
  
  /// 检查缓存是否存�?  bool has(String key) {
    if (!_isInitialized) return false;
    
    final data = _box.get(key);
    if (data == null) return false;
    
    // 检查过期时�?    final expiry = data['expiry'] as int?;
    if (expiry != null) {
      final timestamp = data['timestamp'] as int;
      final now = DateTime.now().millisecondsSinceEpoch;
      if (now - timestamp > expiry) {
        return false;
      }
    }
    
    return true;
  }
  
  /// 删除缓存
  Future<void> delete(String key) async {
    await _ensureInitialized();
    await _box.delete(key);
  }
  
  /// 清除所有缓�?  Future<void> clear() async {
    await _ensureInitialized();
    await _box.clear();
  }
  
  /// 获取缓存大小（字节数估算�?  int getCacheSize() {
    if (!_isInitialized) return 0;
    
    return _box.values.fold(0, (sum, item) {
      return sum + (item.toString().length * 2); // 估算UTF-16编码
    });
  }
  
  /// 获取缓存项数�?  int getCacheCount() {
    if (!_isInitialized) return 0;
    return _box.length;
  }
  
  /// 清除过期缓存
  Future<int> clearExpired() async {
    await _ensureInitialized();
    
    final now = DateTime.now().millisecondsSinceEpoch;
    final keysToDelete = <dynamic>[];
    
    for (final key in _box.keys) {
      final data = _box.get(key);
      if (data == null) continue;
      
      final expiry = data['expiry'] as int?;
      if (expiry != null) {
        final timestamp = data['timestamp'] as int;
        if (now - timestamp > expiry) {
          keysToDelete.add(key);
        }
      }
    }
    
    for (final key in keysToDelete) {
      await _box.delete(key);
    }
    
    return keysToDelete.length;
  }
  
  /// 获取所有缓存键
  List<String> getAllKeys() {
    if (!_isInitialized) return [];
    return _box.keys.map((k) => k.toString()).toList();
  }
  
  /// 获取缓存统计信息
  Map<String, dynamic> getStats() {
    return {
      'count': getCacheCount(),
      'size': getCacheSize(),
      'maxSize': _maxCacheSize,
      'isInitialized': _isInitialized,
    };
  }
  
  /// 检查缓存是否需要清�?  bool needsCleanup() {
    return getCacheSize() > _maxCacheSize * 0.8; // 超过80%时需要清�?  }
  
  /// 智能清理缓存（LRU策略�?  Future<int> smartCleanup({double targetRatio = 0.5}) async {
    await _ensureInitialized();
    
    final targetSize = (_maxCacheSize * targetRatio).toInt();
    var currentSize = getCacheSize();
    var deletedCount = 0;
    
    // 获取所有缓存项及其时间�?    final items = <MapEntry<dynamic, dynamic>>[];
    for (final key in _box.keys) {
      final data = _box.get(key);
      if (data != null) {
        items.add(MapEntry(key, data));
      }
    }
    
    // 按时间戳排序（最旧的优先删除�?    items.sort((a, b) {
      final timestampA = a.value['timestamp'] as int;
      final timestampB = b.value['timestamp'] as int;
      return timestampA.compareTo(timestampB);
    });
    
    // 删除直到达到目标大小
    for (final item in items) {
      if (currentSize <= targetSize) break;
      
      final key = item.key;
      final data = item.value;
      final itemSize = data.toString().length * 2;
      
      await _box.delete(key);
      currentSize -= itemSize;
      deletedCount++;
    }
    
    return deletedCount;
  }
  
  /// 释放资源
  Future<void> dispose() async {
    if (_isInitialized) {
      await _box.close();
      _isInitialized = false;
    }
  }
}
