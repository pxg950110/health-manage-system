import 'dart:convert';
import 'dart:io';
import 'package:path_provider/path_provider.dart';
import 'package:share_plus/share_plus.dart';
import 'package:hive_flutter/hive_flutter.dart';

/// 备份数据结构
class BackupData {
  final String version;
  final DateTime createdAt;
  final String deviceId;
  final Map<String, dynamic> data;
  
  BackupData({
    required this.version,
    required this.createdAt,
    required this.deviceId,
    required this.data,
  });
  
  Map<String, dynamic> toJson() => {
    'version': version,
    'createdAt': createdAt.toIso8601String(),
    'deviceId': deviceId,
    'data': data,
  };
  
  factory BackupData.fromJson(Map<String, dynamic> json) => BackupData(
    version: json['version'],
    createdAt: DateTime.parse(json['createdAt']),
    deviceId: json['deviceId'],
    data: json['data'],
  );
}

/// 备份结果
class BackupResult {
  final bool success;
  final String message;
  final File? file;
  final int? sizeBytes;
  
  BackupResult({
    required this.success,
    required this.message,
    this.file,
    this.sizeBytes,
  });
}

/// 数据备份服务
class BackupService {
  static const String _backupVersion = '1.0.0';
  static const String _backupFileNamePrefix = 'health_manager_backup_';
  
  /// 创建备份
  Future<BackupResult> createBackup({
    String? deviceId,
    bool includeCache = false,
  }) async {
    try {
      // 1. 收集所有数据
      final data = await _collectData(includeCache: includeCache);
      
      // 2. 创建备份数据结构
      final backup = BackupData(
        version: _backupVersion,
        createdAt: DateTime.now(),
        deviceId: deviceId ?? await _getDeviceId(),
        data: data,
      );
      
      // 3. 转换为JSON
      final json = const JsonEncoder.withIndent('  ').convert(backup.toJson());
      
      // 4. 保存到文件
      final directory = await getApplicationDocumentsDirectory();
      final backupDir = Directory('${directory.path}/backups');
      if (!await backupDir.exists()) {
        await backupDir.create(recursive: true);
      }
      
      final timestamp = DateTime.now()
          .toIso8601String()
          .replaceAll(':', '-')
          .replaceAll('.', '-');
      final file = File('${backupDir.path}/$_backupFileNamePrefix$timestamp.json');
      await file.writeAsString(json);
      
      return BackupResult(
        success: true,
        message: '备份创建成功',
        file: file,
        sizeBytes: json.length,
      );
    } catch (e) {
      return BackupResult(
        success: false,
        message: '备份失败: $e',
      );
    }
  }
  
  /// 分享备份文件
  Future<void> shareBackup(File file) async {
    await Share.shareXFiles(
      [XFile(file.path)],
      subject: '健康管家数据备份 ${DateTime.now().toString().split(' ')[0]}',
    );
  }
  
  /// 创建并分享备份
  Future<BackupResult> createAndShareBackup({String? deviceId}) async {
    final result = await createBackup(deviceId: deviceId);
    if (result.success && result.file != null) {
      await shareBackup(result.file!);
    }
    return result;
  }
  
  /// 收集所有需要备份的数据
  Future<Map<String, dynamic>> _collectData({bool includeCache = false}) async {
    final data = <String, dynamic>{};
    
    // 收集用户数据
    data['user'] = await _collectUserData();
    
    // 收集健康记录
    data['health_records'] = await _collectHealthRecords();
    
    // 收集用药记录
    data['medications'] = await _collectMedications();
    
    // 收集预约记录
    data['appointments'] = await _collectAppointments();
    
    // 收集设置
    data['settings'] = await _collectSettings();
    
    // 收集缓存数据（可选）
    if (includeCache) {
      data['cache'] = await _collectCacheData();
    }
    
    return data;
  }
  
  /// 收集用户数据
  Future<Map<String, dynamic>> _collectUserData() async {
    try {
      final userBox = await Hive.openBox('user_data');
      final data = <String, dynamic>{};
      
      for (final key in userBox.keys) {
        data[key.toString()] = userBox.get(key);
      }
      
      await userBox.close();
      return data;
    } catch (e) {
      return {};
    }
  }
  
  /// 收集健康记录
  Future<List<Map<String, dynamic>>> _collectHealthRecords() async {
    try {
      final healthBox = await Hive.openBox('health_records');
      final records = <Map<String, dynamic>>[];
      
      for (final key in healthBox.keys) {
        final value = healthBox.get(key);
        if (value is Map) {
          records.add(Map<String, dynamic>.from(value));
        }
      }
      
      await healthBox.close();
      return records;
    } catch (e) {
      return [];
    }
  }
  
  /// 收集用药记录
  Future<List<Map<String, dynamic>>> _collectMedications() async {
    try {
      final medBox = await Hive.openBox('medications');
      final medications = <Map<String, dynamic>>[];
      
      for (final key in medBox.keys) {
        final value = medBox.get(key);
        if (value is Map) {
          medications.add(Map<String, dynamic>.from(value));
        }
      }
      
      await medBox.close();
      return medications;
    } catch (e) {
      return [];
    }
  }
  
  /// 收集预约记录
  Future<List<Map<String, dynamic>>> _collectAppointments() async {
    try {
      final aptBox = await Hive.openBox('appointments');
      final appointments = <Map<String, dynamic>>[];
      
      for (final key in aptBox.keys) {
        final value = aptBox.get(key);
        if (value is Map) {
          appointments.add(Map<String, dynamic>.from(value));
        }
      }
      
      await aptBox.close();
      return appointments;
    } catch (e) {
      return [];
    }
  }
  
  /// 收集设置
  Future<Map<String, dynamic>> _collectSettings() async {
    try {
      final settingsBox = await Hive.openBox('settings');
      final settings = <String, dynamic>{};
      
      for (final key in settingsBox.keys) {
        settings[key.toString()] = settingsBox.get(key);
      }
      
      await settingsBox.close();
      return settings;
    } catch (e) {
      return {};
    }
  }
  
  /// 收集缓存数据
  Future<Map<String, dynamic>> _collectCacheData() async {
    try {
      final cacheBox = await Hive.openBox('app_cache');
      final cache = <String, dynamic>{};
      
      for (final key in cacheBox.keys) {
        cache[key.toString()] = cacheBox.get(key);
      }
      
      await cacheBox.close();
      return cache;
    } catch (e) {
      return {};
    }
  }
  
  /// 获取设备ID
  Future<String> _getDeviceId() async {
    try {
      final deviceInfoBox = await Hive.openBox('device_info');
      var deviceId = deviceInfoBox.get('device_id') as String?;
      
      if (deviceId == null) {
        deviceId = 'device_${DateTime.now().millisecondsSinceEpoch}';
        await deviceInfoBox.put('device_id', deviceId);
      }
      
      await deviceInfoBox.close();
      return deviceId;
    } catch (e) {
      return 'unknown_device';
    }
  }
  
  /// 获取备份文件列表
  Future<List<File>> getBackupFiles() async {
    try {
      final directory = await getApplicationDocumentsDirectory();
      final backupDir = Directory('${directory.path}/backups');
      
      if (!await backupDir.exists()) {
        return [];
      }
      
      final files = await backupDir
          .list()
          .where((entity) => 
              entity is File && 
              entity.path.contains(_backupFileNamePrefix))
          .cast<File>()
          .toList();
      
      // 按修改时间降序排序
      files.sort((a, b) {
        final statA = a.statSync();
        final statB = b.statSync();
        return statB.modified.compareTo(statA.modified);
      });
      
      return files;
    } catch (e) {
      return [];
    }
  }
  
  /// 删除备份文件
  Future<bool> deleteBackup(File file) async {
    try {
      await file.delete();
      return true;
    } catch (e) {
      return false;
    }
  }
  
  /// 清理旧备份（保留最近N个）
  Future<int> cleanupOldBackups({int keepCount = 5}) async {
    final files = await getBackupFiles();
    if (files.length <= keepCount) {
      return 0;
    }
    
    var deletedCount = 0;
    for (var i = keepCount; i < files.length; i++) {
      try {
        await files[i].delete();
        deletedCount++;
      } catch (e) {
        // 忽略删除错误
      }
    }
    
    return deletedCount;
  }
  
  /// 获取备份大小
  Future<int> getBackupSize() async {
    final files = await getBackupFiles();
    var totalSize = 0;
    
    for (final file in files) {
      try {
        totalSize += await file.length();
      } catch (e) {
        // 忽略错误
      }
    }
    
    return totalSize;
  }
}
