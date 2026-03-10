import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import '../providers/profile_provider.dart';

class ProfileScreen extends ConsumerWidget {
  const ProfileScreen({super.key});
  
  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final profileState = ref.watch(profileProvider);
    
    return Scaffold(
      appBar: AppBar(
        title: const Text('个人中心'),
      ),
      body: profileState.when(
        data: (state) {
          final profile = state.profile;
          if (profile == null) {
            return const Center(child: Text('暂无个人信息'));
          }
          
          return SingleChildScrollView(
            child: Column(
              children: [
                // 用户信息卡片
                Container(
                  padding: const EdgeInsets.all(20),
                  child: Row(
                    children: [
                      CircleAvatar(
                        radius: 40,
                        backgroundImage: profile.avatar != null
                            ? NetworkImage(profile.avatar!)
                            : null,
                        child: profile.avatar == null
                            ? const Icon(Icons.person, size: 40)
                            : null,
                      ),
                      const SizedBox(width: 16),
                      Expanded(
                        child: Column(
                          crossAxisAlignment: CrossAxisAlignment.start,
                          children: [
                            Text(
                              profile.name,
                              style: const TextStyle(
                                fontSize: 20,
                                fontWeight: FontWeight.bold,
                              ),
                            ),
                            const SizedBox(height: 4),
                            Text(
                              profile.phone,
                              style: TextStyle(
                                fontSize: 14,
                                color: Colors.grey.shade600,
                              ),
                            ),
                          ],
                        ),
                      ),
                      IconButton(
                        icon: const Icon(Icons.edit),
                        onPressed: () {
                          context.go('/profile/edit');
                        },
                      ),
                    ],
                  ),
                ),
                
                const Divider(),
                
                // 功能菜单
                _buildMenuSection(
                  context,
                  title: '账号管理',
                  items: [
                    _MenuItem(
                      icon: Icons.person_outline,
                      title: '个人信息',
                      onTap: () => context.go('/profile/info'),
                    ),
                    _MenuItem(
                      icon: Icons.security,
                      title: '账号安全',
                      onTap: () => context.go('/profile/security'),
                    ),
                    _MenuItem(
                      icon: Icons.lock_outline,
                      title: '隐私设置',
                      onTap: () => context.go('/profile/privacy'),
                    ),
                  ],
                ),
                
                _buildMenuSection(
                  context,
                  title: '系统设置',
                  items: [
                    _MenuItem(
                      icon: Icons.settings,
                      title: '设置',
                      onTap: () => context.go('/profile/settings'),
                    ),
                    _MenuItem(
                      icon: Icons.info_outline,
                      title: '关于我们',
                      onTap: () => context.go('/profile/about'),
                    ),
                  ],
                ),
                
                // 退出登录按钮
                Padding(
                  padding: const EdgeInsets.all(16),
                  child: ElevatedButton(
                    onPressed: () => _handleLogout(context, ref),
                    style: ElevatedButton.styleFrom(
                      minimumSize: const Size(double.infinity, 50),
                      backgroundColor: Colors.red,
                      foregroundColor: Colors.white,
                    ),
                    child: const Text('退出登录'),
                  ),
                ),
                
                const SizedBox(height: 20),
              ],
            ),
          );
        },
        loading: () => const Center(
          child: CircularProgressIndicator(),
        ),
        error: (error, stack) => Center(
          child: Column(
            mainAxisAlignment: MainAxisAlignment.center,
            children: [
              Text('加载失败: $error'),
              const SizedBox(height: 16),
              ElevatedButton(
                onPressed: () => ref.read(profileProvider.notifier).loadProfile(),
                child: const Text('重试'),
              ),
            ],
          ),
        ),
      ),
    );
  }
  
  Widget _buildMenuSection(
    BuildContext context, {
    required String title,
    required List<_MenuItem> items,
  }) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Padding(
          padding: const EdgeInsets.all(16),
          child: Text(
            title,
            style: const TextStyle(
              fontSize: 14,
              color: Colors.grey,
            ),
          ),
        ),
        ...items.map((item) => ListTile(
          leading: Icon(item.icon),
          title: Text(item.title),
          trailing: const Icon(Icons.chevron_right),
          onTap: item.onTap,
        )),
        const Divider(),
      ],
    );
  }
  
  void _handleLogout(BuildContext context, WidgetRef ref) async {
    final confirmed = await showDialog<bool>(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('确认退出'),
        content: const Text('确定要退出登录吗？'),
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
    
    if (confirmed == true && context.mounted) {
      try {
        final success = await ref.read(logoutProvider.future);
        if (success && context.mounted) {
          context.go('/login');
        }
      } catch (e) {
        if (context.mounted) {
          ScaffoldMessenger.of(context).showSnackBar(
            SnackBar(content: Text('退出失败: $e')),
          );
        }
      }
    }
  }
}

class _MenuItem {
  final IconData icon;
  final String title;
  final VoidCallback onTap;
  
  _MenuItem({
    required this.icon,
    required this.title,
    required this.onTap,
  });
}
