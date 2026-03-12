import 'dart:convert';
import 'dart:io';
import 'package:file_picker/file_picker.dart';
import 'package:path_provider/path_provider.dart';
import 'package:hive_flutter/hive_flutter.dart';
import 'backup_service.dart';

/// 恢复结果
class RestoreResult {
  final bool success;
  final String message;
  final int restoredItems;
  final List<String> warnings;
  final List<String> errors;
  
  RestoreResult({
    required this.success,
    required this.message,
    this.restoredItems = 0,
    this.warnings = const [],
    this.errors = const [],
  });
}

/// 恢复选项
class RestoreOptions {
  final bool restoreUserData;
  final bool restoreHealthRecords;
  final bool restoreMedications;
  final bool restoreAppointments;
  final bool restoreSettings;
  final bool overwriteExisting;
  
  RestoreOptions({
    this.restoreUserData = true,
    this.restoreHealthRecords = true,
    this.restoreMedications = true,
    this.restoreAppointments = true,
    this.restoreSettings = true,
    this.overwriteExisting = false,
  });
}

/// 数据恢复服务
class RestoreService {
  /// 支持的备份版�?  static const String _currentVersion = '1.0.0';
  
  /// 从文件恢�?  Future<RestoreResult> restoreFromFile(
    File file, {
    RestoreOptions? options,
  }) async {
    final opts = options ?? RestoreOptions();
    
    try {
      // 1. 读取文件
      final content = await file.readAsString();
      final jsonData = jsonDecode(content) as Map<String, dynamic>;
      
      // 2. 解析备份数据
      final backup = BackupData.fromJson(jsonData);
      
      // 3. 验证数据格式
      final validationResult = _validateBackupData(backup);
      if (!validationResult.isValid) {
        return RestoreResult(
          success: false,
          message: '备份文件格式无效: ${validationResult.error}',
          errors: [validationResult.error ?? '未知错误'],
        );
      }
      
      // 4. 检查版本兼容�?      if (!_isVersionCompatible(backup.version)) {
        return RestoreResult(
          success: false,
          message: '备份版本不兼容（当前版本: $_currentVersion, 备份版本: ${backup.version}�?,
          warnings: ['建议使用相同版本的APP进行恢复'],
        );
      }
      
      // 5. 创建当前数据快照（以防恢复失败）
      await _createSnapshot();
      
      // 6. 恢复数据
      final result = await _restoreData(backup.data, opts);
      
      return result;
    } catch (e) {
      return RestoreResult(
        success: false,
        message: '恢复失败: $e',
        errors: [e.toString()],
      );
    }
  }
  
  /// 从文件选择器恢�?  Future<RestoreResult> restoreFromPicker({
    RestoreOptions? options,
  }) async {
    try {
      final result = await FilePicker.platform.pickFiles(
        type: FileType.custom,
        allowedExtensions: ['json'],
        dialogTitle: '选择备份文件',
      );
      
      if (result == null || result.files.isEmpty) {
        return RestoreResult(
          success: false,
          message: '未选择文件',
        );
      }
      
      final filePath = result.files.single.path;
      if (filePath == null) {
        return RestoreResult(
          success: false,
          message: '无法获取文件路径',
        );
      }
      
      final file = File(filePath);
      return restoreFromFile(file, options: options);
    } catch (e) {
      return RestoreResult(
        success: false,
        message: '选择文件失败: $e',
        errors: [e.toString()],
      );
    }
  }
  
  /// 从应用备份列表恢�?  Future<RestoreResult> restoreFromAppBackup(
    File file, {
    RestoreOptions? options,
  }) async {
    if (!await file.exists()) {
      return RestoreResult(
        success: false,
        message: '备份文件不存�?,
      );
    }
    
    return restoreFromFile(file, options: options);
  }
  
  /// 验证备份数据
  ValidationResult _validateBackupData(BackupData backup) {
    if (backup.version.isEmpty) {
      return ValidationResult(isValid: false, error: '缺少版本信息');
    }
    
    if (backup.data.isEmpty) {
      return ValidationResult(isValid: false, error: '备份数据为空');
    }
    
    // 验证数据结构
    if (!backup.data.containsKey('user') &&
        !backup.data.containsKey('health_records') &&
        !backup.data.containsKey('medications') &&
        !backup.data.containsKey('appointments')) {
      return ValidationResult(isValid: false, error: '备份数据结构不完�?);
    }
    
    return ValidationResult(isValid: true);
  }
  
  /// 检查版本兼容�?  bool _isVersionCompatible(String backupVersion) {
    // 简单的版本检查：主版本号相同
    final currentParts = _currentVersion.split('.');
    final backupParts = backupVersion.split('.');
    
    if (currentParts.isEmpty || backupParts.isEmpty) {
      return false;
    }
    
    return currentParts[0] == backupParts[0];
  }
  
  /// 创建当前数据快照
  Future<void> _createSnapshot() async {
    final backupService = BackupService();
    await backupService.createBackup(deviceId: 'pre_restore_snapshot');
  }
  
  /// 恢复数据
  Future<RestoreResult> _restoreData(
    Map<String, dynamic> data,
    RestoreOptions options,
  ) async {
    var restoredItems = 0;
    final warnings = <String>[];
    final errors = <String>[];
    
    // 恢复用户数据
    if (options.restoreUserData && data.containsKey('user')) {
      final count = await _restoreUserData(
        data['user'] as Map<String, dynamic>,
        options.overwriteExisting,
      );
      restoredItems += count;
    }
    
    // 恢复健康记录
    if (options.restoreHealthRecords && data.containsKey('health_records')) {
      final count = await _restoreHealthRecords(
        data['health_records'] as List<dynamic>,
        options.overwriteExisting,
      );
      restoredItems += count;
    }
    
    // 恢复用药记录
    if (options.restoreMedications && data.containsKey('medications')) {
      final count = await _restoreMedications(
        data['medications'] as List<dynamic>,
        options.overwriteExisting,
      );
      restoredItems += count;
    }
    
    // 恢复预约记录
    if (options.restoreAppointments && data.containsKey('appointments')) {
      final count = await _restoreAppointments(
        data['appointments'] as List<dynamic>,
        options.overwriteExisting,
      );
      restoredItems += count;
    }
    
    // 恢复设置
    if (options.restoreSettings && data.containsKey('settings')) {
      await _restoreSettings(
        data['settings'] as Map<String, dynamic>,
        options.overwriteExisting,
      );
    }
    
    return RestoreResult(
      success: true,
      message: '恢复成功，共恢复 $restoredItems 条数�?,
      restoredItems: restoredItems,
      warnings: warnings,
      errors: errors,
    );
  }
  
  /// 恢复用户数据
  Future<int> _restoreUserData(
    Map<String, dynamic> data,
    bool overwrite,
  ) async {
    try {
      final userBox = await Hive.openBox('user_data');
      var count = 0;
      
      for (final entry in data.entries) {
        if (overwrite || !userBox.containsKey(entry.key)) {
          await userBox.put(entry.key, entry.value);
          count++;
        }
      }
      
      await userBox.close();
      return count;
    } catch (e) {
      return 0;
    }
  }
  
  /// 恢复健康记录
  Future<int> _restoreHealthRecords(
    List<dynamic> records,
    bool overwrite,
  ) async {
    try {
      final healthBox = await Hive.openBox('health_records');
      var count = 0;
      
      for (final record in records) {
        final recordMap = record as Map<String, dynamic>;
        final id = recordMap['id']?.toString() ?? DateTime.now().millisecondsSinceEpoch.toString();
        
        if (overwrite || !healthBox.containsKey(id)) {
          await healthBox.put(id, recordMap);
          count++;
        }
      }
      
      await healthBox.close();
      return count;
    } catch (e) {
      return 0;
    }
  }
  
  /// 恢复用药记录
  Future<int> _restoreMedications(
    List<dynamic> medications,
    bool overwrite,
  ) async {
    try {
      final medBox = await Hive.openBox('medications');
      var count = 0;
      
      for (final medication in medications) {
        final medMap = medication as Map<String, dynamic>;
        final id = medMap['id']?.toString() ?? DateTime.now().millisecondsSinceEpoch.toString();
        
        if (overwrite || !medBox.containsKey(id)) {
          await medBox.put(id, medMap);
          count++;
        }
      }
      
      await medBox.close();
      return count;
    } catch (e) {
      return 0;
    }
  }
  
  /// 恢复预约记录
  Future<int> _restoreAppointments(
    List<dynamic> appointments,
    bool overwrite,
  ) async {
    try {
      final aptBox = await Hive.openBox('appointments');
      var count = 0;
      
      for (final appointment in appointments) {
        final aptMap = appointment as Map<String, dynamic>;
        final id = aptMap['id']?.toString() ?? DateTime.now().millisecondsSinceEpoch.toString();
        
        if (overwrite || !aptBox.containsKey(id)) {
          await aptBox.put(id, aptMap);
          count++;
        }
      }
      
      await aptBox.close();
      return count;
    } catch (e) {
      return 0;
    }
  }
  
  /// 恢复设置
  Future<void> _restoreSettings(
    Map<String, dynamic> settings,
    bool overwrite,
  ) async {
    try {
      final settingsBox = await Hive.openBox('settings');
      
      for (final entry in settings.entries) {
        if (overwrite || !settingsBox.containsKey(entry.key)) {
          await settingsBox.put(entry.key, entry.value);
        }
      }
      
      await settingsBox.close();
    } catch (e) {
      // 忽略设置恢复错误
    }
  }
  
  /// 预览备份内容
  Future<BackupPreview> previewBackup(File file) async {
    try {
      final content = await file.readAsString();
      final jsonData = jsonDecode(content) as Map<String, dynamic>;
      final backup = BackupData.fromJson(jsonData);
      
      return BackupPreview(
        version: backup.version,
        createdAt: backup.createdAt,
        deviceId: backup.deviceId,
        userCount: (backup.data['user'] as Map<String, dynamic>?)?.length ?? 0,
        healthRecordsCount: (backup.data['health_records'] as List<dynamic>?)?.length ?? 0,
        medicationsCount: (backup.data['medications'] as List<dynamic>?)?.length ?? 0,
        appointmentsCount: (backup.data['appointments'] as List<dynamic>?)?.length ?? 0,
        hasSettings: backup.data.containsKey('settings'),
      );
    } catch (e) {
      throw Exception('无法读取备份文件: $e');
    }
  }
}

/// 验证结果
class ValidationResult {
  final bool isValid;
  final String? error;
  
  ValidationResult({required this.isValid, this.error});
}

/// 备份预览
class BackupPreview {
  final String version;
  final DateTime createdAt;
  final String deviceId;
  final int userCount;
  final int healthRecordsCount;
  final int medicationsCount;
  final int appointmentsCount;
  final bool hasSettings;
  
  BackupPreview({
    required this.version,
    required this.createdAt,
    required this.deviceId,
    required this.userCount,
    required this.healthRecordsCount,
    required this.medicationsCount,
    required this.appointmentsCount,
    required this.hasSettings,
  });
  
  int get totalItems =>
      userCount + healthRecordsCount + medicationsCount + appointmentsCount;
}
