import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:patient_app/features/monitoring/providers/health_data_provider.dart';
import 'package:patient_app/features/monitoring/providers/health_statistics_provider.dart';
import 'package:patient_app/features/monitoring/widgets/data_input_form.dart';
import 'package:patient_app/features/monitoring/widgets/health_trend_chart.dart';
import 'package:patient_app/features/monitoring/models/metric_type.dart';
import 'package:patient_app/features/monitoring/screens/health_statistics_screen.dart';

/// 血压记录页�?class BloodPressureScreen extends ConsumerStatefulWidget {
  const BloodPressureScreen({super.key});

  @override
  ConsumerState<BloodPressureScreen> createState() => _BloodPressureScreenState();
}

class _BloodPressureScreenState extends ConsumerState<BloodPressureScreen> {
  final _systolicController = TextEditingController();
  final _diastolicController = TextEditingController();
  final _pulseController = TextEditingController();
  final _noteController = TextEditingController();
  String? _selectedArm;
  String? _selectedPosition;

  @override
  void dispose() {
    _systolicController.dispose();
    _diastolicController.dispose();
    _pulseController.dispose();
    _noteController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final trendAsync = ref.watch(bloodPressureTrendProvider(7));

    return DefaultTabController(
      length: 2,
      child: Scaffold(
        appBar: AppBar(
          title: const Text('血压记�?),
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
          // 快速输入卡�?          Card(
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
                    '血压�?,
                    style: Theme.of(context).textTheme.titleMedium?.copyWith(
                          fontWeight: FontWeight.bold,
                        ),
                  ),
                  const SizedBox(height: 20),
                  
                  // 收缩�?舒张压输�?                  Row(
                    children: [
                      Expanded(
                        child: _NumberInput(
                          label: '收缩�?,
                          controller: _systolicController,
                          unit: 'mmHg',
                          color: Colors.red,
                        ),
                      ),
                      const Padding(
                        padding: EdgeInsets.symmetric(horizontal: 12),
                        child: Text(
                          '/',
                          style: TextStyle(
                            fontSize: 32,
                            fontWeight: FontWeight.bold,
                          ),
                        ),
                      ),
                      Expanded(
                        child: _NumberInput(
                          label: '舒张�?,
                          controller: _diastolicController,
                          unit: 'mmHg',
                          color: Colors.blue,
                        ),
                      ),
                    ],
                  ),
                  
                  const SizedBox(height: 16),
                  
                  // 脉搏输入
                  _NumberInput(
                    label: '脉搏（可选）',
                    controller: _pulseController,
                    unit: 'bpm',
                    color: Colors.green,
                  ),
                ],
              ),
            ),
          ),
          
          const SizedBox(height: 16),
          
          // 测量条件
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
                    '测量条件（可选）',
                    style: Theme.of(context).textTheme.titleMedium?.copyWith(
                          fontWeight: FontWeight.bold,
                        ),
                  ),
                  const SizedBox(height: 16),
                  
                  // 手臂选择
                  Row(
                    children: [
                      ChoiceChip(
                        label: const Text('左臂'),
                        selected: _selectedArm == '左臂',
                        onSelected: (selected) {
                          setState(() => _selectedArm = selected ? '左臂' : null);
                        },
                      ),
                      const SizedBox(width: 8),
                      ChoiceChip(
                        label: const Text('右臂'),
                        selected: _selectedArm == '右臂',
                        onSelected: (selected) {
                          setState(() => _selectedArm = selected ? '右臂' : null);
                        },
                      ),
                    ],
                  ),
                  
                  const SizedBox(height: 12),
                  
                  // 体位选择
                  Wrap(
                    spacing: 8,
                    children: ['坐姿', '卧姿', '站立'].map((position) {
                      return ChoiceChip(
                        label: Text(position),
                        selected: _selectedPosition == position,
                        onSelected: (selected) {
                          setState(() => _selectedPosition = selected ? position : null);
                        },
                      );
                    }).toList(),
                  ),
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
                      hintText: '例如：运动后、服药后�?,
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
                backgroundColor: MetricType.bloodPressure.color,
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
            metricType: MetricType.bloodPressure,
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
    final systolic = int.tryParse(_systolicController.text);
    final diastolic = int.tryParse(_diastolicController.text);
    
    if (systolic == null || diastolic == null) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('请输入血压�?)),
      );
      return;
    }
    
    final pulse = int.tryParse(_pulseController.text);
    
    final success = await ref.read(healthDataProvider.notifier).recordBloodPressure(
      systolic: systolic,
      diastolic: diastolic,
      pulse: pulse,
      note: _noteController.text.isEmpty ? null : _noteController.text,
      arm: _selectedArm,
      position: _selectedPosition,
    );
    
    if (mounted) {
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: Text(success ? '保存成功' : '保存失败'),
        ),
      );
      
      if (success) {
        _systolicController.clear();
        _diastolicController.clear();
        _pulseController.clear();
        _noteController.clear();
        setState(() {
          _selectedArm = null;
          _selectedPosition = null;
        });
      }
    }
  }

  void _navigateToStatistics(BuildContext context) {
    Navigator.push(
      context,
      MaterialPageRoute(
        builder: (context) => const HealthStatisticsScreen(
          metricType: MetricType.bloodPressure,
        ),
      ),
    );
  }
}

/// 数字输入组件
class _NumberInput extends StatelessWidget {
  final String label;
  final TextEditingController controller;
  final String unit;
  final Color color;

  const _NumberInput({
    required this.label,
    required this.controller,
    required this.unit,
    required this.color,
  });

  @override
  Widget build(BuildContext context) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Text(
          label,
          style: TextStyle(
            fontSize: 12,
            color: Colors.grey.shade600,
          ),
        ),
        const SizedBox(height: 8),
        TextField(
          controller: controller,
          keyboardType: TextInputType.number,
          textAlign: TextAlign.center,
          style: TextStyle(
            fontSize: 28,
            fontWeight: FontWeight.bold,
            color: color,
          ),
          decoration: InputDecoration(
            suffixText: unit,
            border: OutlineInputBorder(
              borderRadius: BorderRadius.circular(12),
            ),
            contentPadding: const EdgeInsets.symmetric(
              horizontal: 12,
              vertical: 8,
            ),
          ),
        ),
      ],
    );
  }
}
