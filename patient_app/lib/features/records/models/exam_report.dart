import 'package:freezed_annotation/freezed_annotation.dart';

part 'exam_report.freezed.dart';
part 'exam_report.g.dart';

/// 检查报告模型
@freezed
class ExamReport with _$ExamReport {
  const factory ExamReport({
    /// 报告ID
    required String id,
    
    /// 患者ID
    @JsonKey(name: 'patient_id') required String patientId,
    
    /// 检查项目名称
    @JsonKey(name: 'exam_name') required String examName,
    
    /// 检查日期
    @JsonKey(name: 'exam_date') required String examDate,
    
    /// 送检医生
    @JsonKey(name: 'doctor_name') required String doctorName,
    
    /// 报告状态
    required String status,
    
    /// 检查所见
    required String findings,
    
    /// 检查结论
    String? conclusion,
    
    /// 检查机构
    String? institution,
    
    /// 检查部位
    @JsonKey(name: 'exam_part') String? examPart,
    
    /// 检查设备
    @JsonKey(name: 'exam_equipment') String? examEquipment,
    
    /// 影像图片URL列表
    @JsonKey(name: 'image_urls') List<String>? imageUrls,
    
    /// 创建时间
    @JsonKey(name: 'created_at') DateTime? createdAt,
    
    /// 更新时间
    @JsonKey(name: 'updated_at') DateTime? updatedAt,
  }) = _ExamReport;

  factory ExamReport.fromJson(Map<String, dynamic> json) =>
      _$ExamReportFromJson(json);
}

/// 检查报告类型枚举
enum ExamReportType {
  /// X光
  xray,
  
  /// CT
  ct,
  
  /// MRI
  mri,
  
  /// 超声
  ultrasound,
  
  /// 心电图
  ecg,
  
  /// 内镜
  endoscopy,
  
  /// 其他
  other,
}

extension ExamReportTypeExtension on ExamReportType {
  String get displayName {
    switch (this) {
      case ExamReportType.xray:
        return 'X光';
      case ExamReportType.ct:
        return 'CT';
      case ExamReportType.mri:
        return 'MRI';
      case ExamReportType.ultrasound:
        return '超声';
      case ExamReportType.ecg:
        return '心电图';
      case ExamReportType.endoscopy:
        return '内镜';
      case ExamReportType.other:
        return '其他';
    }
  }
}
