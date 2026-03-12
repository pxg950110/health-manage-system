import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../../core/providers/sync_provider.dart';
import '../../core/services/sync_service.dart';

/// 同步状态指示器组件
class SyncStatusIndicator extends ConsumerWidget {
  final bool showText;
  final bool showTime;
  final double iconSize;
  final VoidCallback? onTap;
  
  const SyncStatusIndicator({
    super.key,
    this.showText = true,
    this.showTime = true,
    this.iconSize = 16,
    this.onTap,
  });
  
  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final status = ref.watch(syncStatusProvider);
    final lastSync = ref.watch(lastSyncTimeProvider);
    final isOnline = ref.watch(isOnlineProvider);
    
    return InkWell(
      onTap: onTap ?? () => _showSyncDetails(context, ref),
      borderRadius: BorderRadius.circular(8),
      child: Padding(
        padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 4),
        child: Row(
          mainAxisSize: MainAxisSize.min,
          children: [
            _buildStatusIcon(status, isOnline),
            if (showText) ...[
              const SizedBox(width: 8),
              Flexible(
                child: Text(
                  _getStatusText(status, lastSync, isOnline),
                  style: TextStyle(
                    fontSize: 12,
                    color: _getStatusColor(status, isOnline),
                  ),
                  overflow: TextOverflow.ellipsis,
                ),
              ),
            ],
          ],
        ),
      ),
    );
  }
  
  Widget _buildStatusIcon(SyncStatus status, bool isOnline) {
    if (!isOnline) {
      return Icon(
        Icons.cloud_off,
        size: iconSize,
        color: Colors.orange,
      );
    }
    
    switch (status) {
      case SyncStatus.idle:
        return Icon(
          Icons.cloud_done,
          size: iconSize,
          color: Colors.grey,
        );
      case SyncStatus.syncing:
        return SizedBox(
          width: iconSize,
          height: iconSize,
          child: const CircularProgressIndicator(
            strokeWidth: 2,
            valueColor: AlwaysStoppedAnimation<Color>(Colors.blue),
          ),
        );
      case SyncStatus.success:
        return Icon(
          Icons.check_circle,
          size: iconSize,
          color: Colors.green,
        );
      case SyncStatus.error:
        return Icon(
          Icons.error,
          size: iconSize,
          color: Colors.red,
        );
      case SyncStatus.offline:
        return Icon(
          Icons.cloud_off,
          size: iconSize,
          color: Colors.orange,
        );
    }
  }
  
  Color _getStatusColor(SyncStatus status, bool isOnline) {
    if (!isOnline) {
      return Colors.orange;
    }
    
    switch (status) {
      case SyncStatus.idle:
        return Colors.grey;
      case SyncStatus.syncing:
        return Colors.blue;
      case SyncStatus.success:
        return Colors.green;
      case SyncStatus.error:
        return Colors.red;
      case SyncStatus.offline:
        return Colors.orange;
    }
  }
  
  String _getStatusText(SyncStatus status, DateTime? lastSync, bool isOnline) {
    if (!isOnline) {
      return '离线模式';
    }
    
    switch (status) {
      case SyncStatus.idle:
        if (lastSync != null && showTime) {
          final diff = DateTime.now().difference(lastSync);
          if (diff.inMinutes < 1) {
            return '刚刚同步';
          } else if (diff.inHours < 1) {
            return '${diff.inMinutes}分钟前同�?;
          } else if (diff.inDays < 1) {
            return '${diff.inHours}小时前同�?;
          } else {
            return '${diff.inDays}天前同步';
          }
        }
        return '未同�?;
      case SyncStatus.syncing:
        return '同步�?..';
      case SyncStatus.success:
        return '同步成功';
      case SyncStatus.error:
        return '同步失败';
      case SyncStatus.offline:
        return '离线模式';
    }
  }
  
  void _showSyncDetails(BuildContext context, WidgetRef ref) {
    showModalBottomSheet(
      context: context,
      builder: (context) => const SyncDetailsSheet(),
    );
  }
}

/// 同步详情底部弹窗
class SyncDetailsSheet extends ConsumerWidget {
  const SyncDetailsSheet({super.key});
  
  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final status = ref.watch(syncStatusProvider);
    final lastSync = ref.watch(lastSyncTimeProvider);
    final pendingCount = ref.watch(pendingSyncCountProvider);
    final progress = ref.watch(syncProgressProvider);
    final isOnline = ref.watch(isOnlineProvider);
    
    return Container(
      padding: const EdgeInsets.all(20),
      child: Column(
        mainAxisSize: MainAxisSize.min,
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Row(
            mainAxisAlignment: MainAxisAlignment.spaceBetween,
            children: [
              Text(
                '同步状�?,
                style: Theme.of(context).textTheme.titleLarge,
              ),
              IconButton(
                icon: const Icon(Icons.close),
                onPressed: () => Navigator.pop(context),
              ),
            ],
          ),
          const SizedBox(height: 16),
          _buildStatusTile(
            context,
            '网络状�?,
            isOnline ? '已连�? : '未连�?,
            isOnline ? Icons.wifi : Icons.wifi_off,
            isOnline ? Colors.green : Colors.orange,
          ),
          _buildStatusTile(
            context,
            '同步状�?,
            _getStatusName(status),
            _getStatusIcon(status),
            _getStatusColor(status),
          ),
          if (lastSync != null)
            _buildStatusTile(
              context,
              '上次同步',
              _formatDateTime(lastSync),
              Icons.access_time,
              Colors.grey,
            ),
          if (pendingCount > 0)
            _buildStatusTile(
              context,
              '待同�?,
              '$pendingCount 条数�?,
              Icons.pending,
              Colors.blue,
            ),
          if (status == SyncStatus.syncing) ...[
            const SizedBox(height: 8),
            LinearProgressIndicator(
              value: progress,
              backgroundColor: Colors.grey[200],
            ),
            const SizedBox(height: 4),
            Text(
              '进度: ${(progress * 100).toStringAsFixed(0)}%',
              style: const TextStyle(fontSize: 12, color: Colors.grey),
            ),
          ],
          const SizedBox(height: 24),
          SizedBox(
            width: double.infinity,
            child: ElevatedButton.icon(
              onPressed: status == SyncStatus.syncing || !isOnline
                  ? null
                  : () async {
                      final notifier = ref.read(syncStatusProvider.notifier);
                      await notifier.sync();
                    },
              icon: const Icon(Icons.sync),
              label: Text(status == SyncStatus.syncing ? '同步�?..' : '立即同步'),
              style: ElevatedButton.styleFrom(
                padding: const EdgeInsets.symmetric(vertical: 12),
              ),
            ),
          ),
          const SizedBox(height: 8),
          TextButton(
            onPressed: () {
              Navigator.pop(context);
              // 跳转到同步设置页�?            },
            child: const Center(child: Text('同步设置')),
          ),
        ],
      ),
    );
  }
  
  Widget _buildStatusTile(
    BuildContext context,
    String title,
    String value,
    IconData icon,
    Color color,
  ) {
    return ListTile(
      leading: Icon(icon, color: color),
      title: Text(title),
      trailing: Text(
        value,
        style: TextStyle(
          fontWeight: FontWeight.bold,
          color: color,
        ),
      ),
      contentPadding: EdgeInsets.zero,
    );
  }
  
  String _getStatusName(SyncStatus status) {
    switch (status) {
      case SyncStatus.idle:
        return '空闲';
      case SyncStatus.syncing:
        return '同步�?;
      case SyncStatus.success:
        return '成功';
      case SyncStatus.error:
        return '失败';
      case SyncStatus.offline:
        return '离线';
    }
  }
  
  IconData _getStatusIcon(SyncStatus status) {
    switch (status) {
      case SyncStatus.idle:
        return Icons.cloud_done;
      case SyncStatus.syncing:
        return Icons.sync;
      case SyncStatus.success:
        return Icons.check_circle;
      case SyncStatus.error:
        return Icons.error;
      case SyncStatus.offline:
        return Icons.cloud_off;
    }
  }
  
  Color _getStatusColor(SyncStatus status) {
    switch (status) {
      case SyncStatus.idle:
        return Colors.grey;
      case SyncStatus.syncing:
        return Colors.blue;
      case SyncStatus.success:
        return Colors.green;
      case SyncStatus.error:
        return Colors.red;
      case SyncStatus.offline:
        return Colors.orange;
    }
  }
  
  String _formatDateTime(DateTime dateTime) {
    return '${dateTime.year}-${dateTime.month.toString().padLeft(2, '0')}-${dateTime.day.toString().padLeft(2, '0')} '
        '${dateTime.hour.toString().padLeft(2, '0')}:${dateTime.minute.toString().padLeft(2, '0')}';
  }
}

/// 同步按钮组件
class SyncButton extends ConsumerWidget {
  final bool showLabel;
  
  const SyncButton({
    super.key,
    this.showLabel = false,
  });
  
  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final status = ref.watch(syncStatusProvider);
    final isOnline = ref.watch(isOnlineProvider);
    
    return IconButton(
      onPressed: status == SyncStatus.syncing || !isOnline
          ? null
          : () async {
              final notifier = ref.read(syncStatusProvider.notifier);
              final result = await notifier.sync();
              
              if (context.mounted) {
                ScaffoldMessenger.of(context).showSnackBar(
                  SnackBar(
                    content: Text(result.message),
                    backgroundColor: result.isSuccess ? Colors.green : Colors.red,
                    duration: const Duration(seconds: 2),
                  ),
                );
              }
            },
      icon: status == SyncStatus.syncing
          ? const SizedBox(
              width: 20,
              height: 20,
              child: CircularProgressIndicator(strokeWidth: 2),
            )
          : const Icon(Icons.sync),
      tooltip: showLabel ? null : '同步数据',
    );
  }
}
