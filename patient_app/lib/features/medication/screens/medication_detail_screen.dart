import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../models/medication.dart';
import '../models/check_in_request.dart';
import '../providers/medication_provider.dart';

/// 用药提醒详情屏幕
class MedicationDetailScreen extends ConsumerWidget {
  final String medicationId;

  const MedicationDetailScreen({super.key, required this.medicationId});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final medicationAsync = ref.watch(medicationDetailProvider(medicationId));

    return Scaffold(
      appBar: AppBar(
        title: const Text('用药提醒详情'),
        elevation: 0,
        actions: [
          IconButton(
            icon: const Icon(Icons.edit),
            onPressed: () => _navigateToEdit(context, medicationId),
          ),
        ],
      ),
      body: medicationAsync.when(
        data: (medication) {
          if (medication == null) {
            return const Center(child: Text('未找到用药提�?));
          }
          return _buildDetailBody(context, ref, medication);
        },
        loading: () => const Center(child: CircularProgressIndicator()),
        error: (error, stack) => Center(
          child: Column(
            mainAxisAlignment: MainAxisAlignment.center,
            children: [
              const Icon(Icons.error_outline, size: 64, color: Colors.red),
              const SizedBox(height: 16),
              Text(
                '加载失败',
                style: TextStyle(
                  fontSize: 16,
                  color: Colors.grey.shade600,
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }

  Widget _buildDetailBody(
      BuildContext context, WidgetRef ref, Medication medication) {
    return SingleChildScrollView(
      padding: const EdgeInsets.all(16),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          // 状态卡�?          _buildStatusCard(medication),
          const SizedBox(height: 24),

          // 基本信息
          _buildInfoCard(medication),
          const SizedBox(height: 24),

          // 提醒时间
          _buildReminderTimesCard(medication),
          const SizedBox(height: 24),

          // 打卡记录
          _buildCheckInRecordsCard(medication),
          const SizedBox(height: 24),

          // 备注信息
          if (medication.notes != null && medication.notes!.isNotEmpty)
            _buildNotesCard(medication),
          const SizedBox(height: 32),

          // 打卡按钮
          if (!medication.isCheckedToday(DateTime.now()))
            _buildCheckInButton(context, ref, medication)
          else
            _buildCheckedInCard(),
        ],
      ),
    );
  }

  Widget _buildStatusCard(Medication medication) {
    final isActive = medication.isActive;
    return Container(
      width: double.infinity,
      padding: const EdgeInsets.all(20),
      decoration: BoxDecoration(
        gradient: LinearGradient(
          colors: isActive
              ? [Colors.green.shade400, Colors.green.shade600]
              : [Colors.grey.shade400, Colors.grey.shade600],
          begin: Alignment.topLeft,
          end: Alignment.bottomRight,
        ),
        borderRadius: BorderRadius.circular(16),
      ),
      child: Row(
        children: [
          Icon(
            isActive ? Icons.notifications_active : Icons.notifications_off,
            color: Colors.white,
            size: 48,
          ),
          const SizedBox(width: 16),
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(
                  medication.name,
                  style: const TextStyle(
                    color: Colors.white,
                    fontSize: 24,
                    fontWeight: FontWeight.bold,
                  ),
                ),
                const SizedBox(height: 4),
                Text(
                  isActive ? '提醒已启�? : '提醒已停�?,
                  style: const TextStyle(
                    color: Colors.white70,
                    fontSize: 14,
                  ),
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }

  Widget _buildInfoCard(Medication medication) {
    return Card(
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            const Text(
              '基本信息',
              style: TextStyle(
                fontSize: 18,
                fontWeight: FontWeight.bold,
              ),
            ),
            const SizedBox(height: 16),
            _buildInfoRow('剂量', medication.dosage),
            const Divider(),
            _buildInfoRow('频率', medication.frequencyText),
            const Divider(),
            _buildInfoRow(
                '开始日�?,
                '${medication.startDate.year}-${medication.startDate.month.toString().padLeft(2, '0')}-${medication.startDate.day.toString().padLeft(2, '0')}'),
            if (medication.endDate != null) ...[
              const Divider(),
              _buildInfoRow(
                  '结束日期',
                  '${medication.endDate!.year}-${medication.endDate!.month.toString().padLeft(2, '0')}-${medication.endDate!.day.toString().padLeft(2, '0')}'),
            ],
          ],
        ),
      ),
    );
  }

  Widget _buildReminderTimesCard(Medication medication) {
    return Card(
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            const Text(
              '提醒时间',
              style: TextStyle(
                fontSize: 18,
                fontWeight: FontWeight.bold,
              ),
            ),
            const SizedBox(height: 16),
            Wrap(
              spacing: 8,
              runSpacing: 8,
              children: medication.reminderTimes.map((time) {
                return Chip(
                  avatar: const Icon(Icons.access_time, size: 18),
                  label: Text(time.formatted),
                  backgroundColor: Colors.blue.shade50,
                );
              }).toList(),
            ),
            const SizedBox(height: 16),
            const Text(
              '下次提醒',
              style: TextStyle(
                fontSize: 14,
                color: Colors.grey,
              ),
            ),
            const SizedBox(height: 4),
            Text(
              medication.nextReminderTime,
              style: const TextStyle(
                fontSize: 20,
                fontWeight: FontWeight.bold,
                color: Colors.blue,
              ),
            ),
          ],
        ),
      ),
    );
  }

  Widget _buildCheckInRecordsCard(Medication medication) {
    final records = medication.checkInRecords.take(10).toList();
    return Card(
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text(
              '打卡记录 (${medication.checkInRecords.length})',
              style: const TextStyle(
                fontSize: 18,
                fontWeight: FontWeight.bold,
              ),
            ),
            if (records.isEmpty) ...[
              const SizedBox(height: 16),
              Center(
                child: Text(
                  '暂无打卡记录',
                  style: TextStyle(color: Colors.grey.shade500),
                ),
              ),
            ] else ...[
              const SizedBox(height: 16),
              ...records.map((record) {
                return Padding(
                  padding: const EdgeInsets.only(bottom: 12),
                  child: Row(
                    children: [
                      const Icon(Icons.check_circle,
                          color: Colors.green, size: 20),
                      const SizedBox(width: 12),
                      Expanded(
                        child: Column(
                          crossAxisAlignment: CrossAxisAlignment.start,
                          children: [
                            Text(
                              _formatDate(record.checkedAt),
                              style: const TextStyle(
                                fontWeight: FontWeight.w500,
                              ),
                            ),
                            if (record.notes != null && record.notes!.isNotEmpty)
                              Text(
                                record.notes!,
                                style: TextStyle(
                                  fontSize: 12,
                                  color: Colors.grey.shade600,
                                ),
                              ),
                          ],
                        ),
                      ),
                      Text(
                        _formatTime(record.checkedAt),
                        style: TextStyle(
                          fontSize: 12,
                          color: Colors.grey.shade500,
                        ),
                      ),
                    ],
                  ),
                );
              }).toList(),
            ],
          ],
        ),
      ),
    );
  }

  Widget _buildNotesCard(Medication medication) {
    return Card(
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            const Text(
              '备注',
              style: TextStyle(
                fontSize: 18,
                fontWeight: FontWeight.bold,
              ),
            ),
            const SizedBox(height: 12),
            Text(
              medication.notes!,
              style: TextStyle(
                fontSize: 14,
                color: Colors.grey.shade700,
                height: 1.5,
              ),
            ),
          ],
        ),
      ),
    );
  }

  Widget _buildCheckInButton(
      BuildContext context, WidgetRef ref, Medication medication) {
    return SizedBox(
      width: double.infinity,
      child: ElevatedButton.icon(
        onPressed: () => _showCheckInDialog(context, ref, medication),
        icon: const Icon(Icons.check_circle),
        label: const Text('立即打卡'),
        style: ElevatedButton.styleFrom(
          padding: const EdgeInsets.symmetric(vertical: 16),
          backgroundColor: Colors.green,
          foregroundColor: Colors.white,
          shape: RoundedRectangleBorder(
            borderRadius: BorderRadius.circular(8),
          ),
        ),
      ),
    );
  }

  Widget _buildCheckedInCard() {
    return Container(
      width: double.infinity,
      padding: const EdgeInsets.all(20),
      decoration: BoxDecoration(
        color: Colors.green.shade50,
        borderRadius: BorderRadius.circular(12),
        border: Border.all(color: Colors.green.shade300),
      ),
      child: const Row(
        mainAxisAlignment: MainAxisAlignment.center,
        children: [
          Icon(Icons.check_circle, color: Colors.green, size: 32),
          SizedBox(width: 12),
          Text(
            '今日已打�?,
            style: TextStyle(
              fontSize: 18,
              fontWeight: FontWeight.bold,
              color: Colors.green,
            ),
          ),
        ],
      ),
    );
  }

  Widget _buildInfoRow(String label, String value) {
    return Padding(
      padding: const EdgeInsets.symmetric(vertical: 4),
      child: Row(
        mainAxisAlignment: MainAxisAlignment.spaceBetween,
        children: [
          Text(
            label,
            style: TextStyle(
              fontSize: 14,
              color: Colors.grey.shade600,
            ),
          ),
          Text(
            value,
            style: const TextStyle(
              fontSize: 14,
              fontWeight: FontWeight.w500,
            ),
          ),
        ],
      ),
    );
  }

  String _formatDate(DateTime date) {
    return '${date.year}-${date.month.toString().padLeft(2, '0')}-${date.day.toString().padLeft(2, '0')}';
  }

  String _formatTime(DateTime date) {
    return '${date.hour.toString().padLeft(2, '0')}:${date.minute.toString().padLeft(2, '0')}';
  }

  void _navigateToEdit(BuildContext context, String medicationId) {
    Navigator.of(context).push(
      MaterialPageRoute(
        builder: (context) => MedicationFormScreen(medicationId: medicationId),
      ),
    ).then((_) {
      // 刷新数据
      ref.invalidate(medicationDetailProvider(medicationId));
    });
  }

  void _showCheckInDialog(
      BuildContext context, WidgetRef ref, Medication medication) {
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
                  ScaffoldMessenger.of(context).showSnackBar(
                    const SnackBar(
                      content: Text('打卡成功'),
                      backgroundColor: Colors.green,
                    ),
                  );
                  ref.invalidate(medicationDetailProvider(medicationId));
                } else {
                  ScaffoldMessenger.of(context).showSnackBar(
                    const SnackBar(
                      content: Text('打卡失败'),
                      backgroundColor: Colors.red,
                    ),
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
