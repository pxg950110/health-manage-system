import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'app/app.dart';
import 'core/services/startup_optimizer.dart';
import 'core/services/cache_service.dart';
import 'core/services/sync_service.dart';

/// 健康管家 - 患者端APP主入口
/// 
/// Sprint 14 - 最终集成与交付
/// 
/// 主要功能：
/// - 初始化核心服务
/// - 配置缓存
/// - 启动数据同步
/// - 启动应用
void main() async {
  // 确保Flutter绑定初始化
  WidgetsFlutterBinding.ensureInitialized();
  
  // 初始化核心服务（分阶段优化启动）
  await StartupOptimizer().initializeInStages();
  
  // 初始化缓存服务
  await CacheService().init();
  
  // 启动自动同步服务
  SyncService().startAutoSync();
  
  // 启动应用
  runApp(
    const ProviderScope(
      child: HealthManagerApp(),
    ),
  );
}
