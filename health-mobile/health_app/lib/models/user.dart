class User {
  final String id;
  final String username;
  final String name;
  final String? avatar;
  final String? phone;
  final String? email;
  final String? department;
  final String? title;
  final List<String> roles;
  final DateTime createdAt;
  final DateTime? lastLoginAt;

  User({
    required this.id,
    required this.username,
    required this.name,
    this.avatar,
    this.phone,
    this.email,
    this.department,
    this.title,
    this.roles = const [],
    required this.createdAt,
    this.lastLoginAt,
  });

  factory User.fromJson(Map<String, dynamic> json) {
    return User(
      id: json['id'] ?? '',
      username: json['username'] ?? '',
      name: json['name'] ?? '',
      avatar: json['avatar'],
      phone: json['phone'],
      email: json['email'],
      department: json['department'],
      title: json['title'],
      roles: List<String>.from(json['roles'] ?? []),
      createdAt: DateTime.parse(json['createdAt']),
      lastLoginAt: json['lastLoginAt'] != null 
          ? DateTime.parse(json['lastLoginAt']) 
          : null,
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'id': id,
      'username': username,
      'name': name,
      'avatar': avatar,
      'phone': phone,
      'email': email,
      'department': department,
      'title': title,
      'roles': roles,
      'createdAt': createdAt.toIso8601String(),
      'lastLoginAt': lastLoginAt?.toIso8601String(),
    };
  }
}
