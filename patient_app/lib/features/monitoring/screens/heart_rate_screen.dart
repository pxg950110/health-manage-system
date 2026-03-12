import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:patient_app/features/monitoring/providers/health_data_provider.dart';
import 'package:patient_app/features/monitoring/widgets/health_trend_chart.dart';
import 'package:patient_app/features/monitoring/models/metric_type.dart';
import 'package:patient_app/features/monitoring/screens/health_statistics_screen.dart';

/// 心率记录页面
class HeartRateScreen extends ConsumerStatefulWidget {
  const HeartRateScreen({super.key});

  @override
  ConsumerState<HeartRateScreen> createState() => _HeartRateScreenState();
}

class _HeartRateScreenState extends ConsumerState<HeartRateScreen> {
  final _valueController = TextEditingController();
  final _noteController = TextEditingController();
  String _activityState = '静息';

  final List<String> _activityStates = [
    '静息',
    '运动',
    '睡眠',
  ];

  @override
  void dispose() {
    _valueController.dispose();
    _noteController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final trendAsync = ref.watch(heartRateTrendProvider(7));

    return DefaultTabController(
      length: 2,
      child: Scaffold(
        appBar: AppBar(
          title: const Text('心率记录'),
          bottom: const TabBar(
            tabs: [
              Tab(text: '记录'),
              Tab(text: '趋势'),
            ],
          ),
          actions: [
            IconButton(
              icon: const Icon(Icons.bar_chart),
              onPressed: () => _navigateToStatistics(context),
            ),
          ],
        ),
        body: TabBarView(
          children: [
            _buildRecordTab(context),
            _buildTrendTab(context, trendAsync),
          ],
        ),
      ),
    );
  }

  Widget _buildRecordTab(BuildContext context) {
    return SingleChildScrollView(
      padding: const EdgeInsets.all(16),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          // 心率值输�?          Card(
            elevation: 0,
            shape: RoundedRectangleBorder(
              borderRadius: BorderRadius.circular(16),
              side: BorderSide(color: Colors.grey.shade200),
            ),
            child: Padding(
              padding: const EdgeInsets.all(20),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(
                    '心率�?,
                    style: Theme.of(context).textTheme.titleMedium?.copyWith(
                          fontWeight: FontWeight.bold,
                        ),
                  ),
                  const SizedBox(height: 20),
                  
                  // 心率值输入框
                  TextField(
                    controller: _valueController,
                    keyboardType: TextInputType.number,
                    textAlign: TextAlign.center,
                    style: TextStyle(
                      fontSize: 48,
                      fontWeight: FontWeight.bold,
                      color: MetricType.heartRate.color,
                    ),
                    decoration: InputDecoration(
                      suffixText: 'bpm',
                      hintText: '0',
                      border: OutlineInputBorder(
                        borderRadius: BorderRadius.circular(12),
                      ),
                      contentPadding: const EdgeInsets.symmetric(
                        horizontal: 16,
                        vertical: 12,
                      ),
                    ),
                  ),
                  
                  const SizedBox(height: 24),
                  
                  // 活动状态选择
                  Text(
                    '活动状�?,
                    style: TextStyle(
                      fontSize: 14,
                      color: Colors.grey.shade600,
                    ),
                  ),
                  const SizedBox(height: 12),
                  Wrap(
                    spacing: 8,
                    children: _activityStates.map((state) {
                      return ChoiceChip(
                        label: Text(state),
                        selected: _activityState == state,
                        selectedColor: MetricType.heartRate.color.withOpacity(0.2),
                        onSelected: (selected) {
                          if (selected) {
                            setState(() => _activityState = state);
                          }
                        },
                      );
                    }).toList(),
                  ),
                ],
              ),
            ),
          ),
          
          const SizedBox(height: 16),
          
          // 心率范围提示
          Card(
            elevation: 0,
            color: Colors.green.shade50,
            shape: RoundedRectangleBorder(
              borderRadius: BorderRadius.circular(16),
            ),
            child: Padding(
              padding: const EdgeInsets.all(16),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Row(
                    children: [
                      Icon(Icons.info_outline, color: Colors.green.shade700, size: 20),
                      const SizedBox(width: 8),
                      Text(
                        '正常心率范围',
                        style: TextStyle(
                          fontWeight: FontWeight.bold,
                          color: Colors.green.shade700,
                        ),
                      ),
                    ],
                  ),
                  const SizedBox(height: 12),
                  _buildReferenceRow('静息心率', '60 - 100 bpm'),
                  _buildReferenceRow('运动心率', '根据年龄计算'),
                  _buildReferenceRow('睡眠心率', '通常低于静息心率'),
                ],
              ),
            ),
          ),
          
          const SizedBox(height: 16),
          
          // 心率区間可视�?          Card(
            elevation: 0,
            shape: RoundedRectangleBorder(
              borderRadius: BorderRadius.circular(16),
              side: BorderSide(color: Colors.grey.shade200),
            ),
            child: Padding(
              padding: const EdgeInsets.all(20),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(
                    '心率区间',
                    style: Theme.of(context).textTheme.titleMedium?.copyWith(
                          fontWeight: FontWeight.bold,
                        ),
                  ),
                  const SizedBox(height: 16),
                  _buildHeartRateZones(),
                ],
              ),
            ),
          ),
          
          const SizedBox(height: 16),
          
          // 备注
          Card(
            elevation: 0,
            shape: RoundedRectangleBorder(
              borderRadius: BorderRadius.circular(16),
              side: BorderSide(color: Colors.grey.shade200),
            ),
            child: Padding(
              padding: const EdgeInsets.all(20),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(
                    '备注（可选）',
                    style: Theme.of(context).textTheme.titleMedium?.copyWith(
                          fontWeight: FontWeight.bold,
                        ),
                  ),
                  const SizedBox(height: 12),
                  TextField(
                    controller: _noteController,
                    maxLines: 2,
                    decoration: InputDecoration(
                      hintText: '例如：运动后、情绪激动等',
                      border: OutlineInputBorder(
                        borderRadius: BorderRadius.circular(12),
                      ),
                    ),
                  ),
                ],
              ),
            ),
          ),
          
          const SizedBox(height: 24),
          
          // 保存按钮
          SizedBox(
            width: double.infinity,
            height: 50,
            child: ElevatedButton(
              onPressed: _saveRecord,
              style: ElevatedButton.styleFrom(
                backgroundColor: MetricType.heartRate.color,
                shape: RoundedRectangleBorder(
                  borderRadius: BorderRadius.circular(12),
                ),
              ),
              child: const Text(
                '保存记录',
                style: TextStyle(fontSize: 16, fontWeight: FontWeight.bold),
              ),
            ),
          ),
        ],
      ),
    );
  }

  Widget _buildReferenceRow(String label, String range) {
    return Padding(
      padding: const EdgeInsets.symmetric(vertical: 4),
      child: Row(
        mainAxisAlignment: MainAxisAlignment.spaceBetween,
        children: [
          Text(label, style: TextStyle(color: Colors.green.shade700)),
          Text(range, style: TextStyle(color: Colors.green.shade600)),
        ],
      ),
    );
  }

  Widget _buildHeartRateZones() {
    return Column(
      children: [
        _buildZoneItem('休息�?, '< 60', Colors.blue, 0.2),
        _buildZoneItem('燃脂�?, '60 - 70%', Colors.green, 0.4),
        _buildZoneItem('有氧�?, '70 - 80%', Colors.yellow, 0.6),
        _buildZoneItem('无氧�?, '80 - 90%', Colors.orange, 0.8),
        _buildZoneItem('极限�?, '> 90%', Colors.red, 1.0),
      ],
    );
  }

  Widget _buildZoneItem(String name, String range, Color color, double percentage) {
    return Padding(
      padding: const EdgeInsets.symmetric(vertical: 4),
      child: Row(
        children: [
          SizedBox(
            width: 60,
            child: Text(name, style: const TextStyle(fontSize: 12)),
          ),
          Expanded(
            child: Stack(
              children: [
                Container(
                  height: 24,
                  decoration: BoxDecoration(
                    color: Colors.grey.shade200,
                    borderRadius: BorderRadius.circular(4),
                  ),
                ),
                FractionallySizedBox(
                  widthFactor: percentage,
                  child: Container(
                    height: 24,
                    decoration: BoxDecoration(
                      color: color,
                      borderRadius: BorderRadius.circular(4),
                    ),
                  ),
                ),
              ],
            ),
          ),
          const SizedBox(width: 8),
          SizedBox(
            width: 60,
            child: Text(range, style: const TextStyle(fontSize: 12)),
          ),
        ],
      ),
    );
  }

  Widget _buildTrendTab(BuildContext context, AsyncValue<List<dynamic>> trendAsync) {
    return trendAsync.when(
      data: (trendData) {
        if (trendData.isEmpty) {
          return const Center(child: Text('暂无趋势数据'));
        }
        return SingleChildScrollView(
          padding: const EdgeInsets.all(16),
          child: HealthTrendChart(
            data: trendData.cast(),
            metricType: MetricType.heartRate,
            daysToShow: 7,
            enableSelection: true,
          ),
        );
      },
      loading: () => const Center(child: CircularProgressIndicator()),
      error: (error, _) => Center(child: Text('加载失败: $error')),
    );
  }

  Future<void> _saveRecord() async {
    final value = int.tryParse(_valueController.text);
    
    if (value == null) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('请输入心率�?)),
      );
      return;
    }
    
    final success = await ref.read(healthDataProvider.notifier).recordHeartRate(
      value: value,
      activityState: _activityState,
      note: _noteController.text.isEmpty ? null : _noteController.text,
    );
    
    if (mounted) {
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: Text(success ? '保存成功' : '保存失败'),
        ),
      );
      
      if (success) {
        _valueController.clear();
        _noteController.clear();
      }
    }
  }

  void _navigateToStatistics(BuildContext context) {
    Navigator.push(
      context,
      MaterialPageRoute(
        builder: (context) => const HealthStatisticsScreen(
          metricType: MetricType.heartRate,
        ),
      ),
    );
  }
}
