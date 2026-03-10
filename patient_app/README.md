# 患者端健康管理APP

基于Flutter开发的健康管理患者端应用。

## 功能模块

- **认证登录** - 手机号登录、验证码登录
- **首页** - 功能入口、快捷操作
- **预约挂号** - 医院科室预约
- **在线问诊** - 远程医疗咨询
- **健康档案** - 病历、检查报告
- **健康监测** - 体征数据记录
- **用药提醒** - 服药时间提醒
- **支付功能** - 医疗费用支付
- **个人中心** - 用户信息管理

## 技术栈

- **框架**: Flutter 3.19.6
- **语言**: Dart 3.3.4
- **状态管理**: Riverpod
- **路由**: go_router
- **网络请求**: Dio + Retrofit
- **本地存储**: Hive + Flutter Secure Storage

## 开始使用

### 环境要求

- Flutter SDK 3.19+
- Dart SDK 3.3+
- Android Studio / VS Code

### 安装依赖

```bash
flutter pub get
```

### 运行项目

```bash
# 开发模式
flutter run

# Web版本
flutter run -d chrome

# Windows桌面
flutter run -d windows

# 构建生产版本
flutter build web --release
flutter build apk --release
```

## 项目结构

```
lib/
├── main.dart                # 应用入口
├── app/                     # 应用层
│   ├── app.dart             # MaterialApp配置
│   ├── routes/              # 路由配置
│   └── theme/               # 主题配置
├── core/                    # 核心层
│   ├── constants/           # 常量定义
│   ├── errors/              # 错误处理
│   ├── network/             # 网络层
│   ├── storage/             # 存储层
│   └── utils/               # 工具类
├── features/                # 功能模块
│   ├── auth/                # 认证模块
│   ├── home/                # 首页模块
│   ├── appointment/         # 预约挂号
│   ├── consultation/        # 在线问诊
│   ├── records/             # 健康档案
│   ├── monitoring/          # 健康监测
│   ├── medication/          # 用药提醒
│   ├── payment/             # 支付功能
│   └── profile/             # 个人中心
└── shared/                  # 共享组件
    ├── widgets/             # 通用组件
    ├── models/              # 数据模型
    └── services/            # 共享服务
```

## 开发指南

### 代码规范

- 使用 `flutter analyze` 进行静态分析
- 使用 `dart format .` 格式化代码
- 遵循 Effective Dart 规范

### 提交规范

- feat: 新功能
- fix: 修复bug
- refactor: 重构代码
- docs: 文档更新
- style: 代码格式
- test: 测试相关

## 文档

- [环境搭建报告](docs/environment-setup.md)

## 许可证

MIT License
