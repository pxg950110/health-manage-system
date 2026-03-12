import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:hive_flutter/hive_flutter.dart';

/// 高对比度模式Provider
final highContrastProvider = StateNotifierProvider<HighContrastNotifier, bool>((ref) {
  return HighContrastNotifier();
});

/// 高对比度模式状态管理器
class HighContrastNotifier extends StateNotifier<bool> {
  static const String _boxName = 'accessibility_settings';
  static const String _key = 'high_contrast_enabled';
  
  HighContrastNotifier() : super(false) {
    _loadState();
  }

  Future<Box> _getBox() async {
    if (!Hive.isBoxOpen(_boxName)) {
      return await Hive.openBox(_boxName);
    }
    return Hive.box(_boxName);
  }

  Future<void> _loadState() async {
    final box = await _getBox();
    state = box.get(_key, defaultValue: false) as bool;
  }

  Future<void> setEnabled(bool enabled) async {
    final box = await _getBox();
    await box.put(_key, enabled);
    state = enabled;
  }
}

/// 触觉反馈Provider
final hapticFeedbackProvider = StateNotifierProvider<HapticFeedbackNotifier, bool>((ref) {
  return HapticFeedbackNotifier();
});

/// 触觉反馈状态管理器
class HapticFeedbackNotifier extends StateNotifier<bool> {
  static const String _boxName = 'accessibility_settings';
  static const String _key = 'haptic_feedback_enabled';
  
  HapticFeedbackNotifier() : super(true) {
    _loadState();
  }

  Future<Box> _getBox() async {
    if (!Hive.isBoxOpen(_boxName)) {
      return await Hive.openBox(_boxName);
    }
    return Hive.box(_boxName);
  }

  Future<void> _loadState() async {
    final box = await _getBox();
    state = box.get(_key, defaultValue: true) as bool;
  }

  Future<void> setEnabled(bool enabled) async {
    final box = await _getBox();
    await box.put(_key, enabled);
    state = enabled;
  }
}

/// 屏幕阅读器提示Provider
final screenReaderHintsProvider = StateNotifierProvider<ScreenReaderHintsNotifier, bool>((ref) {
  return ScreenReaderHintsNotifier();
});

/// 屏幕阅读器提示状态管理器
class ScreenReaderHintsNotifier extends StateNotifier<bool> {
  static const String _boxName = 'accessibility_settings';
  static const String _key = 'screen_reader_hints_enabled';
  
  ScreenReaderHintsNotifier() : super(false) {
    _loadState();
  }

  Future<Box> _getBox() async {
    if (!Hive.isBoxOpen(_boxName)) {
      return await Hive.openBox(_boxName);
    }
    return Hive.box(_boxName);
  }

  Future<void> _loadState() async {
    final box = await _getBox();
    state = box.get(_key, defaultValue: false) as bool;
  }

  Future<void> setEnabled(bool enabled) async {
    final box = await _getBox();
    await box.put(_key, enabled);
    state = enabled;
  }
}

/// 屏幕阅读器启用状态Provider
final screenReaderEnabledProvider = Provider<bool>((ref) {
  // 这个值通常由系统决定，这里提供一个占�?  // 实际应用中可能需要通过platform channel获取系统设置
  return false;
});
