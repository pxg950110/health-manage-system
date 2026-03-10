import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import '../providers/message_provider.dart';
import '../models/message.dart';
import '../widgets/message_category_card.dart';
import '../widgets/message_tile.dart';

/// 消息中心首页
class MessageCenterScreen extends ConsumerStatefulWidget {
  const MessageCenterScreen({super.key});

  @override
  ConsumerState<MessageCenterScreen> createState() => _MessageCenterScreenState();
}

class _MessageCenterScreenState extends ConsumerState<MessageCenterScreen> {
  @override
  void initState() {
    super.initState();
    // 加载消息列表和统计数据
    Future.microtask(() {
      ref.read(messageListProvider.notifier).loadMessages();
      ref.refresh(messageCategoryStatsProvider);
    });
  }

  @override
  Widget build(BuildContext context) {
    final messagesAsync = ref.watch(messageListProvider);
    final statsAsync = ref.watch(messageCategoryStatsProvider);

    return Scaffold(
      appBar: AppBar(
        title: const Text('消息中心'),
        centerTitle: true,
        elevation: 0,
        actions: [
          IconButton(
            icon: const Icon(Icons.done_all),
            tooltip: '全部已读',
            onPressed: () => _markAllAsRead(),
          ),
        ],
      ),
      body: RefreshIndicator(
        onRefresh: () async {
          await ref.read(messageListProvider.notifier).refresh();
          ref.refresh(messageCategoryStatsProvider);
        },
        child: SingleChildScrollView(
          physics: const AlwaysScrollableScrollPhysics(),
          child: Column(
            children: [
              // 消息分类卡片
              Container(
                padding: const EdgeInsets.all(16),
                child: statsAsync.when(
                  data: (stats) => Row(
                    children: [
                      Expanded(
                        child: MessageCategoryCard(
                          icon: Icons.notifications,
                          title: '系统通知',
                          count: stats.systemCount,
                          color: Colors.blue,
                          onTap: () => context.push('/message/system'),
                        ),
                      ),
                      const SizedBox(width: 12),
                      Expanded(
                        child: MessageCategoryCard(
                          icon: Icons.favorite,
                          title: '健康提醒',
                          count: stats.healthCount,
                          color: Colors.red,
                          onTap: () => context.push('/message/health'),
                        ),
                      ),
                      const SizedBox(width: 12),
                      Expanded(
                        child: MessageCategoryCard(
                          icon: Icons.calendar_today,
                          title: '预约提醒',
                          count: stats.appointmentCount,
                          color: Colors.green,
                          onTap: () => context.push('/message/appointment'),
                        ),
                      ),
                    ],
                  ),
                  loading: () => _buildLoadingCategories(),
                  error: (_, __) => _buildEmptyCategories(),
                ),
              ),

              const Divider(height: 1),

              // 最近消息列表标签
              Padding(
                padding: const EdgeInsets.fromLTRB(16, 16, 16, 8),
                child: Row(
                  children: [
                    const Text(
                      '最近消息',
                      style: TextStyle(
                        fontSize: 16,
                        fontWeight: FontWeight.bold,
                      ),
                    ),
                    const Spacer(),
                    if (messagesAsync.hasValue && messagesAsync.value!.messages.isNotEmpty)
                      TextButton(
                        onPressed: () => context.push('/message/all'),
                        child: const Text('查看全部'),
                      ),
                  ],
                ),
              ),

              // 最近消息列表
              messagesAsync.when(
                data: (state) {
                  if (state.messages.isEmpty) {
                    return _buildEmptyState();
                  }
                  return ListView.separated(
                    shrinkWrap: true,
                    physics: const NeverScrollableScrollPhysics(),
                    padding: const EdgeInsets.symmetric(horizontal: 16),
                    itemCount: state.messages.length > 10
                        ? 10
                        : state.messages.length,
                    separatorBuilder: (_, __) => const SizedBox(height: 0),
                    itemBuilder: (context, index) {
                      final message = state.messages[index];
                      return MessageTile(
                        message: message,
                        onTap: () => context.push('/message/${message.id}'),
                      );
                    },
                  );
                },
                loading: () => _buildLoadingList(),
                error_: (error) => _buildErrorState(error),
              ),

              const SizedBox(height: 16),
            ],
          ),
        ),
      ),
    );
  }

  Widget _buildLoadingCategories() {
    return Row(
      children: List.generate(
        3,
        (index) => Expanded(
          child: Container(
            height: 100,
            margin: EdgeInsets.only(right: index < 2 ? 12 : 0),
            decoration: BoxDecoration(
              color: Colors.grey.shade200,
              borderRadius: BorderRadius.circular(12),
            ),
          ),
        ),
      ),
    );
  }

  Widget _buildEmptyCategories() {
    return Row(
      children: [
        Expanded(
          child: MessageCategoryCard(
            icon: Icons.notifications,
            title: '系统通知',
            count: 0,
            color: Colors.blue,
            onTap: () => context.push('/message/system'),
          ),
        ),
        const SizedBox(width: 12),
        Expanded(
          child: MessageCategoryCard(
            icon: Icons.favorite,
            title: '健康提醒',
            count: 0,
            color: Colors.red,
            onTap: () => context.push('/message/health'),
          ),
        ),
        const SizedBox(width: 12),
        Expanded(
          child: MessageCategoryCard(
            icon: Icons.calendar_today,
            title: '预约提醒',
            count: 0,
            color: Colors.green,
            onTap: () => context.push('/message/appointment'),
          ),
        ),
      ],
    );
  }

  Widget _buildEmptyState() {
    return Container(
      height: 300,
      alignment: Alignment.center,
      child: Column(
        mainAxisAlignment: MainAxisAlignment.center,
        children: [
          Icon(
            Icons.inbox_outlined,
            size: 64,
            color: Colors.grey.shade400,
          ),
          const SizedBox(height: 16),
          Text(
            '暂无消息',
            style: TextStyle(
              fontSize: 16,
              color: Colors.grey.shade600,
            ),
          ),
        ],
      ),
    );
  }

  Widget _buildLoadingList() {
    return Container(
      height: 300,
      alignment: Alignment.center,
      child: const CircularProgressIndicator(),
    );
  }

  Widget _buildErrorState(String error) {
    return Container(
      height: 300,
      alignment: Alignment.center,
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
            '加载失败: $error',
            style: TextStyle(
              fontSize: 14,
              color: Colors.grey.shade600,
            ),
            textAlign: TextAlign.center,
          ),
          const SizedBox(height: 16),
          ElevatedButton(
            onPressed: () => ref.read(messageListProvider.notifier).refresh(),
            child: const Text('重试'),
          ),
        ],
      ),
    );
  }

  Future<void> _markAllAsRead() async {
    final confirmed = await showDialog<bool>(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('确认'),
        content: const Text('确定将所有消息标记为已读吗？'),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(context, false),
            child: const Text('取消'),
          ),
          TextButton(
            onPressed: () => Navigator.pop(context, true),
            child: const Text('确定'),
          ),
        ],
      ),
    );

    if (confirmed == true) {
      final success = await ref.read(messageListProvider.notifier).markAllAsRead();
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
}
