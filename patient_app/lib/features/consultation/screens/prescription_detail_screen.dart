import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../providers/prescription_provider.dart';

class PrescriptionDetailScreen extends ConsumerWidget {
  final String prescriptionId;
  
  const PrescriptionDetailScreen({
    super.key,
    required this.prescriptionId,
  });
  
  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final prescriptionAsync = ref.watch(prescriptionProvider(prescriptionId));
    
    return Scaffold(
      appBar: AppBar(
        title: const Text('电子处方'),
        actions: [
          IconButton(
            icon: const Icon(Icons.download),
            onPressed: () {
              _downloadPrescription(context);
            },
          ),
          IconButton(
            icon: const Icon(Icons.share),
            onPressed: () {
              _sharePrescription(context);
            },
          ),
        ],
      ),
      body: prescriptionAsync.when(
        data: (prescription) => SingleChildScrollView(
          padding: const EdgeInsets.all(16),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              // 处方头部
              Card(
                child: Padding(
                  padding: const EdgeInsets.all(16),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Row(
                        children: [
                          Icon(Icons.description, color: Theme.of(context).primaryColor),
                          const SizedBox(width: 8),
                          Text(
                            '电子处方',
                            style: TextStyle(
                              fontSize: 18,
                              fontWeight: FontWeight.bold,
                              color: Theme.of(context).primaryColor,
                            ),
                          ),
                        ],
                      ),
                      const Divider(height: 24),
                      _buildInfoRow('处方编号', prescription.id),
                      const SizedBox(height: 8),
                      _buildInfoRow('开具时间', _formatDateTime(prescription.createdAt)),
                      const SizedBox(height: 8),
                      _buildInfoRow('医生', prescription.doctorName),
                      const SizedBox(height: 8),
                      _buildInfoRow('患者', prescription.patientName),
                      if (prescription.validUntil != null) ...[
                        const SizedBox(height: 8),
                        _buildInfoRow('有效期至', _formatDateTime(prescription.validUntil!)),
                      ],
                    ],
                  ),
                ),
              ),
              
              const SizedBox(height: 16),
              
              // 诊断信息
              const Text(
                '诊断信息',
                style: TextStyle(
                  fontSize: 16,
                  fontWeight: FontWeight.bold,
                ),
              ),
              const SizedBox(height: 8),
              Card(
                child: Padding(
                  padding: const EdgeInsets.all(16),
                  child: Text(
                    prescription.diagnosis,
                    style: const TextStyle(fontSize: 14),
                  ),
                ),
              ),
              
              const SizedBox(height: 16),
              
              // 用药清单
              const Text(
                '用药清单',
                style: TextStyle(
                  fontSize: 16,
                  fontWeight: FontWeight.bold,
                ),
              ),
              const SizedBox(height: 8),
              ...prescription.medicines.asMap().entries.map((entry) {
                final index = entry.key;
                final medicine = entry.value;
                return Card(
                  child: Padding(
                    padding: const EdgeInsets.all(16),
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Row(
                          children: [
                            Container(
                              padding: const EdgeInsets.symmetric(
                                horizontal: 8,
                                vertical: 4,
                              ),
                              decoration: BoxDecoration(
                                color: Theme.of(context).primaryColor.withOpacity(0.1),
                                borderRadius: BorderRadius.circular(4),
                              ),
                              child: Text(
                                '${index + 1}',
                                style: TextStyle(
                                  color: Theme.of(context).primaryColor,
                                  fontWeight: FontWeight.bold,
                                ),
                              ),
                            ),
                            const SizedBox(width: 12),
                            Expanded(
                              child: Text(
                                medicine.name,
                                style: const TextStyle(
                                  fontSize: 16,
                                  fontWeight: FontWeight.bold,
                                ),
                              ),
                            ),
                            Text(
                              'x${medicine.quantity}',
                              style: const TextStyle(
                                fontSize: 14,
                                color: Colors.grey,
                              ),
                            ),
                          ],
                        ),
                        const SizedBox(height: 12),
                        _buildMedicineInfo('剂量', medicine.dosage),
                        const SizedBox(height: 4),
                        _buildMedicineInfo('频次', medicine.frequency),
                        if (medicine.usage != null) ...[
                          const SizedBox(height: 4),
                          _buildMedicineInfo('用法', medicine.usage!),
                        ],
                      ],
                    ),
                  ),
                );
              }),
              
              const SizedBox(height: 16),
              
              // 医嘱
              const Text(
                '医嘱',
                style: TextStyle(
                  fontSize: 16,
                  fontWeight: FontWeight.bold,
                ),
              ),
              const SizedBox(height: 8),
              Card(
                child: Padding(
                  padding: const EdgeInsets.all(16),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Row(
                        children: [
                          Icon(Icons.info_outline, color: Colors.orange, size: 20),
                          const SizedBox(width: 8),
                          Expanded(
                            child: Text(
                              prescription.advice,
                              style: const TextStyle(fontSize: 14),
                            ),
                          ),
                        ],
                      ),
                    ],
                  ),
                ),
              ),
              
              const SizedBox(height: 24),
              
              // 温馨提示
              Container(
                padding: const EdgeInsets.all(16),
                decoration: BoxDecoration(
                  color: Colors.blue.shade50,
                  borderRadius: BorderRadius.circular(8),
                ),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Row(
                      children: [
                        Icon(Icons.tips_and_updates, color: Colors.blue, size: 20),
                        const SizedBox(width: 8),
                        Text(
                          '温馨提示',
                          style: TextStyle(
                            fontSize: 14,
                            fontWeight: FontWeight.bold,
                            color: Colors.blue,
                          ),
                        ),
                      ],
                    ),
                    const SizedBox(height: 8),
                    Text(
                      '1. 请按医嘱用药，不要自行调整剂量\n'
                      '2. 如有不良反应，请立即停药并就医\n'
                      '3. 处方有效期内可到药房取药\n'
                      '4. 如有疑问请咨询医生',
                      style: TextStyle(
                        fontSize: 12,
                        color: Colors.blue.shade700,
                      ),
                    ),
                  ],
                ),
              ),
            ],
          ),
        ),
        loading: () => const Center(
          child: CircularProgressIndicator(),
        ),
        error: (error, stack) => Center(
          child: Column(
            mainAxisAlignment: MainAxisAlignment.center,
            children: [
              const Icon(Icons.error_outline, size: 48, color: Colors.grey),
              const SizedBox(height: 16),
              Text('加载失败: $error'),
              const SizedBox(height: 16),
              ElevatedButton(
                onPressed: () {
                  ref.invalidate(prescriptionProvider(prescriptionId));
                },
                child: const Text('重试'),
              ),
            ],
          ),
        ),
      ),
    );
  }
  
  Widget _buildInfoRow(String label, String value) {
    return Row(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        SizedBox(
          width: 80,
          child: Text(
            '$label:',
            style: const TextStyle(
              fontSize: 14,
              color: Colors.grey,
            ),
          ),
        ),
        Expanded(
          child: Text(
            value,
            style: const TextStyle(fontSize: 14),
          ),
        ),
      ],
    );
  }
  
  Widget _buildMedicineInfo(String label, String value) {
    return Row(
      children: [
        Text(
          '$label: ',
          style: const TextStyle(
            fontSize: 13,
            color: Colors.grey,
          ),
        ),
        Text(
          value,
          style: const TextStyle(fontSize: 13),
        ),
      ],
    );
  }
  
  String _formatDateTime(DateTime dateTime) {
    return '${dateTime.year}-${dateTime.month.toString().padLeft(2, '0')}-${dateTime.day.toString().padLeft(2, '0')} '
           '${dateTime.hour.toString().padLeft(2, '0')}:${dateTime.minute.toString().padLeft(2, '0')}';
  }
  
  void _downloadPrescription(BuildContext context) {
    // TODO: 实现下载处方功能
    ScaffoldMessenger.of(context).showSnackBar(
      const SnackBar(content: Text('处方下载功能开发中')),
    );
  }
  
  void _sharePrescription(BuildContext context) {
    // TODO: 实现分享处方功能
    ScaffoldMessenger.of(context).showSnackBar(
      const SnackBar(content: Text('处方分享功能开发中')),
    );
  }
}
