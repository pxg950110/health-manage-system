import 'package:flutter/material.dart';

/// 健康指标类型枚举
enum MetricType {
  bloodPressure('血�?, 'mmHg', Icons.favorite, Colors.red),
  bloodGlucose('血�?, 'mmol/L', Icons.water_drop, Colors.blue),
  heartRate('心率', 'bpm', Icons.monitor_heart, Colors.green),
  weight('体重', 'kg', Icons.monitor_weight, Colors.orange),
  temperature('体温', '°C', Icons.thermostat, Colors.purple),
  oxygenSaturation('血�?, '%', Icons.air, Colors.cyan);

  final String label;
  final String unit;
  final IconData icon;
  final Color color;

  const MetricType(this.label, this.unit, this.icon, this.color);
}
