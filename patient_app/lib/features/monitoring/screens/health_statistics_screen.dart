import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:patient_app/features/monitoring/providers/health_statistics_provider.dart';
import 'package:patient_app/features/monitoring/models/metric_type.dart';
import 'package:patient_app/features/monitoring/models/health_statistics.dart';
import 'package:patient_app/features/monitoring/widgets/health_trend_chart.dart';

/// 健康数据统计页面
class HealthStatisticsScreen extends ConsumerStatefulWidget {
  final MetricType metricType;

  const HealthStatisticsScreen({
    super.key,
    required this.metricType,
  });

  @override
  ConsumerState<HealthStatisticsScreen> createState() => _HealthStatisticsScreenState();
}

class _HealthStatisticsScreenState extends ConsumerState<HealthStatisticsScreen> {
  StatisticsRange _selectedRange = StatisticsRange.week;

  @override
  Widget build(BuildContext context) {
    final statsAsync = ref.watch(metricStatisticsProvider((widget.metricType, _selectedRange.days)));
    final bpStatsAsync = widget.metricType == MetricType.bloodPressure
        ? ref.watch(bloodPressureStatisticsProvider(_selectedRange.days))
        : null;

    return Scaffold(
      appBar: AppBar(
        title: Text('${widget.metricType.label}统计'),
      ),
      body: RefreshIndicator(
        onRefresh: () async {
          ref.invalidate(metricStatisticsProvider);
          if (bpStatsAsync != null) {
            ref.invalidate(bloodPressureStatisticsProvider);
          }
        },
        child: SingleChildScrollView(
          physics: const AlwaysScrollableScrollPhysics(),
          padding: const EdgeInsets.all(16),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              // 时间范围选择
              _buildRangeSelector(),
              
              const SizedBox(height: 24),
              
              // 统计数据
              if (widget.metricType == MetricType.bloodPressure && bpStatsAsync != null)
                bpStatsAsync.when(
                  data: (stats) => stats != null
                      ? _buildBloodPressureStatistics(stats)
                      : _buildEmptyState(),
                  loading: () => const Center(child: CircularProgressIndicator()),
                  error: (error, _) => _buildErrorState(error),
                )
              else
                statsAsync.when(
                  data: (stats) => _buildStatistics(stats),
                  loading: () => const Center(child: CircularProgressIndicator()),
                  error: (error, _) => _buildErrorState(error),
                ),
              
              const SizedBox(height: 24),
              
              // 趋势图表
              Text(
                '趋势�?,
                style: Theme.of(context).textTheme.titleMedium?.copyWith(
                      fontWeight: FontWeight.bold,
                    ),
              ),
              const SizedBox(height: 16),
              
              // TODO: 添加趋势图表
              Card(
                elevation: 0,
                shape: RoundedRectangleBorder(
                  borderRadius: BorderRadius.circular(16),
                  side: BorderSide(color: Colors.grey.shade200),
                ),
                child: Padding(
                  padding: const EdgeInsets.all(32),
                  child: Center(
                    child: Column(
                      children: [
                        Icon(Icons.show_chart, size: 48, color: Colors.grey.shade400),
                        const SizedBox(height: 8),
                        Text(
                          '趋势图表',
                          style: TextStyle(color: Colors.grey.shade600),
                        ),
                      ],
                    ),
                  ),
                ),
              ),
              
              const SizedBox(height: 24),
              
              // 记录历史
              Text(
                '最近记�?,
                style: Theme.of(context).textTheme.titleMedium?.copyWith(
                      fontWeight: FontWeight.bold,
                    ),
              ),
              const SizedBox(height: 16),
              
              _buildRecentRecords(),
            ],
          ),
        ),
      ),
    );
  }

  Widget _buildRangeSelector() {
    return SegmentedButton<StatisticsRange>(
      segments: StatisticsRange.values.map((range) {
        return ButtonSegment(
          value: range,
          label: Text(range.label),
        );
      }).toList(),
      selected: {_selectedRange},
      onSelectionChanged: (value) {
        setState(() => _selectedRange = value.first);
      },
    );
  }

  Widget _buildStatistics(HealthStatistics stats) {
    return Column(
      children: [
        // 统计卡片�?        Row(
          children: [
            Expanded(
              child: _StatCard(
                title: '平均�?,
                value: stats.averageDisplay,
                unit: widget.metricType.unit,
                color: Colors.blue,
              ),
            ),
            const SizedBox(width: 12),
            Expanded(
              child: _StatCard(
                title: '最高�?,
                value: stats.maxDisplay,
                unit: widget.metricType.unit,
                color: Colors.red,
              ),
            ),
            const SizedBox(width: 12),
            Expanded(
              child: _StatCard(
                title: '最低�?,
                value: stats.minDisplay,
                unit: widget.metricType.unit,
                color: Colors.green,
              ),
            ),
          ],
        ),
        
        const SizedBox(height: 16),
        
        // 记录次数
        Card(
          elevation: 0,
          shape: RoundedRectangleBorder(
            borderRadius: BorderRadius.circular(16),
            side: BorderSide(color: Colors.grey.shade200),
          ),
          child: ListTile(
            leading: Container(
              padding: const EdgeInsets.all(8),
              decoration: BoxDecoration(
                color: widget.metricType.color.withOpacity(0.1),
                borderRadius: BorderRadius.circular(8),
              ),
              child: Icon(Icons.history, color: widget.metricType.color),
            ),
            title: const Text('记录次数'),
            trailing: Text(
              '${stats.recordCount} �?,
              style: const TextStyle(
                fontSize: 18,
                fontWeight: FontWeight.bold,
              ),
            ),
          ),
        ),
        
        const SizedBox(height: 16),
        
        // 趋势
        Card(
          elevation: 0,
          shape: RoundedRectangleBorder(
            borderRadius: BorderRadius.circular(16),
            side: BorderSide(color: Colors.grey.shade200),
          ),
          child: ListTile(
            leading: Container(
              padding: const EdgeInsets.all(8),
              decoration: BoxDecoration(
                color: Colors.purple.withOpacity(0.1),
                borderRadius: BorderRadius.circular(8),
              ),
              child: Icon(Icons.trending_up, color: Colors.purple.shade700),
            ),
            title: const Text('趋势'),
            trailing: Text(
              stats.trendDescription,
              style: TextStyle(
                fontSize: 16,
                fontWeight: FontWeight.w500,
                color: stats.trendDescription == '上升'
                    ? Colors.red
                    : stats.trendDescription == '下降'
                        ? Colors.green
                        : Colors.grey,
              ),
            ),
          ),
        ),
      ],
    );
  }

  Widget _buildBloodPressureStatistics(BloodPressureStatistics stats) {
    return Column(
      children: [
        // 收缩压统�?        Card(
          elevation: 0,
          shape: RoundedRectangleBorder(
            borderRadius: BorderRadius.circular(16),
            side: BorderSide(color: Colors.grey.shade200),
          ),
          child: Padding(
            padding: const EdgeInsets.all(16),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Row(
                  children: [
                    Container(
                      padding: const EdgeInsets.all(8),
                      decoration: BoxDecoration(
                        color: Colors.red.withOpacity(0.1),
                        borderRadius: BorderRadius.circular(8),
                      ),
                      child: const Icon(Icons.favorite, color: Colors.red),
                    ),
                    const SizedBox(width: 12),
                    const Text(
                      '收缩�?,
                      style: TextStyle(
                        fontSize: 16,
                        fontWeight: FontWeight.bold,
                      ),
                    ),
                  ],
                ),
                const SizedBox(height: 16),
                Row(
                  mainAxisAlignment: MainAxisAlignment.spaceAround,
                  children: [
                    _buildBPStatItem('平均', stats.systolicAverageDisplay),
                    _buildBPStatItem('最�?, stats.systolicMax.toString()),
                    _buildBPStatItem('最�?, stats.systolicMin.toString()),
                  ],
                ),
              ],
            ),
          ),
        ),
        
        const SizedBox(height: 12),
        
        // 舒张压统�?        Card(
          elevation: 0,
          shape: RoundedRectangleBorder(
            borderRadius: BorderRadius.circular(16),
            side: BorderSide(color: Colors.grey.shade200),
          ),
          child: Padding(
            padding: const EdgeInsets.all(16),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Row(
                  children: [
                    Container(
                      padding: const EdgeInsets.all(8),
                      decoration: BoxDecoration(
                        color: Colors.blue.withOpacity(0.1),
                        borderRadius: BorderRadius.circular(8),
                      ),
                      child: const Icon(Icons.favorite_border, color: Colors.blue),
                    ),
                    const SizedBox(width: 12),
                    const Text(
                      '舒张�?,
                      style: TextStyle(
                        fontSize: 16,
                        fontWeight: FontWeight.bold,
                      ),
                    ),
                  ],
                ),
                const SizedBox(height: 16),
                Row(
                  mainAxisAlignment: MainAxisAlignment.spaceAround,
                  children: [
                    _buildBPStatItem('平均', stats.diastolicAverageDisplay),
                    _buildBPStatItem('最�?, stats.diastolicMax.toString()),
                    _buildBPStatItem('最�?, stats.diastolicMin.toString()),
                  ],
                ),
              ],
            ),
          ),
        ),
        
        const SizedBox(height: 16),
        
        // 记录次数
        Card(
          elevation: 0,
          shape: RoundedRectangleBorder(
            borderRadius: BorderRadius.circular(16),
            side: BorderSide(color: Colors.grey.shade200),
          ),
          child: ListTile(
            leading: Container(
              padding: const EdgeInsets.all(8),
              decoration: BoxDecoration(
                color: Colors.purple.withOpacity(0.1),
                borderRadius: BorderRadius.circular(8),
              ),
              child: const Icon(Icons.history, color: Colors.purple),
            ),
            title: const Text('记录次数'),
            trailing: Text(
              '${stats.recordCount} �?,
              style: const TextStyle(
                fontSize: 18,
                fontWeight: FontWeight.bold,
              ),
            ),
          ),
        ),
      ],
    );
  }

  Widget _buildBPStatItem(String label, String value) {
    return Column(
      children: [
        Text(
          label,
          style: TextStyle(
            fontSize: 12,
            color: Colors.grey.shade600,
          ),
        ),
        const SizedBox(height: 4),
        Text(
          value,
          style: const TextStyle(
            fontSize: 20,
            fontWeight: FontWeight.bold,
          ),
        ),
      ],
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
            children: [
              Icon(Icons.bar_chart, size: 48, color: Colors.grey.shade400),
              const SizedBox(height: 8),
              Text(
                '暂无统计数据',
                style: TextStyle(color: Colors.grey.shade600),
              ),
            ],
          ),
        ),
      ),
    );
  }

  Widget _buildErrorState(Object error) {
    return Card(
      elevation: 0,
      color: Colors.red.shade50,
      shape: RoundedRectangleBorder(
        borderRadius: BorderRadius.circular(16),
      ),
      child: Padding(
        padding: const EdgeInsets.all(32),
        child: Center(
          child: Column(
            children: [
              Icon(Icons.error_outline, size: 48, color: Colors.red.shade400),
              const SizedBox(height: 8),
              Text(
                '加载失败',
                style: TextStyle(color: Colors.red.shade600),
              ),
              Text(
                error.toString(),
                style: TextStyle(color: Colors.red.shade400, fontSize: 12),
              ),
            ],
          ),
        ),
      ),
    );
  }

  Widget _buildRecentRecords() {
    // 模拟数据
    final records = List.generate(5, (index) {
      return {
        'date': DateTime.now().subtract(Duration(days: index)),
        'value': widget.metricType == MetricType.bloodPressure
            ? '120/80'
            : widget.metricType == MetricType.bloodGlucose
                ? '5.5'
                : widget.metricType == MetricType.heartRate
                    ? '72'
                    : '65.5',
      };
    });

    return Card(
      elevation: 0,
      shape: RoundedRectangleBorder(
        borderRadius: BorderRadius.circular(16),
        side: BorderSide(color: Colors.grey.shade200),
      ),
      child: ListView.separated(
        shrinkWrap: true,
        physics: const NeverScrollableScrollPhysics(),
        itemCount: records.length,
        separatorBuilder: (context, index) => Divider(color: Colors.grey.shade200),
        itemBuilder: (context, index) {
          final record = records[index];
          final date = record['date'] as DateTime;
          return ListTile(
            leading: Container(
              padding: const EdgeInsets.all(8),
              decoration: BoxDecoration(
                color: widget.metricType.color.withOpacity(0.1),
                borderRadius: BorderRadius.circular(8),
              ),
              child: Icon(widget.metricType.icon, color: widget.metricType.color),
            ),
            title: Text(
              '${record['value']} ${widget.metricType.unit}',
              style: const TextStyle(fontWeight: FontWeight.w500),
            ),
            subtitle: Text(
              '${date.month}�?{date.day}�?${date.hour}:${date.minute.toString().padLeft(2, '0')}',
              style: TextStyle(color: Colors.grey.shade600, fontSize: 12),
            ),
          );
        },
      ),
    );
  }
}

/// 统计卡片
class _StatCard extends StatelessWidget {
  final String title;
  final String value;
  final String unit;
  final Color color;

  const _StatCard({
    required this.title,
    required this.value,
    required this.unit,
    required this.color,
  });

  @override
  Widget build(BuildContext context) {
    return Card(
      elevation: 0,
      shape: RoundedRectangleBorder(
        borderRadius: BorderRadius.circular(16),
        side: BorderSide(color: Colors.grey.shade200),
      ),
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          children: [
            Text(
              title,
              style: TextStyle(
                color: Colors.grey.shade600,
                fontSize: 12,
              ),
            ),
            const SizedBox(height: 8),
            Text(
              value,
              style: TextStyle(
                fontSize: 24,
                fontWeight: FontWeight.bold,
                color: color,
              ),
            ),
            Text(
              unit,
              style: TextStyle(
                fontSize: 10,
                color: Colors.grey.shade600,
              ),
            ),
          ],
        ),
      ),
    );
  }
}
