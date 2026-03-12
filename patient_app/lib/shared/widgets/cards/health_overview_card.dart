import 'package:flutter/material.dart';
import 'package:patient_app/core/models/health_overview.dart';

/// 健康概览卡片组件
class HealthOverviewCard extends StatelessWidget {
  final HealthOverview? data;
  final VoidCallback? onTap;
  final bool showLoading;

  const HealthOverviewCard({
    super.key,
    this.data,
    this.onTap,
    this.showLoading = false,
  });

  @override
  Widget build(BuildContext context) {
    if (showLoading) {
      return _buildLoadingCard(context);
    }

    if (data == null) {
      return _buildEmptyCard(context);
    }

    return Card(
      margin: const EdgeInsets.symmetric(horizontal: 16),
      child: InkWell(
        onTap: onTap,
        borderRadius: BorderRadius.circular(12),
        child: Padding(
          padding: const EdgeInsets.all(16),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              // 标题�?              Row(
                mainAxisAlignment: MainAxisAlignment.spaceBetween,
                children: [
                  const Text(
                    '健康评分',
                    style: TextStyle(
                      fontSize: 14,
                      color: Colors.grey,
                    ),
                  ),
                  Text(
                    data!.level,
                    style: TextStyle(
                      fontSize: 12,
                      color: _getScoreColor(data!.score),
                      fontWeight: FontWeight.w500,
                    ),
                  ),
                ],
              ),
              const SizedBox(height: 8),

              // 分数显示
              Row(
                crossAxisAlignment: CrossAxisAlignment.end,
                children: [
                  Text(
                    '${data!.score}',
                    style: TextStyle(
                      fontSize: 48,
                      fontWeight: FontWeight.bold,
                      color: _getScoreColor(data!.score),
                    ),
                  ),
                  const SizedBox(width: 4),
                  Padding(
                    padding: const EdgeInsets.only(bottom: 8),
                    child: Text(
                      '/ 100',
                      style: TextStyle(
                        fontSize: 16,
                        color: Colors.grey.shade600,
                      ),
                    ),
                  ),
                ],
              ),

              const SizedBox(height: 16),

              // 健康指标
              Row(
                mainAxisAlignment: MainAxisAlignment.spaceAround,
                children: data!.indicators
                    .map((indicator) => _buildHealthItem(context, indicator))
                    .toList(),
              ),
            ],
          ),
        ),
      ),
    );
  }

  /// 构建单个健康指标�?  Widget _buildHealthItem(BuildContext context, HealthIndicator indicator) {
    final color = _parseColor(indicator.color);

    return Column(
      children: [
        Container(
          padding: const EdgeInsets.all(12),
          decoration: BoxDecoration(
            color: color.withOpacity(0.1),
            shape: BoxShape.circle,
          ),
          child: Icon(
            _parseIcon(indicator.icon),
            color: color,
            size: 24,
          ),
        ),
        const SizedBox(height: 8),
        Text(
          indicator.name,
          style: const TextStyle(fontSize: 12),
        ),
        const SizedBox(height: 2),
        Text(
          indicator.status.label,
          style: TextStyle(
            fontSize: 10,
            color: color,
            fontWeight: FontWeight.bold,
          ),
        ),
      ],
    );
  }

  /// 构建加载中卡�?  Widget _buildLoadingCard(BuildContext context) {
    return Card(
      margin: const EdgeInsets.symmetric(horizontal: 16),
      child: Padding(
        padding: const EdgeInsets.all(32),
        child: Center(
          child: Column(
            children: [
              const CircularProgressIndicator(),
              const SizedBox(height: 16),
              Text(
                '加载�?..',
                style: TextStyle(color: Colors.grey.shade600),
              ),
            ],
          ),
        ),
      ),
    );
  }

  /// 构建空数据卡�?  Widget _buildEmptyCard(BuildContext context) {
    return Card(
      margin: const EdgeInsets.symmetric(horizontal: 16),
      child: Padding(
        padding: const EdgeInsets.all(32),
        child: Center(
          child: Column(
            children: [
              Icon(
                Icons.info_outline,
                size: 48,
                color: Colors.grey.shade400,
              ),
              const SizedBox(height: 16),
              Text(
                '暂无健康数据',
                style: TextStyle(color: Colors.grey.shade600),
              ),
            ],
          ),
        ),
      ),
    );
  }

  /// 根据分数获取颜色
  Color _getScoreColor(int score) {
    if (score >= 80) return Colors.green;
    if (score >= 60) return Colors.orange;
    return Colors.red;
  }

  /// 解析颜色字符�?  Color _parseColor(String colorString) {
    switch (colorString.toLowerCase()) {
      case 'red':
        return Colors.red;
      case 'blue':
        return Colors.blue;
      case 'green':
        return Colors.green;
      case 'orange':
        return Colors.orange;
      case 'purple':
        return Colors.purple;
      default:
        return Colors.grey;
    }
  }

  /// 解析图标字符�?  IconData _parseIcon(String iconString) {
    switch (iconString) {
      case 'favorite':
        return Icons.favorite;
      case 'water_drop':
        return Icons.water_drop;
      case 'monitor_heart':
        return Icons.monitor_heart;
      case 'thermostat':
        return Icons.thermostat;
      case 'scale':
        return Icons.scale;
      default:
        return Icons.favorite_border;
    }
  }
}
