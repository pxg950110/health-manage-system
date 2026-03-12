import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../providers/profile_provider.dart';
import '../models/user_settings.dart';

class SettingsScreen extends ConsumerWidget {
  const SettingsScreen({super.key});
  
  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final settingsState = ref.watch(userSettingsProvider);
    
    return Scaffold(
      appBar: AppBar(
        title: const Text('设置'),
      ),
      body: settingsState.when(
        data: (state) {
          final settings = state.settings ?? const UserSettings();
          return ListView(
            children: [
              // 通知设置
              _buildSection(
                '通知设置',
                [
                  _buildSwitchTile(
                    icon: Icons.notifications,
                    title: '推送通知',
                    value: settings.pushNotification,
                    onChanged: (value) => _updateSettings(
                      ref,
                      settings.copyWith(pushNotification: value),
                    ),
                  ),
                  _buildSwitchTile(
                    icon: Icons.mail_outline,
                    title: '邮件通知',
                    value: settings.emailNotification,
                    onChanged: (value) => _updateSettings(
                      ref,
                      settings.copyWith(emailNotification: value),
                    ),
                  ),
                  _buildSwitchTile(
                    icon: Icons.sms_outlined,
                    title: '短信通知',
                    value: settings.smsNotification,
                    onChanged: (value) => _updateSettings(
                      ref,
                      settings.copyWith(smsNotification: value),
                    ),
                  ),
                ],
              ),
              
              // 隐私设置
              _buildSection(
                '隐私设置',
                [
                  _buildSwitchTile(
                    icon: Icons.visibility_outlined,
                    title: '显示在线状�?,
                    value: settings.showOnlineStatus,
                    onChanged: (value) => _updateSettings(
                      ref,
                      settings.copyWith(showOnlineStatus: value),
                    ),
                  ),
                  _buildSwitchTile(
                    icon: Icons.location_on_outlined,
                    title: '位置共享',
                    value: settings.locationSharing,
                    onChanged: (value) => _updateSettings(
                      ref,
                      settings.copyWith(locationSharing: value),
                    ),
                  ),
                ],
              ),
              
              // 数据设置
              _buildSection(
                '数据设置',
                [
                  _buildListTile(
                    icon: Icons.storage_outlined,
                    title: '清除缓存',
                    subtitle: '${settings.cacheSize.toStringAsFixed(1)} MB',
                    onTap: () => _clearCache(context, ref),
                  ),
                  _buildListTile(
                    icon: Icons.download_outlined,
                    title: '数据导出',
                    onTap: () {
                      // TODO: 数据导出功能
                      ScaffoldMessenger.of(context).showSnackBar(
                        const SnackBar(content: Text('数据导出功能开发中')),
                      );
                    },
                  ),
                ],
              ),
              
              // 其他设置
              _buildSection(
                '其他设置',
                [
                  _buildListTile(
                    icon: Icons.language,
                    title: '语言',
                    subtitle: _getLanguageName(settings.language),
                    onTap: () => _showLanguageSelector(context, ref, settings),
                  ),
                  _buildListTile(
                    icon: Icons.dark_mode_outlined,
                    title: '深色模式',
                    subtitle: _getDarkModeName(settings.darkMode),
                    onTap: () => _showDarkModeSelector(context, ref, settings),
                  ),
                  _buildListTile(
                    icon: Icons.text_fields,
                    title: '字体大小',
                    subtitle: _getFontSizeName(settings.fontSize),
                    onTap: () => _showFontSizeSelector(context, ref, settings),
                  ),
                ],
              ),
            ],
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
                onPressed: () => ref.read(userSettingsProvider.notifier).loadSettings(),
                child: const Text('重试'),
              ),
            ],
          ),
        ),
      ),
    );
  }
  
  Widget _buildSection(String title, List<Widget> children) {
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
        ...children,
        const Divider(),
      ],
    );
  }
  
  Widget _buildSwitchTile({
    required IconData icon,
    required String title,
    required bool value,
    required ValueChanged<bool> onChanged,
  }) {
    return ListTile(
      leading: Icon(icon),
      title: Text(title),
      trailing: Switch(
        value: value,
        onChanged: onChanged,
      ),
    );
  }
  
  Widget _buildListTile({
    required IconData icon,
    required String title,
    String? subtitle,
    required VoidCallback onTap,
  }) {
    return ListTile(
      leading: Icon(icon),
      title: Text(title),
      subtitle: subtitle != null ? Text(subtitle) : null,
      trailing: const Icon(Icons.chevron_right),
      onTap: onTap,
    );
  }
  
  void _updateSettings(WidgetRef ref, UserSettings settings) {
    ref.read(userSettingsProvider.notifier).updateSettings(settings);
  }
  
  Future<void> _clearCache(BuildContext context, WidgetRef ref) async {
    final confirmed = await showDialog<bool>(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('清除缓存'),
        content: const Text('确定要清除缓存吗�?),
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
      final success = await ref.read(userSettingsProvider.notifier).clearCache();
      if (context.mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(
            content: Text(success ? '缓存已清�? : '清除缓存失败'),
          ),
        );
      }
    }
  }
  
  void _showLanguageSelector(BuildContext context, WidgetRef ref, UserSettings settings) {
    showModalBottomSheet(
      context: context,
      builder: (context) => SafeArea(
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            ListTile(
              title: const Text('简体中�?),
              trailing: settings.language == 'zh_CN'
                  ? const Icon(Icons.check, color: Colors.blue)
                  : null,
              onTap: () {
                _updateSettings(ref, settings.copyWith(language: 'zh_CN'));
                Navigator.pop(context);
              },
            ),
            ListTile(
              title: const Text('English'),
              trailing: settings.language == 'en_US'
                  ? const Icon(Icons.check, color: Colors.blue)
                  : null,
              onTap: () {
                _updateSettings(ref, settings.copyWith(language: 'en_US'));
                Navigator.pop(context);
              },
            ),
          ],
        ),
      ),
    );
  }
  
  void _showDarkModeSelector(BuildContext context, WidgetRef ref, UserSettings settings) {
    showModalBottomSheet(
      context: context,
      builder: (context) => SafeArea(
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            ListTile(
              title: const Text('跟随系统'),
              trailing: settings.darkMode == 'auto'
                  ? const Icon(Icons.check, color: Colors.blue)
                  : null,
              onTap: () {
                _updateSettings(ref, settings.copyWith(darkMode: 'auto'));
                Navigator.pop(context);
              },
            ),
            ListTile(
              title: const Text('开�?),
              trailing: settings.darkMode == 'on'
                  ? const Icon(Icons.check, color: Colors.blue)
                  : null,
              onTap: () {
                _updateSettings(ref, settings.copyWith(darkMode: 'on'));
                Navigator.pop(context);
              },
            ),
            ListTile(
              title: const Text('关闭'),
              trailing: settings.darkMode == 'off'
                  ? const Icon(Icons.check, color: Colors.blue)
                  : null,
              onTap: () {
                _updateSettings(ref, settings.copyWith(darkMode: 'off'));
                Navigator.pop(context);
              },
            ),
          ],
        ),
      ),
    );
  }
  
  void _showFontSizeSelector(BuildContext context, WidgetRef ref, UserSettings settings) {
    showModalBottomSheet(
      context: context,
      builder: (context) => SafeArea(
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            ListTile(
              title: const Text('�?),
              trailing: settings.fontSize == 'small'
                  ? const Icon(Icons.check, color: Colors.blue)
                  : null,
              onTap: () {
                _updateSettings(ref, settings.copyWith(fontSize: 'small'));
                Navigator.pop(context);
              },
            ),
            ListTile(
              title: const Text('标准'),
              trailing: settings.fontSize == 'normal'
                  ? const Icon(Icons.check, color: Colors.blue)
                  : null,
              onTap: () {
                _updateSettings(ref, settings.copyWith(fontSize: 'normal'));
                Navigator.pop(context);
              },
            ),
            ListTile(
              title: const Text('�?),
              trailing: settings.fontSize == 'large'
                  ? const Icon(Icons.check, color: Colors.blue)
                  : null,
              onTap: () {
                _updateSettings(ref, settings.copyWith(fontSize: 'large'));
                Navigator.pop(context);
              },
            ),
          ],
        ),
      ),
    );
  }
  
  String _getLanguageName(String code) {
    switch (code) {
      case 'zh_CN':
        return '简体中�?;
      case 'en_US':
        return 'English';
      default:
        return '简体中�?;
    }
  }
  
  String _getDarkModeName(String mode) {
    switch (mode) {
      case 'auto':
        return '跟随系统';
      case 'on':
        return '开�?;
      case 'off':
        return '关闭';
      default:
        return '跟随系统';
    }
  }
  
  String _getFontSizeName(String size) {
    switch (size) {
      case 'small':
        return '�?;
      case 'normal':
        return '标准';
      case 'large':
        return '�?;
      default:
        return '标准';
    }
  }
}
