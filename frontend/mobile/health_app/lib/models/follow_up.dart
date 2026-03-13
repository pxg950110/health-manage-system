class FollowUp {
  final String id;
  final String patientId;
  final String patientName;
  final String type; // phone, video, home, outpatient
  final String planName;
  final DateTime planTime;
  final String status; // pending, completed, missed
  final DateTime? completedTime;
  final Map<String, dynamic>? data;
  final String? notes;
  final DateTime createdAt;

  FollowUp({
    required this.id,
    required this.patientId,
    required this.patientName,
    required this.type,
    required this.planName,
    required this.planTime,
    this.status = 'pending',
    this.completedTime,
    this.data,
    this.notes,
    required this.createdAt,
  });

  // 随访类型文本
  String get typeText {
    const map = {
      'phone': '电话随访',
      'video': '视频随访',
      'home': '家庭随访',
      'outpatient': '门诊随访',
    };
    return map[type] ?? type;
  }

  // 状态文本
  String get statusText {
    const map = {
      'pending': '待执行',
      'completed': '已完成',
      'missed': '已逾期',
    };
    return map[status] ?? status;
  }

  factory FollowUp.fromJson(Map<String, dynamic> json) {
    return FollowUp(
      id: json['id'] ?? '',
      patientId: json['patientId'] ?? '',
      patientName: json['patientName'] ?? '',
      type: json['type'] ?? 'phone',
      planName: json['planName'] ?? '',
      planTime: DateTime.parse(json['planTime']),
      status: json['status'] ?? 'pending',
      completedTime: json['completedTime'] != null 
          ? DateTime.parse(json['completedTime']) 
          : null,
      data: json['data'],
      notes: json['notes'],
      createdAt: DateTime.parse(json['createdAt']),
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'id': id,
      'patientId': patientId,
      'patientName': patientName,
      'type': type,
      'planName': planName,
      'planTime': planTime.toIso8601String(),
      'status': status,
      'completedTime': completedTime?.toIso8601String(),
      'data': data,
      'notes': notes,
      'createdAt': createdAt.toIso8601String(),
    };
  }
}
