import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import 'package:patient_app/features/home/providers/home_provider.dart';
import 'package:patient_app/shared/widgets/cards/health_overview_card.dart';
import 'package:patient_app/shared/widgets/buttons/quick_action_button.dart';

/// 首页Screen - Sprint 2 实现
class HomeScreen extends ConsumerWidget {
  const HomeScreen({super.key});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final homeState = ref.watch(homeStateProvider);

    return Scaffold(
      appBar: AppBar(
        title: const Text('健康管家'),
        actions: [
          IconButton(
            icon: const Icon(Icons.notifications_none),
            onPressed: () {
              // 跳转通知页面
              _showNotifications(context);
            },
          ),
          IconButton(
            icon: const Icon(Icons.settings),
            onPressed: () {
              // 跳转设置页面
              context.push('/settings');
            },
          ),
        ],
      ),
      body: RefreshIndicator(
        onRefresh: () async {
          await ref.read(homeStateProvider.notifier).refresh();
        },
        child: SingleChildScrollView(
          physics: const AlwaysScrollableScrollPhysics(),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              // 用户信息卡片
              _buildUserInfoCard(context, ref),

              // 健康概览
              const Padding(
                padding: EdgeInsets.fromLTRB(16, 16, 16, 8),
                child: Text(
                  '健康概览',
                  style: TextStyle(
                    fontSize: 18,
                    fontWeight: FontWeight.bold,
                  ),
                ),
              ),
              HealthOverviewCard(
                data: homeState.healthOverview,
                showLoading: homeState.isLoadingOverview,
                onTap: () => context.push('/health-detail'),
              ),

              // 快捷功能
              const Padding(
                padding: EdgeInsets.fromLTRB(16, 24, 16, 8),
                child: Text(
                  '快捷功能',
                  style: TextStyle(
                    fontSize: 18,
                    fontWeight: FontWeight.bold,
                  ),
                ),
              ),
              _buildQuickActions(context, ref),

              // 最近记�?              const Padding(
                padding: EdgeInsets.fromLTRB(16, 24, 16, 8),
                child: Text(
                  '最近记�?,
                  style: TextStyle(
                    fontSize: 18,
                    fontWeight: FontWeight.bold,
                  ),
                ),
              ),
              _buildRecentRecords(context, ref, homeState),

              const SizedBox(height: 24),
            ],
          ),
        ),
      ),
      bottomNavigationBar: _buildBottomNavBar(context, ref),
    );
  }

  /// 构建用户信息卡片
  Widget _buildUserInfoCard(BuildContext context, WidgetRef ref) {
    return Card(
      margin: const EdgeInsets.all(16),
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Row(
          children: [
            // 用户头像
            CircleAvatar(
              radius: 30,
              backgroundColor: Theme.of(context).colorScheme.primary,
              child: const Text(
                'U',
                style: TextStyle(
                  fontSize: 24,
                  color: Colors.white,
                ),
              ),
            ),
            const SizedBox(width: 12),
            // 用户信息
            const Expanded(
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(
                    '用户',
                    style: TextStyle(
                      fontSize: 18,
                      fontWeight: FontWeight.bold,
                    ),
                  ),
                  SizedBox(height: 4),
                  Text(
                    '今天感觉怎么样？',
                    style: TextStyle(
                      fontSize: 14,
                      color: Colors.grey,
                    ),
                  ),
                ],
              ),
            ),
            // 健康卡二维码按钮
            IconButton(
              icon: const Icon(Icons.qr_code),
              onPressed: () {
                _showHealthCard(context);
              },
              tooltip: '健康�?,
            ),
          ],
        ),
      ),
    );
  }

  /// 构建快捷功能按钮
  Widget _buildQuickActions(BuildContext context, WidgetRef ref) {
    return Padding(
      padding: const EdgeInsets.symmetric(horizontal: 16),
      child: Row(
        mainAxisAlignment: MainAxisAlignment.spaceAround,
        children: [
          QuickActionButton(
            icon: Icons.calendar_today,
            label: '预约挂号',
            onTap: () => context.push('/appointment'),
          ),
          QuickActionButton(
            icon: Icons.chat,
            label: '在线问诊',
            onTap: () => context.push('/consultation'),
          ),
          QuickActionButton(
            icon: Icons.description,
            label: '健康档案',
            onTap: () => context.push('/records'),
          ),
          QuickActionButton(
            icon: Icons.monitor_heart,
            label: '健康监测',
            onTap: () => context.push('/monitoring'),
          ),
        ],
      ),
    );
  }

  /// 构建最近记录列�?  Widget _buildRecentRecords(
      BuildContext context, WidgetRef ref, dynamic homeState) {
    if (homeState.isLoadingRecords) {
      return const Padding(
        padding: EdgeInsets.all(32),
        child: Center(child: CircularProgressIndicator()),
      );
    }

    final records = homeState.recentRecords ?? [];

    if (records.isEmpty) {
      return Padding(
        padding: const EdgeInsets.all(32),
        child: Center(
          child: Column(
            children: [
              Icon(
                Icons.history,
                size: 48,
                color: Colors.grey.shade400,
              ),
              const SizedBox(height: 8),
              Text(
                '暂无记录',
                style: TextStyle(color: Colors.grey.shade600),
              ),
            ],
          ),
        ),
      );
    }

    return Padding(
      padding: const EdgeInsets.symmetric(horizontal: 16),
      child: Column(
        children: records.map<Widget>((record) {
          return _buildRecordItem(
            context,
            title: record.title,
            value: record.displayValue,
            icon: _getRecordIcon(record.type),
            color: _getRecordColor(record.type),
            onTap: () => context.push('/records/${record.id}'),
          );
        }).toList(),
      ),
    );
  }

  /// 构建单个记录�?  Widget _buildRecordItem(
    BuildContext context, {
    required String title,
    required String value,
    required IconData icon,
    required Color color,
    required VoidCallback onTap,
  }) {
    return Card(
      margin: const EdgeInsets.only(bottom: 8),
      child: ListTile(
        leading: Container(
          padding: const EdgeInsets.all(8),
          decoration: BoxDecoration(
            color: color.withOpacity(0.1),
            borderRadius: BorderRadius.circular(8),
          ),
          child: Icon(icon, color: color),
        ),
        title: Text(title),
        subtitle: Text(value),
        trailing: const Icon(Icons.chevron_right),
        onTap: onTap,
      ),
    );
  }

  /// 构建底部导航�?  Widget _buildBottomNavBar(BuildContext context, WidgetRef ref) {
    return BottomNavigationBar(
      type: BottomNavigationBarType.fixed,
      selectedItemColor: Theme.of(context).colorScheme.primary,
      unselectedItemColor: Colors.grey,
      items: const [
        BottomNavigationBarItem(
          icon: Icon(Icons.home),
          label: '首页',
        ),
        BottomNavigationBarItem(
          icon: Icon(Icons.calendar_today),
          label: '预约',
        ),
        BottomNavigationBarItem(
          icon: Icon(Icons.chat),
          label: '问诊',
        ),
        BottomNavigationBarItem(
          icon: Icon(Icons.person),
          label: '我的',
        ),
      ],
      currentIndex: 0,
      onTap: (index) {
        _handleNavigation(context, index);
      },
    );
  }

  /// 处理导航
  void _handleNavigation(BuildContext context, int index) {
    switch (index) {
      case 0:
        // 当前页面，不做任何操�?        break;
      case 1:
        context.go('/appointment');
        break;
      case 2:
        context.go('/consultation');
        break;
      case 3:
        context.go('/profile');
        break;
    }
  }

  /// 获取记录类型对应的图�?  IconData _getRecordIcon(String type) {
    switch (type) {
      case 'blood_pressure':
        return Icons.favorite;
      case 'blood_sugar':
        return Icons.water_drop;
      case 'heart_rate':
        return Icons.monitor_heart;
      case 'weight':
        return Icons.scale;
      case 'temperature':
        return Icons.thermostat;
      default:
        return Icons.note;
    }
  }

  /// 获取记录类型对应的颜�?  Color _getRecordColor(String type) {
    switch (type) {
      case 'blood_pressure':
        return Colors.red;
      case 'blood_sugar':
        return Colors.blue;
      case 'heart_rate':
        return Colors.green;
      case 'weight':
        return Colors.orange;
      case 'temperature':
        return Colors.purple;
      default:
        return Colors.grey;
    }
  }

  /// 显示通知
  void _showNotifications(BuildContext context) {
    ScaffoldMessenger.of(context).showSnackBar(
      const SnackBar(content: Text('通知功能开发中...')),
    );
  }

  /// 显示健康�?  void _showHealthCard(BuildContext context) {
    showDialog(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('健康�?),
        content: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            Container(
              padding: const EdgeInsets.all(16),
              decoration: BoxDecoration(
                color: Colors.grey.shade200,
                borderRadius: BorderRadius.circular(8),
              ),
              child: const Column(
                children: [
                  Icon(Icons.qr_code, size: 150),
                  SizedBox(height: 8),
                  Text('扫码查看健康档案'),
                ],
              ),
            ),
          ],
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(context),
            child: const Text('关闭'),
          ),
        ],
      ),
    );
  }
}
