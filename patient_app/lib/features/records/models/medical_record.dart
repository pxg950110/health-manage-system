import 'package:freezed_annotation/freezed_annotation.dart';

part 'medical_record.freezed.dart';
part 'medical_record.g.dart';

/// 病历记录模型
@freezed
class MedicalRecord with _$MedicalRecord {
  const factory MedicalRecord({
    /// 病历ID
    required String id,
    
    /// 患者ID
    @JsonKey(name: 'patient_id') required String patientId,
    
    /// 就诊日期
    @JsonKey(name: 'visit_date') required String visitDate,
    
    /// 就诊科室
    required String department,
    
    /// 就诊医生
    @JsonKey(name: 'doctor_name') required String doctorName,
    
    /// 就诊类型（门�?住院/急诊�?    @JsonKey(name: 'visit_type') required String visitType,
    
    /// 医院名称
    @JsonKey(name: 'hospital_name') required String hospitalName,
    
    /// 主诉
    @JsonKey(name: 'chief_complaint') required String chiefComplaint,
    
    /// 现病�?    @JsonKey(name: 'present_illness') required String presentIllness,
    
    /// 既往�?    @JsonKey(name: 'past_history') String? pastHistory,
    
    /// 诊断列表
    required List<String> diagnoses,
    
    /// 处方信息
    Prescription? prescription,
    
    /// 备注
    String? notes,
    
    /// 创建时间
    @JsonKey(name: 'created_at') DateTime? createdAt,
    
    /// 更新时间
    @JsonKey(name: 'updated_at') DateTime? updatedAt,
  }) = _MedicalRecord;

  factory MedicalRecord.fromJson(Map<String, dynamic> json) =>
      _$MedicalRecordFromJson(json);
}

/// 处方模型
@freezed
class Prescription with _$Prescription {
  const factory Prescription({
    /// 处方ID
    required String id,
    
    /// 药品列表
    required List<Medicine> medicines,
    
    /// 医嘱
    String? advice,
    
    /// 开方日�?    @JsonKey(name: 'prescribed_date') String? prescribedDate,
  }) = _Prescription;

  factory Prescription.fromJson(Map<String, dynamic> json) =>
      _$PrescriptionFromJson(json);
}

/// 药品模型
@freezed
class Medicine with _$Medicine {
  const factory Medicine({
    /// 药品ID
    required String id,
    
    /// 药品名称
    required String name,
    
    /// 规格
    String? specification,
    
    /// 用量
    required String dosage,
    
    /// 用法
    String? usage,
    
    /// 频次
    required String frequency,
    
    /// 数量
    required int quantity,
    
    /// 单价
    double? price,
    
    /// 备注
    String? notes,
  }) = _Medicine;

  factory Medicine.fromJson(Map<String, dynamic> json) =>
      _$MedicineFromJson(json);
}
