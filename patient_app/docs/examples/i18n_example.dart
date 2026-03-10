/// 国际化使用示例
/// 
/// 本文件展示了如何在项目中使用国际化功能
/// 包括文本翻译、语言切换、日期格式化等

import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:patient_app/core/i18n/app_localizations.dart';
import 'package:patient_app/core/providers/locale_provider.dart';
import 'package:patient_app/core/utils/locale_formatting.dart';
import 'package:patient_app/core/utils/rtl_utils.dart';
import 'package:patient_app/app/app.dart'; // 导入扩展方法

/// 示例1：基础文本翻译
class BasicTranslationExample extends ConsumerWidget {
  const BasicTranslationExample({super.key});
  
  @override
  Widget build(BuildContext context, WidgetRef ref) {
    return Scaffold(
      appBar: AppBar(
        // 使用扩展方法获取翻译
        title: Text(context.tr('app_title')),
      ),
      body: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            // 通用翻译
            Text(
              context.tr('home_welcome'),
              style: Theme.of(context).textTheme.headlineMedium,
            ),
            const SizedBox(height: 16),
            
            // 按钮文本
            ElevatedButton(
              onPressed: () {},
              child: Text(context.tr('confirm')),
            ),
            const SizedBox(height: 8),
            
            OutlinedButton(
              onPressed: () {},
              child: Text(context.tr('cancel')),
            ),
            const SizedBox(height: 8),
            
            TextButton(
              onPressed: () {},
              child: Text(context.tr('retry')),
            ),
          ],
        ),
      ),
    );
  }
}

/// 示例2：语言切换
class LanguageSwitchExample extends ConsumerWidget {
  const LanguageSwitchExample({super.key});
  
  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final currentLocale = ref.watch(localeProvider);
    final supportedLocales = ref.watch(supportedLocalesProvider);
    
    return Scaffold(
      appBar: AppBar(
        title: Text(context.tr('language_title')),
      ),
      body: ListView.builder(
        itemCount: supportedLocales.length,
        itemBuilder: (context, index) {
          final localeInfo = supportedLocales[index];
          final isSelected = localeInfo.locale.languageCode == currentLocale.languageCode;
          
          return ListTile(
            leading: Text(localeInfo.flag, style: const TextStyle(fontSize: 28)),
            title: Text(localeInfo.name),
            subtitle: Text(localeInfo.nativeName),
            trailing: isSelected
                ? const Icon(Icons.check_circle, color: Colors.blue)
                : const Icon(Icons.radio_button_unchecked),
            onTap: () {
              // 切换语言
              ref.read(localeProvider.notifier).setLocale(localeInfo.locale);
              
              // 显示提示
              ScaffoldMessenger.of(context).showSnackBar(
                SnackBar(
                  content: Text(
                    localeInfo.locale.languageCode == 'zh'
                        ? '语言已更改为简体中文'
                        : 'Language changed to English',
                  ),
                ),
              );
            },
          );
        },
      ),
    );
  }
}

/// 示例3：日期时间格式化
class DateTimeFormattingExample extends ConsumerWidget {
  const DateTimeFormattingExample({super.key});
  
  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final now = DateTime.now();
    final locale = context.currentLocale;
    
    return Scaffold(
      appBar: AppBar(
        title: const Text('日期时间格式化示例'),
      ),
      body: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text(
              '当前日期时间: $now',
              style: const TextStyle(color: Colors.grey),
            ),
            const Divider(height: 32),
            
            // 日期格式化
            _buildItem(
              context,
              '短日期',
              LocaleFormatting.formatDateShort(now, locale),
            ),
            _buildItem(
              context,
              '标准日期',
              LocaleFormatting.formatDate(now, locale),
            ),
            _buildItem(
              context,
              '长日期',
              LocaleFormatting.formatDateLong(now, locale),
            ),
            
            const Divider(height: 32),
            
            // 时间格式化
            _buildItem(
              context,
              '时间 (24小时)',
              LocaleFormatting.formatTime(now, locale),
            ),
            _buildItem(
              context,
              '时间 (12小时)',
              LocaleFormatting.formatTime12Hour(now, locale),
            ),
            
            const Divider(height: 32),
            
            // 日期时间
            _buildItem(
              context,
              '日期时间',
              LocaleFormatting.formatDateTime(now, locale),
            ),
            
            const Divider(height: 32),
            
            // 星期
            _buildItem(
              context,
              '星期',
              LocaleFormatting.formatWeekday(now, locale),
            ),
            
            // 月份年份
            _buildItem(
              context,
              '月份年份',
              LocaleFormatting.formatMonthYear(now, locale),
            ),
            
            const Divider(height: 32),
            
            // 相对时间
            _buildItem(
              context,
              '相对时间 (明天)',
              LocaleFormatting.formatRelative(
                now.add(const Duration(days: 1)),
                locale,
              ),
            ),
            _buildItem(
              context,
              '相对时间 (昨天)',
              LocaleFormatting.formatRelative(
                now.subtract(const Duration(days: 1)),
                locale,
              ),
            ),
            _buildItem(
              context,
              '相对时间 (3天后)',
              LocaleFormatting.formatRelative(
                now.add(const Duration(days: 3)),
                locale,
              ),
            ),
          ],
        ),
      ),
    );
  }
  
  Widget _buildItem(BuildContext context, String label, String value) {
    return Padding(
      padding: const EdgeInsets.symmetric(vertical: 8),
      child: Row(
        mainAxisAlignment: MainAxisAlignment.spaceBetween,
        children: [
          Text(label, style: const TextStyle(fontWeight: FontWeight.bold)),
          Text(value),
        ],
      ),
    );
  }
}

/// 示例4：数字和货币格式化
class NumberFormattingExample extends ConsumerWidget {
  const NumberFormattingExample({super.key});
  
  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final locale = context.currentLocale;
    
    return Scaffold(
      appBar: AppBar(
        title: const Text('数字格式化示例'),
      ),
      body: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            // 数字格式化
            _buildItem(
              context,
              '数字 (1,234,567.89)',
              LocaleFormatting.formatNumber(1234567.89, locale),
            ),
            _buildItem(
              context,
              '数字 (2位小数)',
              LocaleFormatting.formatNumberWithDecimals(
                1234.5678,
                locale,
                decimalDigits: 2,
              ),
            ),
            _buildItem(
              context,
              '紧凑数字',
              LocaleFormatting.formatCompactNumber(1234567, locale),
            ),
            
            const Divider(height: 32),
            
            // 货币格式化
            _buildItem(
              context,
              '人民币',
              LocaleFormatting.formatCNY(1234.56, locale),
            ),
            _buildItem(
              context,
              '美元',
              LocaleFormatting.formatUSD(1234.56, locale),
            ),
            
            const Divider(height: 32),
            
            // 百分比格式化
            _buildItem(
              context,
              '百分比',
              LocaleFormatting.formatPercentage(0.1234, locale),
            ),
            _buildItem(
              context,
              '百分比 (2位小数)',
              LocaleFormatting.formatPercentageWithDecimals(
                0.123456,
                locale,
                decimalDigits: 2,
              ),
            ),
            
            const Divider(height: 32),
            
            // 特殊格式化
            _buildItem(
              context,
              '文件大小',
              LocaleFormatting.formatFileSize(12345678, locale),
            ),
            _buildItem(
              context,
              '手机号码',
              LocaleFormatting.formatPhoneNumber('13888888888', locale),
            ),
            _buildItem(
              context,
              '银行卡号',
              LocaleFormatting.formatBankCard('1234567890123456'),
            ),
          ],
        ),
      ),
    );
  }
  
  Widget _buildItem(BuildContext context, String label, String value) {
    return Padding(
      padding: const EdgeInsets.symmetric(vertical: 8),
      child: Row(
        mainAxisAlignment: MainAxisAlignment.spaceBetween,
        children: [
          Text(label, style: const TextStyle(fontWeight: FontWeight.bold)),
          Text(value),
        ],
      ),
    );
  }
}

/// 示例5：RTL支持
class RTLSupportExample extends ConsumerWidget {
  const RTLSupportExample({super.key});
  
  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final locale = context.currentLocale;
    
    return Scaffold(
      appBar: AppBar(
        title: const Text('RTL支持示例'),
      ),
      body: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text(
              '当前语言: ${locale.languageCode}',
              style: const TextStyle(fontSize: 16, fontWeight: FontWeight.bold),
            ),
            Text(
              '是否RTL: ${RTLUtils.isRTL(locale)}',
              style: const TextStyle(fontSize: 16),
            ),
            Text(
              '文本方向: ${RTLUtils.getTextDirection(locale)}',
              style: const TextStyle(fontSize: 16),
            ),
            
            const Divider(height: 32),
            
            // RTL感知的Widget
            const Text('RTL感知的Padding:', style: TextStyle(fontWeight: FontWeight.bold)),
            const SizedBox(height: 8),
            RTLPadding(
              locale: locale,
              start: 32,
              end: 8,
              top: 16,
              bottom: 16,
              child: Container(
                color: Colors.blue.shade100,
                child: const Text('这段文本有RTL感知的内边距'),
              ),
            ),
            
            const SizedBox(height: 24),
            
            // RTL感知的对齐
            const Text('RTL感知的对齐:', style: TextStyle(fontWeight: FontWeight.bold)),
            const SizedBox(height: 8),
            RTLAlign(
              locale: locale,
              alignStart: true,
              child: Container(
                color: Colors.green.shade100,
                padding: const EdgeInsets.all(16),
                child: const Text('起始对齐'),
              ),
            ),
            
            const SizedBox(height: 16),
            
            RTLAlign(
              locale: locale,
              alignStart: false,
              child: Container(
                color: Colors.orange.shade100,
                padding: const EdgeInsets.all(16),
                child: const Text('结束对齐'),
              ),
            ),
          ],
        ),
      ),
    );
  }
}

/// 示例6：完整的页面示例
class CompletePageExample extends ConsumerWidget {
  const CompletePageExample({super.key});
  
  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final locale = ref.watch(localeProvider);
    final now = DateTime.now();
    
    return Scaffold(
      appBar: AppBar(
        title: Text(context.tr('home_welcome')),
        actions: [
          // 语言切换按钮
          IconButton(
            icon: const Icon(Icons.language),
            onPressed: () {
              ref.read(localeProvider.notifier).toggleLanguage();
            },
            tooltip: context.tr('settings_language'),
          ),
        ],
      ),
      body: SingleChildScrollView(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            // 欢迎卡片
            Card(
              child: Padding(
                padding: const EdgeInsets.all(16),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      context.tr('home_welcome'),
                      style: Theme.of(context).textTheme.headlineSmall,
                    ),
                    const SizedBox(height: 8),
                    Text(
                      '${context.tr('date_today')}: ${LocaleFormatting.formatDate(now, locale)}',
                      style: Theme.of(context).textTheme.bodyMedium,
                    ),
                  ],
                ),
              ),
            ),
            
            const SizedBox(height: 24),
            
            // 健康状态
            Text(
              context.tr('home_health_status'),
              style: Theme.of(context).textTheme.titleLarge,
            ),
            const SizedBox(height: 16),
            
            Row(
              children: [
                Expanded(
                  child: _buildHealthCard(
                    context,
                    icon: Icons.favorite,
                    label: context.tr('monitoring_blood_pressure'),
                    value: '120/80',
                    unit: context.tr('monitoring_unit_mmhg'),
                  ),
                ),
                const SizedBox(width: 16),
                Expanded(
                  child: _buildHealthCard(
                    context,
                    icon: Icons.water_drop,
                    label: context.tr('monitoring_blood_sugar'),
                    value: '5.6',
                    unit: context.tr('monitoring_unit_mmol'),
                  ),
                ),
              ],
            ),
            
            const SizedBox(height: 24),
            
            // 快捷操作
            Text(
              context.tr('home_quick_actions'),
              style: Theme.of(context).textTheme.titleLarge,
            ),
            const SizedBox(height: 16),
            
            Wrap(
              spacing: 16,
              runSpacing: 16,
              children: [
                _buildActionChip(
                  context,
                  icon: Icons.calendar_today,
                  label: context.tr('appointment_title'),
                  onTap: () {},
                ),
                _buildActionChip(
                  context,
                  icon: Icons.chat,
                  label: context.tr('consultation_title'),
                  onTap: () {},
                ),
                _buildActionChip(
                  context,
                  icon: Icons.folder,
                  label: context.tr('records_title'),
                  onTap: () {},
                ),
                _buildActionChip(
                  context,
                  icon: Icons.medication,
                  label: context.tr('medication_title'),
                  onTap: () {},
                ),
              ],
            ),
          ],
        ),
      ),
    );
  }
  
  Widget _buildHealthCard(
    BuildContext context, {
    required IconData icon,
    required String label,
    required String value,
    required String unit,
  }) {
    return Card(
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Row(
              children: [
                Icon(icon, color: Theme.of(context).colorScheme.primary),
                const SizedBox(width: 8),
                Expanded(
                  child: Text(
                    label,
                    style: Theme.of(context).textTheme.bodySmall,
                  ),
                ),
              ],
            ),
            const SizedBox(height: 12),
            Row(
              crossAxisAlignment: CrossAxisAlignment.end,
              children: [
                Text(
                  value,
                  style: Theme.of(context).textTheme.headlineMedium?.copyWith(
                    fontWeight: FontWeight.bold,
                  ),
                ),
                const SizedBox(width: 4),
                Padding(
                  padding: const EdgeInsets.only(bottom: 4),
                  child: Text(
                    unit,
                    style: Theme.of(context).textTheme.bodySmall,
                  ),
                ),
              ],
            ),
          ],
        ),
      ),
    );
  }
  
  Widget _buildActionChip(
    BuildContext context, {
    required IconData icon,
    required String label,
    required VoidCallback onTap,
  }) {
    return ActionChip(
      avatar: Icon(icon, size: 20),
      label: Text(label),
      onPressed: onTap,
    );
  }
}
