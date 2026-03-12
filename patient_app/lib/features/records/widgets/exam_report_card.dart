import 'package:flutter/material.dart';
import '../models/exam_report.dart';

/// 检查报告卡片组�?class ExamReportCard extends StatelessWidget {
  final ExamReport report;
  final VoidCallback? onTap;
  
  const ExamReportCard({
    super.key,
    required this.report,
    this.onTap,
  });
  
  @override
  Widget build(BuildContext context) {
    return Card(
      margin: const EdgeInsets.only(bottom: 12),
      child: InkWell(
        onTap: onTap,
        borderRadius: BorderRadius.circular(12),
        child: Padding(
          padding: const EdgeInsets.all(16),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              // 顶部：检查项目和状�?              Row(
                mainAxisAlignment: MainAxisAlignment.spaceBetween,
                children: [
                  Expanded(
                    child: Row(
                      children: [
                        Icon(
                          _getExamIcon(),
                          size: 20,
                          color: Theme.of(context).primaryColor,
                        ),
                        const SizedBox(width: 8),
                        Expanded(
                          child: Text(
                            report.examName,
                            style: const TextStyle(
                              fontSize: 16,
                              fontWeight: FontWeight.w500,
                            ),
                            maxLines: 1,
                            overflow: TextOverflow.ellipsis,
                          ),
                        ),
                      ],
                    ),
                  ),
                  _buildStatusChip(context),
                ],
              ),
              
              const SizedBox(height: 12),
              
              // 检查日期和医生
              Row(
                children: [
                  Icon(
                    Icons.calendar_today,
                    size: 16,
                    color: Colors.grey.shade600,
                  ),
                  const SizedBox(width: 4),
                  Text(
                    report.examDate,
                    style: TextStyle(
                      fontSize: 14,
                      color: Colors.grey.shade700,
                    ),
                  ),
                  const SizedBox(width: 16),
                  Icon(
                    Icons.person,
                    size: 16,
                    color: Colors.grey.shade600,
                  ),
                  const SizedBox(width: 4),
                  Expanded(
                    child: Text(
                      report.doctorName,
                      style: TextStyle(
                        fontSize: 14,
                        color: Colors.grey.shade700,
                      ),
                      maxLines: 1,
                      overflow: TextOverflow.ellipsis,
                    ),
                  ),
                ],
              ),
              
              // 检查部�?              if (report.examPart != null && report.examPart!.isNotEmpty) ...[
                const SizedBox(height: 8),
                Row(
                  children: [
                    Icon(
                      Icons.location_on,
                      size: 16,
                      color: Colors.grey.shade600,
                    ),
                    const SizedBox(width: 4),
                    Text(
                      report.examPart!,
                      style: TextStyle(
                        fontSize: 14,
                        color: Colors.grey.shade700,
                      ),
                    ),
                  ],
                ),
              ],
              
              // 影像数量
              if (report.imageUrls != null && report.imageUrls!.isNotEmpty) ...[
                const SizedBox(height: 8),
                Row(
                  children: [
                    Icon(
                      Icons.image,
                      size: 16,
                      color: Theme.of(context).colorScheme.secondary,
                    ),
                    const SizedBox(width: 4),
                    Text(
                      '${report.imageUrls!.length}张影�?,
                      style: TextStyle(
                        fontSize: 12,
                        color: Theme.of(context).colorScheme.secondary,
                      ),
                    ),
                  ],
                ),
              ],
              
              // 检查结�?              if (report.conclusion != null && report.conclusion!.isNotEmpty) ...[
                const Divider(height: 16),
                Row(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      '结论�?,
                      style: TextStyle(
                        fontSize: 13,
                        color: Colors.grey.shade600,
                      ),
                    ),
                    Expanded(
                      child: Text(
                        report.conclusion!,
                        style: const TextStyle(
                          fontSize: 13,
                          fontWeight: FontWeight.w500,
                        ),
                        maxLines: 2,
                        overflow: TextOverflow.ellipsis,
                      ),
                    ),
                  ],
                ),
              ],
            ],
          ),
        ),
      ),
    );
  }
  
  /// 获取检查类型图�?  IconData _getExamIcon() {
    final examName = report.examName.toLowerCase();
    
    if (examName.contains('x�?) || examName.contains('x�?)) {
      return Icons.image_search;
    } else if (examName.contains('ct')) {
      return Icons.scanner;
    } else if (examName.contains('mri') || examName.contains('磁共�?)) {
      return Icons.view_in_ar;
    } else if (examName.contains('超声') || examName.contains('b�?)) {
      return Icons.monitor_heart;
    } else if (examName.contains('心电�?) || examName.contains('ecg')) {
      return Icons.favorite;
    } else if (examName.contains('内镜')) {
      return Icons.video_camera_front;
    } else {
      return Icons.description;
    }
  }
  
  /// 构建状态标�?  Widget _buildStatusChip(BuildContext context) {
    Color statusColor;
    String statusText;
    
    switch (report.status) {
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
    
    statusText = report.status;
    
    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 4),
      decoration: BoxDecoration(
        color: statusColor.withOpacity(0.1),
        borderRadius: BorderRadius.circular(4),
      ),
      child: Text(
        statusText,
        style: TextStyle(
          fontSize: 12,
          color: statusColor,
          fontWeight: FontWeight.w500,
        ),
      ),
    );
  }
}
