import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import '../providers/message_provider.dart';
import '../models/message.dart';
import '../widgets/message_tile.dart';

/// 健康提醒列表页面
class HealthMessageScreen extends ConsumerStatefulWidget {
  const HealthMessageScreen({super.key});

  @override
  ConsumerState<HealthMessageScreen> createState() => _HealthMessageScreenState();
}

class _HealthMessageScreenState extends ConsumerState<HealthMessageScreen> {
  @override
  void initState() {
    super.initState();
    // 加载健康提醒
    Future.microtask(() {
      ref.read(healthMessageProvider.notifier).refresh(type: MessageType.health);
    });
  }

  @override
  Widget build(BuildContext context) {
    final messagesAsync = ref.watch(healthMessageProvider);

    return Scaffold(
      appBar: AppBar(
        title: const Text('健康提醒'),
        centerTitle: true,
        elevation: 0,
        actions: [
          TextButton(
            onPressed: messagesAsync.hasValue && 
                       messagesAsync.value!.messages.any((m) => !m.isRead)
                ? () => _markAllAsRead()
                : null,
            child: const Text('全部已读'),
          ),
        ],
      ),
      body: messagesAsync.when(
        data: (state) {
          if (state.isLoading && state.messages.isEmpty) {
            return const Center(child: CircularProgressIndicator());
          }

          if (state.messages.isEmpty) {
            return _buildEmptyState();
          }

          return RefreshIndicator(
            onRefresh: () async {
              await ref
                  .read(healthMessageProvider.notifier)
                  .refresh(type: MessageType.health);
            },
            child: ListView.builder(
              padding: const EdgeInsets.all(16),
              itemCount: state.messages.length + (state.hasMore ? 1 : 0),
              itemBuilder: (context, index) {
                if (index == state.messages.length) {
                  // 加载更多指示�?                  if (state.isLoading) {
                    return const Padding(
                      padding: EdgeInsets.all(16),
                      child: Center(child: CircularProgressIndicator()),
                    );
                  }
                  // 触发加载更多
                  Future.microtask(() {
                    ref
                        .read(healthMessageProvider.notifier)
                        .loadMore(type: MessageType.health);
                  });
                  return const SizedBox.shrink();
                }

                final message = state.messages[index];
                return MessageTile(
                  message: message,
                  onTap: () {
                    // 标记为已�?                    ref
                        .read(healthMessageProvider.notifier)
                        .markAsRead(message.id);
                    // 跳转到详�?                    context.push('/message/${message.id}');
                  },
                );
              },
            ),
          );
        },
        loading: () => const Center(child: CircularProgressIndicator()),
        error_: (error) => _buildErrorState(error),
      ),
    );
  }

  Widget _buildEmptyState() {
    return Center(
      child: Column(
        mainAxisAlignment: MainAxisAlignment.center,
        children: [
          Icon(
            Icons.favorite_border,
            size: 80,
            color: Colors.grey.shade400,
          ),
          const SizedBox(height: 16),
          Text(
            '暂无健康提醒',
            style: TextStyle(
              fontSize: 16,
              color: Colors.grey.shade600,
            ),
          ),
          const SizedBox(height: 8),
          Text(
            '健康相关的提醒会显示在这�?,
            style: TextStyle(
              fontSize: 14,
              color: Colors.grey.shade500,
            ),
          ),
        ],
      ),
    );
  }

  Widget _buildErrorState(String error) {
    return Center(
      child: Column(
        mainAxisAlignment: MainAxisAlignment.center,
        children: [
          Icon(
            Icons.error_outline,
            size: 64,
            color: Colors.grey.shade400,
          ),
          const SizedBox(height: 16),
          Text(
            '加载失败',
            style: TextStyle(
              fontSize: 16,
              color: Colors.grey.shade600,
            ),
          ),
          const SizedBox(height: 8),
          Text(
            error,
            style: TextStyle(
              fontSize: 12,
              color: Colors.grey.shade500,
            ),
            textAlign: TextAlign.center,
          ),
          const SizedBox(height: 16),
          ElevatedButton(
            onPressed: () => ref
                .read(healthMessageProvider.notifier)
                .refresh(type: MessageType.health),
            child: const Text('重试'),
          ),
        ],
      ),
    );
  }

  Future<void> _markAllAsRead() async {
    final success = await ref
        .read(healthMessageProvider.notifier)
        .markAllAsRead(type: MessageType.health);
    
    if (mounted) {
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: Text(success ? '已全部标记为已读' : '操作失败'),
          behavior: SnackBarBehavior.floating,
        ),
      );
    }
  }
}
