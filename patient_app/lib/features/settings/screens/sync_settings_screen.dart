import 'dart:io';
import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:intl/intl.dart';
import '../../../core/providers/sync_provider.dart';
import '../../../core/services/sync_service.dart';
import '../../../core/services/backup_service.dart';
import '../../../core/services/restore_service.dart';

/// 同步设置页面
class SyncSettingsScreen extends ConsumerStatefulWidget {
  const SyncSettingsScreen({super.key});
  
  @override
  ConsumerState<SyncSettingsScreen> createState() => _SyncSettingsScreenState();
}

class _SyncSettingsScreenState extends ConsumerState<SyncSettingsScreen> {
  List<File> _backupFiles = [];
  bool _isLoading = true;
  BackupPreview? _previewBackup;
  
  @override
  void initState() {
    super.initState();
    _loadBackupFiles();
  }
  
  Future<void> _loadBackupFiles() async {
    final backupService = ref.read(backupServiceProvider);
    final files = await backupService.getBackupFiles();
    setState(() {
      _backupFiles = files;
      _isLoading = false;
    });
  }
  
  @override
  Widget build(BuildContext context) {
    final settings = ref.watch(syncSettingsProvider);
    final syncStatus = ref.watch(syncStatusProvider);
    final lastSyncTime = ref.watch(lastSyncTimeProvider);
    final isOnline = ref.watch(isOnlineProvider);
    final cacheStats = ref.watch(cacheStatsProvider);
    
    return Scaffold(
      appBar: AppBar(
        title: const Text('数据同步设置'),
        actions: [
          IconButton(
            icon: const Icon(Icons.help_outline),
            onPressed: _showHelp,
          ),
        ],
      ),
      body: ListView(
        padding: const EdgeInsets.all(16),
        children: [
          // 同步状态卡片
          _buildSyncStatusCard(syncStatus, lastSyncTime, isOnline),
          const SizedBox(height: 16),
          
          // 自动同步设置
          _buildSectionHeader('自动同步'),
          _buildSettingsCard([
            SwitchListTile(
              title: const Text('启用自动同步'),
              subtitle: const Text('定期自动同步数据到云端'),
              value: settings.autoSync,
              onChanged: (value) {
                ref.read(syncSettingsProvider.notifier).setAutoSync(value);
              },
            ),
            ListTile(
              title: const Text('同步间隔'),
              subtitle: Text(_formatDuration(settings.syncInterval)),
              trailing: const Icon(Icons.chevron_right),
              enabled: settings.autoSync,
              onTap: () => _showSyncIntervalDialog(settings.syncInterval),
            ),
            SwitchListTile(
              title: const Text('仅WiFi下同步'),
              subtitle: const Text('仅在WiFi连接时同步数据'),
              value: settings.syncOnWifiOnly,
              onChanged: settings.autoSync
                  ? (value) {
                      ref.read(syncSettingsProvider.notifier).setSyncOnWifiOnly(value);
                    }
                  : null,
            ),
            SwitchListTile(
              title: const Text('充电时同步'),
              subtitle: const Text('仅在充电时同步数据'),
              value: settings.syncOnChargeOnly,
              onChanged: settings.autoSync
                  ? (value) {
                      ref.read(syncSettingsProvider.notifier).setSyncOnChargeOnly(value);
                    }
                  : null,
            ),
          ]),
          const SizedBox(height: 16),
          
          // 冲突解决设置
          _buildSectionHeader('冲突解决'),
          _buildSettingsCard([
            ListTile(
              title: const Text('默认策略'),
              subtitle: Text(_getConflictStrategyName(settings.defaultConflictStrategy)),
              trailing: const Icon(Icons.chevron_right),
              onTap: () => _showConflictStrategyDialog(settings.defaultConflictStrategy),
            ),
          ]),
          const SizedBox(height: 16),
          
          // 缓存管理
          _buildSectionHeader('缓存管理'),
          _buildSettingsCard([
            ListTile(
              title: const Text('缓存大小'),
              subtitle: Text(_formatBytes(cacheStats['size'] ?? 0)),
              trailing: const Icon(Icons.chevron_right),
              onTap: _showCacheDetails,
            ),
            ListTile(
              title: const Text('清除缓存'),
              subtitle: const Text('清除所有本地缓存数据'),
              trailing: const Icon(Icons.delete_outline),
              onTap: _confirmClearCache,
            ),
          ]),
          const SizedBox(height: 16),
          
          // 数据备份与恢复
          _buildSectionHeader('数据备份与恢复'),
          _buildSettingsCard([
            ListTile(
              leading: const Icon(Icons.backup),
              title: const Text('创建备份'),
              subtitle: const Text('备份所有数据到本地'),
              trailing: const Icon(Icons.chevron_right),
              onTap: _createBackup,
            ),
            ListTile(
              leading: const Icon(Icons.share),
              title: const Text('分享备份'),
              subtitle: const Text('将备份文件分享到其他应用'),
              trailing: const Icon(Icons.chevron_right),
              onTap: _shareBackup,
            ),
            ListTile(
              leading: const Icon(Icons.restore),
              title: const Text('恢复数据'),
              subtitle: const Text('从备份文件恢复数据'),
              trailing: const Icon(Icons.chevron_right),
              onTap: _restoreData,
            ),
          ]),
          const SizedBox(height: 16),
          
          // 备份文件列表
          if (_backupFiles.isNotEmpty) ...[
            _buildSectionHeader('备份文件 (${_backupFiles.length})'),
            _buildSettingsCard(
              _backupFiles.take(5).map((file) {
                return ListTile(
                  title: Text(_getFileName(file)),
                  subtitle: Text(_formatFileSize(file)),
                  trailing: PopupMenuButton<String>(
                    onSelected: (value) => _handleBackupFileAction(file, value),
                    itemBuilder: (context) => [
                      const PopupMenuItem(value: 'restore', child: Text('恢复')),
                      const PopupMenuItem(value: 'share', child: Text('分享')),
                      const PopupMenuItem(value: 'delete', child: Text('删除')),
                    ],
                  ),
                );
              }).toList(),
            ),
          ],
        ],
      ),
    );
  }
  
  Widget _buildSyncStatusCard(SyncStatus status, DateTime? lastSyncTime, bool isOnline) {
    return Card(
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          children: [
            Row(
              children: [
                Icon(
                  isOnline ? Icons.cloud_done : Icons.cloud_off,
                  size: 48,
                  color: isOnline ? Colors.green : Colors.orange,
                ),
                const SizedBox(width: 16),
                Expanded(
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text(
                        isOnline ? '已连接到云端' : '离线模式',
                        style: const TextStyle(
                          fontSize: 18,
                          fontWeight: FontWeight.bold,
                        ),
                      ),
                      const SizedBox(height: 4),
                      Text(
                        _getStatusDescription(status, lastSyncTime),
                        style: TextStyle(
                          fontSize: 14,
                          color: Colors.grey[600],
                        ),
                      ),
                    ],
                  ),
                ),
              ],
            ),
            const SizedBox(height: 16),
            SizedBox(
              width: double.infinity,
              child: ElevatedButton.icon(
                onPressed: status == SyncStatus.syncing || !isOnline
                    ? null
                    : _manualSync,
                icon: status == SyncStatus.syncing
                    ? const SizedBox(
                        width: 16,
                        height: 16,
                        child: CircularProgressIndicator(
                          strokeWidth: 2,
                          color: Colors.white,
                        ),
                      )
                    : const Icon(Icons.sync),
                label: Text(status == SyncStatus.syncing ? '同步中...' : '立即同步'),
              ),
            ),
          ],
        ),
      ),
    );
  }
  
  Widget _buildSectionHeader(String title) {
    return Padding(
      padding: const EdgeInsets.only(bottom: 8),
      child: Text(
        title,
        style: const TextStyle(
          fontSize: 16,
          fontWeight: FontWeight.bold,
        ),
      ),
    );
  }
  
  Widget _buildSettingsCard(List<Widget> children) {
    return Card(
      child: Column(
        children: children,
      ),
    );
  }
  
  String _formatDuration(Duration duration) {
    if (duration.inMinutes < 60) {
      return '${duration.inMinutes} 分钟';
    } else {
      return '${duration.inHours} 小时';
    }
  }
  
  String _formatBytes(int bytes) {
    if (bytes < 1024) {
      return '$bytes B';
    } else if (bytes < 1024 * 1024) {
      return '${(bytes / 1024).toStringAsFixed(1)} KB';
    } else {
      return '${(bytes / (1024 * 1024)).toStringAsFixed(1)} MB';
    }
  }
  
  String _getConflictStrategyName(ConflictStrategy strategy) {
    switch (strategy) {
      case ConflictStrategy.localWins:
        return '本地优先';
      case ConflictStrategy.serverWins:
        return '服务器优先';
      case ConflictStrategy.merge:
        return '自动合并';
      case ConflictStrategy.manual:
        return '手动解决';
    }
  }
  
  String _getStatusDescription(SyncStatus status, DateTime? lastSyncTime) {
    switch (status) {
      case SyncStatus.idle:
        if (lastSyncTime != null) {
          final diff = DateTime.now().difference(lastSyncTime);
          if (diff.inMinutes < 1) {
            return '刚刚完成同步';
          } else if (diff.inHours < 1) {
            return '${diff.inMinutes}分钟前完成同步';
          } else {
            return '${diff.inHours}小时前完成同步';
          }
        }
        return '尚未同步数据';
      case SyncStatus.syncing:
        return '正在同步数据...';
      case SyncStatus.success:
        return '同步成功';
      case SyncStatus.error:
        return '同步失败，请重试';
      case SyncStatus.offline:
        return '网络不可用';
    }
  }
  
  String _getFileName(File file) {
    final fileName = file.path.split('/').last;
    return fileName.replaceAll('health_manager_backup_', '').replaceAll('.json', '');
  }
  
  String _formatFileSize(File file) {
    try {
      final bytes = file.lengthSync();
      return _formatBytes(bytes);
    } catch (e) {
      return '未知大小';
    }
  }
  
  void _showSyncIntervalDialog(Duration currentInterval) {
    showDialog(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('同步间隔'),
        content: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            RadioListTile<Duration>(
              title: const Text('1 分钟'),
              value: const Duration(minutes: 1),
              groupValue: currentInterval,
              onChanged: (value) {
                ref.read(syncSettingsProvider.notifier).setSyncInterval(value!);
                Navigator.pop(context);
              },
            ),
            RadioListTile<Duration>(
              title: const Text('5 分钟'),
              value: const Duration(minutes: 5),
              groupValue: currentInterval,
              onChanged: (value) {
                ref.read(syncSettingsProvider.notifier).setSyncInterval(value!);
                Navigator.pop(context);
              },
            ),
            RadioListTile<Duration>(
              title: const Text('15 分钟'),
              value: const Duration(minutes: 15),
              groupValue: currentInterval,
              onChanged: (value) {
                ref.read(syncSettingsProvider.notifier).setSyncInterval(value!);
                Navigator.pop(context);
              },
            ),
            RadioListTile<Duration>(
              title: const Text('30 分钟'),
              value: const Duration(minutes: 30),
              groupValue: currentInterval,
              onChanged: (value) {
                ref.read(syncSettingsProvider.notifier).setSyncInterval(value!);
                Navigator.pop(context);
              },
            ),
            RadioListTile<Duration>(
              title: const Text('1 小时'),
              value: const Duration(hours: 1),
              groupValue: currentInterval,
              onChanged: (value) {
                ref.read(syncSettingsProvider.notifier).setSyncInterval(value!);
                Navigator.pop(context);
              },
            ),
          ],
        ),
      ),
    );
  }
  
  void _showConflictStrategyDialog(ConflictStrategy currentStrategy) {
    showDialog(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('冲突解决策略'),
        content: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            RadioListTile<ConflictStrategy>(
              title: const Text('本地优先'),
              subtitle: const Text('冲突时保留本地数据'),
              value: ConflictStrategy.localWins,
              groupValue: currentStrategy,
              onChanged: (value) {
                ref.read(syncSettingsProvider.notifier).setDefaultConflictStrategy(value!);
                Navigator.pop(context);
              },
            ),
            RadioListTile<ConflictStrategy>(
              title: const Text('服务器优先'),
              subtitle: const Text('冲突时使用服务器数据'),
              value: ConflictStrategy.serverWins,
              groupValue: currentStrategy,
              onChanged: (value) {
                ref.read(syncSettingsProvider.notifier).setDefaultConflictStrategy(value!);
                Navigator.pop(context);
              },
            ),
            RadioListTile<ConflictStrategy>(
              title: const Text('自动合并'),
              subtitle: const Text('自动合并两边数据'),
              value: ConflictStrategy.merge,
              groupValue: currentStrategy,
              onChanged: (value) {
                ref.read(syncSettingsProvider.notifier).setDefaultConflictStrategy(value!);
                Navigator.pop(context);
              },
            ),
            RadioListTile<ConflictStrategy>(
              title: const Text('手动解决'),
              subtitle: const Text('需要手动处理每个冲突'),
              value: ConflictStrategy.manual,
              groupValue: currentStrategy,
              onChanged: (value) {
                ref.read(syncSettingsProvider.notifier).setDefaultConflictStrategy(value!);
                Navigator.pop(context);
              },
            ),
          ],
        ),
      ),
    );
  }
  
  Future<void> _manualSync() async {
    final notifier = ref.read(syncStatusProvider.notifier);
    final result = await notifier.sync();
    
    if (mounted) {
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: Text(result.message),
          backgroundColor: result.isSuccess ? Colors.green : Colors.red,
        ),
      );
    }
  }
  
  void _showCacheDetails() {
    final stats = ref.read(cacheStatsProvider);
    
    showDialog(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('缓存详情'),
        content: Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            ListTile(
              title: const Text('缓存项数量'),
              trailing: Text('${stats['count'] ?? 0}'),
            ),
            ListTile(
              title: const Text('缓存大小'),
              trailing: Text(_formatBytes(stats['size'] ?? 0)),
            ),
            ListTile(
              title: const Text('最大容量'),
              trailing: Text(_formatBytes(stats['maxSize'] ?? 0)),
            ),
          ],
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(context),
            child: const Text('关闭'),
          ),
          ElevatedButton(
            onPressed: () {
              Navigator.pop(context);
              _confirmClearCache();
            },
            child: const Text('清除缓存'),
          ),
        ],
      ),
    );
  }
  
  void _confirmClearCache() {
    showDialog(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('清除缓存'),
        content: const Text('确定要清除所有缓存数据吗？这不会影响您的实际数据。'),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(context),
            child: const Text('取消'),
          ),
          ElevatedButton(
            onPressed: () async {
              Navigator.pop(context);
              
              final cacheService = ref.read(cacheServiceProvider);
              await cacheService.clear();
              
              if (mounted) {
                ScaffoldMessenger.of(context).showSnackBar(
                  const SnackBar(
                    content: Text('缓存已清除'),
                    backgroundColor: Colors.green,
                  ),
                );
              }
            },
            child: const Text('确定'),
          ),
        ],
      ),
    );
  }
  
  Future<void> _createBackup() async {
    try {
      final backupService = ref.read(backupServiceProvider);
      final result = await backupService.createBackup();
      
      if (mounted) {
        if (result.success) {
          ScaffoldMessenger.of(context).showSnackBar(
            SnackBar(
              content: Text('备份成功: ${_formatBytes(result.sizeBytes ?? 0)}'),
              backgroundColor: Colors.green,
            ),
          );
          await _loadBackupFiles();
        } else {
          ScaffoldMessenger.of(context).showSnackBar(
            SnackBar(
              content: Text(result.message),
              backgroundColor: Colors.red,
            ),
          );
        }
      }
    } catch (e) {
      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(
            content: Text('备份失败: $e'),
            backgroundColor: Colors.red,
          ),
        );
      }
    }
  }
  
  Future<void> _shareBackup() async {
    try {
      final backupService = ref.read(backupServiceProvider);
      final result = await backupService.createAndShareBackup();
      
      if (!result.success && mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(
            content: Text(result.message),
            backgroundColor: Colors.red,
          ),
        );
      }
    } catch (e) {
      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(
            content: Text('分享失败: $e'),
            backgroundColor: Colors.red,
          ),
        );
      }
    }
  }
  
  Future<void> _restoreData() async {
    try {
      final restoreService = ref.read(restoreServiceProvider);
      final result = await restoreService.restoreFromPicker();
      
      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(
            content: Text(result.message),
            backgroundColor: result.success ? Colors.green : Colors.red,
          ),
        );
      }
    } catch (e) {
      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(
            content: Text('恢复失败: $e'),
            backgroundColor: Colors.red,
          ),
        );
      }
    }
  }
  
  void _handleBackupFileAction(File file, String action) {
    switch (action) {
      case 'restore':
        _restoreFromFile(file);
        break;
      case 'share':
        _shareBackupFile(file);
        break;
      case 'delete':
        _deleteBackupFile(file);
        break;
    }
  }
  
  Future<void> _restoreFromFile(File file) async {
    final confirmed = await showDialog<bool>(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('恢复数据'),
        content: const Text('确定要从该备份恢复数据吗？这将覆盖现有数据。'),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(context, false),
            child: const Text('取消'),
          ),
          ElevatedButton(
            onPressed: () => Navigator.pop(context, true),
            child: const Text('确定'),
          ),
        ],
      ),
    );
    
    if (confirmed == true) {
      try {
        final restoreService = ref.read(restoreServiceProvider);
        final result = await restoreService.restoreFromFile(file);
        
        if (mounted) {
          ScaffoldMessenger.of(context).showSnackBar(
            SnackBar(
              content: Text(result.message),
              backgroundColor: result.success ? Colors.green : Colors.red,
            ),
          );
        }
      } catch (e) {
        if (mounted) {
          ScaffoldMessenger.of(context).showSnackBar(
            SnackBar(
              content: Text('恢复失败: $e'),
              backgroundColor: Colors.red,
            ),
          );
        }
      }
    }
  }
  
  Future<void> _shareBackupFile(File file) async {
    try {
      final backupService = ref.read(backupServiceProvider);
      await backupService.shareBackup(file);
    } catch (e) {
      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(
            content: Text('分享失败: $e'),
            backgroundColor: Colors.red,
          ),
        );
      }
    }
  }
  
  Future<void> _deleteBackupFile(File file) async {
    final confirmed = await showDialog<bool>(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('删除备份'),
        content: const Text('确定要删除该备份文件吗？此操作无法撤销。'),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(context, false),
            child: const Text('取消'),
          ),
          ElevatedButton(
            onPressed: () => Navigator.pop(context, true),
            style: ElevatedButton.styleFrom(
              backgroundColor: Colors.red,
            ),
            child: const Text('删除'),
          ),
        ],
      ),
    );
    
    if (confirmed == true) {
      try {
        final backupService = ref.read(backupServiceProvider);
        await backupService.deleteBackup(file);
        await _loadBackupFiles();
        
        if (mounted) {
          ScaffoldMessenger.of(context).showSnackBar(
            const SnackBar(
              content: Text('备份已删除'),
              backgroundColor: Colors.green,
            ),
          );
        }
      } catch (e) {
        if (mounted) {
          ScaffoldMessenger.of(context).showSnackBar(
            SnackBar(
              content: Text('删除失败: $e'),
              backgroundColor: Colors.red,
            ),
          );
        }
      }
    }
  }
  
  void _showHelp() {
    showDialog(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('同步帮助'),
        content: const SingleChildScrollView(
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            mainAxisSize: MainAxisSize.min,
            children: [
              Text('数据同步功能可以将您的健康数据安全地备份到云端，并在多个设备之间同步。'),
              SizedBox(height: 16),
              Text('• 自动同步：定期自动同步数据'),
              SizedBox(height: 8),
              Text('• 手动同步：点击"立即同步"按钮手动同步'),
              SizedBox(height: 8),
              Text('• 离线模式：网络不可用时自动切换到离线模式'),
              SizedBox(height: 8),
              Text('• 冲突解决：当本地和云端数据冲突时自动解决'),
              SizedBox(height: 16),
              Text('建议：定期备份数据，以防数据丢失。'),
            ],
          ),
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(context),
            child: const Text('知道了'),
          ),
        ],
      ),
    );
  }
}
