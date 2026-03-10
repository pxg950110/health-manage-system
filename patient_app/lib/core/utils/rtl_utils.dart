import 'package:flutter/material.dart';

/// RTL（Right-to-Left）语言支持工具类
/// 
/// 提供RTL语言的判断和布局支持
/// 支持的RTL语言包括：阿拉伯语(ar)、波斯语(fa)、希伯来语(he)、乌尔都语(ur)
class RTLUtils {
  RTLUtils._();
  
  /// RTL语言代码列表
  static const List<String> rtlLanguages = ['ar', 'fa', 'he', 'ur'];
  
  /// 判断是否为RTL语言
  /// 
  /// [locale] - 语言区域设置
  /// 返回true表示是RTL语言，false表示是LTR语言
  static bool isRTL(Locale locale) {
    return rtlLanguages.contains(locale.languageCode);
  }
  
  /// 获取文本方向
  /// 
  /// [locale] - 语言区域设置
  /// 返回对应的文本方向（RTL或LTR）
  static TextDirection getTextDirection(Locale locale) {
    return isRTL(locale) ? TextDirection.rtl : TextDirection.ltr;
  }
  
  /// 获取文本对齐方式
  /// 
  /// [locale] - 语言区域设置
  /// 返回对应的文本对齐方式
  static TextAlign getTextAlign(Locale locale) {
    return isRTL(locale) ? TextAlign.right : TextAlign.left;
  }
  
  /// 判断是否需要镜像图标
  /// 
  /// 在RTL语言中，某些图标需要镜像处理
  /// [locale] - 语言区域设置
  static bool shouldMirrorIcon(Locale locale) {
    return isRTL(locale);
  }
  
  /// 获取边缘内边距
  /// 
  /// 根据语言方向返回对应的内边距
  /// [locale] - 语言区域设置
  /// [start] - 起始边距
  /// [end] - 结束边距
  /// [top] - 上边距
  /// [bottom] - 下边距
  static EdgeInsets getDirectionalPadding(
    Locale locale, {
    double start = 0.0,
    double end = 0.0,
    double top = 0.0,
    double bottom = 0.0,
  }) {
    if (isRTL(locale)) {
      return EdgeInsets.only(
        left: end,
        right: start,
        top: top,
        bottom: bottom,
      );
    } else {
      return EdgeInsets.only(
        left: start,
        right: end,
        top: top,
        bottom: bottom,
      );
    }
  }
  
  /// 获取水平方向的对齐
  /// 
  /// [locale] - 语言区域设置
  /// 返回对应的 MainAxisAlignment
  static MainAxisAlignment getMainAxisAlignment(Locale locale) {
    return isRTL(locale) ? MainAxisAlignment.end : MainAxisAlignment.start;
  }
  
  /// 获取交叉轴对齐
  /// 
  /// [locale] - 语言区域设置
  /// 返回对应的 CrossAxisAlignment
  static CrossAxisAlignment getCrossAxisAlignment(Locale locale) {
    return isRTL(locale) ? CrossAxisAlignment.end : CrossAxisAlignment.start;
  }
  
  /// 转换动画方向
  /// 
  /// 在RTL语言中，滑入滑出的方向需要反转
  /// [locale] - 语言区域设置
  /// [offset] - 原始偏移量
  static Offset transformOffset(Locale locale, Offset offset) {
    if (isRTL(locale)) {
      return Offset(-offset.dx, offset.dy);
    }
    return offset;
  }
  
  /// 获取列表滚动方向
  /// 
  /// [locale] - 语言区域设置
  /// 返回对应的滚动方向
  static Axis getScrollDirection(Locale locale, Axis original) {
    // 对于水平滚动，在RTL中需要反向
    if (original == Axis.horizontal && isRTL(locale)) {
      return Axis.horizontal; // 保持horizontal，但在实际使用时需要设置reverse: true
    }
    return original;
  }
  
  /// 是否需要反转列表
  /// 
  /// 对于水平列表，在RTL语言中需要反转
  /// [locale] - 语言区域设置
  /// [isHorizontal] - 是否为水平列表
  static bool shouldReverseList(Locale locale, {bool isHorizontal = true}) {
    return isHorizontal && isRTL(locale);
  }
  
  /// 获取位置调整
  /// 
  /// 用于调整组件在RTL环境下的位置
  /// [locale] - 语言区域设置
  /// [left] - 左侧位置（LTR时使用）
  /// [right] - 右侧位置（RTL时使用）
  static double getPosition(Locale locale, {double? left, double? right}) {
    if (isRTL(locale)) {
      return right ?? left ?? 0.0;
    }
    return left ?? right ?? 0.0;
  }
}

/// RTL感知的Widget包装器
/// 
/// 自动根据语言方向调整子组件的布局
class RTLWidget extends StatelessWidget {
  final Widget child;
  final Locale locale;
  final bool mirrorIcons;
  
  const RTLWidget({
    super.key,
    required this.child,
    required this.locale,
    this.mirrorIcons = false,
  });
  
  @override
  Widget build(BuildContext context) {
    return Directionality(
      textDirection: RTLUtils.getTextDirection(locale),
      child: mirrorIcons && RTLUtils.shouldMirrorIcon(locale)
          ? Transform.flip(flipX: true, child: child)
          : child,
    );
  }
}

/// RTL感知的Padding
/// 
/// 自动根据语言方向调整内边距
class RTLPadding extends StatelessWidget {
  final Widget child;
  final Locale locale;
  final double start;
  final double end;
  final double top;
  final double bottom;
  
  const RTLPadding({
    super.key,
    required this.child,
    required this.locale,
    this.start = 0.0,
    this.end = 0.0,
    this.top = 0.0,
    this.bottom = 0.0,
  });
  
  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: RTLUtils.getDirectionalPadding(
        locale,
        start: start,
        end: end,
        top: top,
        bottom: bottom,
      ),
      child: child,
    );
  }
}

/// RTL感知的Align
/// 
/// 自动根据语言方向调整对齐方式
class RTLAlign extends StatelessWidget {
  final Widget child;
  final Locale locale;
  final bool alignStart;
  
  const RTLAlign({
    super.key,
    required this.child,
    required this.locale,
    this.alignStart = true,
  });
  
  @override
  Widget build(BuildContext context) {
    return Align(
      alignment: alignStart
          ? (RTLUtils.isRTL(locale) ? Alignment.centerRight : Alignment.centerLeft)
          : (RTLUtils.isRTL(locale) ? Alignment.centerLeft : Alignment.centerRight),
      child: child,
    );
  }
}
