import 'package:flutter/material.dart';
import 'package:go_router/go_router.dart';
import 'package:patient_app/features/splash/presentation/pages/splash_page.dart';
import 'package:patient_app/features/auth/presentation/pages/login_page.dart';
import 'package:patient_app/features/home/presentation/pages/home_page.dart';
// Sprint 2 - 新首�?import 'package:patient_app/features/home/screens/home_screen.dart';
// Sprint 8 - 消息中心
import 'package:patient_app/features/message/screens/message_center_screen.dart';
import 'package:patient_app/features/message/screens/system_message_screen.dart';
import 'package:patient_app/features/message/screens/health_message_screen.dart';
import 'package:patient_app/features/message/screens/appointment_message_screen.dart';
import 'package:patient_app/features/message/screens/message_detail_screen.dart';
// Sprint 9 - 个人中心
import 'package:patient_app/features/profile/screens/profile_screen.dart';
import 'package:patient_app/features/profile/screens/profile_info_screen.dart';
import 'package:patient_app/features/profile/screens/profile_edit_screen.dart';
import 'package:patient_app/features/profile/screens/settings_screen.dart';
import 'package:patient_app/features/profile/screens/about_screen.dart';
import 'package:patient_app/features/profile/screens/security_screen.dart';
import 'package:patient_app/features/profile/screens/privacy_screen.dart';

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
        builder: (context, state) => const ProfileScreen(),
      ),
      // Sprint 9 - 个人中心路由
      GoRoute(
        path: '/profile/info',
        name: 'profile-info',
        builder: (context, state) => const ProfileInfoScreen(),
      ),
      GoRoute(
        path: '/profile/edit',
        name: 'profile-edit',
        builder: (context, state) => const ProfileEditScreen(),
      ),
      GoRoute(
        path: '/profile/settings',
        name: 'profile-settings',
        builder: (context, state) => const SettingsScreen(),
      ),
      GoRoute(
        path: '/profile/about',
        name: 'profile-about',
        builder: (context, state) => const AboutScreen(),
      ),
      GoRoute(
        path: '/profile/security',
        name: 'profile-security',
        builder: (context, state) => const SecurityScreen(),
      ),
      GoRoute(
        path: '/profile/privacy',
        name: 'profile-privacy',
        builder: (context, state) => const PrivacyScreen(),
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
      // Sprint 8 - 消息中心路由
      GoRoute(
        path: '/message',
        name: 'message',
        builder: (context, state) => const MessageCenterScreen(),
      ),
      GoRoute(
        path: '/message/system',
        name: 'message-system',
        builder: (context, state) => const SystemMessageScreen(),
      ),
      GoRoute(
        path: '/message/health',
        name: 'message-health',
        builder: (context, state) => const HealthMessageScreen(),
      ),
      GoRoute(
        path: '/message/appointment',
        name: 'message-appointment',
        builder: (context, state) => const AppointmentMessageScreen(),
      ),
      GoRoute(
        path: '/message/:id',
        name: 'message-detail',
        builder: (context, state) {
          final messageId = state.pathParameters['id'] ?? '';
          return MessageDetailScreen(messageId: messageId);
        },
      ),
    ],
    errorBuilder: (context, state) => Scaffold(
      body: Center(
        child: Text('页面不存�? ${state.error}'),
      ),
    ),
  );
}
