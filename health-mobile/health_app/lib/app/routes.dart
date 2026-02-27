import 'package:flutter/material.dart';
import 'package:go_router/go_router.dart';
import '../screens/home/home_screen.dart';
import '../screens/patient/patient_list_screen.dart';
import '../screens/patient/patient_detail_screen.dart';
import '../screens/follow_up/follow_up_list_screen.dart';
import '../screens/follow_up/follow_up_execute_screen.dart';
import '../screens/profile/profile_screen.dart';
import '../screens/login/login_screen.dart';
import '../widgets/main_layout.dart';

class AppRouter {
  static final GoRouter router = GoRouter(
    initialLocation: '/home',
    routes: [
      // 登录
      GoRoute(
        path: '/login',
        name: 'login',
        builder: (context, state) => const LoginScreen(),
      ),
      
      // 主布局（带底部导航）
      ShellRoute(
        builder: (context, state, child) => MainLayout(child: child),
        routes: [
          // 首页
          GoRoute(
            path: '/home',
            name: 'home',
            builder: (context, state) => const HomeScreen(),
          ),
          
          // 患者管理
          GoRoute(
            path: '/patients',
            name: 'patients',
            builder: (context, state) => const PatientListScreen(),
            routes: [
              GoRoute(
                path: ':id',
                name: 'patient-detail',
                builder: (context, state) {
                  final id = state.pathParameters['id']!;
                  return PatientDetailScreen(patientId: id);
                },
              ),
            ],
          ),
          
          // 随访管理
          GoRoute(
            path: '/follow-ups',
            name: 'follow-ups',
            builder: (context, state) => const FollowUpListScreen(),
            routes: [
              GoRoute(
                path: 'execute/:id',
                name: 'follow-up-execute',
                builder: (context, state) {
                  final id = state.pathParameters['id']!;
                  return FollowUpExecuteScreen(followUpId: id);
                },
              ),
            ],
          ),
          
          // 我的
          GoRoute(
            path: '/profile',
            name: 'profile',
            builder: (context, state) => const ProfileScreen(),
          ),
        ],
      ),
    ],
    
    // 错误处理
    errorBuilder: (context, state) => Scaffold(
      body: Center(
        child: Text('页面未找到: ${state.error}'),
      ),
    ),
  );
}
