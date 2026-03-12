import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../providers/medication_provider.dart';
import '../widgets/medication_card.dart';

/// 用药提醒列表屏幕
class MedicationListScreen extends ConsumerStatefulWidget {
  const MedicationListScreen({super.key});

  @override
  ConsumerState<MedicationListScreen> createState() =>
      _MedicationListScreenState();
}

class _MedicationListScreenState extends ConsumerState<MedicationListScreen> {
  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addPostFrameCallback((_) {
      ref.read(medicationListProvider.notifier).loadMedications();
    });
  }

  @override
  Widget build(BuildContext context) {
    final state = ref.watch(medicationListProvider);
    final stats = ref.watch(todayCheckInStatsProvider);

    return Scaffold(
      appBar: AppBar(
        title: const Text('用药提醒'),
        elevation: 0,
      ),
      body: Column(
        children: [
          // 今日统计卡片
          _buildTodayStatsCard(stats),
          const SizedBox(height: 8),
          
          // 提醒列表
          Expanded(
            child: state.isLoading
                ? const Center(child: CircularProgressIndicator())
                : state.error != null
                    ? _buildErrorWidget(state.error!)
                    : state.medications.isEmpty
                        ? _buildEmptyWidget()
                        : _buildMedicationList(state.medications),
          ),
        ],
      ),
      floatingActionButton: FloatingActionButton.extended(
        onPressed: () => _navigateToForm(),
        icon: const Icon(Icons.add),
        label: const Text('添加提醒'),
      ),
    );
  }

  Widget _buildTodayStatsCard(Map<String, dynamic> stats) {
    return Container(
      width: double.infinity,
      margin: const EdgeInsets.all(16),
      padding: const EdgeInsets.all(20),
      decoration: BoxDecoration(
        gradient: LinearGradient(
          colors: [Colors.blue.shade400, Colors.blue.shade600],
          begin: Alignment.topLeft,
          end: Alignment.bottomRight,
        ),
        borderRadius: BorderRadius.circular(16),
        boxShadow: [
          BoxShadow(
            color: Colors.blue.shade200,
            blurRadius: 8,
            offset: const Offset(0, 4),
          ),
        ],
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          const Text(
            '今日用药',
            style: TextStyle(
              color: Colors.white,
              fontSize: 14,
            ),
          ),
          const SizedBox(height: 8),
          Row(
            children: [
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      '${stats['checked']}/${stats['total']}',
                      style: const TextStyle(
                        color: Colors.white,
                        fontSize: 32,
                        fontWeight: FontWeight.bold,
                      ),
                    ),
                    const Text(
                      '已完成次�?,
                      style: TextStyle(
                        color: Colors.white70,
                        fontSize: 12,
                      ),
                    ),
                  ],
                ),
              ),
              Container(
                width: 80,
                height: 80,
                decoration: BoxDecoration(
                  color: Colors.white20,
                  shape: BoxShape.circle,
                ),
                child: Center(
                  child: Text(
                    '${stats['percentage']}%',
                    style: const TextStyle(
                      color: Colors.white,
                      fontSize: 20,
                      fontWeight: FontWeight.bold,
                    ),
                  ),
                ),
              ),
            ],
          ),
        ],
      ),
    );
  }

  Widget _buildErrorWidget(String error) {
    return Center(
      child: Column(
        mainAxisAlignment: MainAxisAlignment.center,
        children: [
          Icon(Icons.error_outline, size: 64, color: Colors.grey.shade400),
          const SizedBox(height: 16),
          Text(
            '加载失败',
            style: TextStyle(
              fontSize: 16,
              color: Colors.grey.shade600,
            ),
          ),
          const SizedBox(height: 8),
          Text(
            error,
            style: TextStyle(
              fontSize: 12,
              color: Colors.grey.shade400,
            ),
            textAlign: TextAlign.center,
          ),
          const SizedBox(height: 16),
          ElevatedButton(
            onPressed: () {
              ref.read(medicationListProvider.notifier).refresh();
            },
            child: const Text('重试'),
          ),
        ],
      ),
    );
  }

  Widget _buildEmptyWidget() {
    return Center(
      child: Column(
        mainAxisAlignment: MainAxisAlignment.center,
        children: [
          Icon(Icons.medication, size: 64, color: Colors.grey.shade300),
          const SizedBox(height: 16),
          Text(
            '暂无用药提醒',
            style: TextStyle(
              fontSize: 16,
              color: Colors.grey.shade600,
            ),
          ),
          const SizedBox(height: 8),
          Text(
            '点击下方按钮添加您的第一个提�?,
            style: TextStyle(
              fontSize: 12,
              color: Colors.grey.shade400,
            ),
          ),
        ],
      ),
    );
  }

  Widget _buildMedicationList(List medications) {
    return RefreshIndicator(
      onRefresh: () async {
        await ref.read(medicationListProvider.notifier).refresh();
      },
      child: ListView.builder(
        padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 8),
        itemCount: medications.length,
        itemBuilder: (context, index) {
          final medication = medications[index];
          return Padding(
            padding: const EdgeInsets.only(bottom: 12),
            child: MedicationCard(
              medication: medication,
              onTap: () => _navigateToDetail(medication.id),
              onEdit: () => _navigateToForm(medication.id),
              onDelete: () => _confirmDelete(medication),
              onToggle: () {
                ref
                    .read(medicationListProvider.notifier)
                    .toggleMedicationActive(medication.id);
              },
              onCheckIn: () {
                _showCheckInDialog(medication);
              },
            ),
          );
        },
      ),
    );
  }

  void _navigateToForm([String? medicationId]) {
    Navigator.of(context).push(
      MaterialPageRoute(
        builder: (context) => MedicationFormScreen(medicationId: medicationId),
      ),
    ).then((_) {
      ref.read(medicationListProvider.notifier).refresh();
    });
  }

  void _navigateToDetail(String medicationId) {
    Navigator.of(context).push(
      MaterialPageRoute(
        builder: (context) => MedicationDetailScreen(medicationId: medicationId),
      ),
    ).then((_) {
      ref.read(medicationListProvider.notifier).refresh();
    });
  }

  void _confirmDelete(Medication medication) {
    showDialog(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('确认删除'),
        content: Text('确定要删�?${medication.name}"吗？'),
        actions: [
          TextButton(
            onPressed: () => Navigator.of(context).pop(),
            child: const Text('取消'),
          ),
          TextButton(
            onPressed: () async {
              Navigator.of(context).pop();
              await ref
                  .read(medicationListProvider.notifier)
                  .deleteMedication(medication.id);
              if (mounted) {
                ScaffoldMessenger.of(context).showSnackBar(
                  const SnackBar(content: Text('删除成功')),
                );
              }
            },
            child: const Text('删除'),
          ),
        ],
      ),
    );
  }

  void _showCheckInDialog(Medication medication) {
    TextEditingController notesController = TextEditingController();
    
    showDialog(
      context: context,
      builder: (context) => AlertDialog(
        title: Text('打卡 - ${medication.name}'),
        content: TextField(
          controller: notesController,
          decoration: const InputDecoration(
            labelText: '备注（可选）',
            border: OutlineInputBorder(),
          ),
          maxLines: 3,
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.of(context).pop(),
            child: const Text('取消'),
          ),
          ElevatedButton(
            onPressed: () async {
              final notifier = ref.read(medicationActionProvider.notifier);
              final success = await notifier.checkIn(
                CheckInRequest(
                  medicationId: medication.id,
                  notes: notesController.text.isEmpty
                      ? null
                      : notesController.text,
                ),
              );
              if (mounted) {
                Navigator.of(context).pop();
                if (success) {
                  ref.read(medicationListProvider.notifier).refresh();
                  ScaffoldMessenger.of(context).showSnackBar(
                    const SnackBar(content: Text('打卡成功')),
                  );
                } else {
                  ScaffoldMessenger.of(context).showSnackBar(
                    const SnackBar(content: Text('打卡失败')),
                  );
                }
              }
            },
            child: const Text('确认打卡'),
          ),
        ],
      ),
    );
  }
}
