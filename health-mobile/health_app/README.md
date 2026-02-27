# 健康管理系统 - 医护端 APP

基于 Flutter 开发的医护端应用，提供患者管理、随访执行、慢病管理等功能。

## 技术栈

- **框架**: Flutter 3.x
- **语言**: Dart
- **状态管理**: Provider
- **网络请求**: Dio
- **本地存储**: SharedPreferences + Hive
- **路由**: go_router

## 项目结构

```
health_app/
├── lib/
│   ├── main.dart                 # 应用入口
│   ├── app/                      # 应用配置
│   │   ├── app.dart
│   │   ├── routes.dart
│   │   └── theme.dart
│   ├── models/                   # 数据模型
│   │   ├── patient.dart
│   │   ├── follow_up.dart
│   │   └── user.dart
│   ├── services/                 # 服务层
│   │   ├── api/
│   │   │   ├── api_client.dart
│   │   │   ├── patient_api.dart
│   │   │   └── follow_up_api.dart
│   │   ├── storage/
│   │   │   └── local_storage.dart
│   │   └── auth/
│   │       └── auth_service.dart
│   ├── providers/                # 状态管理
│   │   ├── patient_provider.dart
│   │   └── follow_up_provider.dart
│   ├── screens/                  # 页面
│   │   ├── home/
│   │   ├── patient/
│   │   ├── follow_up/
│   │   └── profile/
│   ├── widgets/                  # 组件
│   │   ├── patient_card.dart
│   │   └── follow_up_card.dart
│   └── utils/                    # 工具
│       ├── constants.dart
│       └── helpers.dart
├── pubspec.yaml
└── README.md
```

## 功能模块

### 1. 工作台
- 今日待办
- 随访任务
- 患者列表
- 工作统计

### 2. 患者管理
- 患者列表
- 患者详情
- AI智能检索
- 新增患者
- 患者标签

### 3. 随访管理
- 随访计划
- 执行随访
- 随访记录
- 随访统计

### 4. 慢病管理
- 慢病档案
- 风险评估
- 管理计划
- 健康干预

### 5. 我的
- 个人信息
- 工作统计
- 设置
- 关于

## 开发指南

### 环境准备

1. 安装 Flutter SDK
```bash
flutter doctor
```

2. 安装依赖
```bash
flutter pub get
```

### 运行项目

```bash
# 开发模式
flutter run

# 生产模式
flutter run --release
```

### 打包发布

```bash
# Android APK
flutter build apk --release

# iOS IPA
flutter build ios --release
```

## API配置

修改 `lib/services/api/api_client.dart` 中的基础URL：

```dart
static const String baseUrl = 'https://your-api-domain/api';
```

## 版本历史

- v1.0.0 - 初始版本
  - 患者管理
  - 随访执行
  - 慢病管理
  - 工作统计
