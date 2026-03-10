import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:shared_preferences/shared_preferences.dart';

/// 语言区域状态提供者
/// 
/// 管理应用的语言设置，支持持久化存储
final localeProvider = StateNotifierProvider<LocaleNotifier, Locale>((ref) {
  return LocaleNotifier();
});

/// 语言区域状态通知器
/// 
/// 负责管理语言设置的加载、保存和切换
class LocaleNotifier extends StateNotifier<Locale> {
  /// SharedPreferences 存储键
  static const String _languageCodeKey = 'language_code';
  static const String _countryCodeKey = 'country_code';
  
  /// 默认语言（中文简体）
  static const Locale defaultLocale = Locale('zh', 'CN');
  
  /// 支持的语言列表
  static const List<Locale> supportedLocales = [
    Locale('zh', 'CN'), // 中文简体
    Locale('en', 'US'), // 英语（美国）
  ];
  
  LocaleNotifier() : super(defaultLocale) {
    _loadLocale();
  }
  
  /// 从本地存储加载语言设置
  Future<void> _loadLocale() async {
    try {
      final prefs = await SharedPreferences.getInstance();
      final languageCode = prefs.getString(_languageCodeKey);
      final countryCode = prefs.getString(_countryCodeKey);
      
      if (languageCode != null) {
        state = Locale(languageCode, countryCode);
      }
    } catch (e) {
      // 加载失败，使用默认语言
      debugPrint('Failed to load locale: $e');
    }
  }
  
  /// 设置语言
  /// 
  /// [locale] - 要设置的语言区域
  /// 会自动保存到本地存储
  Future<void> setLocale(Locale locale) async {
    try {
      final prefs = await SharedPreferences.getInstance();
      await prefs.setString(_languageCodeKey, locale.languageCode);
      if (locale.countryCode != null) {
        await prefs.setString(_countryCodeKey, locale.countryCode!);
      }
      state = locale;
    } catch (e) {
      debugPrint('Failed to save locale: $e');
      // 即使保存失败也更新状态
      state = locale;
    }
  }
  
  /// 重置为默认语言
  Future<void> resetToDefault() async {
    await setLocale(defaultLocale);
  }
  
  /// 切换到下一个支持的语言
  Future<void> toggleLanguage() async {
    final currentIndex = supportedLocales.indexOf(state);
    final nextIndex = (currentIndex + 1) % supportedLocales.length;
    await setLocale(supportedLocales[nextIndex]);
  }
  
  /// 检查是否为中文
  bool get isChinese => state.languageCode == 'zh';
  
  /// 检查是否为英文
  bool get isEnglish => state.languageCode == 'en';
  
  /// 获取语言显示名称
  String getLanguageDisplayName() {
    switch (state.languageCode) {
      case 'zh':
        return '简体中文';
      case 'en':
        return 'English';
      default:
        return state.languageCode;
    }
  }
  
  /// 获取语言国旗表情
  String getLanguageFlag() {
    switch (state.languageCode) {
      case 'zh':
        return '🇨🇳';
      case 'en':
        return '🇺🇸';
      default:
        return '🌐';
    }
  }
}

/// 语言区域列表提供者
/// 
/// 提供所有支持的语言列表及其信息
final supportedLocalesProvider = Provider<List<LocaleInfo>>((ref) {
  return [
    LocaleInfo(
      locale: const Locale('zh', 'CN'),
      name: '简体中文',
      nativeName: '中文（简体）',
      flag: '🇨🇳',
    ),
    LocaleInfo(
      locale: const Locale('en', 'US'),
      name: 'English',
      nativeName: 'English (US)',
      flag: '🇺🇸',
    ),
  ];
});

/// 语言区域信息类
class LocaleInfo {
  final Locale locale;
  final String name;
  final String nativeName;
  final String flag;
  
  const LocaleInfo({
    required this.locale,
    required this.name,
    required this.nativeName,
    required this.flag,
  });
  
  /// 检查是否为当前选中的语言
  bool isSelected(Locale currentLocale) {
    return locale.languageCode == currentLocale.languageCode;
  }
}

/// 语言切换结果
class LocaleChangeResult {
  final bool success;
  final Locale? previousLocale;
  final Locale? newLocale;
  final String? error;
  
  const LocaleChangeResult({
    required this.success,
    this.previousLocale,
    this.newLocale,
    this.error,
  });
  
  factory LocaleChangeResult.success({
    required Locale previousLocale,
    required Locale newLocale,
  }) {
    return LocaleChangeResult(
      success: true,
      previousLocale: previousLocale,
      newLocale: newLocale,
    );
  }
  
  factory LocaleChangeResult.failure(String error) {
    return LocaleChangeResult(
      success: false,
      error: error,
    );
  }
}
