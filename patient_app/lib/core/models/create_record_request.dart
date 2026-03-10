/// 创建健康记录请求
class CreateRecordRequest {
  final String type;
  final String value;
  final String? notes;
  final DateTime recordedAt;

  const CreateRecordRequest({
    required this.type,
    required this.value,
    this.notes,
    required this.recordedAt,
  });

  Map<String, dynamic> toJson() {
    return {
      'type': type,
      'value': value,
      'notes': notes,
      'recordedAt': recordedAt.toIso8601String(),
    };
  }

  factory CreateRecordRequest.fromJson(Map<String, dynamic> json) {
    return CreateRecordRequest(
      type: json['type'] as String? ?? '',
      value: json['value'] as String? ?? '',
      notes: json['notes'] as String?,
      recordedAt: json['recordedAt'] != null
          ? DateTime.parse(json['recordedAt'] as String)
          : DateTime.now(),
    );
  }
}

/// 更新健康记录请求
class UpdateRecordRequest {
  final String? value;
  final String? notes;
  final DateTime? recordedAt;

  const UpdateRecordRequest({
    this.value,
    this.notes,
    this.recordedAt,
  });

  Map<String, dynamic> toJson() {
    return {
      if (value != null) 'value': value,
      if (notes != null) 'notes': notes,
      if (recordedAt != null) 'recordedAt': recordedAt!.toIso8601String(),
    };
  }
}
