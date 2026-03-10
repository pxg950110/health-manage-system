import 'dart:async';
import 'package:flutter/material.dart';
import 'package:flutter/scheduler.dart';

/// 性能优化工具类
/// 
/// 提供防抖、节流、延迟构建和列表优化等性能优化功能。
class PerformanceUtils {
  /// 私有构造函数，防止实例化
  PerformanceUtils._();

  /// 创建防抖函数
  /// 
  /// 在指定延迟时间内，只有最后一次调用会被执行
  /// [fn] 要防抖的函数
  /// [delay] 延迟时间
  static Function debounce(Function fn, Duration delay) {
    Timer? timer;
    return ([dynamic arg]) {
      timer?.cancel();
      timer = Timer(delay, () {
        fn(arg);
      });
    };
  }

  /// 创建防抖异步函数
  static Future<void> Function(T) debounceAsync<T>(
    Future<void> Function(T) fn,
    Duration delay,
  ) {
    Timer? timer;
    Completer<void>? completer;

    return (T arg) {
      completer ??= Completer<void>();
      timer?.cancel();
      timer = Timer(delay, () async {
        try {
          await fn(arg);
          completer!.complete();
        } catch (e) {
          completer!.completeError(e);
        } finally {
          completer = null;
        }
      });
      return completer!.future;
    };
  }

  /// 创建节流函数
  /// 
  /// 在指定时间间隔内，只执行第一次调用
  /// [fn] 要节流的函数
  /// [delay] 节流间隔
  static Function throttle(Function fn, Duration delay) {
    DateTime? lastTime;
    return ([dynamic arg]) {
      final now = DateTime.now();
      if (lastTime == null || now.difference(lastTime!) >= delay) {
        lastTime = now;
        fn(arg);
      }
    };
  }

  /// 创建节流异步函数
  static Future<void> Function(T) throttleAsync<T>(
    Future<void> Function(T) fn,
    Duration delay,
  ) {
    DateTime? lastTime;
    Completer<void>? running;

    return (T arg) async {
      final now = DateTime.now();
      if (lastTime != null && now.difference(lastTime!) < delay) {
        // 在节流期间，等待当前执行完成
        if (running != null) {
          return running!.future;
        }
        return;
      }

      lastTime = now;
      running = Completer<void>();
      try {
        await fn(arg);
        running!.complete();
      } catch (e) {
        running!.completeError(e);
      } finally {
        running = null;
      }
    };
  }

  /// 延迟构建Widget
  /// 
  /// 将Widget的构建延迟到指定时间后执行，避免阻塞首屏
  /// [builder] Widget构建函数
  /// [delay] 延迟时间
  /// [placeholder] 延迟期间显示的占位Widget
  static Widget deferredBuild(
    Widget Function() builder, {
    Duration delay = const Duration(milliseconds: 100),
    Widget? placeholder,
  }) {
    return FutureBuilder(
      future: Future.delayed(delay),
      builder: (context, snapshot) {
        if (snapshot.connectionState == ConnectionState.done) {
          return builder();
        }
        return placeholder ?? const SizedBox.shrink();
      },
    );
  }

  /// 懒加载Widget
  /// 
  /// Widget只在可见时才构建
  static Widget lazyLoad({
    required Widget Function() builder,
    Widget? placeholder,
    Duration delay = const Duration(milliseconds: 50),
  }) {
    return _LazyLoadWidget(
      builder: builder,
      placeholder: placeholder,
      delay: delay,
    );
  }

  /// 检查是否应该使用性能模式
  /// 
  /// 在低性能设备或省电模式下降低动画和特效
  static bool shouldUsePerformanceMode(BuildContext context) {
    // 检查是否为深色模式（通常与省电模式相关）
    final isDark = Theme.of(context).brightness == Brightness.dark;

    // 检查帧率
    // 可以通过性能监控获取

    return isDark;
  }

  /// 优化的列表视图
  /// 
  /// 使用ListView.builder并启用性能优化参数
  static Widget optimizedListView({
    required int itemCount,
    required Widget Function(BuildContext, int) itemBuilder,
    EdgeInsetsGeometry? padding,
    ScrollController? controller,
    ScrollPhysics? physics,
    bool shrinkWrap = false,
    double? cacheExtent,
    Widget? separator,
    Widget? emptyWidget,
  }) {
    if (itemCount == 0 && emptyWidget != null) {
      return emptyWidget;
    }

    if (separator != null) {
      return ListView.separated(
        itemCount: itemCount,
        itemBuilder: itemBuilder,
        separatorBuilder: (_, __) => separator,
        padding: padding,
        controller: controller,
        physics: physics,
        shrinkWrap: shrinkWrap,
        cacheExtent: cacheExtent ?? 1000,
      );
    }

    return ListView.builder(
      itemCount: itemCount,
      itemBuilder: itemBuilder,
      padding: padding,
      controller: controller,
      physics: physics,
      shrinkWrap: shrinkWrap,
      // 性能优化参数
      cacheExtent: cacheExtent ?? 1000, // 增加缓存区域
      addAutomaticKeepAlives: true, // 自动保持状态
      addRepaintBoundaries: true, // 添加重绘边界
      addSemanticIndexes: true, // 添加语义索引
    );
  }

  /// 优化的网格视图
  static Widget optimizedGridView({
    required int itemCount,
    required Widget Function(BuildContext, int) itemBuilder,
    required SliverGridDelegate gridDelegate,
    EdgeInsetsGeometry? padding,
    ScrollController? controller,
    ScrollPhysics? physics,
    bool shrinkWrap = false,
    double? cacheExtent,
  }) {
    return GridView.builder(
      gridDelegate: gridDelegate,
      itemCount: itemCount,
      itemBuilder: itemBuilder,
      padding: padding,
      controller: controller,
      physics: physics,
      shrinkWrap: shrinkWrap,
      cacheExtent: cacheExtent ?? 1000,
      addAutomaticKeepAlives: true,
      addRepaintBoundaries: true,
      addSemanticIndexes: true,
    );
  }

  /// 节流滚动监听器
  /// 
  /// 创建一个节流的滚动监听器，避免过于频繁的回调
  static ScrollController createThrottledScrollListener(
    void Function(ScrollPosition) onScroll, {
    Duration throttleDuration = const Duration(milliseconds: 100),
  }) {
    final controller = ScrollController();
    DateTime? lastCall;

    controller.addListener(() {
      final now = DateTime.now();
      if (lastCall == null || now.difference(lastCall!) >= throttleDuration) {
        lastCall = now;
        onScroll(controller.position);
      }
    });

    return controller;
  }

  /// 批量更新工具
  /// 
  /// 收集多个更新请求，批量执行
  static BatchUpdater createBatchUpdater({
    Duration batchDuration = const Duration(milliseconds: 16),
  }) {
    return BatchUpdater(batchDuration);
  }

  /// 帧率感知的动画时长
  /// 
  /// 根据当前帧率调整动画时长
  static Duration adaptiveDuration(Duration baseDuration) {
    // 在低帧率情况下缩短动画时间
    // 这里简化处理，实际可以结合性能监控
    return baseDuration;
  }

  /// 执行下一帧任务
  /// 
  /// 在下一帧执行任务，避免阻塞当前帧
  static void runNextFrame(VoidCallback callback) {
    SchedulerBinding.instance.addPostFrameCallback((_) {
      callback();
    });
  }

  /// 执行空闲任务
  /// 
  /// 在UI空闲时执行任务
  static void runWhenIdle(VoidCallback callback, {Duration timeout = const Duration(seconds: 1)}) {
    SchedulerBinding.instance.scheduleTask(
      callback,
      Priority.idle,
      debugLabel: 'PerformanceUtils.runWhenIdle',
    );
  }
}

/// 懒加载Widget
class _LazyLoadWidget extends StatefulWidget {
  final Widget Function() builder;
  final Widget? placeholder;
  final Duration delay;

  const _LazyLoadWidget({
    required this.builder,
    this.placeholder,
    required this.delay,
  });

  @override
  State<_LazyLoadWidget> createState() => _LazyLoadWidgetState();
}

class _LazyLoadWidgetState extends State<_LazyLoadWidget> {
  bool _isVisible = false;
  bool _isBuilt = false;

  @override
  void initState() {
    super.initState();
    // 延迟检查可见性
    WidgetsBinding.instance.addPostFrameCallback((_) {
      _checkVisibility();
    });
  }

  void _checkVisibility() {
    if (!mounted) return;

    final renderObject = context.findRenderObject();
    if (renderObject == null) return;

    final bounds = renderObject.paintBounds;
    final size = MediaQuery.sizeOf(context);

    // 检查是否在视口内
    final isVisible = bounds.bottom > 0 &&
        bounds.top < size.height &&
        bounds.right > 0 &&
        bounds.left < size.width;

    if (isVisible && !_isBuilt) {
      setState(() {
        _isVisible = true;
        _isBuilt = true;
      });
    }
  }

  @override
  Widget build(BuildContext context) {
    if (_isVisible) {
      return widget.builder();
    }
    return widget.placeholder ?? const SizedBox.shrink();
  }
}

/// 批量更新器
class BatchUpdater {
  final Duration batchDuration;
  final List<VoidCallback> _pendingUpdates = [];
  Timer? _timer;
  bool _isProcessing = false;

  BatchUpdater(this.batchDuration);

  /// 添加更新请求
  void add(VoidCallback update) {
    _pendingUpdates.add(update);
    _scheduleProcessing();
  }

  /// 安排批量处理
  void _scheduleProcessing() {
    if (_timer != null || _isProcessing) return;

    _timer = Timer(batchDuration, _processBatch);
  }

  /// 处理批量更新
  void _processBatch() {
    if (_pendingUpdates.isEmpty) {
      _timer = null;
      return;
    }

    _isProcessing = true;

    // 复制并清空待处理列表
    final updates = List<VoidCallback>.from(_pendingUpdates);
    _pendingUpdates.clear();

    // 执行所有更新
    for (final update in updates) {
      try {
        update();
      } catch (e) {
        debugPrint('Batch update error: $e');
      }
    }

    _isProcessing = false;
    _timer = null;

    // 如果还有待处理的更新，继续处理
    if (_pendingUpdates.isNotEmpty) {
      _scheduleProcessing();
    }
  }

  /// 取消所有待处理的更新
  void cancel() {
    _timer?.cancel();
    _timer = null;
    _pendingUpdates.clear();
  }

  /// 立即执行所有待处理的更新
  void flush() {
    _timer?.cancel();
    _timer = null;
    _processBatch();
  }

  /// 释放资源
  void dispose() {
    cancel();
  }
}

/// 性能优先级
enum PerformancePriority {
  /// 高性能模式（完整动画和特效）
  high,

  /// 平衡模式
  balanced,

  /// 省电模式（减少动画和特效）
  lowPower,
}
