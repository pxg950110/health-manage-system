# 国际化 (i18n) 快速参考指南

## 📚 目录

1. [基础使用](#基础使用)
2. [语言切换](#语言切换)
3. [格式化工具](#格式化工具)
4. [RTL支持](#rtl支持)
5. [最佳实践](#最佳实践)

---

## 基础使用

### 获取翻译文本

```dart
import 'package:patient_app/core/i18n/app_localizations.dart';
import 'package:patient_app/app/app.dart'; // 包含扩展方法

// 方式1：使用 AppLocalizations（传统方式）
final text = AppLocalizations.of(context)?.translate('app_title') ?? '健康管理';

// 方式2：使用扩展方法（推荐）✨
final text = context.tr('app_title');
```

### 获取当前语言信息

```dart
// 获取当前语言区域
final locale = context.currentLocale;

// 判断是否为中文
if (context.isChinese) {
  // 中文特殊处理
}

// 判断是否为英文
if (context.isEnglish) {
  // 英文特殊处理
}

// 判断是否为RTL语言
if (context.isRTL) {
  // RTL特殊处理
}

// 获取文本方向
final direction = context.textDirection;
```

---

## 语言切换

### 使用 Provider 切换语言

```dart
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:patient_app/core/providers/locale_provider.dart';

class LanguageSwitcher extends ConsumerWidget {
  @override
  Widget build(BuildContext context, WidgetRef ref) {
    return Row(
      children: [
        // 切换到中文
        ElevatedButton(
          onPressed: () {
            ref.read(localeProvider.notifier).setLocale(Locale('zh', 'CN'));
          },
          child: Text('中文'),
        ),
        
        SizedBox(width: 16),
        
        // 切换到英文
        ElevatedButton(
          onPressed: () {
            ref.read(localeProvider.notifier).setLocale(Locale('en', 'US'));
          },
          child: Text('English'),
        ),
        
        SizedBox(width: 16),
        
        // 循环切换
        ElevatedButton(
          onPressed: () {
            ref.read(localeProvider.notifier).toggleLanguage();
          },
          child: Text('切换语言'),
        ),
      ],
    );
  }
}
```

### 使用语言设置页面

```dart
import 'package:patient_app/features/settings/screens/language_screen.dart';

// 导航到语言设置页面
Navigator.of(context).push(
  MaterialPageRoute(
    builder: (context) => const LanguageScreen(),
  ),
);

// 或显示语言选择对话框
LanguageSelectionDialog.show(context);
```

### 监听语言变化

```dart
class MyWidget extends ConsumerWidget {
  @override
  Widget build(BuildContext context, WidgetRef ref) {
    // 监听语言变化
    final locale = ref.watch(localeProvider);
    
    return Text('当前语言: ${locale.languageCode}');
  }
}
```

---

## 格式化工具

### 日期格式化

```dart
import 'package:patient_app/core/utils/locale_formatting.dart';

final now = DateTime.now();
final locale = context.currentLocale;

// 基础日期
final date = LocaleFormatting.formatDate(now, locale);
// 中文: 2026年3月10日
// 英文: Mar 10, 2026

// 长格式日期
final dateLong = LocaleFormatting.formatDateLong(now, locale);
// 中文: 2026年3月10日
// 英文: March 10, 2026

// 短格式日期
final dateShort = LocaleFormatting.formatDateShort(now, locale);
// 中文: 2026/3/10
// 英文: 3/10/2026

// 时间
final time = LocaleFormatting.formatTime(now, locale);
// 14:30

// 12小时制时间
final time12 = LocaleFormatting.formatTime12Hour(now, locale);
// 中文: 下午2:30
// 英文: 2:30 PM

// 日期时间
final dateTime = LocaleFormatting.formatDateTime(now, locale);
// 中文: 2026年3月10日 14:30
// 英文: Mar 10, 2026 2:30 PM

// 相对时间
final relative = LocaleFormatting.formatRelative(now.add(Duration(days: 3)), locale);
// 中文: 3天后
// 英文: In 3 days

// 星期
final weekday = LocaleFormatting.formatWeekday(now, locale);
// 中文: 星期一
// 英文: Monday

// 月份年份
final monthYear = LocaleFormatting.formatMonthYear(now, locale);
// 中文: 2026年3月
// 英文: March 2026
```

### 数字格式化

```dart
// 千位分隔符
final number = LocaleFormatting.formatNumber(1234567.89, locale);
// 中文: 1,234,567.89
// 英文: 1,234,567.89

// 指定小数位
final decimals = LocaleFormatting.formatNumberWithDecimals(1234.5678, locale, decimalDigits: 2);
// 1,234.57

// 紧凑数字
final compact = LocaleFormatting.formatCompactNumber(1234567, locale);
// 中文: 123万
// 英文: 1.2M
```

### 货币格式化

```dart
// 通用货币
final currency = LocaleFormatting.formatCurrency(1234.56, locale, symbol: '¥');
// ¥1,234.56

// 人民币
final cny = LocaleFormatting.formatCNY(1234.56, locale);
// ¥1,234.56

// 美元
final usd = LocaleFormatting.formatUSD(1234.56, locale);
// $1,234.56

// 指定小数位
final currencyDecimals = LocaleFormatting.formatCurrencyWithDecimals(
  1234.5678,
  locale,
  symbol: '¥',
  decimalDigits: 2,
);
// ¥1,234.57
```

### 百分比格式化

```dart
// 百分比
final percent = LocaleFormatting.formatPercentage(0.1234, locale);
// 中文: 12%
// 英文: 12%

// 指定小数位
final percentDecimals = LocaleFormatting.formatPercentageWithDecimals(
  0.123456,
  locale,
  decimalDigits: 2,
);
// 12.35%
```

### 特殊格式化

```dart
// 文件大小
final fileSize = LocaleFormatting.formatFileSize(12345678, locale);
// 11.77 MB

// 手机号码
final phone = LocaleFormatting.formatPhoneNumber('13888888888', locale);
// 中文: 138 8888 8888

// 银行卡号
final card = LocaleFormatting.formatBankCard('1234567890123456');
// 1234 5678 9012 3456

// 身份证号
final idCard = LocaleFormatting.formatIdCard('110101199001011234');
// 110101 19900101 1234
```

---

## RTL支持

### 判断RTL语言

```dart
import 'package:patient_app/core/utils/rtl_utils.dart';

final locale = context.currentLocale;

// 判断是否为RTL语言
if (RTLUtils.isRTL(locale)) {
  // RTL特殊处理
}

// 获取文本方向
final direction = RTLUtils.getTextDirection(locale);
// TextDirection.rtl 或 TextDirection.ltr

// 获取对齐方式
final align = RTLUtils.getTextAlign(locale);
// TextAlign.right 或 TextAlign.left

// 是否需要镜像图标
final shouldMirror = RTLUtils.shouldMirrorIcon(locale);
```

### 使用RTL组件

```dart
// RTL感知的Widget
RTLWidget(
  locale: context.currentLocale,
  mirrorIcons: true, // 是否镜像图标
  child: MyWidget(),
)

// RTL感知的Padding
RTLPadding(
  locale: context.currentLocale,
  start: 16, // 起始边距（LTR为左，RTL为右）
  end: 8, // 结束边距
  top: 4,
  bottom: 4,
  child: Text('Hello'),
)

// RTL感知的对齐
RTLAlign(
  locale: context.currentLocale,
  alignStart: true, // true为起始对齐，false为结束对齐
  child: Text('Hello'),
)
```

### 手动RTL处理

```dart
// 获取边缘内边距
final padding = RTLUtils.getDirectionalPadding(
  locale,
  start: 16,
  end: 8,
  top: 4,
  bottom: 4,
);

// 获取主轴对齐
final mainAxis = RTLUtils.getMainAxisAlignment(locale);

// 获取交叉轴对齐
final crossAxis = RTLUtils.getCrossAxisAlignment(locale);

// 转换动画偏移
final offset = RTLUtils.transformOffset(locale, Offset(100, 0));
// RTL时会反转x轴

// 是否需要反转列表
final shouldReverse = RTLUtils.shouldReverseList(locale, isHorizontal: true);
```

---

## 最佳实践

### 1. 使用扩展方法

```dart
// ✅ 推荐
final text = context.tr('app_title');

// ❌ 不推荐
final text = AppLocalizations.of(context)?.translate('app_title') ?? 'app_title';
```

### 2. 翻译键命名规范

```dart
// ✅ 推荐：使用模块前缀
'tab_home'  // 底部导航-首页
'appointment_title'  // 预约模块-标题
'settings_language'  // 设置模块-语言

// ❌ 不推荐：过于简单
'home'
'title'
'language'
```

### 3. 格式化时传递locale

```dart
// ✅ 推荐
final date = LocaleFormatting.formatDate(dateTime, context.currentLocale);

// ❌ 不推荐
final date = DateFormat.yMMMd().format(dateTime); // 可能不匹配当前语言
```

### 4. 处理RTL布局

```dart
// ✅ 推荐：使用RTL工具
Directionality(
  textDirection: RTLUtils.getTextDirection(context.currentLocale),
  child: MyWidget(),
)

// ❌ 不推荐：硬编码
Directionality(
  textDirection: TextDirection.ltr,
  child: MyWidget(),
)
```

### 5. 语言切换后提示

```dart
// ✅ 推荐：提示用户重启
ref.read(localeProvider.notifier).setLocale(newLocale);
ScaffoldMessenger.of(context).showSnackBar(
  SnackBar(content: Text(context.tr('language_restart_required'))),
);
```

### 6. 使用Provider监听语言变化

```dart
// ✅ 推荐：响应式更新
class MyWidget extends ConsumerWidget {
  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final locale = ref.watch(localeProvider);
    return Text(context.tr('app_title'));
  }
}
```

---

## 常见问题

### Q1: 如何添加新的翻译？

1. 在 `lib/core/i18n/strings/strings_zh.dart` 添加中文翻译
2. 在 `lib/core/i18n/strings/strings_en.dart` 添加对应的英文翻译
3. 确保两个文件的键完全一致

### Q2: 语言切换后部分文本没有更新？

- 确保使用 `ref.watch(localeProvider)` 监听语言变化
- 检查是否使用了缓存的文本

### Q3: 如何支持更多语言？

1. 创建新的翻译文件，如 `strings_ja.dart`
2. 在 `app_localizations.dart` 中添加支持
3. 在 `locale_provider.dart` 中添加到 `supportedLocales`
4. 更新 `supportedLocalesProvider`

### Q4: 日期格式化不正确？

- 确保传递了正确的 `locale` 参数
- 检查 `intl` 包的版本是否正确

---

## 快速查询表

| 功能 | 方法 |
|------|------|
| 获取翻译 | `context.tr('key')` |
| 当前语言 | `context.currentLocale` |
| 是否中文 | `context.isChinese` |
| 是否英文 | `context.isEnglish` |
| 是否RTL | `context.isRTL` |
| 切换语言 | `ref.read(localeProvider.notifier).setLocale(locale)` |
| 格式化日期 | `LocaleFormatting.formatDate(date, locale)` |
| 格式化数字 | `LocaleFormatting.formatNumber(num, locale)` |
| 格式化货币 | `LocaleFormatting.formatCurrency(amount, locale)` |
| 格式化百分比 | `LocaleFormatting.formatPercentage(value, locale)` |

---

**最后更新**: 2026-03-10
