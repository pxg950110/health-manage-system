# 状态管理说明

## 概述

本项目使用 Riverpod 作为状态管理方案，具有以下特点：

- 编译时安全
- 易于测试
- 支持依赖注入
- 声明式编程

## 架构设计

```
lib/core/providers/
├── providers.dart           # Provider 导出
├── auth_provider.dart       # 认证状态
├── theme_provider.dart      # 主题状态
└── connectivity_provider.dart # 网络连接状态
```

## 核心概念

### 1. StateNotifier

用于管理复杂状态，支持状态变化监听。

```dart
class AuthNotifier extends StateNotifier<AuthState> {
  AuthNotifier() : super(const AuthState.initial());
  
  Future<void> login(String phone, String password) async {
    state = const AuthState.loading();
    // ...
    state = AuthState.authenticated(user);
  }
}
```

### 2. Provider

提供只读数据，可以依赖其他 Provider。

```dart
final isAuthenticatedProvider = Provider<bool>((ref) {
  return ref.watch(authStateProvider).isAuthenticated;
});
```

### 3. StateNotifierProvider

将 StateNotifier 暴露给 Widget 树。

```dart
final authStateProvider = StateNotifierProvider<AuthNotifier, AuthState>((ref) {
  return AuthNotifier();
});
```

## 使用方法

### 读取状态

```dart
class MyWidget extends ConsumerWidget {
  @override
  Widget build(BuildContext context, WidgetRef ref) {
    // 监听状态变化
    final authState = ref.watch(authStateProvider);
    
    // 读取一次性数据
    final isAuthenticated = ref.read(isAuthenticatedProvider);
    
    return Text(authState.user?.name ?? '未登录');
  }
}
```

### 修改状态

```dart
class LoginScreen extends ConsumerWidget {
  @override
  Widget build(BuildContext context, WidgetRef ref) {
    return ElevatedButton(
      onPressed: () {
        ref.read(authStateProvider.notifier).login(
          phone: '13800138000',
          password: '123456',
        );
      },
      child: Text('登录'),
    );
  }
}
```

### 监听状态变化

```dart
ref.listen<AuthState>(authStateProvider, (previous, next) {
  if (next.isAuthenticated) {
    // 登录成功，跳转首页
    context.go('/home');
  } else if (next.hasError) {
    // 登录失败，显示错误
    ScaffoldMessenger.of(context).showSnackBar(
      SnackBar(content: Text(next.errorMessage!)),
    );
  }
});
```

## 状态模型

### 认证状态 (AuthState)

使用 Freezed 创建不可变状态类：

```dart
@freezed
class AuthState with _$AuthState {
  const factory AuthState.initial() = AuthInitial;
  const factory AuthState.unauthenticated() = AuthUnauthenticated;
  const factory AuthState.authenticated(User user) = AuthAuthenticated;
  const factory AuthState.loading() = AuthLoading;
  const factory AuthState.error(String message) = AuthError;
}
```

扩展方法：

```dart
extension AuthStateExtension on AuthState {
  bool get isAuthenticated => this is AuthAuthenticated;
  bool get isLoading => this is AuthLoading;
  bool get hasError => this is AuthError;
  User? get user => when(
    initial: () => null,
    unauthenticated: () => null,
    authenticated: (user) => user,
    loading: () => null,
    error: (_) => null,
  );
}
```

### 主题状态 (ThemeMode)

使用 SharedPreferences 持久化主题设置：

```dart
class ThemeModeNotifier extends StateNotifier<ThemeMode> {
  final SharedPreferences _prefs;
  
  Future<void> setThemeMode(ThemeMode mode) async {
    await _prefs.setString('theme_mode', mode.toString());
    state = mode;
  }
}
```

### 网络连接状态 (ConnectivityInfo)

监听网络变化：

```dart
class ConnectivityNotifier extends StateNotifier<ConnectivityInfo> {
  final Connectivity _connectivity;
  
  ConnectivityNotifier(this._connectivity) : super(...) {
    _connectivity.onConnectivityChanged.listen(_updateConnectivity);
  }
}
```

## 依赖注入

### 覆盖 Provider

在测试中覆盖 Provider：

```dart
void main() {
  testWidgets('Login test', (tester) async {
    await tester.pumpWidget(
      ProviderScope(
        overrides: [
          authStateProvider.overrideWith((ref) => MockAuthNotifier()),
        ],
        child: MyApp(),
      ),
    );
  });
}
```

### 初始化 Provider

在 main.dart 中初始化：

```dart
void main() async {
  WidgetsFlutterBinding.ensureInitialized();
  
  final sharedPreferences = await SharedPreferences.getInstance();
  
  runApp(
    ProviderScope(
      overrides: [
        sharedPreferencesProvider.overrideWithValue(sharedPreferences),
      ],
      child: const MyApp(),
    ),
  );
}
```

## 最佳实践

1. **状态不可变**：使用 Freezed 创建不可变状态类
2. **单一职责**：每个 Provider 只管理一个状态
3. **组合 Provider**：通过 watch/read 组合多个 Provider
4. **异步处理**：使用 AsyncValue 处理异步状态
5. **选择性监听**：使用 select 减少不必要的重建

```dart
// 只监听用户名变化
final userName = ref.watch(
  authStateProvider.select((state) => state.user?.name),
);
```

## 常见模式

### 加载状态

```dart
final dataProvider = FutureProvider<Data>((ref) async {
  final api = ref.watch(apiProvider);
  return api.fetchData();
});

// Widget 中
final asyncData = ref.watch(dataProvider);
return asyncData.when(
  data: (data) => Text(data.title),
  loading: () => CircularProgressIndicator(),
  error: (error, stack) => Text('Error: $error'),
);
```

### 缓存数据

```dart
final cachedDataProvider = StateProvider<Data?>((ref) => null);

Future<void> refreshData(WidgetRef ref) async {
  final api = ref.read(apiProvider);
  final data = await api.fetchData();
  ref.read(cachedDataProvider.notifier).state = data;
}
```

### 依赖注入

```dart
// 定义抽象接口
abstract class StorageService {
  Future<void> save(String key, String value);
  Future<String?> read(String key);
}

// 实现
final storageServiceProvider = Provider<StorageService>((ref) {
  return SharedPreferencesStorage();
});
```
