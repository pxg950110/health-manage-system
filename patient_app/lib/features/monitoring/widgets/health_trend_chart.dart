import 'dart:math';
import 'package:flutter/material.dart';
import 'package:fl_chart/fl_chart.dart';
import 'package:patient_app/features/monitoring/models/health_trend_data.dart';
import 'package:patient_app/features/monitoring/models/metric_type.dart';

/// 健康趋势图表组件
class HealthTrendChart extends StatefulWidget {
  final List<HealthTrendData> data;
  final MetricType metricType;
  final int daysToShow;
  final double? height;
  final bool showLegend;
  final bool enableSelection;

  const HealthTrendChart({
    super.key,
    required this.data,
    required this.metricType,
    this.daysToShow = 7,
    this.height = 200,
    this.showLegend = true,
    this.enableSelection = false,
  });

  @override
  State<HealthTrendChart> createState() => _HealthTrendChartState();
}

class _HealthTrendChartState extends State<HealthTrendChart> {
  int _selectedSpotIndex = -1;

  @override
  Widget build(BuildContext context) {
    if (widget.data.isEmpty) {
      return _buildEmptyState();
    }

    return Card(
      elevation: 0,
      shape: RoundedRectangleBorder(
        borderRadius: BorderRadius.circular(16),
        side: BorderSide(color: Colors.grey.shade200),
      ),
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          mainAxisSize: MainAxisSize.min,
          children: [
            // 标题�?            Row(
              children: [
                Text(
                  '最�?{widget.daysToShow}天趋�?,
                  style: Theme.of(context).textTheme.titleMedium?.copyWith(
                        fontWeight: FontWeight.w600,
                      ),
                ),
                const Spacer(),
                if (widget.showLegend) _buildLegend(),
              ],
            ),
            const SizedBox(height: 16),
            
            // 图表
            SizedBox(
              height: widget.height,
              child: LineChart(
                _buildLineChartData(),
              ),
            ),
            
            // 选中数据显示
            if (_selectedSpotIndex >= 0 && _selectedSpotIndex < widget.data.length)
              _buildSelectedDataInfo(),
          ],
        ),
      ),
    );
  }

  Widget _buildEmptyState() {
    return Card(
      elevation: 0,
      shape: RoundedRectangleBorder(
        borderRadius: BorderRadius.circular(16),
        side: BorderSide(color: Colors.grey.shade200),
      ),
      child: Padding(
        padding: const EdgeInsets.all(32),
        child: Center(
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              Icon(
                Icons.show_chart,
                size: 48,
                color: Colors.grey.shade400,
              ),
              const SizedBox(height: 8),
              Text(
                '暂无趋势数据',
                style: TextStyle(
                  color: Colors.grey.shade600,
                  fontSize: 14,
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }

  LineChartData _buildLineChartData() {
    final spots = _buildSpots();
    final color = widget.metricType.color;

    return LineChartData(
      gridData: FlGridData(
        show: true,
        drawVerticalLine: false,
        horizontalInterval: _calculateInterval(),
        getDrawingHorizontalLine: (value) {
          return FlLine(
            color: Colors.grey.shade200,
            strokeWidth: 1,
          );
        },
      ),
      titlesData: FlTitlesData(
        show: true,
        rightTitles: const AxisTitles(sideTitles: SideTitles(showTitles: false)),
        topTitles: const AxisTitles(sideTitles: SideTitles(showTitles: false)),
        bottomTitles: AxisTitles(
          sideTitles: SideTitles(
            showTitles: true,
            reservedSize: 30,
            interval: 1,
            getTitlesWidget: (value, meta) {
              final index = value.toInt();
              if (index < 0 || index >= widget.data.length) {
                return const SizedBox();
              }
              return Padding(
                padding: const EdgeInsets.only(top: 8),
                child: Text(
                  widget.data[index].dateLabel,
                  style: const TextStyle(fontSize: 10),
                ),
              );
            },
          ),
        ),
        leftTitles: AxisTitles(
          sideTitles: SideTitles(
            showTitles: true,
            reservedSize: 40,
            interval: _calculateInterval(),
            getTitlesWidget: (value, meta) {
              return Text(
                value.toStringAsFixed(0),
                style: const TextStyle(fontSize: 10),
              );
            },
          ),
        ),
      ),
      borderData: FlBorderData(show: false),
      minX: 0,
      maxX: (widget.data.length - 1).toDouble(),
      minY: _getMinY(),
      maxY: _getMaxY(),
      lineTouchData: LineTouchData(
        enabled: widget.enableSelection,
        touchCallback: (event, response) {
          if (response != null && response.lineBarSpots != null) {
            setState(() {
              _selectedSpotIndex = response.lineBarSpots!.first.x.toInt();
            });
          }
        },
        touchTooltipData: LineTouchTooltipData(
          getTooltipColor: (_) => Colors.blueGrey.shade800,
          getTooltipItems: (touchedSpots) {
            return touchedSpots.map((spot) {
              final index = spot.x.toInt();
              if (index < 0 || index >= widget.data.length) {
                return null;
              }
              final data = widget.data[index];
              return LineTooltipItem(
                '${data.fullDateLabel}\n${data.value.toStringAsFixed(1)} ${widget.metricType.unit}',
                const TextStyle(color: Colors.white, fontSize: 12),
              );
            }).toList();
          },
        ),
      ),
      lineBarsData: [
        LineChartBarData(
          spots: spots,
          isCurved: true,
          color: color,
          barWidth: 3,
          isStrokeCapRound: true,
          dotData: FlDotData(
            show: true,
            getDotPainter: (spot, percent, barData, index) {
              return FlDotCirclePainter(
                radius: 4,
                color: color,
                strokeWidth: 2,
                strokeColor: Colors.white,
              );
            },
          ),
          belowBarData: BarAreaData(
            show: true,
            color: color.withOpacity(0.1),
          ),
        ),
      ],
    );
  }

  List<FlSpot> _buildSpots() {
    return widget.data.asMap().entries.map((entry) {
      return FlSpot(entry.key.toDouble(), entry.value.value);
    }).toList();
  }

  double _calculateInterval() {
    final values = widget.data.map((e) => e.value).toList();
    final max = values.reduce((a, b) => a > b ? a : b);
    final min = values.reduce((a, b) => a < b ? a : b);
    final range = max - min;
    
    if (range <= 0) return 10;
    
    // 计算合适的间隔
    final rawInterval = range / 4;
    final magnitude = (rawInterval == 0) ? 1 : (rawInterval.abs().log10()).floor();
    final residual = rawInterval / (10.toDouble() * magnitude);
    
    double niceInterval;
    if (residual <= 1.5) {
      niceInterval = 1;
    } else if (residual <= 3) {
      niceInterval = 2;
    } else if (residual <= 7) {
      niceInterval = 5;
    } else {
      niceInterval = 10;
    }
    
    return niceInterval * (10.toDouble() * magnitude);
  }

  double _getMinY() {
    if (widget.data.isEmpty) return 0;
    final min = widget.data.map((e) => e.value).reduce((a, b) => a < b ? a : b);
    return (min * 0.9).floorToDouble();
  }

  double _getMaxY() {
    if (widget.data.isEmpty) return 100;
    final max = widget.data.map((e) => e.value).reduce((a, b) => a > b ? a : b);
    return (max * 1.1).ceilToDouble();
  }

  Widget _buildLegend() {
    return Row(
      mainAxisSize: MainAxisSize.min,
      children: [
        Container(
          width: 12,
          height: 3,
          decoration: BoxDecoration(
            color: widget.metricType.color,
            borderRadius: BorderRadius.circular(2),
          ),
        ),
        const SizedBox(width: 4),
        Text(
          widget.metricType.label,
          style: TextStyle(
            fontSize: 12,
            color: Colors.grey.shade600,
          ),
        ),
      ],
    );
  }

  Widget _buildSelectedDataInfo() {
    final data = widget.data[_selectedSpotIndex];
    return Padding(
      padding: const EdgeInsets.only(top: 8),
      child: Text(
        '${data.fullDateLabel}: ${data.value.toStringAsFixed(1)} ${widget.metricType.unit}',
        style: TextStyle(
          fontSize: 12,
          color: Colors.grey.shade600,
        ),
      ),
    );
  }
}

extension on double {
  double log10() {
    return log(this) / ln10;
  }
}
