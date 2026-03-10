import 'package:flutter/material.dart';

class PrivacyScreen extends StatelessWidget {
  const PrivacyScreen({super.key});

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('隐私设置'),
      ),
      body: ListView(
        children: [
          _buildSection('个人信息可见性'),
          SwitchListTile(
            secondary: const Icon(Icons.person),
            title: const Text('公开个人资料'),
            subtitle: const Text('允许其他用户查看您的基本信息'),
            value: false,
            onChanged: (value) {
              // TODO: 更新设置
            },
          ),
          SwitchListTile(
            secondary: const Icon(Icons.photo_camera),
            title: const Text('显示头像'),
            value: true,
            onChanged: (value) {
              // TODO: 更新设置
            },
          ),
          SwitchListTile(
            secondary: const Icon(Icons.phone),
            title: const Text('显示手机号'),
            value: false,
            onChanged: (value) {
              // TODO: 更新设置
            },
          ),
          SwitchListTile(
            secondary: const Icon(Icons.email),
            title: const Text('显示邮箱'),
            value: false,
            onChanged: (value) {
              // TODO: 更新设置
            },
          ),
          
          const Divider(),
          
          _buildSection('健康数据'),
          SwitchListTile(
            secondary: const Icon(Icons.favorite),
            title: const Text('共享健康数据'),
            subtitle: const Text('允许医生查看您的健康数据'),
            value: true,
            onChanged: (value) {
              // TODO: 更新设置
            },
          ),
          SwitchListTile(
            secondary: const Icon(Icons.history),
            title: const Text('保存历史记录'),
            subtitle: const Text('保存您的问诊和用药记录'),
            value: true,
            onChanged: (value) {
              // TODO: 更新设置
            },
          ),
          SwitchListTile(
            secondary: const Icon(Icons.location_on),
            title: const Text('位置信息'),
            subtitle: const Text('允许应用获取您的位置信息'),
            value: false,
            onChanged: (value) {
              // TODO: 更新设置
            },
          ),
          
          const Divider(),
          
          _buildSection('通讯权限'),
          SwitchListTile(
            secondary: const Icon(Icons.contacts),
            title: const Text('访问通讯录'),
            subtitle: const Text('允许应用访问您的通讯录'),
            value: false,
            onChanged: (value) {
              // TODO: 更新设置
            },
          ),
          SwitchListTile(
            secondary: const Icon(Icons.camera_alt),
            title: const Text('访问相机'),
            subtitle: const Text('允许应用使用相机'),
            value: true,
            onChanged: (value) {
              // TODO: 更新设置
            },
          ),
          SwitchListTile(
            secondary: const Icon(Icons.photo_library),
            title: const Text('访问相册'),
            subtitle: const Text('允许应用访问相册'),
            value: true,
            onChanged: (value) {
              // TODO: 更新设置
            },
          ),
          
          const Divider(),
          
          _buildSection('数据分析'),
          SwitchListTile(
            secondary: const Icon(Icons.analytics),
            title: const Text('参与数据分析'),
            subtitle: const Text('允许我们使用您的匿名数据改进服务'),
            value: true,
            onChanged: (value) {
              // TODO: 更新设置
            },
          ),
          SwitchListTile(
            secondary: const Icon(Icons.bug_report),
            title: const Text('错误报告'),
            subtitle: const Text('自动发送错误报告帮助我们改进应用'),
            value: true,
            onChanged: (value) {
              // TODO: 更新设置
            },
          ),
          
          const SizedBox(height: 20),
          
          Padding(
            padding: const EdgeInsets.all(16),
            child: Column(
              children: [
                OutlinedButton(
                  onPressed: () => _showDataExportDialog(context),
                  style: OutlinedButton.styleFrom(
                    minimumSize: const Size(double.infinity, 50),
                  ),
                  child: const Text('导出我的数据'),
                ),
                const SizedBox(height: 12),
                OutlinedButton(
                  onPressed: () => _showDeleteAccountDialog(context),
                  style: OutlinedButton.styleFrom(
                    foregroundColor: Colors.red,
                    side: const BorderSide(color: Colors.red),
                    minimumSize: const Size(double.infinity, 50),
                  ),
                  child: const Text('删除账号'),
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }

  Widget _buildSection(String title) {
    return Padding(
      padding: const EdgeInsets.fromLTRB(16, 16, 16, 8),
      child: Text(
        title,
        style: const TextStyle(
          fontSize: 14,
          color: Colors.grey,
          fontWeight: FontWeight.bold,
        ),
      ),
    );
  }

  void _showDataExportDialog(BuildContext context) {
    showDialog(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('导出数据'),
        content: const Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text('我们将为您生成一个包含以下数据的数据包：'),
            SizedBox(height: 16),
            Text('• 个人信息'),
            Text('• 健康档案'),
            Text('• 问诊记录'),
            Text('• 用药记录'),
            Text('• 健康数据'),
            SizedBox(height: 16),
            Text(
              '数据将在24小时内生成，并通过邮件发送给您。',
              style: TextStyle(color: Colors.grey),
            ),
          ],
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(context),
            child: const Text('取消'),
          ),
          TextButton(
            onPressed: () {
              Navigator.pop(context);
              ScaffoldMessenger.of(context).showSnackBar(
                const SnackBar(content: Text('数据导出请求已提交，请查收邮件')),
              );
            },
            child: const Text('确定'),
          ),
        ],
      ),
    );
  }

  void _showDeleteAccountDialog(BuildContext context) {
    final passwordController = TextEditingController();

    showDialog(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('删除账号'),
        content: Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            const Text(
              '警告：此操作不可恢复！',
              style: TextStyle(
                color: Colors.red,
                fontWeight: FontWeight.bold,
              ),
            ),
            const SizedBox(height: 16),
            const Text('删除账号将：'),
            const SizedBox(height: 8),
            const Text('• 删除您的所有个人信息'),
            const Text('• 删除您的健康档案'),
            const Text('• 删除您的问诊记录'),
            const Text('• 删除您的用药记录'),
            const SizedBox(height: 16),
            TextField(
              controller: passwordController,
              obscureText: true,
              decoration: const InputDecoration(
                labelText: '请输入密码确认',
                border: OutlineInputBorder(),
              ),
            ),
          ],
        ),
        actions: [
          TextButton(
            onPressed: () {
              Navigator.pop(context);
              passwordController.dispose();
            },
            child: const Text('取消'),
          ),
          TextButton(
            onPressed: () {
              Navigator.pop(context);
              _confirmDeleteAccount(context);
              passwordController.dispose();
            },
            style: TextButton.styleFrom(foregroundColor: Colors.red),
            child: const Text('删除账号'),
          ),
        ],
      ),
    );
  }

  void _confirmDeleteAccount(BuildContext context) {
    showDialog(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('最后确认'),
        content: const Text('您确定要删除账号吗？此操作无法撤销。'),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(context),
            child: const Text('我再想想'),
          ),
          TextButton(
            onPressed: () {
              Navigator.pop(context);
              // TODO: 执行删除账号操作
              ScaffoldMessenger.of(context).showSnackBar(
                const SnackBar(content: Text('账号删除请求已提交')),
              );
            },
            style: TextButton.styleFrom(foregroundColor: Colors.red),
            child: const Text('确认删除'),
          ),
        ],
      ),
    );
  }
}
