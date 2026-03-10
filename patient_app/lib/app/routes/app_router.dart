import 'package:flutter/material.dart';
import 'package:go_router/go_router.dart';
import 'package:patient_app/features/splash/presentation/pages/splash_page.dart';
import 'package:patient_app/features/auth/presentation/pages/login_page.dart';
import 'package:patient_app/features/home/presentation/pages/home_page.dart';
// Sprint 2 - 新首页
import 'package:patient_app/features/home/screens/home_screen.dart';

class AppRouter {
  static final GoRouter router = GoRouter(
    routes: [
      GoRoute(
        path: '/',
        name: 'splash',
        builder: (context, state) => const SplashPage(),
      ),
      GoRoute(
        path: '/login',
        name: 'login',
        builder: (context, state) => const LoginPage(),
      ),
      // Sprint 2 - 使用新的首页
      GoRoute(
        path: '/home',
        name: 'home',
        builder: (context, state) => const HomeScreen(),
      ),
      // 保留旧的首页（兼容）
      GoRoute(
        path: '/home-old',
        name: 'home-old',
        builder: (context, state) => const HomePage(),
      ),
      GoRoute(
        path: '/appointment',
        name: 'appointment',
        builder: (context, state) => const Scaffold(body: Center(child: Text('预约挂号'))),
      ),
      GoRoute(
        path: '/consultation',
        name: 'consultation',
        builder: (context, state) => const Scaffold(body: Center(child: Text('在线问诊'))),
      ),
      GoRoute(
        path: '/records',
        name: 'records',
        builder: (context, state) => const Scaffold(body: Center(child: Text('健康档案'))),
      ),
      GoRoute(
        path: '/monitoring',
        name: 'monitoring',
        builder: (context, state) => const Scaffold(body: Center(child: Text('健康监测'))),
      ),
      GoRoute(
        path: '/medication',
        name: 'medication',
        builder: (context, state) => const Scaffold(body: Center(child: Text('用药提醒'))),
      ),
      GoRoute(
        path: '/payment',
        name: 'payment',
        builder: (context, state) => const Scaffold(body: Center(child: Text('支付功能'))),
      ),
      GoRoute(
        path: '/profile',
        name: 'profile',
        builder: (context, state) => const Scaffold(body: Center(child: Text('个人中心'))),
      ),
      // Sprint 2 - 新增路由
      GoRoute(
        path: '/settings',
        name: 'settings',
        builder: (context, state) => const Scaffold(body: Center(child: Text('设置'))),
      ),
      GoRoute(
        path: '/health-detail',
        name: 'health-detail',
        builder: (context, state) => const Scaffold(body: Center(child: Text('健康详情'))),
      ),
    ],
    errorBuilder: (context, state) => Scaffold(
      body: Center(
        child: Text('页面不存在: ${state.error}'),
      ),
    ),
  );
}
