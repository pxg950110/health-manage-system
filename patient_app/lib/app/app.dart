import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:patient_app/app/routes/app_router.dart';
import 'package:patient_app/app/theme/app_theme.dart';
import 'package:patient_app/core/i18n/app_localizations.dart';
import 'package:patient_app/core/providers/locale_provider.dart';
import 'package:patient_app/core/providers/accessibility_provider.dart';
import 'package:patient_app/core/providers/text_scale_provider.dart';
import 'package:patient_app/core/theme/high_contrast_theme.dart';

/// 患者端健康管理应用主入口
/// 
/// 支持多语言、主题切换、无障碍等功能
class PatientApp extends ConsumerWidget {
  const PatientApp({super.key});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final locale = ref.watch(localeProvider);
    final highContrast = ref.watch(highContrastProvider);
    final textScaleNotifier = ref.read(textScaleProvider.notifier);
    
    // 根据高对比度设置选择主题
    const themeMode = ThemeMode.system;
    final lightTheme = highContrast ? HighContrastTheme.light : AppTheme.light;
    final darkTheme = highContrast ? HighContrastTheme.dark : AppTheme.dark;
    
    return MaterialApp.router(
      // 应用标题
      title: '健康管理',
      debugShowCheckedModeBanner: false,
      
      // 主题配置（支持高对比度）
      theme: lightTheme,
      darkTheme: darkTheme,
      themeMode: themeMode,
      
      // 国际化配置
      locale: locale,
      supportedLocales: AppLocalizations.supportedLocales,
      localizationsDelegates: const [
        AppLocalizations.delegate,
        // Flutter内置的Material和Cupertino本地化
        // 这些委托会自动处理Material和Cupertino组件的本地化
        // 如日期选择器、时间选择器等
      ],
      
      // 路由配置
      routerConfig: AppRouter.router,
      
      // 构建器，用于添加全局UI覆盖层和无障碍支持
      builder: (context, child) {
        // 设置全局文本方向和无障碍支持
        return MediaQuery(
          // 应用文本缩放因子
          data: MediaQuery.of(context).copyWith(
            textScaler: TextScaler.linear(textScaleNotifier.scale),
          ),
          child: Directionality(
            textDirection: AppLocalizations.of(context)?.textDirection ?? TextDirection.ltr,
            child: child ?? const SizedBox.shrink(),
          ),
        );
      },
    );
  }
}

/// 应用本地化扩展
/// 
/// 提供便捷的翻译方法
extension AppLocalizationsExtension on BuildContext {
  /// 获取翻译文本
  /// 
  /// [key] - 翻译键
  String tr(String key) {
    final localizations = AppLocalizations.of(this);
    return localizations?.translate(key) ?? key;
  }
  
  /// 获取当前语言区域
  Locale get currentLocale {
    return Localizations.localeOf(this);
  }
  
  /// 判断是否为中文
  bool get isChinese {
    return currentLocale.languageCode == 'zh';
  }
  
  /// 判断是否为英文
  bool get isEnglish {
    return currentLocale.languageCode == 'en';
  }
  
  /// 判断是否为RTL语言
  bool get isRTL {
    return AppLocalizations.of(this)?.isRTL ?? false;
  }
  
  /// 获取文本方向
  TextDirection get textDirection {
    return AppLocalizations.of(this)?.textDirection ?? TextDirection.ltr;
  }
}

/// 无障碍扩展
/// 
/// 提供便捷的无障碍相关方法
extension AccessibilityExtension on BuildContext {
  /// 获取当前文本缩放因子
  double get textScaleFactor {
    return MediaQuery.textScalerOf(this).scale(1.0);
  }
  
  /// 判断是否使用大字体
  bool get isLargeText {
    return textScaleFactor > 1.0;
  }
  
  /// 获取适合当前缩放的字体大小
  double scaledFontSize(double baseSize) {
    return MediaQuery.textScalerOf(this).scale(baseSize);
  }
}
