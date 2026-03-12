import 'dart:async';
import 'dart:developer' as developer;
import 'package:flutter/foundation.dart';
import 'package:flutter/scheduler.dart';

/// 性能监控服务
/// 
/// 提供性能追踪、帧率监控和性能报告功能�?/// 帮助开发者发现和解决性能问题�?class PerformanceMonitor {
  static final PerformanceMonitor _instance = PerformanceMonitor._internal();
  factory PerformanceMonitor() => _instance;
  PerformanceMonitor._internal();

  /// 性能指标存储
  final Map<String, _PerformanceMetric> _metrics = {};

  /// 帧率历史记录
  final List<_FrameInfo> _frameHistory = [];
  static const int _maxFrameHistory = 100;

  /// 帧率回调
  final List<void Function(double fps)> _fpsCallbacks = [];

  /// 慢帧阈值（毫秒�?  static const double _slowFrameThreshold = 16.67; // 60fps

  /// 是否正在监控
  bool _isMonitoring = false;

  /// 监控间隔
  Duration _monitorInterval = const Duration(seconds: 1);

  /// 计时�?  Timer? _monitorTimer;

  /// 开始性能追踪
  /// 
  /// [name] 追踪名称
  void startTrace(String name) {
    _metrics[name] = _PerformanceMetric(
      startTime: DateTime.now(),
      startTicks: _getTimestamp(),
    );

    if (kDebugMode) {
      developer.Timeline.startSync(name);
    }
  }

  /// 结束性能追踪
  /// 
  /// [name] 追踪名称
  void endTrace(String name) {
    final metric = _metrics[name];
    if (metric == null) return;

    metric.endTime = DateTime.now();
    metric.endTicks = _getTimestamp();

    if (kDebugMode) {
      developer.Timeline.finishSync();
    }

    // 计算性能数据
    final duration = metric.endTime!.difference(metric.startTime);
    if (kDebugMode) {
      debugPrint('[PerformanceMonitor] $name took ${duration.inMilliseconds}ms');
    }
  }

  /// 异步性能追踪
  /// 
  /// 自动处理开始和结束追踪
  Future<T> trace<T>(String name, Future<T> Function() operation) async {
    startTrace(name);
    try {
      return await operation();
    } finally {
      endTrace(name);
    }
  }

  /// 同步性能追踪
  T traceSync<T>(String name, T Function() operation) {
    startTrace(name);
    try {
      return operation();
    } finally {
      endTrace(name);
    }
  }

  /// 开始帧率监�?  void startFrameRateMonitoring() {
    if (_isMonitoring) return;
    _isMonitoring = true;

    SchedulerBinding.instance.addPersistentFrameCallback(_onFrame);
    _startPeriodicReport();
  }

  /// 停止帧率监控
  void stopFrameRateMonitoring() {
    _isMonitoring = false;
    _monitorTimer?.cancel();
    _monitorTimer = null;
  }

  /// 帧回�?  void _onFrame(Duration timestamp) {
    if (!_isMonitoring) return;

    // 记录帧信�?    if (_frameHistory.isNotEmpty) {
      final lastFrame = _frameHistory.last;
      final frameTime = timestamp - lastFrame.timestamp;
      final fps = 1000000 / frameTime.inMicroseconds; // 微秒转fps

      _frameHistory.add(_FrameInfo(
        timestamp: timestamp,
        frameTime: frameTime,
        fps: fps,
        isSlowFrame: frameTime.inMicroseconds > _slowFrameThreshold * 1000,
      ));

      // 通知FPS回调
      for (final callback in _fpsCallbacks) {
        callback(fps);
      }
    } else {
      _frameHistory.add(_FrameInfo(
        timestamp: timestamp,
        frameTime: Duration.zero,
        fps: 60.0,
        isSlowFrame: false,
      ));
    }

    // 限制历史记录大小
    if (_frameHistory.length > _maxFrameHistory) {
      _frameHistory.removeAt(0);
    }

    // 继续监听
    SchedulerBinding.instance.addPersistentFrameCallback(_onFrame);
  }

  /// 开始定期报�?  void _startPeriodicReport() {
    _monitorTimer?.cancel();
    _monitorTimer = Timer.periodic(_monitorInterval, (_) {
      _reportFrameStats();
    });
  }

  /// 报告帧统�?  void _reportFrameStats() {
    if (_frameHistory.isEmpty) return;

    final stats = getFrameStats();
    if (kDebugMode) {
      debugPrint(
        '[PerformanceMonitor] FPS: ${stats['avg_fps']?.toStringAsFixed(1)}, '
        'Slow frames: ${stats['slow_frame_count']}, '
        'Min: ${stats['min_fps']?.toStringAsFixed(1)}, '
        'Max: ${stats['max_fps']?.toStringAsFixed(1)}',
      );
    }
  }

  /// 获取帧率统计
  Map<String, dynamic> getFrameStats() {
    if (_frameHistory.isEmpty) {
      return {
        'avg_fps': 0.0,
        'min_fps': 0.0,
        'max_fps': 0.0,
        'slow_frame_count': 0,
        'total_frames': 0,
      };
    }

    final fpsList = _frameHistory
        .skip(1) // 跳过第一帧（没有fps数据�?        .map((f) => f.fps)
        .toList();

    if (fpsList.isEmpty) {
      return {
        'avg_fps': 60.0,
        'min_fps': 60.0,
        'max_fps': 60.0,
        'slow_frame_count': 0,
        'total_frames': 1,
      };
    }

    final avgFps = fpsList.reduce((a, b) => a + b) / fpsList.length;
    final minFps = fpsList.reduce((a, b) => a < b ? a : b);
    final maxFps = fpsList.reduce((a, b) => a > b ? a : b);
    final slowFrameCount = _frameHistory.where((f) => f.isSlowFrame).length;

    return {
      'avg_fps': avgFps,
      'min_fps': minFps,
      'max_fps': maxFps,
      'slow_frame_count': slowFrameCount,
      'total_frames': _frameHistory.length,
    };
  }

  /// 添加FPS回调
  void addFpsCallback(void Function(double fps) callback) {
    _fpsCallbacks.add(callback);
  }

  /// 移除FPS回调
  void removeFpsCallback(void Function(double fps) callback) {
    _fpsCallbacks.remove(callback);
  }

  /// 获取性能报告
  Map<String, dynamic> getPerformanceReport() {
    final report = <String, dynamic>{
      'traces': <String, dynamic>{},
      'frame_stats': getFrameStats(),
      'timestamp': DateTime.now().toIso8601String(),
    };

    for (final entry in _metrics.entries) {
      final metric = entry.value;
      if (metric.endTime != null) {
        final duration = metric.endTime!.difference(metric.startTime);
        report['traces'][entry.key] = {
          'duration_ms': duration.inMilliseconds,
          'start_time': metric.startTime.toIso8601String(),
          'end_time': metric.endTime!.toIso8601String(),
        };
      }
    }

    return report;
  }

  /// 获取性能摘要
  String getPerformanceSummary() {
    final report = getPerformanceReport();
    final buffer = StringBuffer();

    buffer.writeln('=== Performance Report ===');
    buffer.writeln('Timestamp: ${report['timestamp']}');
    buffer.writeln();

    // 帧率统计
    final frameStats = report['frame_stats'] as Map<String, dynamic>;
    buffer.writeln('Frame Stats:');
    buffer.writeln('  Average FPS: ${(frameStats['avg_fps'] as num?)?.toStringAsFixed(1) ?? 'N/A'}');
    buffer.writeln('  Min FPS: ${(frameStats['min_fps'] as num?)?.toStringAsFixed(1) ?? 'N/A'}');
    buffer.writeln('  Max FPS: ${(frameStats['max_fps'] as num?)?.toStringAsFixed(1) ?? 'N/A'}');
    buffer.writeln('  Slow Frames: ${frameStats['slow_frame_count']}');
    buffer.writeln();

    // 追踪数据
    final traces = report['traces'] as Map<String, dynamic>;
    if (traces.isNotEmpty) {
      buffer.writeln('Traces:');
      traces.forEach((key, value) {
        final traceData = value as Map<String, dynamic>;
        buffer.writeln('  $key: ${traceData['duration_ms']}ms');
      });
    }

    return buffer.toString();
  }

  /// 清除性能数据
  void clearMetrics() {
    _metrics.clear();
    _frameHistory.clear();
  }

  /// 获取时间戳（微秒�?  int _getTimestamp() {
    return DateTime.now().microsecondsSinceEpoch;
  }

  /// 记录自定义指�?  void recordMetric(String name, num value, {String? unit}) {
    final metric = _metrics[name];
    if (metric != null) {
      metric.customMetrics[name] = {
        'value': value,
        'unit': unit ?? '',
        'timestamp': DateTime.now().toIso8601String(),
      };
    } else {
      _metrics[name] = _PerformanceMetric(
        startTime: DateTime.now(),
        startTicks: _getTimestamp(),
        customMetrics: {
          name: {
            'value': value,
            'unit': unit ?? '',
            'timestamp': DateTime.now().toIso8601String(),
          },
        },
      );
    }
  }

  /// 导出性能数据为JSON
  Map<String, dynamic> exportToJson() {
    return getPerformanceReport();
  }

  /// 释放资源
  void dispose() {
    stopFrameRateMonitoring();
    clearMetrics();
    _fpsCallbacks.clear();
  }
}

/// 性能指标
class _PerformanceMetric {
  final DateTime startTime;
  final int startTicks;
  DateTime? endTime;
  int? endTicks;
  final Map<String, Map<String, dynamic>> customMetrics;

  _PerformanceMetric({
    required this.startTime,
    required this.startTicks,
    this.customMetrics = const {},
  });
}

/// 帧信�?class _FrameInfo {
  final Duration timestamp;
  final Duration frameTime;
  final double fps;
  final bool isSlowFrame;

  _FrameInfo({
    required this.timestamp,
    required this.frameTime,
    required this.fps,
    required this.isSlowFrame,
  });
}

/// 性能追踪Widget
/// 
/// 自动追踪Widget的构建时�?class PerformanceTrackedWidget extends StatefulWidget {
  final Widget child;
  final String traceName;

  const PerformanceTrackedWidget({
    super.key,
    required this.child,
    required this.traceName,
  });

  @override
  State<PerformanceTrackedWidget> createState() => _PerformanceTrackedWidgetState();
}

class _PerformanceTrackedWidgetState extends State<PerformanceTrackedWidget> {
  @override
  void initState() {
    super.initState();
    PerformanceMonitor().startTrace('build_${widget.traceName}');
  }

  @override
  Widget build(BuildContext context) {
    PerformanceMonitor().endTrace('build_${widget.traceName}');
    return widget.child;
  }
}

/// 性能日志扩展
extension PerformanceLogExtension on Object {
  /// 记录性能日志
  void logPerformance(String operation, [Duration? duration]) {
    if (kDebugMode) {
      final durationStr = duration != null ? ' (${duration.inMilliseconds}ms)' : '';
      debugPrint('[Performance] $runtimeType.$operation$durationStr');
    }
  }
}
