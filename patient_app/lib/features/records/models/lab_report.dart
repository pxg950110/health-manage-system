import 'package:freezed_annotation/freezed_annotation.dart';

part 'lab_report.freezed.dart';
part 'lab_report.g.dart';

/// 检验报告模型
@freezed
class LabReport with _$LabReport {
  const factory LabReport({
    /// 报告ID
    required String id,
    
    /// 患者ID
    @JsonKey(name: 'patient_id') required String patientId,
    
    /// 检验项目名称
    @JsonKey(name: 'test_name') required String testName,
    
    /// 检验日期
    @JsonKey(name: 'test_date') required String testDate,
    
    /// 送检医生
    @JsonKey(name: 'doctor_name') required String doctorName,
    
    /// 报告状态
    required String status,
    
    /// 检验项目列表
    required List<LabTestItem> items,
    
    /// 检验结论
    String? conclusion,
    
    /// 检验机构
    String? institution,
    
    /// 标本类型
    @JsonKey(name: 'specimen_type') String? specimenType,
    
    /// 创建时间
    @JsonKey(name: 'created_at') DateTime? createdAt,
    
    /// 更新时间
    @JsonKey(name: 'updated_at') DateTime? updatedAt,
  }) = _LabReport;

  factory LabReport.fromJson(Map<String, dynamic> json) =>
      _$LabReportFromJson(json);
}

/// 检验项目模型
@freezed
class LabTestItem with _$LabTestItem {
  const factory LabTestItem({
    /// 项目ID
    required String id,
    
    /// 项目名称
    required String name,
    
    /// 检验结果值
    required String value,
    
    /// 单位
    required String unit,
    
    /// 参考范围
    @JsonKey(name: 'reference_range') required String referenceRange,
    
    /// 是否异常
    @JsonKey(name: 'is_abnormal') @Default(false) bool isAbnormal,
    
    /// 异常标记（↑/↓）
    String? abnormalFlag,
    
    /// 备注
    String? notes,
  }) = _LabTestItem;

  factory LabTestItem.fromJson(Map<String, dynamic> json) =>
      _$LabTestItemFromJson(json);
}
