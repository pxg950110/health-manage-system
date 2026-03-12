import 'package:equatable/equatable.dart';

/// 消息类型枚举
enum MessageType {
  system,       // 系统通知
  health,       // 健康提醒
  appointment,  // 预约提醒
}

/// 消息模型
class Message extends Equatable {
  final String id;
  final String title;
  final String content;
  final MessageType type;
  final bool isRead;
  final DateTime createdAt;
  final DateTime? readAt;
  final String? actionUrl;
  final String? actionText;
  final Map<String, dynamic>? extra;

  const Message({
    required this.id,
    required this.title,
    required this.content,
    required this.type,
    this.isRead = false,
    required this.createdAt,
    this.readAt,
    this.actionUrl,
    this.actionText,
    this.extra,
  });

  /// 获取消息类型显示文本
  String get typeText {
    switch (type) {
      case MessageType.system:
        return '系统通知';
      case MessageType.health:
        return '健康提醒';
      case MessageType.appointment:
        return '预约提醒';
    }
  }

  /// 获取格式化的创建时间
  String get formattedCreatedAt {
    final now = DateTime.now();
    final difference = now.difference(createdAt);

    if (difference.inMinutes < 1) {
      return '刚刚';
    } else if (difference.inHours < 1) {
      return '${difference.inMinutes}分钟�?;
    } else if (difference.inDays < 1) {
      return '${difference.inHours}小时�?;
    } else if (difference.inDays < 7) {
      return '${difference.inDays}天前';
    } else {
      return '${createdAt.month}�?{createdAt.day}�?;
    }
  }

  Message copyWith({
    String? id,
    String? title,
    String? content,
    MessageType? type,
    bool? isRead,
    DateTime? createdAt,
    DateTime? readAt,
    String? actionUrl,
    String? actionText,
    Map<String, dynamic>? extra,
  }) {
    return Message(
      id: id ?? this.id,
      title: title ?? this.title,
      content: content ?? this.content,
      type: type ?? this.type,
      isRead: isRead ?? this.isRead,
      createdAt: createdAt ?? this.createdAt,
      readAt: readAt ?? this.readAt,
      actionUrl: actionUrl ?? this.actionUrl,
      actionText: actionText ?? this.actionText,
      extra: extra ?? this.extra,
    );
  }

  factory Message.fromJson(Map<String, dynamic> json) {
    return Message(
      id: json['id'] as String,
      title: json['title'] as String,
      content: json['content'] as String,
      type: MessageType.values.firstWhere(
        (e) => e.name == json['type'],
        orElse: () => MessageType.system,
      ),
      isRead: json['isRead'] as bool? ?? false,
      createdAt: DateTime.parse(json['createdAt'] as String),
      readAt: json['readAt'] != null
          ? DateTime.parse(json['readAt'] as String)
          : null,
      actionUrl: json['actionUrl'] as String?,
      actionText: json['actionText'] as String?,
      extra: json['extra'] as Map<String, dynamic>?,
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'id': id,
      'title': title,
      'content': content,
      'type': type.name,
      'isRead': isRead,
      'createdAt': createdAt.toIso8601String(),
      'readAt': readAt?.toIso8601String(),
      'actionUrl': actionUrl,
      'actionText': actionText,
      'extra': extra,
    };
  }

  @override
  List<Object?> get props => [
        id,
        title,
        content,
        type,
        isRead,
        createdAt,
        readAt,
        actionUrl,
        actionText,
        extra,
      ];
}

/// 消息分类统计
class MessageCategoryStats extends Equatable {
  final int systemCount;
  final int healthCount;
  final int appointmentCount;

  const MessageCategoryStats({
    this.systemCount = 0,
    this.healthCount = 0,
    this.appointmentCount = 0,
  });

  int get total => systemCount + healthCount + appointmentCount;

  MessageCategoryStats copyWith({
    int? systemCount,
    int? healthCount,
    int? appointmentCount,
  }) {
    return MessageCategoryStats(
      systemCount: systemCount ?? this.systemCount,
      healthCount: healthCount ?? this.healthCount,
      appointmentCount: appointmentCount ?? this.appointmentCount,
    );
  }

  factory MessageCategoryStats.fromJson(Map<String, dynamic> json) {
    return MessageCategoryStats(
      systemCount: json['systemCount'] as int? ?? 0,
      healthCount: json['healthCount'] as int? ?? 0,
      appointmentCount: json['appointmentCount'] as int? ?? 0,
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'systemCount': systemCount,
      'healthCount': healthCount,
      'appointmentCount': appointmentCount,
    };
  }

  @override
  List<Object?> get props => [systemCount, healthCount, appointmentCount];
}
