/// 健康概览数据模型
class HealthOverview {
  final int score;
  final String level;
  final List<HealthIndicator> indicators;
  final DateTime lastUpdated;

  const HealthOverview({
    required this.score,
    required this.level,
    required this.indicators,
    required this.lastUpdated,
  });

  factory HealthOverview.fromJson(Map<String, dynamic> json) {
    return HealthOverview(
      score: json['score'] as int? ?? 0,
      level: json['level'] as String? ?? '未知',
      indicators: (json['indicators'] as List<dynamic>?)
              ?.map((e) => HealthIndicator.fromJson(e as Map<String, dynamic>))
              .toList() ??
          [],
      lastUpdated: json['lastUpdated'] != null
          ? DateTime.parse(json['lastUpdated'] as String)
          : DateTime.now(),
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'score': score,
      'level': level,
      'indicators': indicators.map((e) => e.toJson()).toList(),
      'lastUpdated': lastUpdated.toIso8601String(),
    };
  }

  /// 获取默认的健康概览数据（用于演示）
  factory HealthOverview.defaultData() {
    return HealthOverview(
      score: 85,
      level: '良好',
      indicators: const [
        HealthIndicator(
          name: '血压',
          value: '120/80',
          unit: 'mmHg',
          status: HealthStatus.normal,
          icon: 'favorite',
          color: 'red',
        ),
        HealthIndicator(
          name: '血糖',
          value: '5.6',
          unit: 'mmol/L',
          status: HealthStatus.normal,
          icon: 'water_drop',
          color: 'blue',
        ),
        HealthIndicator(
          name: '心率',
          value: '72',
          unit: 'bpm',
          status: HealthStatus.normal,
          icon: 'monitor_heart',
          color: 'green',
        ),
      ],
      lastUpdated: DateTime.now(),
    );
  }
}

/// 健康指标
class HealthIndicator {
  final String name;
  final String value;
  final String unit;
  final HealthStatus status;
  final String icon;
  final String color;

  const HealthIndicator({
    required this.name,
    required this.value,
    required this.unit,
    required this.status,
    required this.icon,
    required this.color,
  });

  factory HealthIndicator.fromJson(Map<String, dynamic> json) {
    return HealthIndicator(
      name: json['name'] as String? ?? '',
      value: json['value'] as String? ?? '',
      unit: json['unit'] as String? ?? '',
      status: HealthStatus.values.firstWhere(
        (e) => e.name == json['status'],
        orElse: () => HealthStatus.unknown,
      ),
      icon: json['icon'] as String? ?? '',
      color: json['color'] as String? ?? 'grey',
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'name': name,
      'value': value,
      'unit': unit,
      'status': status.name,
      'icon': icon,
      'color': color,
    };
  }
}

/// 健康状态枚举
enum HealthStatus {
  normal,    // 正常
  warning,   // 警告
  danger,    // 危险
  unknown,   // 未知
}

extension HealthStatusExtension on HealthStatus {
  String get label {
    switch (this) {
      case HealthStatus.normal:
        return '正常';
      case HealthStatus.warning:
        return '偏高';
      case HealthStatus.danger:
        return '异常';
      case HealthStatus.unknown:
        return '未知';
    }
  }
}
