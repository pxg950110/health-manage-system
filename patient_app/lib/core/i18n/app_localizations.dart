import 'package:flutter/material.dart';
import 'package:patient_app/core/i18n/strings/strings_zh.dart';
import 'package:patient_app/core/i18n/strings/strings_en.dart';

/// 应用本地化配置类
/// 
/// 提供多语言翻译支持，包括中文和英文
class AppLocalizations {
  final Locale locale;
  
  AppLocalizations(this.locale);
  
  /// 从BuildContext获取AppLocalizations实例
  static AppLocalizations? of(BuildContext context) {
    return Localizations.of<AppLocalizations>(context, AppLocalizations);
  }
  
  /// 本地化代理
  static const LocalizationsDelegate<AppLocalizations> delegate =
      _AppLocalizationsDelegate();
  
  /// 获取翻译文本
  /// 
  /// [key] - 翻译键
  /// 返回对应语言的翻译文本，如果找不到则返回键本身
  String translate(String key) {
    return _localizedValues[locale.languageCode]?[key] ?? key;
  }
  
  /// 支持的语言列表
  static final List<Locale> supportedLocales = [
    const Locale('zh', 'CN'),
    const Locale('en', 'US'),
  ];
  
  /// 翻译数据映射
  static final Map<String, Map<String, String>> _localizedValues = {
    'zh': zhCN,
    'en': enUS,
  };
  
  /// 判断是否为RTL语言
  bool get isRTL {
    final rtlLanguages = ['ar', 'fa', 'he', 'ur'];
    return rtlLanguages.contains(locale.languageCode);
  }
  
  /// 获取文本方向
  TextDirection get textDirection {
    return isRTL ? TextDirection.rtl : TextDirection.ltr;
  }
}

/// AppLocalizations的本地化代理类
class _AppLocalizationsDelegate
    extends LocalizationsDelegate<AppLocalizations> {
  const _AppLocalizationsDelegate();
  
  @override
  bool isSupported(Locale locale) {
    return ['zh', 'en'].contains(locale.languageCode);
  }
  
  @override
  Future<AppLocalizations> load(Locale locale) async {
    return AppLocalizations(locale);
  }
  
  @override
  bool shouldReload(_AppLocalizationsDelegate old) => false;
}
