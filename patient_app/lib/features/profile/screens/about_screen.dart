import 'package:flutter/material.dart';
import 'package:url_launcher/url_launcher.dart';

class AboutScreen extends StatelessWidget {
  const AboutScreen({super.key});
  
  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('关于我们'),
      ),
      body: ListView(
        children: [
          // 应用信息
          Container(
            padding: const EdgeInsets.all(32),
            child: Column(
              children: [
                Container(
                  width: 80,
                  height: 80,
                  decoration: BoxDecoration(
                    color: Theme.of(context).primaryColor,
                    borderRadius: BorderRadius.circular(16),
                  ),
                  child: const Icon(
                    Icons.health_and_safety,
                    size: 48,
                    color: Colors.white,
                  ),
                ),
                const SizedBox(height: 16),
                const Text(
                  '健康管家',
                  style: TextStyle(
                    fontSize: 24,
                    fontWeight: FontWeight.bold,
                  ),
                ),
                const SizedBox(height: 8),
                Text(
                  '版本 1.0.0',
                  style: TextStyle(
                    fontSize: 14,
                    color: Colors.grey.shade600,
                  ),
                ),
              ],
            ),
          ),
          
          const Divider(),
          
          // 功能介绍
          _buildInfoTile(
            icon: Icons.info_outline,
            title: '功能介绍',
            onTap: () {
              _showFeatureIntroduction(context);
            },
          ),
          _buildInfoTile(
            icon: Icons.star_outline,
            title: '给我们评分',
            onTap: () {
              _openAppStore();
            },
          ),
          _buildInfoTile(
            icon: Icons.share_outlined,
            title: '分享应用',
            onTap: () {
              _shareApp();
            },
          ),
          _buildInfoTile(
            icon: Icons.feedback_outlined,
            title: '意见反馈',
            onTap: () {
              _showFeedbackDialog(context);
            },
          ),
          _buildInfoTile(
            icon: Icons.description_outlined,
            title: '用户协议',
            onTap: () {
              _openUserAgreement();
            },
          ),
          _buildInfoTile(
            icon: Icons.privacy_tip_outlined,
            title: '隐私政策',
            onTap: () {
              _openPrivacyPolicy();
            },
          ),
          
          const Divider(),
          
          // 版权信息
          Container(
            padding: const EdgeInsets.all(16),
            child: Column(
              children: [
                Text(
                  '© 2026 健康管家团队',
                  style: TextStyle(
                    fontSize: 12,
                    color: Colors.grey.shade600,
                  ),
                ),
                const SizedBox(height: 8),
                Text(
                  '为您的健康保驾护航',
                  style: TextStyle(
                    fontSize: 12,
                    color: Colors.grey.shade600,
                  ),
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }
  
  Widget _buildInfoTile({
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
  
  void _showFeatureIntroduction(BuildContext context) {
    showDialog(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('功能介绍'),
        content: const SingleChildScrollView(
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            mainAxisSize: MainAxisSize.min,
            children: [
              Text(
                '健康管家是一款综合性的健康管理应用，主要功能包括：',
                style: TextStyle(fontWeight: FontWeight.bold),
              ),
              SizedBox(height: 16),
              _FeatureItem(title: '预约挂号', desc: '在线预约医院挂号'),
              _FeatureItem(title: '在线问诊', desc: '与医生进行远程咨询'),
              _FeatureItem(title: '健康档案', desc: '管理个人健康记录'),
              _FeatureItem(title: '健康监测', desc: '实时监测健康数据'),
              _FeatureItem(title: '用药提醒', desc: '智能用药提醒服务'),
              _FeatureItem(title: '消息中心', desc: '接收健康提醒通知'),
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
  
  Future<void> _openAppStore() async {
    // TODO: 替换为实际的应用商店链接
    const url = 'https://apps.apple.com/app/health-manager';
    if (await canLaunchUrl(Uri.parse(url))) {
      await launchUrl(Uri.parse(url));
    }
  }
  
  Future<void> _shareApp() async {
    // TODO: 实现应用分享功能
    // 可以使用 share_plus 包
  }
  
  void _showFeedbackDialog(BuildContext context) {
    final controller = TextEditingController();
    
    showDialog(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('意见反馈'),
        content: TextField(
          controller: controller,
          maxLines: 5,
          decoration: const InputDecoration(
            hintText: '请输入您的意见和建议',
            border: OutlineInputBorder(),
          ),
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(context),
            child: const Text('取消'),
          ),
          TextButton(
            onPressed: () {
              // TODO: 提交反馈
              Navigator.pop(context);
              ScaffoldMessenger.of(context).showSnackBar(
                const SnackBar(content: Text('感谢您的反馈！')),
              );
            },
            child: const Text('提交'),
          ),
        ],
      ),
    );
  }
  
  Future<void> _openUserAgreement() async {
    // TODO: 替换为实际的用户协议链接
    const url = 'https://example.com/user-agreement';
    if (await canLaunchUrl(Uri.parse(url))) {
      await launchUrl(Uri.parse(url));
    }
  }
  
  Future<void> _openPrivacyPolicy() async {
    // TODO: 替换为实际的隐私政策链接
    const url = 'https://example.com/privacy-policy';
    if (await canLaunchUrl(Uri.parse(url))) {
      await launchUrl(Uri.parse(url));
    }
  }
}

class _FeatureItem extends StatelessWidget {
  final String title;
  final String desc;
  
  const _FeatureItem({
    required this.title,
    required this.desc,
  });
  
  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: const EdgeInsets.only(bottom: 12),
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          const Text('• ', style: TextStyle(fontWeight: FontWeight.bold)),
          Expanded(
            child: RichText(
              text: TextSpan(
                style: DefaultTextStyle.of(context).style,
                children: [
                  TextSpan(
                    text: title,
                    style: const TextStyle(fontWeight: FontWeight.bold),
                  ),
                  const TextSpan(text: '：'),
                  TextSpan(text: desc),
                ],
              ),
            ),
          ),
        ],
      ),
    );
  }
}
