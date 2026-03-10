import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:patient_app/core/providers/accessibility_provider.dart';
import 'package:patient_app/core/providers/text_scale_provider.dart';
import 'package:patient_app/core/services/accessibility_service.dart';

/// 无障碍设置页面
/// 
/// 提供大字体、高对比度、触觉反馈、屏幕阅读器等无障碍功能设置
class AccessibilityScreen extends ConsumerStatefulWidget {
  const AccessibilityScreen({super.key});

  @override
  ConsumerState<AccessibilityScreen> createState() => _AccessibilityScreenState();
}

class _AccessibilityScreenState extends ConsumerState<AccessibilityScreen> {
  final AccessibilityService _accessibilityService = AccessibilityService();
  bool _screenReaderEnabled = false;

  @override
  void initState() {
    super.initState();
    _loadScreenReaderState();
  }

  Future<void> _loadScreenReaderState() async {
    final enabled = await _accessibilityService.isScreenReaderEnabled();
    if (mounted) {
      setState(() {
        _screenReaderEnabled = enabled;
      });
    }
  }

  @override
  Widget build(BuildContext context) {
    final textScale = ref.watch(textScaleProvider);
    final textScaleNotifier = ref.read(textScaleProvider.notifier);
    final highContrast = ref.watch(highContrastProvider);
    final hapticFeedback = ref.watch(hapticFeedbackProvider);
    final screenReaderHints = ref.watch(screenReaderHintsProvider);

    return Scaffold(
      appBar: AppBar(
        title: const Text('无障碍设置'),
        centerTitle: true,
      ),
      body: ListView(
        children: [
          // 视觉设置
          _buildSection(
            context,
            '视觉',
            Icons.visibility,
            [
              ListTile(
                leading: const Icon(Icons.text_fields),
                title: const Text('字体大小'),
                subtitle: Text('当前：${textScaleNotifier.getLevelName(textScale)}'),
                trailing: const Icon(Icons.chevron_right),
                onTap: () => _showTextScaleDialog(context),
              ),
              SwitchListTile(
                secondary: const Icon(Icons.contrast),
                title: const Text('高对比度'),
                subtitle: const Text('增强文字和背景的对比度，提高可读性'),
                value: highContrast,
                onChanged: (value) async {
                  await ref.read(highContrastProvider.notifier).setEnabled(value);
                  _triggerHaptic(HapticFeedbackType.selection);
                  if (mounted) {
                    ScaffoldMessenger.of(this.context).showSnackBar(
                      SnackBar(
                        content: Text(value ? '已开启高对比度模式' : '已关闭高对比度模式'),
                        duration: const Duration(seconds: 2),
                      ),
                    );
                  }
                },
              ),
            ],
          ),

          // 触觉设置
          _buildSection(
            context,
            '触觉',
            Icons.vibration,
            [
              SwitchListTile(
                secondary: const Icon(Icons.touch_app),
                title: const Text('触觉反馈'),
                subtitle: const Text('触摸时震动提示'),
                value: hapticFeedback,
                onChanged: (value) async {
                  await ref.read(hapticFeedbackProvider.notifier).setEnabled(value);
                  if (value) {
                    _triggerHaptic(HapticFeedbackType.medium);
                  }
                },
              ),
              ListTile(
                leading: const Icon(Icons.vibration),
                title: const Text('测试触觉反馈'),
                subtitle: const Text('点击测试不同强度的震动'),
                trailing: const Icon(Icons.chevron_right),
                onTap: () => _showHapticTestDialog(context),
              ),
            ],
          ),

          // 屏幕阅读器设置
          _buildSection(
            context,
            '屏幕阅读器',
            Icons.record_voice_over,
            [
              SwitchListTile(
                secondary: const Icon(Icons.accessibility_new),
                title: const Text('屏幕阅读器优化'),
                subtitle: const Text('增强屏幕阅读器体验'),
                value: _screenReaderEnabled,
                onChanged: (value) async {
                  await _accessibilityService.setScreenReaderEnabled(value);
                  setState(() {
                    _screenReaderEnabled = value;
                  });
                  _triggerHaptic(HapticFeedbackType.selection);
                },
              ),
              SwitchListTile(
                secondary: const Icon(Icons.help_outline),
                title: const Text('屏幕阅读器提示'),
                subtitle: const Text('显示额外的屏幕阅读器使用提示'),
                value: screenReaderHints,
                onChanged: (value) async {
                  await ref.read(screenReaderHintsProvider.notifier).setEnabled(value);
                },
              ),
            ],
          ),

          // 更多设置
          _buildSection(
            context,
            '更多',
            Icons.more_horiz,
            [
              ListTile(
                leading: const Icon(Icons.info_outline),
                title: const Text('关于无障碍功能'),
                subtitle: const Text('了解如何使用无障碍功能'),
                trailing: const Icon(Icons.chevron_right),
                onTap: () => _showAccessibilityInfo(context),
              ),
              ListTile(
                leading: const Icon(Icons.restore),
                title: const Text('重置设置'),
                subtitle: const Text('将所有无障碍设置恢复默认'),
                trailing: const Icon(Icons.chevron_right),
                onTap: () => _showResetConfirmDialog(context),
              ),
            ],
          ),

          // 版本信息
          Padding(
            padding: const EdgeInsets.all(16.0),
            child: Center(
              child: Text(
                '无障碍功能版本 1.0.0',
                style: TextStyle(
                  color: Theme.of(context).colorScheme.outline,
                  fontSize: 12,
                ),
              ),
            ),
          ),
        ],
      ),
    );
  }

  Widget _buildSection(
    BuildContext context,
    String title,
    IconData icon,
    List<Widget> children,
  ) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Padding(
          padding: const EdgeInsets.fromLTRB(16, 16, 16, 8),
          child: Row(
            children: [
              Icon(
                icon,
                size: 18,
                color: Theme.of(context).colorScheme.primary,
              ),
              const SizedBox(width: 8),
              Text(
                title,
                style: TextStyle(
                  fontSize: 14,
                  fontWeight: FontWeight.w600,
                  color: Theme.of(context).colorScheme.primary,
                ),
              ),
            ],
          ),
        ),
        ...children,
        const Divider(height: 1),
      ],
    );
  }

  void _showTextScaleDialog(BuildContext context) {
    showDialog(
      context: context,
      builder: (context) {
        return Consumer(
          builder: (context, ref, child) {
            final textScale = ref.watch(textScaleProvider);
            final notifier = ref.read(textScaleProvider.notifier);
            
            return AlertDialog(
              title: const Text('字体大小'),
              content: SizedBox(
                width: double.maxFinite,
                child: ListView.builder(
                  shrinkWrap: true,
                  itemCount: TextScaleLevel.values.length,
                  itemBuilder: (context, index) {
                    final level = TextScaleLevel.values[index];
                    final isSelected = textScale == level;
                    
                    return RadioListTile<TextScaleLevel>(
                      title: Row(
                        children: [
                          Text(notifier.getLevelName(level)),
                          const SizedBox(width: 8),
                          Text(
                            '(${notifier.scale}x)',
                            style: TextStyle(
                              fontSize: 12,
                              color: Theme.of(context).colorScheme.outline,
                            ),
                          ),
                        ],
                      ),
                      subtitle: _buildTextScalePreview(level),
                      value: level,
                      groupValue: textScale,
                      selected: isSelected,
                      onChanged: (value) async {
                        if (value != null) {
                          await notifier.setScale(value);
                          _triggerHaptic(HapticFeedbackType.selection);
                          if (context.mounted) {
                            Navigator.pop(context);
                          }
                        }
                      },
                    );
                  },
                ),
              ),
              actions: [
                TextButton(
                  onPressed: () => Navigator.pop(context),
                  child: const Text('取消'),
                ),
              ],
            );
          },
        );
      },
    );
  }

  Widget _buildTextScalePreview(TextScaleLevel level) {
    double scale;
    switch (level) {
      case TextScaleLevel.normal:
        scale = 1.0;
        break;
      case TextScaleLevel.large:
        scale = 1.2;
        break;
      case TextScaleLevel.extraLarge:
        scale = 1.4;
        break;
      case TextScaleLevel.huge:
        scale = 1.6;
        break;
    }
    
    return Text(
      '预览文本',
      style: TextStyle(fontSize: 14 * scale),
    );
  }

  void _showHapticTestDialog(BuildContext context) {
    showDialog(
      context: context,
      builder: (context) {
        return AlertDialog(
          title: const Text('测试触觉反馈'),
          content: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              ListTile(
                leading: const Icon(Icons.touch_app),
                title: const Text('轻微震动'),
                onTap: () => _triggerHaptic(HapticFeedbackType.light),
              ),
              ListTile(
                leading: const Icon(Icons.touch_app),
                title: const Text('中等震动'),
                onTap: () => _triggerHaptic(HapticFeedbackType.medium),
              ),
              ListTile(
                leading: const Icon(Icons.touch_app),
                title: const Text('强烈震动'),
                onTap: () => _triggerHaptic(HapticFeedbackType.heavy),
              ),
              ListTile(
                leading: const Icon(Icons.touch_app),
                title: const Text('选择点击'),
                onTap: () => _triggerHaptic(HapticFeedbackType.selection),
              ),
            ],
          ),
          actions: [
            TextButton(
              onPressed: () => Navigator.pop(context),
              child: const Text('关闭'),
            ),
          ],
        );
      },
    );
  }

  void _showAccessibilityInfo(BuildContext context) {
    showDialog(
      context: context,
      builder: (context) {
        return AlertDialog(
          title: const Text('关于无障碍功能'),
          content: const SingleChildScrollView(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              mainAxisSize: MainAxisSize.min,
              children: [
                Text(
                  '我们的应用致力于为所有用户提供良好的使用体验。',
                  style: TextStyle(fontSize: 16),
                ),
                SizedBox(height: 16),
                Text(
                  '字体大小',
                  style: TextStyle(fontWeight: FontWeight.bold),
                ),
                Text('调整应用内的文字大小，方便阅读。'),
                SizedBox(height: 12),
                Text(
                  '高对比度',
                  style: TextStyle(fontWeight: FontWeight.bold),
                ),
                Text('使用高对比度配色，提高可读性。'),
                SizedBox(height: 12),
                Text(
                  '触觉反馈',
                  style: TextStyle(fontWeight: FontWeight.bold),
                ),
                Text('触摸屏幕时提供震动反馈。'),
                SizedBox(height: 12),
                Text(
                  '屏幕阅读器',
                  style: TextStyle(fontWeight: FontWeight.bold),
                ),
                Text('优化屏幕阅读器体验，为视障用户提供更好的支持。'),
              ],
            ),
          ),
          actions: [
            TextButton(
              onPressed: () => Navigator.pop(context),
              child: const Text('知道了'),
            ),
          ],
        );
      },
    );
  }

  void _showResetConfirmDialog(BuildContext context) {
    showDialog(
      context: context,
      builder: (context) {
        return AlertDialog(
          title: const Text('重置设置'),
          content: const Text('确定要将所有无障碍设置恢复为默认值吗？'),
          actions: [
            TextButton(
              onPressed: () => Navigator.pop(context),
              child: const Text('取消'),
            ),
            FilledButton(
              onPressed: () async {
                // 重置所有设置
                await ref.read(textScaleProvider.notifier).resetToDefault();
                await ref.read(highContrastProvider.notifier).setEnabled(false);
                await ref.read(hapticFeedbackProvider.notifier).setEnabled(true);
                await ref.read(screenReaderHintsProvider.notifier).setEnabled(false);
                await _accessibilityService.resetToDefaults();
                
                if (context.mounted) {
                  Navigator.pop(context);
                  ScaffoldMessenger.of(context).showSnackBar(
                    const SnackBar(
                      content: Text('已重置所有无障碍设置'),
                      duration: Duration(seconds: 2),
                    ),
                  );
                }
              },
              child: const Text('确定'),
            ),
          ],
        );
      },
    );
  }

  void _triggerHaptic(HapticFeedbackType type) {
    _accessibilityService.triggerHaptic(type);
  }
}
