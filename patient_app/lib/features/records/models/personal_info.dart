import 'package:freezed_annotation/freezed_annotation.dart';

part 'personal_info.freezed.dart';
part 'personal_info.g.dart';

/// 个人信息模型
@freezed
class PersonalInfo with _$PersonalInfo {
  const factory PersonalInfo({
    /// 用户ID
    required String id,
    
    /// 头像URL
    String? avatar,
    
    /// 姓名
    required String name,
    
    /// 性别
    required String gender,
    
    /// 出生日期
    required String birthDate,
    
    /// 身份证号
    required String idCard,
    
    /// 联系电话
    required String phone,
    
    /// 家庭住址
    String? address,
    
    /// 血�?    String? bloodType,
    
    /// 身高(cm)
    double? height,
    
    /// 体重(kg)
    double? weight,
    
    /// 过敏�?    String? allergyHistory,
    
    /// 既往病史
    String? medicalHistory,
    
    /// 紧急联系人
    String? emergencyContact,
    
    /// 紧急联系电�?    String? emergencyPhone,
    
    /// 创建时间
    @JsonKey(name: 'created_at') DateTime? createdAt,
    
    /// 更新时间
    @JsonKey(name: 'updated_at') DateTime? updatedAt,
  }) = _PersonalInfo;

  factory PersonalInfo.fromJson(Map<String, dynamic> json) =>
      _$PersonalInfoFromJson(json);
}
