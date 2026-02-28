class Patient {
  final String id;
  final String name;
  final String gender;
  final DateTime birthDate;
  final String? idCard;
  final String? phone;
  final String? address;
  final String? emergencyContact;
  final String? emergencyPhone;
  final List<String> diseases;
  final String riskLevel; // low, medium, high, critical
  final List<String> tags;
  final DateTime createdAt;
  final DateTime? updatedAt;

  Patient({
    required this.id,
    required this.name,
    required this.gender,
    required this.birthDate,
    this.idCard,
    this.phone,
    this.address,
    this.emergencyContact,
    this.emergencyPhone,
    this.diseases = const [],
    this.riskLevel = 'low',
    this.tags = const [],
    required this.createdAt,
    this.updatedAt,
  });

  // 计算年龄
  int get age {
    final now = DateTime.now();
    int age = now.year - birthDate.year;
    if (now.month < birthDate.month || 
        (now.month == birthDate.month && now.day < birthDate.day)) {
      age--;
    }
    return age;
  }

  // 风险等级文本
  String get riskLevelText {
    const map = {
      'low': '低风险',
      'medium': '中风险',
      'high': '高风险',
      'critical': '极高风险',
    };
    return map[riskLevel] ?? '未知';
  }

  // 风险等级颜色
  String get riskLevelColor {
    const map = {
      'low': '#4CAF50',
      'medium': '#FF9800',
      'high': '#F44336',
      'critical': '#9C27B0',
    };
    return map[riskLevel] ?? '#9E9E9E';
  }

  factory Patient.fromJson(Map<String, dynamic> json) {
    return Patient(
      id: json['id'] ?? '',
      name: json['name'] ?? '',
      gender: json['gender'] ?? '男',
      birthDate: DateTime.parse(json['birthDate']),
      idCard: json['idCard'],
      phone: json['phone'],
      address: json['address'],
      emergencyContact: json['emergencyContact'],
      emergencyPhone: json['emergencyPhone'],
      diseases: List<String>.from(json['diseases'] ?? []),
      riskLevel: json['riskLevel'] ?? 'low',
      tags: List<String>.from(json['tags'] ?? []),
      createdAt: DateTime.parse(json['createdAt']),
      updatedAt: json['updatedAt'] != null 
          ? DateTime.parse(json['updatedAt']) 
          : null,
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'id': id,
      'name': name,
      'gender': gender,
      'birthDate': birthDate.toIso8601String(),
      'idCard': idCard,
      'phone': phone,
      'address': address,
      'emergencyContact': emergencyContact,
      'emergencyPhone': emergencyPhone,
      'diseases': diseases,
      'riskLevel': riskLevel,
      'tags': tags,
      'createdAt': createdAt.toIso8601String(),
      'updatedAt': updatedAt?.toIso8601String(),
    };
  }
}
