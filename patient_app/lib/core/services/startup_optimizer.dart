import 'package:flutter/material.dart';
import 'dart:async';

/// 启动优化服务
/// 
/// 提供分阶段初始化、延迟加载和预加载关键资源的能力，
/// 优化应用启动时间和用户体验。
class StartupOptimizer {
  static final StartupOptimizer _instance = StartupOptimizer._internal();
  factory StartupOptimizer() => _instance;
  StartupOptimizer._internal();

  /// 延迟初始化任务队列
  final List<Future<void> Function()> _deferredTasks = [];

  /// 启动阶段完成回调
  final List<VoidCallback> _onStartupCompleteCallbacks = [];

  /// 启动状态
  bool _isStartupComplete = false;
  bool _isInitializing = false;

  /// 启动各阶段耗时记录
  final Map<String, Duration> _stageDurations = {};

  /// 获取启动状态
  bool get isStartupComplete => _isStartupComplete;

  /// 获取阶段耗时记录
  Map<String, Duration> get stageDurations => Map.unmodifiable(_stageDurations);

  /// 添加延迟初始化任务
  /// 
  /// [task] 要延迟执行的任务
  /// [priority] 优先级（数字越小优先级越高，默认为100）
  void addDeferredTask(
    Future<void> Function() task, {
    int priority = 100,
  }) {
    _deferredTasks.add(task);
    // 可以根据需要排序任务
  }

  /// 执行延迟初始化
  /// 
  /// 按顺序执行所有延迟任务，每个任务之间有短暂延迟以避免阻塞UI
  Future<void> runDeferredTasks() async {
    for (int i = 0; i < _deferredTasks.length; i++) {
      try {
        await _deferredTasks[i]();
        // 避免阻塞UI，给主线程喘息空间
        await Future.delayed(const Duration(milliseconds: 50));
      } catch (e) {
        debugPrint('Deferred task $i failed: $e');
      }
    }
    _deferredTasks.clear();
  }

  /// 预加载关键资源
  /// 
  /// 在启动时预加载字体、图片和配置等关键资源
  Future<void> preloadCriticalAssets() async {
    final stopwatch = Stopwatch()..start();

    try {
      // 预加载字体（通过FontLoader）
      await _preloadFonts();

      // 预加载关键图片
      await _preloadCriticalImages();

      // 预加载配置
      await _preloadConfig();

      stopwatch.stop();
      _stageDurations['preload_assets'] = stopwatch.elapsed;

      debugPrint('Critical assets preloaded in ${stopwatch.elapsedMilliseconds}ms');
    } catch (e) {
      debugPrint('Error preloading assets: $e');
    }
  }

  /// 分阶段初始化
  /// 
  /// 将应用初始化分为多个阶段，优化启动体验
  Future<void> initializeInStages({
    Future<void> Function()? coreServicesInit,
    Future<void> Function()? uiFrameworkInit,
    Future<void> Function()? backgroundInit,
  }) async {
    if (_isInitializing) {
      debugPrint('Startup already in progress');
      return;
    }
    _isInitializing = true;

    try {
      // 阶段1: 核心服务（必须同步完成）
      await _initializeCoreServices(coreServicesInit);

      // 阶段2: UI框架（需要同步完成以显示首屏）
      await _initializeUIFramework(uiFrameworkInit);

      // 阶段3: 后台任务（异步执行，不阻塞启动）
      _startBackgroundInitialization(backgroundInit);

      _isStartupComplete = true;

      // 触发启动完成回调
      for (final callback in _onStartupCompleteCallbacks) {
        callback();
      }
      _onStartupCompleteCallbacks.clear();
    } finally {
      _isInitializing = false;
    }
  }

  /// 核心服务初始化
  Future<void> _initializeCoreServices(
    Future<void> Function()? customInit,
  ) async {
    final stopwatch = Stopwatch()..start();

    // 执行自定义核心服务初始化
    if (customInit != null) {
      await customInit();
    }

    stopwatch.stop();
    _stageDurations['core_services'] = stopwatch.elapsed;
    debugPrint('Core services initialized in ${stopwatch.elapsedMilliseconds}ms');
  }

  /// UI框架初始化
  Future<void> _initializeUIFramework(
    Future<void> Function()? customInit,
  ) async {
    final stopwatch = Stopwatch()..start();

    // 执行自定义UI框架初始化
    if (customInit != null) {
      await customInit();
    }

    stopwatch.stop();
    _stageDurations['ui_framework'] = stopwatch.elapsed;
    debugPrint('UI framework initialized in ${stopwatch.elapsedMilliseconds}ms');
  }

  /// 后台初始化非关键服务
  void _startBackgroundInitialization(
    Future<void> Function()? customInit,
  ) {
    Future.microtask(() async {
      final stopwatch = Stopwatch()..start();

      try {
        // 执行自定义后台初始化
        if (customInit != null) {
          await customInit();
        }

        // 执行延迟任务
        await runDeferredTasks();

        stopwatch.stop();
        _stageDurations['background_init'] = stopwatch.elapsed;
        debugPrint('Background initialization completed in ${stopwatch.elapsedMilliseconds}ms');
      } catch (e) {
        debugPrint('Background initialization error: $e');
      }
    });
  }

  /// 预加载字体
  Future<void> _preloadFonts() async {
    // 可以在这里预加载自定义字体
    // final fontLoader = FontLoader('CustomFont');
    // fontLoader.addFont(rootBundle.load('assets/fonts/CustomFont.ttf'));
    // await fontLoader.load();
  }

  /// 预加载关键图片
  Future<void> _preloadCriticalImages() async {
    // 预加载首屏需要的关键图片
    // 可以使用 precacheImage 方法
  }

  /// 预加载配置
  Future<void> _preloadConfig() async {
    // 预加载应用配置
  }

  /// 注册启动完成回调
  void onStartupComplete(VoidCallback callback) {
    if (_isStartupComplete) {
      // 如果已经启动完成，立即执行
      callback();
    } else {
      _onStartupCompleteCallbacks.add(callback);
    }
  }

  /// 获取启动性能报告
  Map<String, dynamic> getStartupReport() {
    return {
      'is_complete': _isStartupComplete,
      'stages': _stageDurations.map(
        (key, duration) => MapEntry(key, duration.inMilliseconds),
      ),
      'total_time_ms': _stageDurations.values
          .fold<int>(0, (sum, duration) => sum + duration.inMilliseconds),
      'deferred_tasks_count': _deferredTasks.length,
    };
  }

  /// 重置启动优化器（用于测试）
  void reset() {
    _isStartupComplete = false;
    _isInitializing = false;
    _deferredTasks.clear();
    _onStartupCompleteCallbacks.clear();
    _stageDurations.clear();
  }
}
