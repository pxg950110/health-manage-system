import 'package:flutter/material.dart';
import 'dart:async';

/// 电池优化服务
/// 
/// 提供低功耗模式管理、电池状态监听和省电建议�?/// 帮助延长设备续航时间�?class BatteryOptimizer {
  static final BatteryOptimizer _instance = BatteryOptimizer._internal();
  factory BatteryOptimizer() => _instance;
  BatteryOptimizer._internal();

  /// 低功耗模式状�?  bool _lowPowerMode = false;

  /// 电池电量
  int _batteryLevel = 100;

  /// 是否正在充电
  bool _isCharging = false;

  /// 状态变化流控制�?  final _stateController = StreamController<BatteryState>.broadcast();

  /// 优化回调列表
  final List<VoidCallback> _lowPowerModeCallbacks = [];

  /// 动画帧率（正�?0fps，低功�?0fps�?  static const double _normalFrameRate = 60.0;
  static const double _lowPowerFrameRate = 30.0;

  /// 获取低功耗模式状�?  bool get isLowPowerMode => _lowPowerMode;

  /// 获取电池电量
  int get batteryLevel => _batteryLevel;

  /// 获取充电状�?  bool get isCharging => _isCharging;

  /// 获取电池状态流
  Stream<BatteryState> get stateStream => _stateController.stream;

  /// 设置低功耗模�?  /// 
  /// [enabled] 是否启用低功耗模�?  void setLowPowerMode(bool enabled) {
    if (_lowPowerMode == enabled) return;

    _lowPowerMode = enabled;

    if (enabled) {
      _enableLowPowerOptimizations();
    } else {
      _disableLowPowerOptimizations();
    }

    // 通知状态变�?    _notifyStateChange();

    // 触发回调
    for (final callback in _lowPowerModeCallbacks) {
      callback();
    }

    debugPrint('Low power mode: ${enabled ? 'enabled' : 'disabled'}');
  }

  /// 根据电池状态自动切换低功耗模�?  /// 
  /// [level] 电池电量百分�?  /// [charging] 是否正在充电
  void updateBatteryStatus(int level, bool charging) {
    _batteryLevel = level;
    _isCharging = charging;

    // 自动切换低功耗模�?    if (!charging && level <= 20) {
      setLowPowerMode(true);
    } else if (charging && level >= 80) {
      setLowPowerMode(false);
    }

    _notifyStateChange();
  }

  /// 启用低功耗优�?  void _enableLowPowerOptimizations() {
    // 1. 降低动画帧率
    _reduceAnimationFrameRate();

    // 2. 减少后台任务频率
    _reduceBackgroundTaskFrequency();

    // 3. 禁用非必要刷�?    _disableNonEssentialRefreshes();

    // 4. 降低定位精度
    _reduceLocationAccuracy();

    // 5. 禁用动画效果
    _disableAnimations();

    debugPrint('Low power optimizations enabled');
  }

  /// 禁用低功耗优�?  void _disableLowPowerOptimizations() {
    // 1. 恢复正常动画帧率
    _restoreAnimationFrameRate();

    // 2. 恢复后台任务频率
    _restoreBackgroundTaskFrequency();

    // 3. 启用刷新
    _enableRefreshes();

    // 4. 恢复定位精度
    _restoreLocationAccuracy();

    // 5. 启用动画效果
    _enableAnimations();

    debugPrint('Low power optimizations disabled');
  }

  /// 降低动画帧率
  void _reduceAnimationFrameRate() {
    // 在实际实现中，可以调整动画控制器的时间尺�?    // 或使用自定义渲染逻辑
  }

  /// 恢复动画帧率
  void _restoreAnimationFrameRate() {
    // 恢复正常帧率
  }

  /// 减少后台任务频率
  void _reduceBackgroundTaskFrequency() {
    // 降低后台同步、轮询等任务的频�?  }

  /// 恢复后台任务频率
  void _restoreBackgroundTaskFrequency() {
    // 恢复正常频率
  }

  /// 禁用非必要刷�?  void _disableNonEssentialRefreshes() {
    // 停止非关键的数据刷新
  }

  /// 启用刷新
  void _enableRefreshes() {
    // 恢复数据刷新
  }

  /// 降低定位精度
  void _reduceLocationAccuracy() {
    // 从高精度定位切换到低精度
  }

  /// 恢复定位精度
  void _restoreLocationAccuracy() {
    // 恢复高精度定�?  }

  /// 禁用动画效果
  void _disableAnimations() {
    // 可以通过全局设置禁用某些动画
  }

  /// 启用动画效果
  void _enableAnimations() {
    // 恢复动画效果
  }

  /// 通知状态变�?  void _notifyStateChange() {
    _stateController.add(BatteryState(
      level: _batteryLevel,
      isCharging: _isCharging,
      isLowPowerMode: _lowPowerMode,
    ));
  }

  /// 添加低功耗模式变化回�?  void addLowPowerModeCallback(VoidCallback callback) {
    _lowPowerModeCallbacks.add(callback);
  }

  /// 移除低功耗模式变化回�?  void removeLowPowerModeCallback(VoidCallback callback) {
    _lowPowerModeCallbacks.remove(callback);
  }

  /// 获取推荐的动画时�?  /// 
  /// 在低功耗模式下返回调整后的时长
  Duration getAdaptiveAnimationDuration(Duration baseDuration) {
    if (_lowPowerMode) {
      // 低功耗模式下缩短动画时间
      return Duration(
        milliseconds: (baseDuration.inMilliseconds * 0.5).round(),
      );
    }
    return baseDuration;
  }

  /// 检查是否应该执行高耗能操作
  /// 
  /// 在低功耗模式下返回false
  bool shouldPerformHighEnergyOperation() {
    return !_lowPowerMode;
  }

  /// 获取推荐的刷新间�?  Duration getAdaptiveRefreshInterval(Duration baseInterval) {
    if (_lowPowerMode) {
      // 低功耗模式下增加刷新间隔
      return Duration(
        milliseconds: baseInterval.inMilliseconds * 2,
      );
    }
    return baseInterval;
  }

  /// 电池省电建议
  static const List<BatterySavingTip> batterySavingTips = [
    BatterySavingTip(
      title: '降低屏幕亮度',
      description: '屏幕是最大的耗电来源，适当降低亮度可显著延长续�?,
      icon: Icons.brightness_medium,
      impact: 'high',
    ),
    BatterySavingTip(
      title: '关闭后台应用刷新',
      description: '减少后台数据同步和更新频�?,
      icon: Icons.sync_disabled,
      impact: 'medium',
    ),
    BatterySavingTip(
      title: '减少动画效果',
      description: '关闭或减少UI动画可节省GPU能�?,
      icon: Icons.animation,
      impact: 'low',
    ),
    BatterySavingTip(
      title: '使用深色主题',
      description: '在OLED屏幕上，深色主题可节省电�?,
      icon: Icons.dark_mode,
      impact: 'medium',
    ),
    BatterySavingTip(
      title: '减少定位更新频率',
      description: 'GPS定位是高耗能功能，降低精度可省电',
      icon: Icons.location_off,
      impact: 'high',
    ),
    BatterySavingTip(
      title: '关闭蓝牙和WiFi',
      description: '不使用时关闭无线功能可延长续�?,
      icon: Icons.bluetooth_disabled,
      impact: 'medium',
    ),
    BatterySavingTip(
      title: '关闭振动反馈',
      description: '振动马达消耗大量电�?,
      icon: Icons.vibration,
      impact: 'low',
    ),
    BatterySavingTip(
      title: '减少通知频率',
      description: '频繁的通知会唤醒屏幕和CPU',
      icon: Icons.notifications_off,
      impact: 'medium',
    ),
  ];

  /// 根据当前电量获取省电建议
  List<BatterySavingTip> getRelevantTips() {
    if (_batteryLevel <= 10) {
      // 电量极低，显示所有建�?      return batterySavingTips;
    } else if (_batteryLevel <= 20) {
      // 电量较低，显示高影响建议
      return batterySavingTips.where((t) => t.impact == 'high').toList();
    } else if (_batteryLevel <= 50) {
      // 电量中等，显示高和中影响建议
      return batterySavingTips
          .where((t) => t.impact == 'high' || t.impact == 'medium')
          .toList();
    }
    // 电量充足，不需要建�?    return [];
  }

  /// 释放资源
  void dispose() {
    _stateController.close();
    _lowPowerModeCallbacks.clear();
  }
}

/// 电池状�?class BatteryState {
  final int level;
  final bool isCharging;
  final bool isLowPowerMode;

  const BatteryState({
    required this.level,
    required this.isCharging,
    required this.isLowPowerMode,
  });

  /// 获取电池状态描�?  String get statusDescription {
    if (isCharging) {
      return '充电�?($level%)';
    } else if (level <= 20) {
      return '电量�?($level%)';
    } else {
      return '电量正常 ($level%)';
    }
  }

  @override
  String toString() {
    return 'BatteryState(level: $level%, charging: $isCharging, lowPower: $isLowPowerMode)';
  }
}

/// 电池省电建议
class BatterySavingTip {
  final String title;
  final String description;
  final IconData icon;
  final String impact; // 'high', 'medium', 'low'

  const BatterySavingTip({
    required this.title,
    required this.description,
    required this.icon,
    required this.impact,
  });

  /// 获取影响等级颜色
  Color getImpactColor() {
    switch (impact) {
      case 'high':
        return Colors.green;
      case 'medium':
        return Colors.orange;
      case 'low':
        return Colors.blue;
      default:
        return Colors.grey;
    }
  }

  /// 获取影响等级文本
  String getImpactText() {
    switch (impact) {
      case 'high':
        return '高影�?;
      case 'medium':
        return '中等影响';
      case 'low':
        return '低影�?;
      default:
        return '未知';
    }
  }
}

/// 电池感知Widget
/// 
/// 根据电池状态自动调整行为的Widget
class BatteryAwareWidget extends StatefulWidget {
  final Widget Function(BuildContext, BatteryState) builder;

  const BatteryAwareWidget({
    super.key,
    required this.builder,
  });

  @override
  State<BatteryAwareWidget> createState() => _BatteryAwareWidgetState();
}

class _BatteryAwareWidgetState extends State<BatteryAwareWidget> {
  StreamSubscription<BatteryState>? _subscription;
  BatteryState _currentState = const BatteryState(
    level: 100,
    isCharging: false,
    isLowPowerMode: false,
  );

  @override
  void initState() {
    super.initState();
    _subscription = BatteryOptimizer().stateStream.listen((state) {
      if (mounted) {
        setState(() {
          _currentState = state;
        });
      }
    });
  }

  @override
  void dispose() {
    _subscription?.cancel();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return widget.builder(context, _currentState);
  }
}
