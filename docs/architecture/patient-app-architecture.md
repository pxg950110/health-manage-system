# 患者端APP架构设计文档

> 版本：v1.0  
> 创建日期：2026-03-10  
> 架构设计师：AI Architect

---

## 目录

1. [架构概述](#1-架构概述)
2. [技术选型](#2-技术选型)
3. [分层架构设计](#3-分层架构设计)
4. [模块化设计](#4-模块化设计)
5. [数据流设计](#5-数据流设计)
6. [安全架构](#6-安全架构)
7. [性能优化](#7-性能优化)

---

## 1. 架构概述

### 1.1 系统定位

患者端APP是健康管理系统的移动端应用，为患者提供：
- 健康数据管理与监测
- 预约挂号与在线问诊
- 健康档案查看
- 用药提醒与健康预警
- IoT设备数据同步

### 1.2 整体架构图

```
┌─────────────────────────────────────────────────────────────────┐
│                      患者端APP (Patient App)                      │
├─────────────────────────────────────────────────────────────────┤
│                                                                   │
│  ┌──────────────────────────────────────────────────────────┐   │
│  │              表现层 (Presentation Layer)                  │   │
│  │  ┌─────────┐  ┌─────────┐  ┌─────────┐  ┌─────────┐     │   │
│  │  │ 首页    │  │ 预约    │  │ 问诊    │  │ 档案    │     │   │
│  │  └─────────┘  └─────────┘  └─────────┘  └─────────┘     │   │
│  │  ┌─────────┐  ┌─────────┐  ┌─────────┐  ┌─────────┐     │   │
│  │  │ 监测    │  │ 我的    │  │ 支付    │  │ 消息    │     │   │
│  │  └─────────┘  └─────────┘  └─────────┘  └─────────┘     │   │
│  └──────────────────────────────────────────────────────────┘   │
│                              │                                    │
│  ┌──────────────────────────────────────────────────────────┐   │
│  │              业务逻辑层 (Domain Layer)                    │   │
│  │  ┌─────────┐  ┌─────────┐  ┌─────────┐  ┌─────────┐     │   │
│  │  │ 认证    │  │ 预约    │  │ 问诊    │  │ 健康    │     │   │
│  │  │ UseCase │  │ UseCase │  │ UseCase │  │ UseCase │     │   │
│  │  └─────────┘  └─────────┘  └─────────┘  └─────────┘     │   │
│  │  ┌─────────┐  ┌─────────┐  ┌─────────┐  ┌─────────┐     │   │
│  │  │ 支付    │  │ 推送    │  │ IoT     │  │ 文件    │     │   │
│  │  │ UseCase │  │ UseCase │  │ UseCase │  │ UseCase │     │   │
│  │  └─────────┘  └─────────┘  └─────────┘  └─────────┘     │   │
│  └──────────────────────────────────────────────────────────┘   │
│                              │                                    │
│  ┌──────────────────────────────────────────────────────────┐   │
│  │              数据层 (Data Layer)                          │   │
│  │  ┌────────────────┐  ┌────────────────────────────────┐  │   │
│  │  │  Repository    │  │  Data Source                   │  │   │
│  │  │  - 本地缓存     │  │  - API Client (网络)          │  │   │
│  │  │  - 数据持久化   │  │  - Local DB (SQLite/Hive)     │  │   │
│  │  │  - 状态同步     │  │  - Secure Storage (加密)      │  │   │
│  │  └────────────────┘  └────────────────────────────────┘  │   │
│  └──────────────────────────────────────────────────────────┘   │
│                                                                   │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                      后端服务 (Backend Services)                  │
├─────────────────────────────────────────────────────────────────┤
│  ┌──────────────┐                                              │
│  │ API Gateway  │ (8080) - Spring Cloud Gateway                │
│  └──────┬───────┘                                              │
│         │                                                        │
│  ┌──────┴────────┬──────────────┬──────────────┐               │
│  ▼               ▼              ▼              ▼               │
│ ┌────────┐  ┌─────────┐  ┌─────────┐  ┌─────────┐             │
│ │ Auth   │  │ User    │  │ Health  │  │ Alert   │             │
│ │Service │  │Service  │  │ Data    │  │Service  │             │
│ │ (8081) │  │ (8082)  │  │ (8083)  │  │ (8084)  │             │
│ └────────┘  └─────────┘  └─────────┘  └─────────┘             │
│                                                                 │
│ ┌─────────┐  ┌─────────┐  ┌─────────┐  ┌─────────┐            │
│ │Integra- │  │Appoint- │  │Consult  │  │ Payment │            │
│ │tion     │  │ment     │  │Service  │  │ Service │            │
│ │(8085)   │  │Service  │  │         │  │         │            │
│ └─────────┘  └─────────┘  └─────────┘  └─────────┘            │
└─────────────────────────────────────────────────────────────────┘
```

### 1.3 与现有系统集成

```
┌──────────────────┐         ┌──────────────────┐
│   患者端APP      │         │   现有系统        │
│   (Flutter)      │◄───────►│   (后端服务)      │
└──────────────────┘         └──────────────────┘
        │                            │
        │                            │
        ▼                            ▼
┌──────────────────┐         ┌──────────────────┐
│  微信小程序      │         │  Web管理端        │
│  (患者端入口2)   │         │  (医护端)         │
└──────────────────┘         └──────────────────┘
        │                            │
        └────────────┬───────────────┘
                     │
                     ▼
              ┌─────────────┐
              │ 统一API网关  │
              └─────────────┘
```

---

## 2. 技术选型

### 2.1 技术选型对比

| 方案 | 优势 | 劣势 | 推荐度 | 适用场景 |
|------|------|------|--------|----------|
| **Flutter** | ✅ 跨平台(iOS/Android)<br>✅ 性能优秀(60fps)<br>✅ UI一致性高<br>✅ 热重载快速开发<br>✅ Dart语言类型安全 | ⚠️ 生态相对较新<br>⚠️ 包体积稍大<br>⚠️ 学习曲线 | ⭐⭐⭐⭐⭐ | **推荐方案**<br>需要高性能、复杂UI的医疗应用 |
| React Native | ✅ 跨平台<br>✅ 生态成熟<br>✅ JavaScript生态<br>✅ 社区活跃 | ⚠️ 性能略差<br>⚠️ 原生模块桥接<br>⚠️ 版本升级复杂 | ⭐⭐⭐⭐ | 已有RN团队<br>需要快速开发 |
| 原生开发 | ✅ 性能最佳<br>✅ 完全访问系统功能<br>✅ 用户体验最优 | ❌ 开发成本高<br>❌ 需要两套代码<br>❌ 维护成本高 | ⭐⭐⭐ | 极致性能需求<br>预算充足 |

### 2.2 最终技术栈

#### 核心框架

| 技术 | 版本 | 用途 |
|------|------|------|
| **Flutter** | 3.19+ | 跨平台UI框架 |
| **Dart** | 3.3+ | 开发语言 |
| **Flutter SDK** | 3.19+ | 核心SDK |

#### 状态管理

| 技术 | 版本 | 用途 |
|------|------|------|
| **Riverpod** | 2.4+ | 状态管理（推荐） |
| Provider | 6.1+ | 状态管理（备选） |
| Bloc | 8.1+ | 状态管理（备选） |

#### 网络请求

| 技术 | 版本 | 用途 |
|------|------|------|
| **Dio** | 5.4+ | HTTP客户端 |
| Retrofit | 4.1+ | 类型安全的API客户端 |
| Connectivity Plus | 5.0+ | 网络状态检测 |

#### 本地存储

| 技术 | 版本 | 用途 |
|------|------|------|
| **Hive** | 2.2+ | NoSQL数据库 |
| **SQLite** | sqflite 2.3+ | 关系型数据库 |
| **Flutter Secure Storage** | 9.0+ | 加密存储 |
| **Shared Preferences** | 2.2+ | 轻量级KV存储 |

#### 推送通知

| 技术 | 版本 | 用途 |
|------|------|------|
| **Firebase Cloud Messaging** | 14.7+ | 推送通知 |
| **Flutter Local Notifications** | 16.0+ | 本地通知 |
| **Getui (个推)** | SDK 3.x | 国内推送（可选） |

#### 其他核心库

| 技术 | 版本 | 用途 |
|------|------|------|
| **GoRouter** | 13.0+ | 路由管理 |
| **Freezed** | 2.4+ | 不可变数据类 |
| **JSON Serializable** | 6.7+ | JSON序列化 |
| **Intl** | 0.19+ | 国际化 |
| **Flutter ScreenUtil** | 5.9+ | 屏幕适配 |
| **Cached Network Image** | 3.3+ | 图片缓存 |
| **Flutter SVG** | 2.0+ | SVG支持 |
| **Permission Handler** | 11.0+ | 权限管理 |
| **Image Picker** | 1.0+ | 相机/相册 |
| **Geolocator** | 11.0+ | 地理定位 |
| **URL Launcher** | 6.2+ | 外部链接 |

---

## 3. 分层架构设计

### 3.1 Clean Architecture 分层

```
┌────────────────────────────────────────────────────────────┐
│                     表现层 (Presentation)                   │
│  ┌──────────────────────────────────────────────────────┐  │
│  │  Screens/Pages                                       │  │
│  │  - 首页、预约、问诊、档案、监测、我的                 │  │
│  └──────────────────────────────────────────────────────┘  │
│  ┌──────────────────────────────────────────────────────┐  │
│  │  Widgets (可复用组件)                                │  │
│  │  - 按钮、卡片、表单、图表、列表等                     │  │
│  └──────────────────────────────────────────────────────┘  │
│  ┌──────────────────────────────────────────────────────┐  │
│  │  Controllers/Providers (状态管理)                    │  │
│  │  - Riverpod Providers                                │  │
│  └──────────────────────────────────────────────────────┘  │
└────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌────────────────────────────────────────────────────────────┐
│                    业务逻辑层 (Domain)                      │
│  ┌──────────────────────────────────────────────────────┐  │
│  │  Use Cases (业务用例)                                │  │
│  │  - LoginUseCase                                      │  │
│  │  - CreateAppointmentUseCase                          │  │
│  │  - SyncHealthDataUseCase                             │  │
│  └──────────────────────────────────────────────────────┘  │
│  ┌──────────────────────────────────────────────────────┐  │
│  │  Entities (业务实体)                                 │  │
│  │  - User, Patient, Appointment, HealthRecord          │  │
│  └──────────────────────────────────────────────────────┘  │
│  ┌──────────────────────────────────────────────────────┐  │
│  │  Repository Interfaces (仓库接口)                    │  │
│  │  - AuthRepository                                    │  │
│  │  - AppointmentRepository                             │  │
│  └──────────────────────────────────────────────────────┘  │
└────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌────────────────────────────────────────────────────────────┐
│                       数据层 (Data)                         │
│  ┌──────────────────────────────────────────────────────┐  │
│  │  Repository Implementations (仓库实现)               │  │
│  │  - AuthRepositoryImpl                                │  │
│  │  - AppointmentRepositoryImpl                         │  │
│  └──────────────────────────────────────────────────────┘  │
│  ┌──────────────────────────────────────────────────────┐  │
│  │  Data Sources (数据源)                               │  │
│  │  - Remote: API Client (Dio + Retrofit)               │  │
│  │  - Local: Hive/SQLite, SecureStorage                 │  │
│  └──────────────────────────────────────────────────────┘  │
│  ┌──────────────────────────────────────────────────────┐  │
│  │  Models (数据模型)                                   │  │
│  │  - DTOs, Request/Response Models                     │  │
│  └──────────────────────────────────────────────────────┘  │
└────────────────────────────────────────────────────────────┘
```

### 3.2 项目目录结构

```
lib/
├── main.dart                           # 应用入口
├── app.dart                            # 应用配置
│
├── core/                               # 核心层
│   ├── constants/                      # 常量
│   │   ├── app_colors.dart
│   │   ├── app_strings.dart
│   │   ├── app_assets.dart
│   │   └── app_config.dart
│   ├── theme/                          # 主题
│   │   ├── app_theme.dart
│   │   ├── light_theme.dart
│   │   └── dark_theme.dart
│   ├── utils/                          # 工具类
│   │   ├── date_utils.dart
│   │   ├── validators.dart
│   │   ├── formatters.dart
│   │   └── logger.dart
│   ├── errors/                         # 错误处理
│   │   ├── exceptions.dart
│   │   ├── failures.dart
│   │   └── error_handler.dart
│   └── network/                        # 网络配置
│       ├── dio_client.dart
│       ├── interceptors.dart
│       └── api_endpoints.dart
│
├── features/                           # 功能模块
│   ├── auth/                           # 认证模块
│   │   ├── data/
│   │   │   ├── datasources/
│   │   │   │   ├── auth_local_datasource.dart
│   │   │   │   └── auth_remote_datasource.dart
│   │   │   ├── models/
│   │   │   │   ├── login_request.dart
│   │   │   │   ├── login_response.dart
│   │   │   │   └── user_model.dart
│   │   │   └── repositories/
│   │   │       └── auth_repository_impl.dart
│   │   ├── domain/
│   │   │   ├── entities/
│   │   │   │   └── user.dart
│   │   │   ├── repositories/
│   │   │   │   └── auth_repository.dart
│   │   │   └── usecases/
│   │   │       ├── login_usecase.dart
│   │   │       ├── logout_usecase.dart
│   │   │       └── refresh_token_usecase.dart
│   │   └── presentation/
│   │       ├── pages/
│   │       │   ├── login_page.dart
│   │       │   ├── register_page.dart
│   │       │   └── forgot_password_page.dart
│   │       ├── widgets/
│   │       │   ├── login_form.dart
│   │       │   └── social_login_buttons.dart
│   │       └── providers/
│   │           └── auth_provider.dart
│   │
│   ├── home/                           # 首页模块
│   │   ├── data/
│   │   ├── domain/
│   │   └── presentation/
│   │       ├── pages/home_page.dart
│   │       ├── widgets/
│   │       │   ├── health_overview_card.dart
│   │       │   ├── upcoming_appointment_card.dart
│   │       │   └── quick_actions.dart
│   │       └── providers/
│   │
│   ├── appointment/                    # 预约模块
│   │   ├── data/
│   │   ├── domain/
│   │   └── presentation/
│   │       ├── pages/
│   │       │   ├── appointment_list_page.dart
│   │       │   ├── create_appointment_page.dart
│   │       │   └── appointment_detail_page.dart
│   │       └── widgets/
│   │
│   ├── consultation/                   # 问诊模块
│   │   ├── data/
│   │   ├── domain/
│   │   └── presentation/
│   │       ├── pages/
│   │       │   ├── consultation_list_page.dart
│   │       │   ├── chat_page.dart
│   │       │   └── video_consultation_page.dart
│   │       └── widgets/
│   │
│   ├── health_record/                  # 健康档案模块
│   │   ├── data/
│   │   ├── domain/
│   │   └── presentation/
│   │       ├── pages/
│   │       │   ├── health_record_page.dart
│   │       │   ├── medical_history_page.dart
│   │       │   └── lab_results_page.dart
│   │       └── widgets/
│   │
│   ├── health_monitoring/              # 健康监测模块
│   │   ├── data/
│   │   ├── domain/
│   │   └── presentation/
│   │       ├── pages/
│   │       │   ├── monitoring_dashboard_page.dart
│   │       │   ├── iot_devices_page.dart
│   │       │   └── data_sync_page.dart
│   │       └── widgets/
│   │           ├── health_chart.dart
│   │           └── device_card.dart
│   │
│   ├── medication/                     # 用药提醒模块
│   │   ├── data/
│   │   ├── domain/
│   │   └── presentation/
│   │
│   ├── payment/                        # 支付模块
│   │   ├── data/
│   │   ├── domain/
│   │   └── presentation/
│   │
│   └── profile/                        # 个人中心模块
│       ├── data/
│       ├── domain/
│       └── presentation/
│           ├── pages/
│           │   ├── profile_page.dart
│           │   ├── settings_page.dart
│           │   └── about_page.dart
│           └── widgets/
│
├── shared/                             # 共享模块
│   ├── widgets/                        # 通用组件
│   │   ├── buttons/
│   │   │   ├── primary_button.dart
│   │   │   └── secondary_button.dart
│   │   ├── cards/
│   │   │   ├── info_card.dart
│   │   │   └── list_tile_card.dart
│   │   ├── forms/
│   │   │   ├── custom_text_field.dart
│   │   │   └── custom_dropdown.dart
│   │   ├── loading/
│   │   │   ├── loading_indicator.dart
│   │   │   └── shimmer_loading.dart
│   │   └── dialogs/
│   │       ├── confirm_dialog.dart
│   │       └── error_dialog.dart
│   └── providers/                      # 全局Provider
│       ├── connectivity_provider.dart
│       └── theme_provider.dart
│
├── routes/                             # 路由
│   ├── app_router.dart
│   └── route_guards.dart
│
└── l10n/                               # 国际化
    ├── app_localizations.dart
    ├── app_zh.arb
    └── app_en.arb
```

---

## 4. 模块化设计

### 4.1 核心模块划分

```
┌──────────────────────────────────────────────────────────┐
│                    患者端APP 模块架构                     │
└──────────────────────────────────────────────────────────┘

1. 认证模块 (Auth Module)
   ├── 登录/注册
   ├── 生物识别登录 (Face ID/Touch ID)
   ├── 短信验证码
   ├── 微信登录
   ├── Token管理
   └── 密码找回

2. 首页模块 (Home Module)
   ├── 健康概览
   ├── 待办事项
   ├── 健康提醒
   ├── 快捷功能入口
   └── 健康资讯

3. 预约模块 (Appointment Module)
   ├── 医院列表
   ├── 科室选择
   ├── 医生排班
   ├── 在线挂号
   ├── 预约记录
   ├── 取消预约
   └── 排队提醒

4. 问诊模块 (Consultation Module)
   ├── 图文问诊
   ├── 视频问诊
   ├── 历史记录
   ├── 处方查看
   └── 费用支付

5. 档案模块 (Health Record Module)
   ├── 基本信息档案
   ├── 病历记录
   ├── 检验报告
   ├── 检查报告 (CT/MRI/B超)
   ├── 用药记录
   └── 过敏史

6. 监测模块 (Monitoring Module)
   ├── 健康数据概览
   ├── 血压监测
   ├── 血糖监测
   ├── 心率监测
   ├── 体重管理
   ├── IoT设备管理
   └── 数据同步

7. 用药模块 (Medication Module)
   ├── 用药提醒
   ├── 药品信息
   ├── 用药记录
   └── 药品相互作用

8. 支付模块 (Payment Module)
   ├── 订单列表
   ├── 微信支付
   ├── 支付宝支付
   ├── 支付记录
   └── 退款

9. 消息模块 (Message Module)
   ├── 系统通知
   ├── 预约提醒
   ├── 问诊消息
   └── 健康预警

10. 个人中心 (Profile Module)
    ├── 个人信息
    ├── 家庭成员
    ├── 就诊卡管理
    ├── 地址管理
    ├── 设置
    └── 帮助与反馈
```

### 4.2 模块依赖关系

```
┌───────────────────────────────────────────────────────────┐
│                      App Shell (外壳)                      │
│  - 路由管理                                               │
│  - 全局状态                                               │
│  - 主题管理                                               │
└───────────────────────────────────────────────────────────┘
                           │
          ┌────────────────┼────────────────┐
          │                │                │
          ▼                ▼                ▼
    ┌──────────┐    ┌──────────┐    ┌──────────┐
    │   Auth   │    │  Home    │    │ Profile  │
    │  Module  │    │  Module  │    │  Module  │
    └──────────┘    └──────────┘    └──────────┘
          │                │                │
          │                │                │
          └────────────────┼────────────────┘
                           │
          ┌────────────────┼────────────────┐
          │                │                │
          ▼                ▼                ▼
    ┌──────────┐    ┌──────────┐    ┌──────────┐
    │Appointment│   │Consult-  │    │ Health   │
    │  Module  │    │ ation    │    │ Record   │
    │          │    │  Module  │    │  Module  │
    └──────────┘    └──────────┘    └──────────┘
                           │
                           │
          ┌────────────────┼────────────────┐
          │                │                │
          ▼                ▼                ▼
    ┌──────────┐    ┌──────────┐    ┌──────────┐
    │Monitoring│    │Medication│    │ Payment  │
    │  Module  │    │  Module  │    │  Module  │
    └──────────┘    └──────────┘    └──────────┘

依赖说明：
- 所有模块都依赖 Core Layer (基础层)
- 认证模块独立，无业务依赖
- 业务模块可横向依赖 (如支付依赖预约)
- 避免循环依赖
```

---

## 5. 数据流设计

### 5.1 网络层架构

```
┌────────────────────────────────────────────────────────────┐
│                      网络请求流程                           │
└────────────────────────────────────────────────────────────┘

Page/Widget
     │
     ▼
Provider/Controller
     │
     ▼
UseCase (业务逻辑)
     │
     ▼
Repository (数据仓库)
     │
     ├────► Local DataSource (本地缓存)
     │         │
     │         ▼
     │      Hive/SQLite
     │
     └────► Remote DataSource (网络请求)
               │
               ▼
          Dio Client
               │
               ├────► Request Interceptor
               │         - 添加Token
               │         - 签名
               │         - 日志
               │
               ├────► API Gateway (8080)
               │         │
               │         ├────► Auth Service (8081)
               │         ├────► User Service (8082)
               │         ├────► Health Data Service (8083)
               │         ├────► Alert Service (8084)
               │         └────► Integration Service (8085)
               │
               └────► Response Interceptor
                         - 错误处理
                         - Token刷新
                         - 数据转换
```

### 5.2 数据同步策略

```
┌────────────────────────────────────────────────────────────┐
│                    离线数据同步方案                         │
└────────────────────────────────────────────────────────────┘

1. 写入流程 (离线优先)
   ┌──────────┐
   │ 用户操作  │
   └─────┬────┘
         │
         ▼
   ┌──────────────┐
   │ 写入本地DB   │ ◄─── 立即返回成功
   └──────┬───────┘
          │
          ▼
   ┌──────────────┐     网络可用
   │ 加入同步队列 ├───────────► 同步到服务器
   └──────┬───────┘
          │
          ▼ 网络恢复
   ┌──────────────┐
   │ 后台同步任务  │
   └──────────────┘

2. 读取流程 (缓存优先)
   ┌──────────┐
   │ 读取请求  │
   └─────┬────┘
         │
         ▼
   ┌──────────────┐
   │ 检查本地缓存  │
   └──────┬───────┘
          │
     ┌────┴────┐
     │         │
     ▼         ▼
  有效缓存   缓存过期/不存在
     │         │
     ▼         ▼
   返回     请求服务器
  缓存数据     │
               ▼
          更新缓存
               │
               ▼
            返回数据

3. 冲突解决策略
   - 时间戳优先: 最新修改胜出
   - 服务器优先: 服务器数据为准
   - 用户选择: 提示用户手动解决
```

### 5.3 状态管理方案

```
┌────────────────────────────────────────────────────────────┐
│              Riverpod 状态管理架构                          │
└────────────────────────────────────────────────────────────┘

1. Provider 类型
   ├── Provider (只读数据)
   │   └── 用于配置、常量
   │
   ├── StateProvider (简单状态)
   │   └── 用于计数器、开关
   │
   ├── StateNotifierProvider (复杂状态)
   │   └── 用于表单、列表
   │
   ├── FutureProvider (异步数据)
   │   └── 用于一次性数据加载
   │
   └── StreamProvider (实时数据)
       └── 用于WebSocket、实时监控

2. 状态流向
   UI Event → Provider → UseCase → Repository → DataSource
      ▲                                              │
      └────────────── State Update ◄─────────────────┘

3. 示例代码结构

   // Domain Layer
   abstract class AuthRepository {
     Future<User> login(String username, String password);
     Future<void> logout();
   }

   // Data Layer
   class AuthRepositoryImpl implements AuthRepository {
     final AuthRemoteDataSource remote;
     final AuthLocalDataSource local;
     
     @override
     Future<User> login(username, password) async {
       final user = await remote.login(username, password);
       await local.saveUser(user);
       return user;
     }
   }

   // Presentation Layer
   final authProvider = StateNotifierProvider<AuthNotifier, AuthState>(
     (ref) => AuthNotifier(ref.read(authRepositoryProvider))
   );

   class AuthNotifier extends StateNotifier<AuthState> {
     final AuthRepository repository;
     
     Future<void> login(username, password) async {
       state = AuthLoading();
       try {
         final user = await repository.login(username, password);
         state = AuthSuccess(user);
       } catch (e) {
         state = AuthError(e.toString());
       }
     }
   }
```

---

## 6. 安全架构

### 6.1 认证授权方案

```
┌────────────────────────────────────────────────────────────┐
│                      认证流程设计                           │
└────────────────────────────────────────────────────────────┘

1. 登录流程
   ┌──────────┐      ┌──────────┐      ┌──────────┐
   │ 用户登录  │─────►│ 后端验证  │─────►│ 返回JWT  │
   └──────────┘      └──────────┘      └──────────┘
        │                                     │
        │                                     ▼
        │                              ┌──────────────┐
        │                              │ 存储Token    │
        │                              │ (加密存储)   │
        │                              └──────────────┘
        │
        ▼
   ┌──────────────┐
   │ 生物识别绑定 │
   └──────────────┘

2. Token 结构
   {
     "access_token": "xxx",      // 访问令牌 (2小时)
     "refresh_token": "xxx",     // 刷新令牌 (7天)
     "token_type": "Bearer",
     "expires_in": 7200
   }

3. Token 刷新策略
   - 过期前5分钟自动刷新
   - 401响应时自动刷新
   - 刷新失败跳转登录页

4. 请求拦截
  dio.interceptors.add(
     InterceptorsWrapper(
       onRequest: (options, handler) {
         // 添加Token
         options.headers['Authorization'] = 'Bearer $token';
         // 添加签名
         options.headers['X-Signature'] = sign(options);
         // 添加时间戳
         options.headers['X-Timestamp'] = DateTime.now().millisecondsSinceEpoch;
         return handler.next(options);
       },
       onError: (error, handler) async {
         if (error.response?.statusCode == 401) {
           // Token过期，尝试刷新
           final newToken = await refreshToken();
           if (newToken != null) {
             // 重试请求
             return handler.resolve(await retry(error.requestOptions));
           }
         }
         return handler.next(error);
       }
     )
   );
```

### 6.2 数据安全

```
┌────────────────────────────────────────────────────────────┐
│                    数据安全策略                             │
└────────────────────────────────────────────────────────────┘

1. 传输安全
   - HTTPS (TLS 1.3)
   - 证书固定 (Certificate Pinning)
   - 请求签名 (防篡改)

2. 存储安全
   ┌──────────────────────────────────────────────┐
   │ 敏感数据存储策略                              │
   ├──────────────────────────────────────────────┤
   │ Token       → Flutter Secure Storage (Keychain/Keystore) │
   │ 密码        → 不存储                           │
   │ 个人信息    → Hive (加密)                     │
   │ 健康数据    → SQLite (加密)                   │
   │ 缓存数据    → 明文 (非敏感)                   │
   └──────────────────────────────────────────────┘

3. 代码安全
   - 代码混淆 (ProGuard/R8)
   - 反调试保护
   - Root/越狱检测

4. 隐私保护
   - 数据脱敏显示
   - 权限最小化原则
   - 用户授权机制
```

---

## 7. 性能优化

### 7.1 启动优化

```
┌────────────────────────────────────────────────────────────┐
│                     启动优化策略                            │
└────────────────────────────────────────────────────────────┘

1. 启动流程优化
   ┌──────────────────────────────────────────┐
   │ 1. Splash Screen (原生)     0-500ms      │
   │ 2. Flutter初始化            500-1000ms   │
   │ 3. 检查登录状态             1000-1200ms  │
   │ 4. 加载必要数据             1200-1500ms  │
   │ 5. 渲染首页                 1500-2000ms  │
   └──────────────────────────────────────────┘

2. 优化措施
   - 延迟加载非必要模块
   - 预缓存关键数据
   - 使用原生Splash
   - 优化路由初始化

3. 代码示例
   void main() async {
     WidgetsFlutterBinding.ensureInitialized();
     
     // 并行初始化
     await Future.wait([
       initHive(),
       initDio(),
       checkLoginStatus(),
     ]);
     
     runApp(MyApp());
   }
```

### 7.2 列表性能优化

```
┌────────────────────────────────────────────────────────────┐
│                    列表优化方案                             │
└────────────────────────────────────────────────────────────┘

1. 使用 ListView.builder
   ListView.builder(
     itemCount: items.length,
     itemExtent: 80,  // 固定高度提升性能
     itemBuilder: (context, index) {
       return ItemWidget(item: items[index]);
     }
   )

2. 分页加载
   - 每页20条数据
   - 滚动到底部自动加载
   - 使用 ScrollController 监听

3. 图片优化
   - 使用 CachedNetworkImage
   - 缩略图 + 原图
   - 内存缓存 + 磁盘缓存

4. 避免重复构建
   - 使用 const 构造函数
   - 使用 Selector 精准刷新
   - 避免在 build 方法中创建对象
```

### 7.3 内存优化

```
┌────────────────────────────────────────────────────────────┐
│                    内存优化策略                             │
└────────────────────────────────────────────────────────────┘

1. 图片缓存管理
   - 最大内存缓存: 100MB
   - 最大磁盘缓存: 500MB
   - 自动清理过期缓存

2. 对象生命周期管理
   - 使用 AutoDispose 自动释放
   - 页面销毁时清理资源
   - 避免内存泄漏

3. 大数据处理
   - 流式处理 (Stream)
   - 分批加载
   - 压缩存储
```

---

## 8. 部署架构

### 8.1 构建配置

```
┌────────────────────────────────────────────────────────────┐
│                    构建配置管理                             │
└────────────────────────────────────────────────────────────┘

1. 环境配置
   lib/
     config/
       app_config.dart
       app_config_dev.dart
       app_config_staging.dart
       app_config_prod.dart

2. 构建命令
   # 开发环境
   flutter run --flavor dev -t lib/main_dev.dart
   
   # 测试环境
   flutter build apk --flavor staging -t lib/main_staging.dart
   
   # 生产环境
   flutter build apk --release --flavor prod -t lib/main_prod.dart
   flutter build ios --release --flavor prod -t lib/main_prod.dart

3. 配置切换
   class AppConfig {
     static late AppConfig _instance;
     
     static void initialize(Flavor flavor) {
       switch (flavor) {
         case Flavor.dev:
           _instance = AppConfig._dev();
           break;
         case Flavor.staging:
           _instance = AppConfig._staging();
           break;
         case Flavor.prod:
           _instance = AppConfig._prod();
           break;
       }
     }
     
     String get apiBaseUrl;
     String get appName;
     bool get enableLogging;
   }
```

### 8.2 CI/CD 流程

```
┌────────────────────────────────────────────────────────────┐
│                      CI/CD 流程                             │
└────────────────────────────────────────────────────────────┘

1. 开发流程
   Git Push → 自动构建 → 单元测试 → 集成测试 → 通知结果

2. 发布流程
   创建Tag → 构建Release包 → 自动化测试 → 
   内测分发 → 灰度发布 → 全量发布

3. 自动化脚本 (GitHub Actions)
   name: Build and Deploy
   
   on:
     push:
       tags:
         - 'v*'
   
   jobs:
     build:
       runs-on: macos-latest
       steps:
         - uses: actions/checkout@v3
         - uses: subosito/flutter-action@v2
         - run: flutter pub get
         - run: flutter test
         - run: flutter build apk --release
         - run: flutter build ios --release --no-codesign
```

---

## 9. 监控与日志

### 9.1 崩溃监控

```
┌────────────────────────────────────────────────────────────┐
│                   崩溃监控方案                              │
└────────────────────────────────────────────────────────────┘

1. 使用 Firebase Crashlytics
   - 自动收集崩溃日志
   - 用户影响分析
   - 实时告警

2. 自定义日志
   void logError(dynamic error, StackTrace stackTrace) {
     FirebaseCrashlytics.instance.recordError(
       error,
       stackTrace,
       reason: 'Custom error log',
       information: ['Additional context'],
     );
   }
```

### 9.2 性能监控

```
┌────────────────────────────────────────────────────────────┐
│                   性能监控方案                              │
└────────────────────────────────────────────────────────────┘

1. Firebase Performance
   - 页面加载时间
   - 网络请求耗时
   - 自定义性能指标

2. 自定义监控
   class PerformanceMonitor {
     static void trackPageLoad(String pageName, Duration duration) {
       // 上报页面加载时间
       analytics.logEvent(
         name: 'page_load',
         parameters: {
           'page': pageName,
           'duration_ms': duration.inMilliseconds,
         },
       );
     }
   }
```

---

## 10. 总结

### 10.1 架构优势

| 优势 | 说明 |
|------|------|
| **跨平台一致性** | Flutter一套代码，iOS/Android体验一致 |
| **高性能** | 60fps流畅体验，接近原生性能 |
| **可维护性** | Clean Architecture分层清晰，职责单一 |
| **可测试性** | 依赖注入，便于单元测试和集成测试 |
| **可扩展性** | 模块化设计，新功能易于添加 |
| **安全性** | 多层安全防护，数据加密存储 |

### 10.2 技术亮点

1. **Flutter 3.19+** - 最新稳定版本，性能优秀
2. **Riverpod** - 类型安全的状态管理
3. **Clean Architecture** - 清晰的分层架构
4. **离线优先** - 本地优先，提升用户体验
5. **模块化设计** - 功能解耦，团队协作友好

### 10.3 下一步工作

- [ ] 详细UI/UX设计规范制定
- [ ] 组件库开发
- [ ] 核心模块开发
- [ ] 与后端API联调
- [ ] 自动化测试覆盖
- [ ] 性能优化调优

---

*文档版本：v1.0*  
*最后更新：2026-03-10*
