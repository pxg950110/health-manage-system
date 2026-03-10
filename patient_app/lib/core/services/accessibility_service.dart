import 'package:flutter/services.dart';
import 'package:hive_flutter/hive_flutter.dart';

/// 无障碍服务
/// 
/// 提供大字体模式、高对比度模式、屏幕阅读器支持、触觉反馈等无障碍功能
class AccessibilityService {
  static const String _settingsBox = 'accessibility_settings';
  static const String _largeTextKey = 'large_text_enabled';
  static const String _highContrastKey = 'high_contrast_enabled';
  static const String _screenReaderKey = 'screen_reader_enabled';
  static const String _hapticFeedbackKey = 'haptic_feedback_enabled';

  // 单例模式
  static final AccessibilityService _instance = AccessibilityService._internal();
  factory AccessibilityService() => _instance;
  AccessibilityService._internal();

  /// 获取设置存储盒子
  Future<Box> _getSettingsBox() async {
    if (!Hive.isBoxOpen(_settingsBox)) {
      return await Hive.openBox(_settingsBox);
    }
    return Hive.box(_settingsBox);
  }

  /// 检查大字体模式是否启用
  Future<bool> isLargeTextEnabled() async {
    final box = await _getSettingsBox();
    return box.get(_largeTextKey, defaultValue: false) as bool;
  }

  /// 设置大字体模式
  Future<void> setLargeTextEnabled(bool enabled) async {
    final box = await _getSettingsBox();
    await box.put(_largeTextKey, enabled);
  }

  /// 检查高对比度模式是否启用
  Future<bool> isHighContrastEnabled() async {
    final box = await _getSettingsBox();
    return box.get(_highContrastKey, defaultValue: false) as bool;
  }

  /// 设置高对比度模式
  Future<void> setHighContrastEnabled(bool enabled) async {
    final box = await _getSettingsBox();
    await box.put(_highContrastKey, enabled);
  }

  /// 检查屏幕阅读器模式是否启用
  Future<bool> isScreenReaderEnabled() async {
    final box = await _getSettingsBox();
    return box.get(_screenReaderKey, defaultValue: false) as bool;
  }

  /// 设置屏幕阅读器模式
  Future<void> setScreenReaderEnabled(bool enabled) async {
    final box = await _getSettingsBox();
    await box.put(_screenReaderKey, enabled);
  }

  /// 检查触觉反馈是否启用
  Future<bool> isHapticFeedbackEnabled() async {
    final box = await _getSettingsBox();
    return box.get(_hapticFeedbackKey, defaultValue: true) as bool;
  }

  /// 设置触觉反馈开关
  Future<void> setHapticFeedbackEnabled(bool enabled) async {
    final box = await _getSettingsBox();
    await box.put(_hapticFeedbackKey, enabled);
  }

  /// 触发触觉反馈
  /// 
  /// [type] - 触觉反馈类型
  Future<void> triggerHaptic(HapticFeedbackType type) async {
    final enabled = await isHapticFeedbackEnabled();
    
    if (enabled) {
      switch (type) {
        case HapticFeedbackType.light:
          HapticFeedback.lightImpact();
          break;
        case HapticFeedbackType.medium:
          HapticFeedback.mediumImpact();
          break;
        case HapticFeedbackType.heavy:
          HapticFeedback.heavyImpact();
          break;
        case HapticFeedbackType.selection:
          HapticFeedback.selectionClick();
          break;
      }
    }
  }

  /// 获取当前文本缩放因子
  Future<double> getTextScaleFactor() async {
    final enabled = await isLargeTextEnabled();
    return enabled ? 1.3 : 1.0;
  }

  /// 检查是否需要无障碍辅助
  Future<bool> needsAccessibilitySupport() async {
    final largeText = await isLargeTextEnabled();
    final highContrast = await isHighContrastEnabled();
    final screenReader = await isScreenReaderEnabled();
    
    return largeText || highContrast || screenReader;
  }

  /// 重置所有无障碍设置为默认值
  Future<void> resetToDefaults() async {
    final box = await _getSettingsBox();
    await box.delete(_largeTextKey);
    await box.delete(_highContrastKey);
    await box.delete(_screenReaderKey);
    await box.delete(_hapticFeedbackKey);
  }
}

/// 触觉反馈类型枚举
enum HapticFeedbackType {
  /// 轻微震动
  light,
  
  /// 中等震动
  medium,
  
  /// 强烈震动
  heavy,
  
  /// 选择点击震动
  selection,
}
