import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:patient_app/features/monitoring/providers/health_data_provider.dart';
import 'package:patient_app/features/monitoring/widgets/health_trend_chart.dart';
import 'package:patient_app/features/monitoring/models/metric_type.dart';
import 'package:patient_app/features/monitoring/screens/health_statistics_screen.dart';

/// 体重记录页面
class WeightScreen extends ConsumerStatefulWidget {
  const WeightScreen({super.key});

  @override
  ConsumerState<WeightScreen> createState() => _WeightScreenState();
}

class _WeightScreenState extends ConsumerState<WeightScreen> {
  final _weightController = TextEditingController();
  final _heightController = TextEditingController();
  final _bodyFatController = TextEditingController();
  final _muscleMassController = TextEditingController();
  final _noteController = TextEditingController();

  @override
  void dispose() {
    _weightController.dispose();
    _heightController.dispose();
    _bodyFatController.dispose();
    _muscleMassController.dispose();
    _noteController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final trendAsync = ref.watch(weightTrendProvider(7));

    return DefaultTabController(
      length: 2,
      child: Scaffold(
        appBar: AppBar(
          title: const Text('体重记录'),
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
          // 体重输入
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
                    '体重�?,
                    style: Theme.of(context).textTheme.titleMedium?.copyWith(
                          fontWeight: FontWeight.bold,
                        ),
                  ),
                  const SizedBox(height: 20),
                  
                  // 体重输入�?                  TextField(
                    controller: _weightController,
                    keyboardType: const TextInputType.numberWithOptions(decimal: true),
                    textAlign: TextAlign.center,
                    style: TextStyle(
                      fontSize: 48,
                      fontWeight: FontWeight.bold,
                      color: MetricType.weight.color,
                    ),
                    decoration: InputDecoration(
                      suffixText: 'kg',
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
                ],
              ),
            ),
          ),
          
          const SizedBox(height: 16),
          
          // 身体成分（可选）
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
                  Row(
                    children: [
                      Text(
                        '身体成分',
                        style: Theme.of(context).textTheme.titleMedium?.copyWith(
                              fontWeight: FontWeight.bold,
                            ),
                      ),
                      const SizedBox(width: 8),
                      Container(
                        padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 2),
                        decoration: BoxDecoration(
                          color: Colors.grey.shade200,
                          borderRadius: BorderRadius.circular(4),
                        ),
                        child: Text(
                          '可�?,
                          style: TextStyle(
                            fontSize: 10,
                            color: Colors.grey.shade600,
                          ),
                        ),
                      ),
                    ],
                  ),
                  const SizedBox(height: 16),
                  
                  // 身高
                  TextField(
                    controller: _heightController,
                    keyboardType: const TextInputType.numberWithOptions(decimal: true),
                    decoration: InputDecoration(
                      labelText: '身高',
                      suffixText: 'cm',
                      border: OutlineInputBorder(
                        borderRadius: BorderRadius.circular(12),
                      ),
                    ),
                  ),
                  
                  const SizedBox(height: 12),
                  
                  // 体脂�?                  TextField(
                    controller: _bodyFatController,
                    keyboardType: const TextInputType.numberWithOptions(decimal: true),
                    decoration: InputDecoration(
                      labelText: '体脂�?,
                      suffixText: '%',
                      border: OutlineInputBorder(
                        borderRadius: BorderRadius.circular(12),
                      ),
                    ),
                  ),
                  
                  const SizedBox(height: 12),
                  
                  // 肌肉�?                  TextField(
                    controller: _muscleMassController,
                    keyboardType: const TextInputType.numberWithOptions(decimal: true),
                    decoration: InputDecoration(
                      labelText: '肌肉�?,
                      suffixText: 'kg',
                      border: OutlineInputBorder(
                        borderRadius: BorderRadius.circular(12),
                      ),
                    ),
                  ),
                ],
              ),
            ),
          ),
          
          const SizedBox(height: 16),
          
          // BMI 计算
          _buildBMICard(),
          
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
                      hintText: '例如：早晨空腹测�?,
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
                backgroundColor: MetricType.weight.color,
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

  Widget _buildBMICard() {
    final weight = double.tryParse(_weightController.text);
    final height = double.tryParse(_heightController.text);

    double? bmi;
    String? bmiStatus;
    Color? bmiColor;

    if (weight != null && height != null && height > 0) {
      final heightInMeters = height / 100;
      bmi = weight / (heightInMeters * heightInMeters);
      
      if (bmi < 18.5) {
        bmiStatus = '偏瘦';
        bmiColor = Colors.blue;
      } else if (bmi < 24) {
        bmiStatus = '正常';
        bmiColor = Colors.green;
      } else if (bmi < 28) {
        bmiStatus = '超重';
        bmiColor = Colors.orange;
      } else {
        bmiStatus = '肥胖';
        bmiColor = Colors.red;
      }
    }

    return Card(
      elevation: 0,
      color: bmi != null ? bmiColor!.withOpacity(0.1) : Colors.grey.shade50,
      shape: RoundedRectangleBorder(
        borderRadius: BorderRadius.circular(16),
      ),
      child: Padding(
        padding: const EdgeInsets.all(20),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Row(
              children: [
                Icon(Icons.calculate, color: bmiColor ?? Colors.grey),
                const SizedBox(width: 8),
                Text(
                  'BMI 计算',
                  style: Theme.of(context).textTheme.titleMedium?.copyWith(
                        fontWeight: FontWeight.bold,
                      ),
                ),
              ],
            ),
            const SizedBox(height: 16),
            if (bmi != null)
              Row(
                mainAxisAlignment: MainAxisAlignment.spaceBetween,
                children: [
                  Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text(
                        bmi.toStringAsFixed(1),
                        style: TextStyle(
                          fontSize: 36,
                          fontWeight: FontWeight.bold,
                          color: bmiColor,
                        ),
                      ),
                      Text(
                        bmiStatus!,
                        style: TextStyle(
                          color: bmiColor,
                          fontWeight: FontWeight.w500,
                        ),
                      ),
                    ],
                  ),
                  // BMI 刻度
                  Column(
                    crossAxisAlignment: CrossAxisAlignment.end,
                    children: [
                      _buildBMIScaleItem('偏瘦', '< 18.5', Colors.blue),
                      _buildBMIScaleItem('正常', '18.5-24', Colors.green),
                      _buildBMIScaleItem('超重', '24-28', Colors.orange),
                      _buildBMIScaleItem('肥胖', '>= 28', Colors.red),
                    ],
                  ),
                ],
              )
            else
              Text(
                '请输入体重和身高以计算BMI',
                style: TextStyle(color: Colors.grey.shade600),
              ),
          ],
        ),
      ),
    );
  }

  Widget _buildBMIScaleItem(String label, String range, Color color) {
    return Padding(
      padding: const EdgeInsets.symmetric(vertical: 2),
      child: Row(
        mainAxisSize: MainAxisSize.min,
        children: [
          Container(
            width: 12,
            height: 12,
            decoration: BoxDecoration(
              color: color,
              shape: BoxShape.circle,
            ),
          ),
          const SizedBox(width: 8),
          Text(
            '$label ($range)',
            style: TextStyle(fontSize: 11, color: Colors.grey.shade600),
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
            metricType: MetricType.weight,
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
    final weight = double.tryParse(_weightController.text);
    
    if (weight == null) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('请输入体重�?)),
      );
      return;
    }
    
    final height = double.tryParse(_heightController.text);
    final bodyFat = double.tryParse(_bodyFatController.text);
    final muscleMass = double.tryParse(_muscleMassController.text);
    
    final success = await ref.read(healthDataProvider.notifier).recordWeight(
      value: weight,
      height: height,
      bodyFat: bodyFat,
      muscleMass: muscleMass,
      note: _noteController.text.isEmpty ? null : _noteController.text,
    );
    
    if (mounted) {
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: Text(success ? '保存成功' : '保存失败'),
        ),
      );
      
      if (success) {
        _weightController.clear();
        _heightController.clear();
        _bodyFatController.clear();
        _muscleMassController.clear();
        _noteController.clear();
      }
    }
  }

  void _navigateToStatistics(BuildContext context) {
    Navigator.push(
      context,
      MaterialPageRoute(
        builder: (context) => const HealthStatisticsScreen(
          metricType: MetricType.weight,
        ),
      ),
    );
  }
}
