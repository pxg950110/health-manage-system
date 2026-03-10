import 'package:flutter/material.dart';
import '../models/lab_report.dart';

/// 检验报告卡片组件
class LabReportCard extends StatelessWidget {
  final LabReport report;
  final VoidCallback? onTap;
  
  const LabReportCard({
    super.key,
    required this.report,
    this.onTap,
  });
  
  @override
  Widget build(BuildContext context) {
    // 统计异常项目数
    final abnormalCount = report.items.where((item) => item.isAbnormal).length;
    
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
              // 顶部：检验项目和状态
              Row(
                mainAxisAlignment: MainAxisAlignment.spaceBetween,
                children: [
                  Expanded(
                    child: Text(
                      report.testName,
                      style: const TextStyle(
                        fontSize: 16,
                        fontWeight: FontWeight.w500,
                      ),
                      maxLines: 1,
                      overflow: TextOverflow.ellipsis,
                    ),
                  ),
                  _buildStatusChip(context),
                ],
              ),
              
              const SizedBox(height: 12),
              
              // 检验日期和医生
              Row(
                children: [
                  Icon(
                    Icons.calendar_today,
                    size: 16,
                    color: Colors.grey.shade600,
                  ),
                  const SizedBox(width: 4),
                  Text(
                    report.testDate,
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
              
              const SizedBox(height: 8),
              
              // 检验项目数和异常数
              Row(
                children: [
                  _buildInfoChip(
                    context,
                    '共${report.items.length}项',
                    Icons.list_alt,
                    Colors.blue,
                  ),
                  const SizedBox(width: 12),
                  if (abnormalCount > 0)
                    _buildInfoChip(
                      context,
                      '异常$abnormalCount项',
                      Icons.warning,
                      Colors.red,
                    ),
                ],
              ),
              
              // 简要结论
              if (report.conclusion != null && report.conclusion!.isNotEmpty) ...[
                const Divider(height: 16),
                Text(
                  report.conclusion!,
                  style: TextStyle(
                    fontSize: 13,
                    color: Colors.grey.shade700,
                  ),
                  maxLines: 2,
                  overflow: TextOverflow.ellipsis,
                ),
              ],
            ],
          ),
        ),
      ),
    );
  }
  
  /// 构建状态标签
  Widget _buildStatusChip(BuildContext context) {
    Color statusColor;
    String statusText;
    
    switch (report.status) {
      case '已完成':
        statusColor = Colors.green;
        break;
      case '待审核':
        statusColor = Colors.orange;
        break;
      case '进行中':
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
  
  /// 构建信息标签
  Widget _buildInfoChip(
    BuildContext context,
    String text,
    IconData icon,
    Color color,
  ) {
    return Row(
      mainAxisSize: MainAxisSize.min,
      children: [
        Icon(icon, size: 14, color: color),
        const SizedBox(width: 4),
        Text(
          text,
          style: TextStyle(
            fontSize: 12,
            color: color,
            fontWeight: FontWeight.w500,
          ),
        ),
      ],
    );
  }
}
