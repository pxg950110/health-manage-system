import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../providers/exam_report_provider.dart';

/// 检查报告详情页�?class ExamReportDetailScreen extends ConsumerWidget {
  final String reportId;
  
  const ExamReportDetailScreen({
    super.key,
    required this.reportId,
  });
  
  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final reportAsync = ref.watch(examReportDetailProvider(reportId));
    
    return Scaffold(
      appBar: AppBar(
        title: const Text('检查报告详�?),
        actions: [
          IconButton(
            icon: const Icon(Icons.download),
            onPressed: () {
              // 下载报告
              _downloadReport(context);
            },
          ),
        ],
      ),
      body: reportAsync.when(
        data: (report) => SingleChildScrollView(
          padding: const EdgeInsets.all(16),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              // 报告信息
              Card(
                child: Padding(
                  padding: const EdgeInsets.all(16),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Row(
                        mainAxisAlignment: MainAxisAlignment.spaceBetween,
                        children: [
                          Row(
                            children: [
                              Icon(
                                _getExamIcon(report.examName),
                                color: Theme.of(context).primaryColor,
                              ),
                              const SizedBox(width: 8),
                              Text(
                                report.examName,
                                style: Theme.of(context).textTheme.titleMedium?.copyWith(
                                      fontWeight: FontWeight.bold,
                                    ),
                              ),
                            ],
                          ),
                          _buildStatusChip(context, report.status),
                        ],
                      ),
                      const SizedBox(height: 16),
                      _buildInfoRow(context, '报告编号', report.id),
                      _buildInfoRow(context, '检查日�?, report.examDate),
                      _buildInfoRow(context, '送检医生', report.doctorName),
                      if (report.institution != null)
                        _buildInfoRow(context, '检查机�?, report.institution!),
                      if (report.examPart != null)
                        _buildInfoRow(context, '检查部�?, report.examPart!),
                      if (report.examEquipment != null)
                        _buildInfoRow(context, '检查设�?, report.examEquipment!),
                    ],
                  ),
                ),
              ),
              
              const SizedBox(height: 16),
              
              // 影像图片
              if (report.imageUrls != null && report.imageUrls!.isNotEmpty) ...[
                Card(
                  child: Padding(
                    padding: const EdgeInsets.all(16),
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Row(
                          mainAxisAlignment: MainAxisAlignment.spaceBetween,
                          children: [
                            Text(
                              '影像图片',
                              style: Theme.of(context).textTheme.titleMedium?.copyWith(
                                    fontWeight: FontWeight.bold,
                                  ),
                            ),
                            Text(
                              '�?{report.imageUrls!.length}�?,
                              style: TextStyle(
                                fontSize: 14,
                                color: Colors.grey.shade600,
                              ),
                            ),
                          ],
                        ),
                        const SizedBox(height: 12),
                        SizedBox(
                          height: 120,
                          child: ListView.builder(
                            scrollDirection: Axis.horizontal,
                            itemCount: report.imageUrls!.length,
                            itemBuilder: (context, index) {
                              return GestureDetector(
                                onTap: () {
                                  // 查看大图
                                  _showImageDialog(context, report.imageUrls![index]);
                                },
                                child: Container(
                                  width: 120,
                                  margin: const EdgeInsets.only(right: 12),
                                  decoration: BoxDecoration(
                                    borderRadius: BorderRadius.circular(8),
                                    border: Border.all(color: Colors.grey.shade300),
                                  ),
                                  child: ClipRRect(
                                    borderRadius: BorderRadius.circular(8),
                                    child: Image.network(
                                      report.imageUrls![index],
                                      fit: BoxFit.cover,
                                      errorBuilder: (context, error, stack) {
                                        return Container(
                                          color: Colors.grey.shade200,
                                          child: const Center(
                                            child: Icon(Icons.broken_image, color: Colors.grey),
                                          ),
                                        );
                                      },
                                    ),
                                  ),
                                ),
                              );
                            },
                          ),
                        ),
                      ],
                    ),
                  ),
                ),
                const SizedBox(height: 16),
              ],
              
              // 检查所�?              Card(
                child: Padding(
                  padding: const EdgeInsets.all(16),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text(
                        '检查所�?,
                        style: Theme.of(context).textTheme.titleMedium?.copyWith(
                              fontWeight: FontWeight.bold,
                            ),
                      ),
                      const SizedBox(height: 8),
                      Text(
                        report.findings,
                        style: const TextStyle(fontSize: 15),
                      ),
                    ],
                  ),
                ),
              ),
              
              // 检查结�?              if (report.conclusion != null && report.conclusion!.isNotEmpty) ...[
                const SizedBox(height: 16),
                Card(
                  child: Padding(
                    padding: const EdgeInsets.all(16),
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Text(
                          '检查结�?,
                          style: Theme.of(context).textTheme.titleMedium?.copyWith(
                                fontWeight: FontWeight.bold,
                              ),
                        ),
                        const SizedBox(height: 8),
                        Container(
                          width: double.infinity,
                          padding: const EdgeInsets.all(12),
                          decoration: BoxDecoration(
                            color: Colors.blue.shade50,
                            borderRadius: BorderRadius.circular(8),
                          ),
                          child: Text(
                            report.conclusion!,
                            style: const TextStyle(fontSize: 15),
                          ),
                        ),
                      ],
                    ),
                  ),
                ),
              ],
              
              const SizedBox(height: 24),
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
                  ref.invalidate(examReportDetailProvider(reportId));
                },
                child: const Text('重试'),
              ),
            ],
          ),
        ),
      ),
    );
  }
  
  /// 获取检查类型图�?  IconData _getExamIcon(String examName) {
    final name = examName.toLowerCase();
    
    if (name.contains('x�?) || name.contains('x�?)) {
      return Icons.image_search;
    } else if (name.contains('ct')) {
      return Icons.scanner;
    } else if (name.contains('mri') || name.contains('磁共�?)) {
      return Icons.view_in_ar;
    } else if (name.contains('超声') || name.contains('b�?)) {
      return Icons.monitor_heart;
    } else if (name.contains('心电�?) || name.contains('ecg')) {
      return Icons.favorite;
    } else if (name.contains('内镜')) {
      return Icons.video_camera_front;
    } else {
      return Icons.description;
    }
  }
  
  /// 构建信息�?  Widget _buildInfoRow(BuildContext context, String label, String value) {
    return Padding(
      padding: const EdgeInsets.symmetric(vertical: 6),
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
          Flexible(
            child: Text(
              value,
              style: const TextStyle(
                fontSize: 14,
                fontWeight: FontWeight.w500,
              ),
              textAlign: TextAlign.right,
            ),
          ),
        ],
      ),
    );
  }
  
  /// 构建状态标�?  Widget _buildStatusChip(BuildContext context, String status) {
    Color statusColor;
    
    switch (status) {
      case '已完�?:
        statusColor = Colors.green;
        break;
      case '待审�?:
        statusColor = Colors.orange;
        break;
      case '进行�?:
        statusColor = Colors.blue;
        break;
      default:
        statusColor = Colors.grey;
    }
    
    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 4),
      decoration: BoxDecoration(
        color: statusColor.withOpacity(0.1),
        borderRadius: BorderRadius.circular(4),
      ),
      child: Text(
        status,
        style: TextStyle(
          fontSize: 12,
          color: statusColor,
          fontWeight: FontWeight.w500,
        ),
      ),
    );
  }
  
  /// 显示图片对话�?  void _showImageDialog(BuildContext context, String imageUrl) {
    showDialog(
      context: context,
      builder: (context) => Dialog(
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            AppBar(
              title: const Text('影像图片'),
              leading: IconButton(
                icon: const Icon(Icons.close),
                onPressed: () => Navigator.pop(context),
              ),
            ),
            InteractiveViewer(
              child: Image.network(
                imageUrl,
                fit: BoxFit.contain,
                errorBuilder: (context, error, stack) {
                  return Container(
                    height: 300,
                    color: Colors.grey.shade200,
                    child: const Center(
                      child: Text('图片加载失败'),
                    ),
                  );
                },
              ),
            ),
          ],
        ),
      ),
    );
  }
  
  /// 下载报告
  void _downloadReport(BuildContext context) {
    ScaffoldMessenger.of(context).showSnackBar(
      const SnackBar(content: Text('下载功能开发中...')),
    );
  }
}
