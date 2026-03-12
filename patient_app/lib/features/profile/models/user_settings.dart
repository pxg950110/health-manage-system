import 'package:freezed_annotation/freezed_annotation.dart';

part 'user_settings.freezed.dart';
part 'user_settings.g.dart';

/// 用户设置模型
@freezed
class UserSettings with _$UserSettings {
  const factory UserSettings({
    /// 推送通知
    @Default(true) bool pushNotification,
    
    /// 邮件通知
    @Default(false) bool emailNotification,
    
    /// 短信通知
    @Default(true) bool smsNotification,
    
    /// 显示在线状�?    @Default(true) bool showOnlineStatus,
    
    /// 位置共享
    @Default(false) bool locationSharing,
    
    /// 语言
    @Default('zh_CN') String language,
    
    /// 深色模式 (auto/on/off)
    @Default('auto') String darkMode,
    
    /// 字体大小 (small/normal/large)
    @Default('normal') String fontSize,
    
    /// 缓存大小(MB)
    @Default(0.0) double cacheSize,
  }) = _UserSettings;

  factory UserSettings.fromJson(Map<String, dynamic> json) =>
      _$UserSettingsFromJson(json);
}
