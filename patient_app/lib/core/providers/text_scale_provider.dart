import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:hive_flutter/hive_flutter.dart';

/// 文本缩放级别枚举
enum TextScaleLevel {
  /// 标准 (1.0)
  normal,
  
  /// 大 (1.2)
  large,
  
  /// 超大 (1.4)
  extraLarge,
  
  /// 巨大 (1.6)
  huge,
}

/// 文本缩放Provider
final textScaleProvider = StateNotifierProvider<TextScaleNotifier, TextScaleLevel>((ref) {
  return TextScaleNotifier();
});

/// 文本缩放状态管理器
class TextScaleNotifier extends StateNotifier<TextScaleLevel> {
  static const String _boxName = 'accessibility_settings';
  static const String _key = 'text_scale_level';
  
  TextScaleNotifier() : super(TextScaleLevel.normal) {
    _loadScale();
  }

  Future<Box> _getBox() async {
    if (!Hive.isBoxOpen(_boxName)) {
      return await Hive.openBox(_boxName);
    }
    return Hive.box(_boxName);
  }

  /// 从本地存储加载设置
  Future<void> _loadScale() async {
    final box = await _getBox();
    final index = box.get(_key, defaultValue: 0) as int;
    if (index >= 0 && index < TextScaleLevel.values.length) {
      state = TextScaleLevel.values[index];
    }
  }

  /// 设置文本缩放级别
  Future<void> setScale(TextScaleLevel level) async {
    final box = await _getBox();
    await box.put(_key, level.index);
    state = level;
  }

  /// 获取当前缩放因子
  double get scale {
    switch (state) {
      case TextScaleLevel.normal:
        return 1.0;
      case TextScaleLevel.large:
        return 1.2;
      case TextScaleLevel.extraLarge:
        return 1.4;
      case TextScaleLevel.huge:
        return 1.6;
    }
  }

  /// 获取缩放级别名称
  String getLevelName(TextScaleLevel level) {
    switch (level) {
      case TextScaleLevel.normal:
        return '标准';
      case TextScaleLevel.large:
        return '大';
      case TextScaleLevel.extraLarge:
        return '超大';
      case TextScaleLevel.huge:
        return '巨大';
    }
  }

  /// 增加一级缩放
  Future<void> increaseScale() async {
    final currentIndex = state.index;
    if (currentIndex < TextScaleLevel.values.length - 1) {
      await setScale(TextScaleLevel.values[currentIndex + 1]);
    }
  }

  /// 减少一级缩放
  Future<void> decreaseScale() async {
    final currentIndex = state.index;
    if (currentIndex > 0) {
      await setScale(TextScaleLevel.values[currentIndex - 1]);
    }
  }

  /// 重置为默认值
  Future<void> resetToDefault() async {
    await setScale(TextScaleLevel.normal);
  }
}

/// 文本缩放因子Provider（便捷访问）
final textScaleFactorProvider = Provider<double>((ref) {
  return ref.watch(textScaleProvider.notifier).scale;
});
