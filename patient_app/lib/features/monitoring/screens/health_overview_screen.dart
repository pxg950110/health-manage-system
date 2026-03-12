import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:patient_app/features/monitoring/providers/health_data_provider.dart';
import 'package:patient_app/features/monitoring/providers/iot_device_provider.dart';
import 'package:patient_app/features/monitoring/widgets/health_metric_card.dart';
import 'package:patient_app/features/monitoring/widgets/health_trend_chart.dart';
import 'package:patient_app/features/monitoring/models/metric_type.dart';
import 'package:patient_app/features/monitoring/screens/blood_pressure_screen.dart';
import 'package:patient_app/features/monitoring/screens/blood_glucose_screen.dart';
import 'package:patient_app/features/monitoring/screens/heart_rate_screen.dart';
import 'package:patient_app/features/monitoring/screens/weight_screen.dart';

/// 健康数据概览页面
class HealthOverviewScreen extends ConsumerWidget {
  const HealthOverviewScreen({super.key});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final healthDataAsync = ref.watch(healthDataProvider);
    final iotState = ref.watch(iotDeviceProvider);

    return Scaffold(
      appBar: AppBar(
        title: const Text('健康监测'),
        actions: [
          // IoT设备状态指�?          if (iotState.connectionStatus == IoTDeviceStatus.connected)
            IconButton(
              icon: const Icon(Icons.bluetooth_connected, color: Colors.blue),
              onPressed: () => _showIoTStatus(context, ref),
            )
          else
            IconButton(
              icon: Icon(
                Icons.devices,
                color: iotState.connectionStatus == IoTDeviceStatus.connecting
                    ? Colors.orange
                    : Colors.grey,
              ),
              onPressed: () => _showIoTDialog(context, ref),
            ),
          // 添加数据按钮
          IconButton(
            icon: const Icon(Icons.add),
            onPressed: () => _showAddDataDialog(context),
          ),
        ],
      ),
      body: RefreshIndicator(
        onRefresh: () => ref.read(healthDataProvider.notifier).refresh(),
        child: healthDataAsync.when(
          data: (state) => _buildContent(context, ref, state),
          loading: () => const Center(child: CircularProgressIndicator()),
          error: (error, stack) => _buildError(context, ref, error),
        ),
      ),
    );
  }

  Widget _buildContent(
    BuildContext context,
    WidgetRef ref,
    HealthDataState state,
  ) {
    final data = state.todayData;

    return SingleChildScrollView(
      physics: const AlwaysScrollableScrollPhysics(),
      padding: const EdgeInsets.all(16),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          // 今日概览标题
          Text(
            '今日概览',
            style: Theme.of(context).textTheme.headlineSmall?.copyWith(
                  fontWeight: FontWeight.bold,
                ),
          ),
          const SizedBox(height: 16),

          // 健康指标卡片网格
          GridView.count(
            shrinkWrap: true,
            physics: const NeverScrollableScrollPhysics(),
            crossAxisCount: 2,
            mainAxisSpacing: 12,
            crossAxisSpacing: 12,
            childAspectRatio: 1.0,
            children: [
              // 血压卡�?              HealthMetricCard(
                title: '血�?,
                value: data.bloodPressure?.displayValue ?? '--',
                unit: 'mmHg',
                icon: Icons.favorite,
                color: MetricType.bloodPressure.color,
                trend: data.bloodPressure?.trend,
                statusText: data.bloodPressure?.statusDescription,
                onTap: () => _navigateToScreen(
                  context,
                  const BloodPressureScreen(),
                ),
              ),
              // 血糖卡�?              HealthMetricCard(
                title: '血�?,
                value: data.bloodGlucose?.displayValue ?? '--',
                unit: 'mmol/L',
                icon: Icons.water_drop,
                color: MetricType.bloodGlucose.color,
                trend: data.bloodGlucose?.trend,
                statusText: data.bloodGlucose?.statusDescription,
                onTap: () => _navigateToScreen(
                  context,
                  const BloodGlucoseScreen(),
                ),
              ),
              // 心率卡片
              HealthMetricCard(
                title: '心率',
                value: data.heartRate?.displayValue ?? '--',
                unit: 'bpm',
                icon: Icons.monitor_heart,
                color: MetricType.heartRate.color,
                trend: data.heartRate?.trend,
                statusText: data.heartRate?.statusDescription,
                onTap: () => _navigateToScreen(
                  context,
                  const HeartRateScreen(),
                ),
              ),
              // 体重卡片
              HealthMetricCard(
                title: '体重',
                value: data.weight?.displayValue ?? '--',
                unit: 'kg',
                icon: Icons.monitor_weight,
                color: MetricType.weight.color,
                trend: data.weight?.trend,
                statusText: data.weight?.bmiStatusDescription,
                onTap: () => _navigateToScreen(
                  context,
                  const WeightScreen(),
                ),
              ),
            ],
          ),

          const SizedBox(height: 24),

          // 健康趋势
          Text(
            '健康趋势',
            style: Theme.of(context).textTheme.headlineSmall?.copyWith(
                  fontWeight: FontWeight.bold,
                ),
          ),
          const SizedBox(height: 16),

          // 趋势图表
          if (state.weeklyTrend.isNotEmpty)
            HealthTrendChart(
              data: state.weeklyTrend,
              metricType: MetricType.bloodPressure,
              daysToShow: 7,
              enableSelection: true,
            )
          else
            _buildEmptyTrendChart(context),

          const SizedBox(height: 24),

          // 快速操�?          Text(
            '快速记�?,
            style: Theme.of(context).textTheme.headlineSmall?.copyWith(
                  fontWeight: FontWeight.bold,
                ),
          ),
          const SizedBox(height: 16),
          _buildQuickActions(context),
        ],
      ),
    );
  }

  Widget _buildEmptyTrendChart(BuildContext context) {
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
              Icon(Icons.show_chart, size: 48, color: Colors.grey.shade400),
              const SizedBox(height: 8),
              Text(
                '暂无趋势数据',
                style: TextStyle(color: Colors.grey.shade600),
              ),
              const SizedBox(height: 8),
              Text(
                '开始记录您的健康数据吧',
                style: TextStyle(color: Colors.grey.shade500, fontSize: 12),
              ),
            ],
          ),
        ),
      ),
    );
  }

  Widget _buildQuickActions(BuildContext context) {
    return Row(
      children: [
        Expanded(
          child: _QuickActionButton(
            icon: Icons.favorite,
            label: '血�?,
            color: MetricType.bloodPressure.color,
            onTap: () => _navigateToScreen(
              context,
              const BloodPressureScreen(),
            ),
          ),
        ),
        const SizedBox(width: 12),
        Expanded(
          child: _QuickActionButton(
            icon: Icons.water_drop,
            label: '血�?,
            color: MetricType.bloodGlucose.color,
            onTap: () => _navigateToScreen(
              context,
              const BloodGlucoseScreen(),
            ),
          ),
        ),
        const SizedBox(width: 12),
        Expanded(
          child: _QuickActionButton(
            icon: Icons.monitor_heart,
            label: '心率',
            color: MetricType.heartRate.color,
            onTap: () => _navigateToScreen(
              context,
              const HeartRateScreen(),
            ),
          ),
        ),
      ],
    );
  }

  Widget _buildError(BuildContext context, WidgetRef ref, Object error) {
    return Center(
      child: Column(
        mainAxisAlignment: MainAxisAlignment.center,
        children: [
          Icon(Icons.error_outline, size: 64, color: Colors.grey.shade400),
          const SizedBox(height: 16),
          Text(
            '加载失败',
            style: Theme.of(context).textTheme.titleMedium,
          ),
          const SizedBox(height: 8),
          Text(
            error.toString(),
            style: TextStyle(color: Colors.grey.shade600),
            textAlign: TextAlign.center,
          ),
          const SizedBox(height: 16),
          ElevatedButton(
            onPressed: () => ref.read(healthDataProvider.notifier).refresh(),
            child: const Text('重试'),
          ),
        ],
      ),
    );
  }

  void _navigateToScreen(BuildContext context, Widget screen) {
    Navigator.push(
      context,
      MaterialPageRoute(builder: (context) => screen),
    );
  }

  void _showAddDataDialog(BuildContext context) {
    showModalBottomSheet(
      context: context,
      builder: (context) => Container(
        padding: const EdgeInsets.all(24),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            Text(
              '选择要记录的数据类型',
              style: Theme.of(context).textTheme.titleMedium,
            ),
            const SizedBox(height: 24),
            Row(
              mainAxisAlignment: MainAxisAlignment.spaceEvenly,
              children: [
                _DataTypeButton(
                  icon: Icons.favorite,
                  label: '血�?,
                  color: MetricType.bloodPressure.color,
                  onTap: () {
                    Navigator.pop(context);
                    _navigateToScreen(
                      context,
                      const BloodPressureScreen(),
                    );
                  },
                ),
                _DataTypeButton(
                  icon: Icons.water_drop,
                  label: '血�?,
                  color: MetricType.bloodGlucose.color,
                  onTap: () {
                    Navigator.pop(context);
                    _navigateToScreen(
                      context,
                      const BloodGlucoseScreen(),
                    );
                  },
                ),
                _DataTypeButton(
                  icon: Icons.monitor_heart,
                  label: '心率',
                  color: MetricType.heartRate.color,
                  onTap: () {
                    Navigator.pop(context);
                    _navigateToScreen(
                      context,
                      const HeartRateScreen(),
                    );
                  },
                ),
                _DataTypeButton(
                  icon: Icons.monitor_weight,
                  label: '体重',
                  color: MetricType.weight.color,
                  onTap: () {
                    Navigator.pop(context);
                    _navigateToScreen(
                      context,
                      const WeightScreen(),
                    );
                  },
                ),
              ],
            ),
          ],
        ),
      ),
    );
  }

  void _showIoTDialog(BuildContext context, WidgetRef ref) {
    showModalBottomSheet(
      context: context,
      builder: (context) => _IoTDeviceSheet(ref: ref),
    );
  }

  void _showIoTStatus(BuildContext context, WidgetRef ref) {
    final iotState = ref.read(iotDeviceProvider);
    showDialog(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('IoT设备'),
        content: Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text('已连�? ${iotState.connectedDevice?.name ?? "未知"}'),
            Text('状�? ${iotState.connectionStatus.name}'),
          ],
        ),
        actions: [
          TextButton(
            onPressed: () => ref.read(iotDeviceProvider.notifier).disconnect(),
            child: const Text('断开连接'),
          ),
          TextButton(
            onPressed: () => Navigator.pop(context),
            child: const Text('关闭'),
          ),
        ],
      ),
    );
  }
}

/// 快速操作按�?class _QuickActionButton extends StatelessWidget {
  final IconData icon;
  final String label;
  final Color color;
  final VoidCallback onTap;

  const _QuickActionButton({
    required this.icon,
    required this.label,
    required this.color,
    required this.onTap,
  });

  @override
  Widget build(BuildContext context) {
    return InkWell(
      onTap: onTap,
      borderRadius: BorderRadius.circular(12),
      child: Container(
        padding: const EdgeInsets.symmetric(vertical: 16),
        decoration: BoxDecoration(
          color: color.withOpacity(0.1),
          borderRadius: BorderRadius.circular(12),
        ),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            Icon(icon, color: color),
            const SizedBox(height: 8),
            Text(
              label,
              style: TextStyle(
                fontSize: 12,
                color: color,
                fontWeight: FontWeight.w500,
              ),
            ),
          ],
        ),
      ),
    );
  }
}

/// 数据类型按钮
class _DataTypeButton extends StatelessWidget {
  final IconData icon;
  final String label;
  final Color color;
  final VoidCallback onTap;

  const _DataTypeButton({
    required this.icon,
    required this.label,
    required this.color,
    required this.onTap,
  });

  @override
  Widget build(BuildContext context) {
    return InkWell(
      onTap: onTap,
      borderRadius: BorderRadius.circular(12),
      child: Padding(
        padding: const EdgeInsets.all(12),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            Container(
              padding: const EdgeInsets.all(12),
              decoration: BoxDecoration(
                color: color.withOpacity(0.1),
                shape: BoxShape.circle,
              ),
              child: Icon(icon, color: color),
            ),
            const SizedBox(height: 8),
            Text(label, style: TextStyle(color: color, fontSize: 12)),
          ],
        ),
      ),
    );
  }
}

/// IoT设备选择弹窗
class _IoTDeviceSheet extends ConsumerWidget {
  final WidgetRef ref;

  const _IoTDeviceSheet({required this.ref});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final iotState = ref.watch(iotDeviceProvider);

    return Container(
      padding: const EdgeInsets.all(24),
      child: Column(
        mainAxisSize: MainAxisSize.min,
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text(
            '连接IoT设备',
            style: Theme.of(context).textTheme.titleMedium,
          ),
          const SizedBox(height: 16),
          if (iotState.isScanning)
            const Center(
              child: Padding(
                padding: EdgeInsets.all(24),
                child: CircularProgressIndicator(),
              ),
            )
          else if (iotState.discoveredDevices.isEmpty)
            Center(
              child: Column(
                children: [
                  Icon(Icons.bluetooth_disabled, color: Colors.grey.shade400),
                  const SizedBox(height: 8),
                  Text(
                    '未发现设�?,
                    style: TextStyle(color: Colors.grey.shade600),
                  ),
                  const SizedBox(height: 16),
                  ElevatedButton(
                    onPressed: () =>
                        ref.read(iotDeviceProvider.notifier).scanDevices(),
                    child: const Text('扫描设备'),
                  ),
                ],
              ),
            )
          else
            ListView.builder(
              shrinkWrap: true,
              itemCount: iotState.discoveredDevices.length,
              itemBuilder: (context, index) {
                final device = iotState.discoveredDevices[index];
                return ListTile(
                  leading: const Icon(Icons.bluetooth),
                  title: Text(device.name),
                  subtitle: Text(device.type),
                  onTap: () {
                    ref
                        .read(iotDeviceProvider.notifier)
                        .connectDevice(device.id);
                    Navigator.pop(context);
                  },
                );
              },
            ),
        ],
      ),
    );
  }
}
