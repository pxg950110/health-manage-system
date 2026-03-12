import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:patient_app/features/monitoring/providers/health_data_provider.dart';
import 'package:patient_app/features/monitoring/widgets/health_trend_chart.dart';
import 'package:patient_app/features/monitoring/models/metric_type.dart';
import 'package:patient_app/features/monitoring/screens/health_statistics_screen.dart';

/// 血糖记录页�?class BloodGlucoseScreen extends ConsumerStatefulWidget {
  const BloodGlucoseScreen({super.key});

  @override
  ConsumerState<BloodGlucoseScreen> createState() => _BloodGlucoseScreenState();
}

class _BloodGlucoseScreenState extends ConsumerState<BloodGlucoseScreen> {
  final _valueController = TextEditingController();
  final _noteController = TextEditingController();
  String _measurementType = '空腹';

  final List<String> _measurementTypes = [
    '空腹',
    '餐后2小时',
    '随机',
  ];

  @override
  void dispose() {
    _valueController.dispose();
    _noteController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final trendAsync = ref.watch(bloodGlucoseTrendProvider(7));

    return DefaultTabController(
      length: 2,
      child: Scaffold(
        appBar: AppBar(
          title: const Text('血糖记�?),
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
          // 血糖值输�?          Card(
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
                    '血糖�?,
                    style: Theme.of(context).textTheme.titleMedium?.copyWith(
                          fontWeight: FontWeight.bold,
                        ),
                  ),
                  const SizedBox(height: 20),
                  
                  // 血糖值输入框
                  TextField(
                    controller: _valueController,
                    keyboardType: const TextInputType.numberWithOptions(decimal: true),
                    textAlign: TextAlign.center,
                    style: TextStyle(
                      fontSize: 48,
                      fontWeight: FontWeight.bold,
                      color: MetricType.bloodGlucose.color,
                    ),
                    decoration: InputDecoration(
                      suffixText: 'mmol/L',
                      hintText: '0.0',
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
                  
                  // 测量类型选择
                  Text(
                    '测量类型',
                    style: TextStyle(
                      fontSize: 14,
                      color: Colors.grey.shade600,
                    ),
                  ),
                  const SizedBox(height: 12),
                  Wrap(
                    spacing: 8,
                    children: _measurementTypes.map((type) {
                      return ChoiceChip(
                        label: Text(type),
                        selected: _measurementType == type,
                        selectedColor: MetricType.bloodGlucose.color.withOpacity(0.2),
                        onSelected: (selected) {
                          if (selected) {
                            setState(() => _measurementType = type);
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
          
          // 参考范围提�?          Card(
            elevation: 0,
            color: Colors.blue.shade50,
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
                      Icon(Icons.info_outline, color: Colors.blue.shade700, size: 20),
                      const SizedBox(width: 8),
                      Text(
                        '参考范�?,
                        style: TextStyle(
                          fontWeight: FontWeight.bold,
                          color: Colors.blue.shade700,
                        ),
                      ),
                    ],
                  ),
                  const SizedBox(height: 12),
                  _buildReferenceRow('空腹血�?, '3.9 - 6.1 mmol/L'),
                  _buildReferenceRow('餐后2小时', '< 7.8 mmol/L'),
                  _buildReferenceRow('随机血�?, '3.9 - 11.1 mmol/L'),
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
                      hintText: '例如：服药后、运动后�?,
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
                backgroundColor: MetricType.bloodGlucose.color,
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
          Text(label, style: TextStyle(color: Colors.blue.shade700)),
          Text(range, style: TextStyle(color: Colors.blue.shade600)),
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
            metricType: MetricType.bloodGlucose,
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
    final value = double.tryParse(_valueController.text);
    
    if (value == null) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('请输入血糖�?)),
      );
      return;
    }
    
    final success = await ref.read(healthDataProvider.notifier).recordBloodGlucose(
      value: value,
      measurementType: _measurementType,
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
          metricType: MetricType.bloodGlucose,
        ),
      ),
    );
  }
}
