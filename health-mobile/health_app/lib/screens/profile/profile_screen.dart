import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import 'package:go_router/go_router.dart';
import '../../providers/auth_provider.dart';

class ProfileScreen extends StatelessWidget {
  const ProfileScreen({super.key});

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('我的'),
      ),
      body: Consumer<AuthProvider>(
        builder: (context, auth, child) {
          final user = auth.user;
          
          return SingleChildScrollView(
            child: Column(
              children: [
                // 用户信息卡片
                Container(
                  width: double.infinity,
                  padding: const EdgeInsets.all(24),
                  decoration: BoxDecoration(
                    gradient: LinearGradient(
                      colors: [
                        Theme.of(context).primaryColor,
                        Theme.of(context).primaryColor.withOpacity(0.8),
                      ],
                    ),
                  ),
                  child: Column(
                    children: [
                      CircleAvatar(
                        radius: 40,
                        backgroundColor: Colors.white,
                        child: Text(
                          user?.name[0] ?? '?',
                          style: TextStyle(
                            fontSize: 32,
                            color: Theme.of(context).primaryColor,
                          ),
                        ),
                      ),
                      const SizedBox(height: 12),
                      Text(
                        user?.name ?? '未登录',
                        style: const TextStyle(
                          fontSize: 20,
                          fontWeight: FontWeight.bold,
                          color: Colors.white,
                        ),
                      ),
                      const SizedBox(height: 4),
                      Text(
                        '${user?.department ?? ''} ${user?.title ?? ''}',
                        style: const TextStyle(color: Colors.white70),
                      ),
                    ],
                  ),
                ),
                
                const SizedBox(height: 24),
                
                // 功能列表
                _buildSection([
                  _buildListTile(
                    icon: Icons.person,
                    title: '个人信息',
                    onTap: () {
                      // TODO: 个人信息页面
                    },
                  ),
                  _buildListTile(
                    icon: Icons.bar_chart,
                    title: '工作统计',
                    onTap: () {
                      // TODO: 工作统计页面
                    },
                  ),
                ]),
                
                const SizedBox(height: 16),
                
                _buildSection([
                  _buildListTile(
                    icon: Icons.settings,
                    title: '设置',
                    onTap: () {
                      // TODO: 设置页面
                    },
                  ),
                  _buildListTile(
                    icon: Icons.help_outline,
                    title: '帮助',
                    onTap: () {
                      // TODO: 帮助页面
                    },
                  ),
                  _buildListTile(
                    icon: Icons.info_outline,
                    title: '关于',
                    onTap: () {
                      showAboutDialog(
                        context: context,
                        applicationName: '健康管理',
                        applicationVersion: '1.0.0',
                        applicationLegalese: '© 2024 健康管理系统',
                      );
                    },
                  ),
                ]),
                
                const SizedBox(height: 24),
                
                // 退出登录按钮
                Padding(
                  padding: const EdgeInsets.symmetric(horizontal: 24),
                  child: SizedBox(
                    width: double.infinity,
                    child: OutlinedButton(
                      onPressed: () async {
                        final confirm = await showDialog<bool>(
                          context: context,
                          builder: (context) => AlertDialog(
                            title: const Text('退出登录'),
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
                        
                        if (confirm == true && context.mounted) {
                          await context.read<AuthProvider>().logout();
                          context.go('/login');
                        }
                      },
                      style: OutlinedButton.styleFrom(
                        foregroundColor: Colors.red,
                        side: const BorderSide(color: Colors.red),
                      ),
                      child: const Text('退出登录'),
                    ),
                  ),
                ),
                
                const SizedBox(height: 24),
              ],
            ),
          );
        },
      ),
    );
  }

  Widget _buildSection(List<Widget> children) {
    return Container(
      margin: const EdgeInsets.symmetric(horizontal: 16),
      decoration: BoxDecoration(
        color: Colors.white,
        borderRadius: BorderRadius.circular(12),
      ),
      child: Column(children: children),
    );
  }

  Widget _buildListTile({
    required IconData icon,
    required String title,
    required VoidCallback onTap,
  }) {
    return ListTile(
      leading: Icon(icon),
      title: Text(title),
      trailing: const Icon(Icons.chevron_right),
      onTap: onTap,
    );
  }
}
