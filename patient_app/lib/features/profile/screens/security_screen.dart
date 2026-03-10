import 'package:flutter/material.dart';

class SecurityScreen extends StatelessWidget {
  const SecurityScreen({super.key});

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('账号安全'),
      ),
      body: ListView(
        children: [
          _buildSection('账号安全'),
          ListTile(
            leading: const Icon(Icons.lock),
            title: const Text('修改密码'),
            trailing: const Icon(Icons.chevron_right),
            onTap: () => _showChangePasswordDialog(context),
          ),
          ListTile(
            leading: const Icon(Icons.phone_android),
            title: const Text('绑定手机'),
            subtitle: const Text('138****8888'),
            trailing: const Icon(Icons.chevron_right),
            onTap: () => _showBindPhoneDialog(context),
          ),
          ListTile(
            leading: const Icon(Icons.email),
            title: const Text('绑定邮箱'),
            subtitle: const Text('未绑定'),
            trailing: const Icon(Icons.chevron_right),
            onTap: () => _showBindEmailDialog(context),
          ),
          
          const Divider(),
          
          _buildSection('登录设备'),
          ListTile(
            leading: const Icon(Icons.devices),
            title: const Text('当前设备'),
            subtitle: const Text('最后登录: 2026-03-10 15:30'),
            trailing: Container(
              padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 4),
              decoration: BoxDecoration(
                color: Colors.green.shade100,
                borderRadius: BorderRadius.circular(12),
              ),
              child: const Text(
                '当前设备',
                style: TextStyle(color: Colors.green, fontSize: 12),
              ),
            ),
          ),
          ListTile(
            leading: const Icon(Icons.devices),
            title: const Text('Chrome - Windows'),
            subtitle: const Text('最后登录: 2026-03-09 10:20'),
            trailing: TextButton(
              onPressed: () => _confirmRemoveDevice(context),
              child: const Text('移除'),
            ),
          ),
          
          const Divider(),
          
          _buildSection('安全设置'),
          SwitchListTile(
            secondary: const Icon(Icons.fingerprint),
            title: const Text('指纹登录'),
            subtitle: const Text('使用指纹快速登录'),
            value: true,
            onChanged: (value) {
              // TODO: 更新设置
            },
          ),
          SwitchListTile(
            secondary: const Icon(Icons.face),
            title: const Text('面容登录'),
            subtitle: const Text('使用面容快速登录'),
            value: false,
            onChanged: (value) {
              // TODO: 更新设置
            },
          ),
          
          const SizedBox(height: 20),
          
          Padding(
            padding: const EdgeInsets.all(16),
            child: OutlinedButton(
              onPressed: () => _confirmLogoutAllDevices(context),
              style: OutlinedButton.styleFrom(
                foregroundColor: Colors.red,
                side: const BorderSide(color: Colors.red),
                minimumSize: const Size(double.infinity, 50),
              ),
              child: const Text('退出所有设备'),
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

  void _showChangePasswordDialog(BuildContext context) {
    final oldPasswordController = TextEditingController();
    final newPasswordController = TextEditingController();
    final confirmPasswordController = TextEditingController();

    showDialog(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('修改密码'),
        content: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            TextField(
              controller: oldPasswordController,
              obscureText: true,
              decoration: const InputDecoration(
                labelText: '旧密码',
                border: OutlineInputBorder(),
              ),
            ),
            const SizedBox(height: 16),
            TextField(
              controller: newPasswordController,
              obscureText: true,
              decoration: const InputDecoration(
                labelText: '新密码',
                border: OutlineInputBorder(),
              ),
            ),
            const SizedBox(height: 16),
            TextField(
              controller: confirmPasswordController,
              obscureText: true,
              decoration: const InputDecoration(
                labelText: '确认新密码',
                border: OutlineInputBorder(),
              ),
            ),
          ],
        ),
        actions: [
          TextButton(
            onPressed: () {
              Navigator.pop(context);
              oldPasswordController.dispose();
              newPasswordController.dispose();
              confirmPasswordController.dispose();
            },
            child: const Text('取消'),
          ),
          TextButton(
            onPressed: () {
              // TODO: 验证并修改密码
              Navigator.pop(context);
              ScaffoldMessenger.of(context).showSnackBar(
                const SnackBar(content: Text('密码修改成功')),
              );
              oldPasswordController.dispose();
              newPasswordController.dispose();
              confirmPasswordController.dispose();
            },
            child: const Text('确定'),
          ),
        ],
      ),
    );
  }

  void _showBindPhoneDialog(BuildContext context) {
    final phoneController = TextEditingController();
    final codeController = TextEditingController();

    showDialog(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('绑定手机'),
        content: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            TextField(
              controller: phoneController,
              keyboardType: TextInputType.phone,
              decoration: const InputDecoration(
                labelText: '手机号',
                border: OutlineInputBorder(),
              ),
            ),
            const SizedBox(height: 16),
            Row(
              children: [
                Expanded(
                  child: TextField(
                    controller: codeController,
                    keyboardType: TextInputType.number,
                    decoration: const InputDecoration(
                      labelText: '验证码',
                      border: OutlineInputBorder(),
                    ),
                  ),
                ),
                const SizedBox(width: 16),
                TextButton(
                  onPressed: () {
                    // TODO: 发送验证码
                    ScaffoldMessenger.of(context).showSnackBar(
                      const SnackBar(content: Text('验证码已发送')),
                    );
                  },
                  child: const Text('发送验证码'),
                ),
              ],
            ),
          ],
        ),
        actions: [
          TextButton(
            onPressed: () {
              Navigator.pop(context);
              phoneController.dispose();
              codeController.dispose();
            },
            child: const Text('取消'),
          ),
          TextButton(
            onPressed: () {
              // TODO: 验证并绑定手机
              Navigator.pop(context);
              ScaffoldMessenger.of(context).showSnackBar(
                const SnackBar(content: Text('手机绑定成功')),
              );
              phoneController.dispose();
              codeController.dispose();
            },
            child: const Text('确定'),
          ),
        ],
      ),
    );
  }

  void _showBindEmailDialog(BuildContext context) {
    final emailController = TextEditingController();
    final codeController = TextEditingController();

    showDialog(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('绑定邮箱'),
        content: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            TextField(
              controller: emailController,
              keyboardType: TextInputType.emailAddress,
              decoration: const InputDecoration(
                labelText: '邮箱地址',
                border: OutlineInputBorder(),
              ),
            ),
            const SizedBox(height: 16),
            Row(
              children: [
                Expanded(
                  child: TextField(
                    controller: codeController,
                    keyboardType: TextInputType.number,
                    decoration: const InputDecoration(
                      labelText: '验证码',
                      border: OutlineInputBorder(),
                    ),
                  ),
                ),
                const SizedBox(width: 16),
                TextButton(
                  onPressed: () {
                    // TODO: 发送验证码
                    ScaffoldMessenger.of(context).showSnackBar(
                      const SnackBar(content: Text('验证码已发送')),
                    );
                  },
                  child: const Text('发送验证码'),
                ),
              ],
            ),
          ],
        ),
        actions: [
          TextButton(
            onPressed: () {
              Navigator.pop(context);
              emailController.dispose();
              codeController.dispose();
            },
            child: const Text('取消'),
          ),
          TextButton(
            onPressed: () {
              // TODO: 验证并绑定邮箱
              Navigator.pop(context);
              ScaffoldMessenger.of(context).showSnackBar(
                const SnackBar(content: Text('邮箱绑定成功')),
              );
              emailController.dispose();
              codeController.dispose();
            },
            child: const Text('确定'),
          ),
        ],
      ),
    );
  }

  void _confirmRemoveDevice(BuildContext context) {
    showDialog(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('移除设备'),
        content: const Text('确定要移除该设备吗？移除后该设备需要重新登录。'),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(context),
            child: const Text('取消'),
          ),
          TextButton(
            onPressed: () {
              Navigator.pop(context);
              ScaffoldMessenger.of(context).showSnackBar(
                const SnackBar(content: Text('设备已移除')),
              );
            },
            child: const Text('确定'),
          ),
        ],
      ),
    );
  }

  void _confirmLogoutAllDevices(BuildContext context) {
    showDialog(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('退出所有设备'),
        content: const Text('确定要退出所有设备吗？退出后所有设备都需要重新登录。'),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(context),
            child: const Text('取消'),
          ),
          TextButton(
            onPressed: () {
              Navigator.pop(context);
              ScaffoldMessenger.of(context).showSnackBar(
                const SnackBar(content: Text('已退出所有设备')),
              );
            },
            style: TextButton.styleFrom(foregroundColor: Colors.red),
            child: const Text('确定'),
          ),
        ],
      ),
    );
  }
}
