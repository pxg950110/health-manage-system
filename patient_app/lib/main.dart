import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'app/app.dart';
import 'core/services/startup_optimizer.dart';
import 'core/services/cache_service.dart';

/// 健康管家 - 患者端APP主入�?/// 
/// Sprint 14 - 最终集成与交付
/// 
/// 主要功能�?/// - 初始化核心服�?/// - 配置缓存
/// - 启动应用
void main() async {
  // 确保Flutter绑定初始�?  WidgetsFlutterBinding.ensureInitialized();
  
  // 初始化核心服务（分阶段优化启动）
  await StartupOptimizer().initializeInStages();
  
  // 初始化缓存服�?  await CacheService().init();
  
  // 启动应用
  // 注意：SyncService 已移�?Provider 初始化时启动
  runApp(
    const ProviderScope(
      child: PatientApp(),
    ),
  );
}
