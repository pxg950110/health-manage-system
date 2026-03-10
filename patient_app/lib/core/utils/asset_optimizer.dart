import 'package:flutter/material.dart';

/// 资源优化工具类
/// 
/// 提供图片懒加载、网络图片优化和资源优化建议，
/// 帮助减少应用包体积和提升加载性能。
class AssetOptimizer {
  /// 私有构造函数，防止实例化
  AssetOptimizer._();

  /// 懒加载本地图片
  /// 
  /// 使用缓存尺寸参数优化内存使用
  /// [path] 图片路径
  /// [width] 目标宽度
  /// [height] 目标高度
  /// [fit] 图片填充模式
  static Image lazyLoadImage(
    String path, {
    double? width,
    double? height,
    BoxFit fit = BoxFit.cover,
    Color? color,
    BlendMode? colorBlendMode,
    String? semanticLabel,
    bool excludeFromSemantics = false,
  }) {
    return Image.asset(
      path,
      width: width,
      height: height,
      fit: fit,
      color: color,
      colorBlendMode: colorBlendMode,
      semanticLabel: semanticLabel,
      excludeFromSemantics: excludeFromSemantics,
      // 优化：设置缓存尺寸，避免加载过大的图片到内存
      cacheWidth: width != null ? (width * _getDevicePixelRatio()).toInt() : null,
      cacheHeight: height != null ? (height * _getDevicePixelRatio()).toInt() : null,
      // 启用反锯齿
      filterQuality: FilterQuality.low,
    );
  }

  /// 优化的网络图片
  /// 
  /// 提供加载指示器、错误处理和缓存优化
  /// [url] 图片URL
  /// [width] 目标宽度
  /// [height] 目标高度
  /// [fit] 图片填充模式
  /// [placeholder] 占位图路径
  /// [errorWidget] 错误时显示的Widget
  static Image optimizedNetworkImage(
    String url, {
    double? width,
    double? height,
    BoxFit fit = BoxFit.cover,
    String? placeholder,
    Widget? errorWidget,
    Color? color,
    BlendMode? colorBlendMode,
    String? semanticLabel,
    Map<String, String>? headers,
  }) {
    return Image.network(
      url,
      width: width,
      height: height,
      fit: fit,
      color: color,
      colorBlendMode: colorBlendMode,
      semanticLabel: semanticLabel,
      headers: headers,
      // 优化：设置缓存尺寸
      cacheWidth: width != null ? (width * _getDevicePixelRatio()).toInt() : null,
      cacheHeight: height != null ? (height * _getDevicePixelRatio()).toInt() : null,
      filterQuality: FilterQuality.low,
      // 加载指示器
      loadingBuilder: (context, child, loadingProgress) {
        if (loadingProgress == null) return child;
        return Center(
          child: CircularProgressIndicator(
            value: loadingProgress.expectedTotalBytes != null
                ? loadingProgress.cumulativeBytesLoaded /
                    loadingProgress.expectedTotalBytes!
                : null,
            strokeWidth: 2,
          ),
        );
      },
      // 错误处理
      errorBuilder: (context, error, stackTrace) {
        debugPrint('Image load error: $error');
        if (placeholder != null) {
          return Image.asset(
            placeholder,
            width: width,
            height: height,
            fit: fit,
          );
        }
        return errorWidget ?? _buildDefaultErrorWidget(width, height);
      },
    );
  }

  /// 渐进式网络图片加载
  /// 
  /// 使用FadeIn效果提升用户体验
  static Widget progressiveNetworkImage(
    String url, {
    double? width,
    double? height,
    BoxFit fit = BoxFit.cover,
    String? placeholder,
    Duration fadeInDuration = const Duration(milliseconds: 300),
    Widget? errorWidget,
  }) {
    return FadeInImage(
      placeholder: placeholder != null
          ? Image.asset(placeholder).image
          : const AssetImage('assets/images/placeholder.png'),
      image: NetworkImage(url),
      width: width,
      height: height,
      fit: fit,
      fadeInDuration: fadeInDuration,
      // 优化缓存尺寸
      placeholderCacheWidth: width != null
          ? (width * _getDevicePixelRatio()).toInt()
          : null,
      placeholderCacheHeight: height != null
          ? (height * _getDevicePixelRatio()).toInt()
          : null,
      imageCacheWidth: width != null
          ? (width * _getDevicePixelRatio()).toInt()
          : null,
      imageCacheHeight: height != null
          ? (height * _getDevicePixelRatio()).toInt()
          : null,
    );
  }

  /// 创建圆形头像图片
  static Widget circularNetworkImage(
    String url, {
    required double radius,
    BoxFit fit = BoxFit.cover,
    String? placeholder,
    Widget? errorWidget,
  }) {
    return ClipOval(
      child: optimizedNetworkImage(
        url,
        width: radius * 2,
        height: radius * 2,
        fit: fit,
        placeholder: placeholder,
        errorWidget: errorWidget ??
            Container(
              width: radius * 2,
              height: radius * 2,
              color: Colors.grey[300],
              child: Icon(
                Icons.person,
                size: radius,
                color: Colors.grey[500],
              ),
            ),
      ),
    );
  }

  /// 创建圆角图片
  static Widget roundedNetworkImage(
    String url, {
    required double width,
    required double height,
    double borderRadius = 8.0,
    BoxFit fit = BoxFit.cover,
    String? placeholder,
  }) {
    return ClipRRect(
      borderRadius: BorderRadius.circular(borderRadius),
      child: optimizedNetworkImage(
        url,
        width: width,
        height: height,
        fit: fit,
        placeholder: placeholder,
      ),
    );
  }

  /// 构建默认错误Widget
  static Widget _buildDefaultErrorWidget(double? width, double? height) {
    return Container(
      width: width,
      height: height,
      color: Colors.grey[200],
      child: Icon(
        Icons.broken_image_outlined,
        color: Colors.grey[400],
        size: (width != null && height != null)
            ? (width < height ? width : height) * 0.3
            : 24,
      ),
    );
  }

  /// 获取设备像素比
  static double _getDevicePixelRatio() {
    // 获取当前设备的像素比，限制最大为3.0以节省内存
    try {
      final ratio = WidgetsBinding.instance.platformDispatcher.devicePixelRatio;
      return ratio.clamp(1.0, 3.0);
    } catch (e) {
      return 2.0; // 默认值
    }
  }

  /// 图标优化建议
  static const Map<String, String> optimizationTips = {
    'images': '使用 WebP 格式代替 PNG，可减少 25-35% 的体积',
    'icons': '使用 Icon 代替图片图标，矢量图标更清晰且体积更小',
    'fonts': '只包含使用的字体子集，移除未使用的字符',
    'animations': '使用 Lottie 代替 GIF，JSON动画体积更小',
    'svgs': '使用 flutter_svg 处理 SVG 图片',
    'compress': '使用工具压缩图片资源（如 TinyPNG）',
    'resolution': '提供 1x、2x、3x 三个分辨率的图片',
  };

  /// 获取图片格式建议
  static String getImageFormatRecommendation(String useCase) {
    const recommendations = {
      'photo': '使用 JPEG 格式，质量 80-85%',
      'icon': '使用 SVG 或 PNG 格式',
      'transparent': '使用 PNG 或 WebP 格式',
      'animation': '使用 Lottie 或 WebP 动画格式',
      'background': '使用 JPEG 或 WebP 格式',
    };
    return recommendations[useCase] ?? '根据场景选择合适的图片格式';
  }

  /// 计算合适的缓存尺寸
  static int calculateCacheSize(double displaySize, double devicePixelRatio) {
    // 限制最大缓存尺寸，避免内存浪费
    final rawSize = (displaySize * devicePixelRatio).toInt();
    return rawSize.clamp(1, 2048); // 最大 2048 像素
  }

  /// 预缓存图片
  static Future<void> precacheImages(
    BuildContext context,
    List<String> urls, {
    int batchSize = 5,
  }) async {
    for (int i = 0; i < urls.length; i += batchSize) {
      final batch = urls.skip(i).take(batchSize);
      await Future.wait(
        batch.map((url) => precacheImage(NetworkImage(url), context)),
      );
      // 给UI线程喘息的机会
      await Future.delayed(const Duration(milliseconds: 10));
    }
  }
}

/// 资源尺寸优化扩展
extension AssetSizeExtension on num {
  /// 转换为设备像素适配的缓存尺寸
  int toCacheSize() {
    final ratio = WidgetsBinding.instance.platformDispatcher.devicePixelRatio;
    return (this * ratio.clamp(1.0, 3.0)).toInt();
  }
}
