class AppConstants {
  // 应用信息
  static const String appName = '健康管理';
  static const String appVersion = '1.0.0';
  
  // API配置
  static const String apiBaseUrl = 'https://api.health-manager.com';
  static const int apiTimeout = 30000;
  
  // 存储键
  static const String tokenKey = 'auth_token';
  static const String refreshTokenKey = 'refresh_token';
  static const String userInfoKey = 'user_info';
  static const String themeKey = 'app_theme';
  
  // 分页配置
  static const int defaultPageSize = 20;
  static const int maxPageSize = 100;
  
  // 缓存配置
  static const int cacheMaxAgeDays = 7;
  static const int imageCacheMaxAgeDays = 30;
}
