import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:patient_app/core/providers/locale_provider.dart';
import 'package:patient_app/core/i18n/app_localizations.dart';

/// 语言设置页面
/// 
/// 提供语言切换功能，支持中文和英文
class LanguageScreen extends ConsumerStatefulWidget {
  const LanguageScreen({super.key});
  
  @override
  ConsumerState<LanguageScreen> createState() => _LanguageScreenState();
}

class _LanguageScreenState extends ConsumerState<LanguageScreen> {
  Locale? _previousLocale;
  
  @override
  void initState() {
    super.initState();
    _previousLocale = ref.read(localeProvider);
  }
  
  @override
  Widget build(BuildContext context) {
    final currentLocale = ref.watch(localeProvider);
    final localizations = AppLocalizations.of(context);
    final supportedLocales = ref.watch(supportedLocalesProvider);
    
    return Scaffold(
      appBar: AppBar(
        title: Text(localizations?.translate('language_title') ?? '语言设置'),
        centerTitle: true,
        elevation: 0,
      ),
      body: Column(
        children: [
          // 提示信息
          Container(
            width: double.infinity,
            padding: const EdgeInsets.all(16),
            color: Theme.of(context).colorScheme.surfaceContainerHighest,
            child: Row(
              children: [
                Icon(
                  Icons.info_outline,
                  size: 20,
                  color: Theme.of(context).colorScheme.onSurfaceVariant,
                ),
                const SizedBox(width: 12),
                Expanded(
                  child: Text(
                    localizations?.translate('language_restart_required') ?? 
                    '切换语言后需要重启应用',
                    style: Theme.of(context).textTheme.bodyMedium?.copyWith(
                      color: Theme.of(context).colorScheme.onSurfaceVariant,
                    ),
                  ),
                ),
              ],
            ),
          ),
          
          // 语言列表
          Expanded(
            child: ListView.builder(
              itemCount: supportedLocales.length,
              itemBuilder: (context, index) {
                final localeInfo = supportedLocales[index];
                final isSelected = localeInfo.locale.languageCode == currentLocale.languageCode;
                
                return _buildLanguageTile(
                  context,
                  localeInfo: localeInfo,
                  isSelected: isSelected,
                  onTap: () => _onLanguageSelected(localeInfo.locale),
                );
              },
            ),
          ),
          
          // 底部按钮
          if (_previousLocale != null && 
              _previousLocale!.languageCode != currentLocale.languageCode)
            SafeArea(
              child: Padding(
                padding: const EdgeInsets.all(16),
                child: SizedBox(
                  width: double.infinity,
                  child: FilledButton.icon(
                    onPressed: _showRestartDialog,
                    icon: const Icon(Icons.refresh),
                    label: Text(
                      localizations?.translate('app_title') ?? '重启应用',
                    ),
                  ),
                ),
              ),
            ),
        ],
      ),
    );
  }
  
  Widget _buildLanguageTile(
    BuildContext context, {
    required LocaleInfo localeInfo,
    required bool isSelected,
    required VoidCallback onTap,
  }) {
    return InkWell(
      onTap: onTap,
      child: AnimatedContainer(
        duration: const Duration(milliseconds: 200),
        padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 12),
        decoration: BoxDecoration(
          color: isSelected
              ? Theme.of(context).colorScheme.primaryContainer.withOpacity(0.3)
              : null,
          border: Border(
            bottom: BorderSide(
              color: Theme.of(context).dividerColor,
              width: 0.5,
            ),
          ),
        ),
        child: Row(
          children: [
            // 国旗图标
            Container(
              width: 48,
              height: 48,
              decoration: BoxDecoration(
                color: Theme.of(context).colorScheme.surfaceContainerHighest,
                borderRadius: BorderRadius.circular(8),
              ),
              alignment: Alignment.center,
              child: Text(
                localeInfo.flag,
                style: const TextStyle(fontSize: 32),
              ),
            ),
            
            const SizedBox(width: 16),
            
            // 语言信息
            Expanded(
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(
                    localeInfo.name,
                    style: Theme.of(context).textTheme.titleMedium?.copyWith(
                      fontWeight: isSelected ? FontWeight.bold : FontWeight.normal,
                    ),
                  ),
                  const SizedBox(height: 4),
                  Text(
                    localeInfo.nativeName,
                    style: Theme.of(context).textTheme.bodyMedium?.copyWith(
                      color: Theme.of(context).colorScheme.onSurfaceVariant,
                    ),
                  ),
                ],
              ),
            ),
            
            // 选中状态
            if (isSelected)
              Icon(
                Icons.check_circle,
                color: Theme.of(context).colorScheme.primary,
                size: 28,
              )
            else
              Icon(
                Icons.radio_button_unchecked,
                color: Theme.of(context).colorScheme.outline,
                size: 28,
              ),
          ],
        ),
      ),
    );
  }
  
  void _onLanguageSelected(Locale locale) {
    final currentLocale = ref.read(localeProvider);
    
    if (locale.languageCode != currentLocale.languageCode) {
      ref.read(localeProvider.notifier).setLocale(locale);
      
      // 显示提示
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: Text(
            locale.languageCode == 'zh'
                ? '语言已更改为简体中文'
                : 'Language changed to English',
          ),
          duration: const Duration(seconds: 2),
          behavior: SnackBarBehavior.floating,
        ),
      );
    }
  }
  
  void _showRestartDialog() {
    final localizations = AppLocalizations.of(context);
    
    showDialog(
      context: context,
      builder: (context) => AlertDialog(
        title: Text(localizations?.translate('info') ?? '提示'),
        content: Text(
          localizations?.translate('language_restart_required') ??
          '切换语言后需要重启应用才能完全生效',
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.of(context).pop(),
            child: Text(localizations?.translate('cancel') ?? '取消'),
          ),
          FilledButton(
            onPressed: () {
              Navigator.of(context).pop();
              // 注意：Flutter中没有直接重启应用的方法
              // 用户需要手动重启应用
              _showRestartInstruction();
            },
            child: const Text('确定'),
          ),
        ],
      ),
    );
  }
  
  void _showRestartInstruction() {
    final localizations = AppLocalizations.of(context);
    
    ScaffoldMessenger.of(context).showSnackBar(
      SnackBar(
        content: Text(
          localizations?.translate('language_restart_required') ??
          '请关闭并重新打开应用以使语言设置完全生效',
        ),
        duration: const Duration(seconds: 4),
        behavior: SnackBarBehavior.floating,
        action: SnackBarAction(
          label: localizations?.translate('confirm') ?? '知道了',
          onPressed: () {},
        ),
      ),
    );
  }
}

/// 语言选择对话框
/// 
/// 可用于在设置页面中快速切换语言
class LanguageSelectionDialog extends ConsumerWidget {
  const LanguageSelectionDialog({super.key});
  
  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final currentLocale = ref.watch(localeProvider);
    final supportedLocales = ref.watch(supportedLocalesProvider);
    final localizations = AppLocalizations.of(context);
    
    return AlertDialog(
      title: Text(localizations?.translate('language_title') ?? '语言设置'),
      content: SizedBox(
        width: double.maxFinite,
        child: ListView.builder(
          shrinkWrap: true,
          itemCount: supportedLocales.length,
          itemBuilder: (context, index) {
            final localeInfo = supportedLocales[index];
            final isSelected = localeInfo.locale.languageCode == currentLocale.languageCode;
            
            return ListTile(
              leading: Text(
                localeInfo.flag,
                style: const TextStyle(fontSize: 28),
              ),
              title: Text(localeInfo.name),
              subtitle: Text(localeInfo.nativeName),
              trailing: isSelected
                  ? Icon(
                      Icons.check_circle,
                      color: Theme.of(context).colorScheme.primary,
                    )
                  : null,
              onTap: () {
                ref.read(localeProvider.notifier).setLocale(localeInfo.locale);
                Navigator.of(context).pop();
              },
            );
          },
        ),
      ),
      actions: [
        TextButton(
          onPressed: () => Navigator.of(context).pop(),
          child: Text(localizations?.translate('cancel') ?? '取消'),
        ),
      ],
    );
  }
  
  /// 显示语言选择对话框
  static Future<void> show(BuildContext context) {
    return showDialog(
      context: context,
      builder: (context) => const LanguageSelectionDialog(),
    );
  }
}
