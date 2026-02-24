# 健康管理系统 - 系统架构设计文档

> 版本：v1.0  
> 创建日期：2026-02-23  
> 架构设计师：AI Assistant

---

## 目录

1. [系统概述](#1-系统概述)
2. [整体架构图](#2-整体架构图)
3. [技术选型详情](#3-技术选型详情)
4. [模块划分](#4-模块划分)
5. [项目目录结构](#5-项目目录结构)
6. [数据库表设计](#6-数据库表设计)
7. [接口设计规范](#7-接口设计规范)
8. [部署架构](#8-部署架构)

---

## 1. 系统概述

### 1.1 项目背景

健康管理系统是一个面向个人用户的健康管理平台，旨在帮助用户记录、管理和分析个人健康数据，提供科学的健康建议和预警服务。

### 1.2 系统目标

- 🎯 提供全面的健康数据记录功能（体重、血压、血糖、运动、饮食等）
- 🎯 实现健康数据的可视化分析
- 🎯 提供个性化的健康建议和预警
- 🎯 支持多终端访问（Web、移动端）
- 🎯 保障用户数据的安全性和隐私性

### 1.3 设计原则

| 原则 | 说明 |
|------|------|
| 高可用性 | 系统可用性 ≥ 99.9% |
| 可扩展性 | 采用微服务架构，支持水平扩展 |
| 安全性 | 数据加密存储，接口鉴权访问 |
| 易维护性 | 模块化设计，清晰的代码结构 |
| 高性能 | 响应时间 < 500ms（95分位） |

---

## 2. 整体架构图

### 2.1 系统架构总览

```
┌─────────────────────────────────────────────────────────────────────────┐
│                            客户端层 (Client Layer)                        │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                          │
│    ┌──────────────┐      ┌──────────────┐      ┌──────────────┐         │
│    │   Web 端     │      │  移动端 H5   │      │  小程序端    │         │
│    │  (Vue 3)     │      │  (Vue 3)     │      │  (UniApp)    │         │
│    └──────────────┘      └──────────────┘      └──────────────┘         │
│                                                                          │
└─────────────────────────────────────────────────────────────────────────┘
                                    │
                                    ▼
┌─────────────────────────────────────────────────────────────────────────┐
│                           网关层 (Gateway Layer)                          │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                          │
│    ┌──────────────────────────────────────────────────────────────┐     │
│    │                    Nginx (负载均衡 + 反向代理)                 │     │
│    └──────────────────────────────────────────────────────────────┘     │
│                                    │                                     │
│    ┌──────────────────────────────────────────────────────────────┐     │
│    │              Spring Cloud Gateway (API 网关)                  │     │
│    │    - 路由转发  - 统一鉴权  - 限流熔断  - 日志记录              │     │
│    └──────────────────────────────────────────────────────────────┘     │
│                                                                          │
└─────────────────────────────────────────────────────────────────────────┘
                                    │
                                    ▼
┌─────────────────────────────────────────────────────────────────────────┐
│                          服务层 (Service Layer)                           │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                          │
│  ┌─────────────────┐  ┌─────────────────┐  ┌─────────────────┐          │
│  │   用户服务      │  │   健康档案服务   │  │   数据记录服务   │          │
│  │  user-service   │  │  health-profile │  │  data-record    │          │
│  │                 │  │                 │  │                 │          │
│  │ - 用户注册登录  │  │ - 个人健康档案  │  │ - 体重/血压记录 │          │
│  │ - 权限管理      │  │ - 病史管理      │  │ - 血糖/心率记录 │          │
│  │ - 角色管理      │  │ - 过敏史管理    │  │ - 睡眠质量记录  │          │
│  └─────────────────┘  └─────────────────┘  └─────────────────┘          │
│                                                                          │
│  ┌─────────────────┐  ┌─────────────────┐  ┌─────────────────┐          │
│  │   运动服务      │  │   饮食服务      │  │   提醒服务      │          │
│  │  sport-service  │  │  diet-service   │  │ remind-service  │          │
│  │                 │  │                 │  │                 │          │
│  │ - 运动记录      │  │ - 饮食记录      │  │ - 用药提醒      │          │
│  │ - 运动计划      │  │ - 营养分析      │  │ - 体检提醒      │          │
│  │ - 卡路里计算    │  │ - 食谱推荐      │  │ - 健康预警      │          │
│  └─────────────────┘  └─────────────────┘  └─────────────────┘          │
│                                                                          │
│  ┌─────────────────┐  ┌─────────────────┐  ┌─────────────────┐          │
│  │   报告服务      │  │   消息服务      │  │   文件服务      │          │
│  │  report-service │  │ message-service │  │  file-service   │          │
│  │                 │  │                 │  │                 │          │
│  │ - 健康报告生成  │  │ - 站内消息      │  │ - 文件上传      │          │
│  │ - 趋势分析      │  │ - 消息推送      │  │ - 图片处理      │          │
│  │ - 数据导出      │  │ - 通知管理      │  │ - 文件存储      │          │
│  └─────────────────┘  └─────────────────┘  └─────────────────┘          │
│                                                                          │
└─────────────────────────────────────────────────────────────────────────┘
                                    │
                                    ▼
┌─────────────────────────────────────────────────────────────────────────┐
│                        数据层 (Data Layer)                                │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                          │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐  ┌────────────┐  │
│  │  PostgreSQL  │  │    Redis     │  │ Elasticsearch│  │   MinIO    │  │
│  │  (主数据库)   │  │  (缓存/会话) │  │ (日志/搜索)   │  │ (对象存储) │  │
│  └──────────────┘  └──────────────┘  └──────────────┘  └────────────┘  │
│                                                                          │
└─────────────────────────────────────────────────────────────────────────┘
                                    │
                                    ▼
┌─────────────────────────────────────────────────────────────────────────┐
│                        基础设施层 (Infrastructure Layer)                   │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                          │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐  ┌────────────┐  │
│  │   Nacos      │  │   RocketMQ   │  │   Sentinel   │  │   Skywalking│  │
│  │ (注册/配置)   │  │ (消息队列)   │  │ (流量控制)   │  │ (链路追踪) │  │
│  └──────────────┘  └──────────────┘  └──────────────┘  └────────────┘  │
│                                                                          │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐                   │
│  │   Docker     │  │  Kubernetes  │  │   Jenkins    │                   │
│  │ (容器化)     │  │ (容器编排)   │  │ (CI/CD)      │                   │
│  └──────────────┘  └──────────────┘  └──────────────┘                   │
│                                                                          │
└─────────────────────────────────────────────────────────────────────────┘
```

### 2.2 数据流向图

```
┌──────────────────────────────────────────────────────────────────┐
│                        用户操作流程                               │
└──────────────────────────────────────────────────────────────────┘

用户登录:
  Client → Gateway → User Service → MySQL/Redis → 返回Token

记录健康数据:
  Client → Gateway → Data Record Service 
         → MySQL(持久化) + Redis(缓存) + RocketMQ(异步通知)
         → Remind Service(预警检测) → 推送消息

生成健康报告:
  Client → Gateway → Report Service 
         → MySQL(历史数据) → 计算分析 → MySQL(报告存储)
         → File Service(PDF导出) → 返回报告

```

---

## 3. 技术选型详情

### 3.1 后端技术栈

| 技术组件 | 版本 | 用途 | 选型理由 |
|---------|------|------|---------|
| **Java** | 17 | 开发语言 | 长期支持版本，性能优秀，生态成熟 |
| **Spring Boot** | 3.2.x | 基础框架 | 快速开发，自动配置，生产就绪 |
| **Spring Cloud** | 2023.x | 微服务框架 | 完整的微服务解决方案 |
| **Spring Cloud Gateway** | 4.1.x | API网关 | 高性能，功能丰富，易于扩展 |
| **Nacos** | 2.3.x | 注册中心/配置中心 | 阿里开源，功能全面，中文社区活跃 |
| **MyBatis-Plus** | 3.5.x | ORM框架 | 简化CRUD，代码生成，性能优秀 |
| **PostgreSQL** | 16.x | 关系型数据库 | 开源免费，功能强大，支持JSON，性能优秀 |
| **Redis** | 7.2 | 缓存/分布式锁 | 高性能，支持多种数据结构 |
| **RocketMQ** | 5.1.x | 消息队列 | 阿里开源，高可靠，支持事务消息 |
| **Sentinel** | 1.8.x | 流量控制 | 熔断降级，限流保护 |
| **Elasticsearch** | 8.x | 搜索引擎 | 日志检索，全文搜索 |
| **MinIO** | Latest | 对象存储 | 开源，兼容S3协议，易于部署 |
| **JWT** | 0.12.x | 认证授权 | 无状态，跨域友好 |
| **Swagger/Knife4j** | 4.x | API文档 | 自动生成，在线调试 |
| **Docker** | 24.x | 容器化 | 标准化部署，环境一致性 |
| **Kubernetes** | 1.28+ | 容器编排 | 自动扩缩容，高可用 |

### 3.2 前端技术栈

| 技术组件 | 版本 | 用途 | 选型理由 |
|---------|------|------|---------|
| **Vue.js** | 3.4.x | 前端框架 | 响应式，组合式API，TypeScript支持 |
| **TypeScript** | 5.x | 开发语言 | 类型安全，提升代码质量 |
| **Vite** | 5.x | 构建工具 | 快速冷启动，热更新 |
| **Element Plus** | 2.5.x | UI组件库 | Vue3生态，组件丰富，中文友好 |
| **Pinia** | 2.x | 状态管理 | Vue3推荐，轻量，TypeScript友好 |
| **Vue Router** | 4.x | 路由管理 | 官方路由，功能完整 |
| **Axios** | 1.6.x | HTTP客户端 | 拦截器，取消请求，转换器 |
| **ECharts** | 5.x | 图表库 | 功能强大，支持健康数据可视化 |
| **Day.js** | 1.x | 日期处理 | 轻量，API友好 |
| **VueUse** | 10.x | 组合式工具库 | 实用工具函数 |

### 3.3 开发工具

| 工具 | 用途 |
|------|------|
| IntelliJ IDEA | 后端开发IDE |
| VS Code | 前端开发IDE |
| Navicat | 数据库管理 |
| Redis Desktop Manager | Redis管理 |
| Postman | API测试 |
| Git | 版本控制 |
| Jenkins | CI/CD流水线 |
| SonarQube | 代码质量检查 |

---

## 4. 模块划分

### 4.1 后端服务模块

```
健康管理系统（后端）
│
├── health-gateway (网关服务)
│   ├── 路由配置
│   ├── 全局过滤器
│   ├── 跨域处理
│   └── 限流熔断
│
├── health-common (公共模块)
│   ├── common-core (核心工具类)
│   ├── common-redis (Redis配置)
│   ├── common-security (安全认证)
│   ├── common-log (日志处理)
│   └── common-swagger (API文档)
│
├── health-user (用户服务)
│   ├── 用户注册/登录
│   ├── 用户信息管理
│   ├── 角色权限管理
│   └── 第三方登录
│
├── health-profile (健康档案服务)
│   ├── 个人健康档案
│   ├── 家族病史管理
│   ├── 过敏史管理
│   └── 慢性病管理
│
├── health-record (数据记录服务)
│   ├── 体重记录
│   ├── 血压记录
│   ├── 血糖记录
│   ├── 心率记录
│   ├── 体温记录
│   └── 睡眠记录
│
├── health-sport (运动服务)
│   ├── 运动记录
│   ├── 运动计划
│   ├── 卡路里计算
│   └── 运动目标
│
├── health-diet (饮食服务)
│   ├── 饮食记录
│   ├── 营养分析
│   ├── 食谱管理
│   └── 饮水记录
│
├── health-remind (提醒服务)
│   ├── 用药提醒
│   ├── 体检提醒
│   ├── 健康预警
│   └── 自定义提醒
│
├── health-report (报告服务)
│   ├── 健康报告生成
│   ├── 趋势分析
│   ├── 数据对比
│   └── 报告导出
│
├── health-message (消息服务)
│   ├── 站内消息
│   ├── 消息推送
│   ├── 短信通知
│   └── 邮件通知
│
└── health-file (文件服务)
    ├── 文件上传
    ├── 文件下载
    ├── 图片处理
    └── 文件预览
```

### 4.2 前端模块

```
健康管理系统（前端）
│
├── views (页面视图)
│   ├── login (登录注册)
│   ├── dashboard (仪表盘/首页)
│   ├── profile (健康档案)
│   ├── record (数据记录)
│   ├── sport (运动管理)
│   ├── diet (饮食管理)
│   ├── remind (提醒中心)
│   ├── report (健康报告)
│   ├── message (消息中心)
│   └── system (系统管理)
│
├── components (公共组件)
│   ├── charts (图表组件)
│   ├── forms (表单组件)
│   ├── tables (表格组件)
│   └── common (通用组件)
│
├── api (接口模块)
│   ├── user (用户接口)
│   ├── profile (档案接口)
│   ├── record (记录接口)
│   └── ...
│
├── stores (状态管理)
│   ├── user (用户状态)
│   ├── app (应用状态)
│   └── ...
│
└── utils (工具函数)
    ├── request (请求封装)
    ├── auth (认证工具)
    ├── date (日期工具)
    └── validate (验证工具)
```

---

## 5. 项目目录结构

### 5.1 整体项目结构

```
health-manager-system/
│
├── docs/                          # 文档目录
│   ├── architecture.md            # 架构设计文档
│   ├── database-design.md         # 数据库设计文档
│   ├── api-document.md            # API接口文档
│   └── deployment-guide.md        # 部署指南
│
├── backend/                       # 后端项目
│   ├── health-gateway/            # 网关服务
│   ├── health-common/             # 公共模块
│   ├── health-user/               # 用户服务
│   ├── health-profile/            # 健康档案服务
│   ├── health-record/             # 数据记录服务
│   ├── health-sport/              # 运动服务
│   ├── health-diet/               # 饮食服务
│   ├── health-remind/             # 提醒服务
│   ├── health-report/             # 报告服务
│   ├── health-message/            # 消息服务
│   ├── health-file/               # 文件服务
│   ├── sql/                       # SQL脚本
│   └── pom.xml                    # Maven父POM
│
├── frontend/                      # 前端项目
│   ├── public/                    # 静态资源
│   ├── src/                       # 源代码
│   ├── package.json               # NPM配置
│   ├── vite.config.ts             # Vite配置
│   └── tsconfig.json              # TypeScript配置
│
├── deploy/                        # 部署配置
│   ├── docker/                    # Docker配置
│   ├── k8s/                       # Kubernetes配置
│   └── nginx/                     # Nginx配置
│
├── scripts/                       # 脚本工具
│   ├── build.sh                   # 构建脚本
│   ├── deploy.sh                  # 部署脚本
│   └── init-db.sh                 # 数据库初始化
│
├── .gitignore                     # Git忽略配置
├── README.md                      # 项目说明
└── LICENSE                        # 许可证
```

### 5.2 后端服务标准结构（以 user-service 为例）

```
health-user/
│
├── src/
│   ├── main/
│   │   ├── java/com/health/user/
│   │   │   ├── HealthUserApplication.java    # 启动类
│   │   │   │
│   │   │   ├── controller/                   # 控制器层
│   │   │   │   ├── UserController.java
│   │   │   │   ├── AuthController.java
│   │   │   │   └── RoleController.java
│   │   │   │
│   │   │   ├── service/                      # 服务层
│   │   │   │   ├── UserService.java
│   │   │   │   ├── AuthService.java
│   │   │   │   ├── impl/
│   │   │   │   │   ├── UserServiceImpl.java
│   │   │   │   │   └── AuthServiceImpl.java
│   │   │   │   └── facade/                   # 远程服务调用
│   │   │   │
│   │   │   ├── mapper/                       # 数据访问层
│   │   │   │   ├── UserMapper.java
│   │   │   │   └── RoleMapper.java
│   │   │   │
│   │   │   ├── entity/                       # 实体类
│   │   │   │   ├── User.java
│   │   │   │   ├── Role.java
│   │   │   │   └── UserRole.java
│   │   │   │
│   │   │   ├── dto/                          # 数据传输对象
│   │   │   │   ├── request/
│   │   │   │   │   ├── LoginRequest.java
│   │   │   │   │   └── RegisterRequest.java
│   │   │   │   └── response/
│   │   │   │       ├── UserInfoResponse.java
│   │   │   │       └── LoginResponse.java
│   │   │   │
│   │   │   ├── vo/                           # 视图对象
│   │   │   │   └── UserVO.java
│   │   │   │
│   │   │   ├── convert/                      # 对象转换
│   │   │   │   └── UserConvert.java
│   │   │   │
│   │   │   ├── config/                       # 配置类
│   │   │   │   ├── WebMvcConfig.java
│   │   │   │   └── SecurityConfig.java
│   │   │   │
│   │   │   ├── aspect/                       # 切面
│   │   │   │   └── LogAspect.java
│   │   │   │
│   │   │   ├── enums/                        # 枚举类
│   │   │   │   └── UserStatusEnum.java
│   │   │   │
│   │   │   ├── exception/                    # 异常处理
│   │   │   │   └── UserException.java
│   │   │   │
│   │   │   └── constant/                     # 常量
│   │   │       └── UserConstants.java
│   │   │
│   │   └── resources/
│   │       ├── application.yml               # 主配置文件
│   │       ├── application-dev.yml           # 开发环境配置
│   │       ├── application-prod.yml          # 生产环境配置
│   │       ├── mapper/                       # MyBatis XML
│   │       │   ├── UserMapper.xml
│   │       │   └── RoleMapper.xml
│   │       └── logback-spring.xml            # 日志配置
│   │
│   └── test/                                 # 测试代码
│       └── java/com/health/user/
│           ├── service/
│           │   └── UserServiceTest.java
│           └── controller/
│               └── UserControllerTest.java
│
├── Dockerfile                                # Docker构建文件
└── pom.xml                                   # Maven配置
```

### 5.3 前端项目结构

```
frontend/
│
├── public/
│   ├── favicon.ico
│   └── index.html
│
├── src/
│   ├── main.ts                      # 入口文件
│   ├── App.vue                      # 根组件
│   │
│   ├── api/                         # API接口
│   │   ├── user.ts
│   │   ├── profile.ts
│   │   ├── record.ts
│   │   └── types.ts                 # 接口类型定义
│   │
│   ├── assets/                      # 静态资源
│   │   ├── images/
│   │   ├── styles/
│   │   │   ├── index.scss
│   │   │   ├── variables.scss
│   │   │   └── mixins.scss
│   │   └── icons/
│   │
│   ├── components/                  # 公共组件
│   │   ├── charts/
│   │   │   ├── LineChart.vue
│   │   │   ├── PieChart.vue
│   │   │   └── BarChart.vue
│   │   ├── forms/
│   │   │   ├── SearchForm.vue
│   │   │   └── FilterForm.vue
│   │   └── common/
│   │       ├── Pagination.vue
│   │       ├── Upload.vue
│   │       └── Empty.vue
│   │
│   ├── composables/                 # 组合式函数
│   │   ├── useTable.ts
│   │   ├── useForm.ts
│   │   └── usePermission.ts
│   │
│   ├── directives/                  # 自定义指令
│   │   ├── permission.ts
│   │   └── loading.ts
│   │
│   ├── layouts/                     # 布局组件
│   │   ├── default/
│   │   │   ├── index.vue
│   │   │   ├── Header.vue
│   │   │   ├── Sidebar.vue
│   │   │   └── Footer.vue
│   │   └── blank/
│   │       └── index.vue
│   │
│   ├── router/                      # 路由配置
│   │   ├── index.ts
│   │   ├── routes.ts
│   │   └── guards.ts
│   │
│   ├── stores/                      # 状态管理
│   │   ├── index.ts
│   │   ├── modules/
│   │   │   ├── user.ts
│   │   │   ├── app.ts
│   │   │   └── permission.ts
│   │   └── types.ts
│   │
│   ├── utils/                       # 工具函数
│   │   ├── request.ts               # Axios封装
│   │   ├── auth.ts                  # 认证工具
│   │   ├── storage.ts               # 存储工具
│   │   ├── date.ts                  # 日期工具
│   │   ├── validate.ts              # 验证工具
│   │   └── common.ts                # 通用工具
│   │
│   └── views/                       # 页面视图
│       ├── login/
│       │   └── index.vue
│       ├── dashboard/
│       │   └── index.vue
│       ├── profile/
│       │   ├── index.vue
│       │   ├── edit.vue
│       │   └── detail.vue
│       ├── record/
│       │   ├── weight/
│       │   ├── blood-pressure/
│       │   ├── blood-sugar/
│       │   └── sleep/
│       ├── sport/
│       │   ├── record/
│       │   └── plan/
│       ├── diet/
│       │   ├── record/
│       │   └── nutrition/
│       ├── remind/
│       │   └── index.vue
│       ├── report/
│       │   ├── index.vue
│       │   └── detail.vue
│       ├── message/
│       │   └── index.vue
│       └── system/
│           ├── user/
│           ├── role/
│           └── menu/
│
├── .env                             # 环境变量
├── .env.development
├── .env.production
├── .eslintrc.js                     # ESLint配置
├── .prettierrc                      # Prettier配置
├── index.html
├── package.json
├── tsconfig.json
├── vite.config.ts
└── README.md
```

---

## 6. 数据库表设计

### 6.1 数据库设计原则

- 遵循第三范式，减少数据冗余
- 合理使用索引，提升查询性能
- 统一字符集：UTF8
- 所有表包含 `created_at` 和 `updated_at` 字段
- 逻辑删除优先于物理删除
- 使用 SERIAL/BIGSERIAL 作为自增主键
- 使用 TIMESTAMP WITH TIME ZONE 处理时间

### 6.2 核心表设计

#### 6.2.1 用户相关表

##### 用户表 (sys_user)

| 字段名 | 类型 | 长度 | 必填 | 默认值 | 说明 |
|--------|------|------|------|--------|------|
| id | BIGINT | - | Y | - | 主键ID |
| username | VARCHAR | 50 | Y | - | 用户名 |
| password | VARCHAR | 255 | Y | - | 密码(加密) |
| nickname | VARCHAR | 50 | N | NULL | 昵称 |
| avatar | VARCHAR | 500 | N | NULL | 头像URL |
| email | VARCHAR | 100 | N | NULL | 邮箱 |
| phone | VARCHAR | 20 | N | NULL | 手机号 |
| gender | TINYINT | - | N | 0 | 性别(0未知 1男 2女) |
| birthday | DATE | - | N | NULL | 出生日期 |
| status | TINYINT | - | Y | 1 | 状态(0禁用 1正常) |
| last_login_time | DATETIME | - | N | NULL | 最后登录时间 |
| last_login_ip | VARCHAR | 50 | N | NULL | 最后登录IP |
| created_at | DATETIME | - | Y | CURRENT_TIMESTAMP | 创建时间 |
| updated_at | DATETIME | - | Y | CURRENT_TIMESTAMP | 更新时间 |
| deleted | TINYINT | - | Y | 0 | 删除标记(0正常 1删除) |

**索引：**
- PRIMARY KEY (id)
- UNIQUE KEY uk_username (username)
- UNIQUE KEY uk_phone (phone)
- KEY idx_status (status)

```sql
CREATE TABLE sys_user (
  id BIGSERIAL PRIMARY KEY,
  username VARCHAR(50) NOT NULL UNIQUE,
  password VARCHAR(255) NOT NULL,
  nickname VARCHAR(50) DEFAULT NULL,
  avatar VARCHAR(500) DEFAULT NULL,
  email VARCHAR(100) DEFAULT NULL,
  phone VARCHAR(20) DEFAULT NULL UNIQUE,
  gender SMALLINT DEFAULT 0,
  birthday DATE DEFAULT NULL,
  status SMALLINT NOT NULL DEFAULT 1,
  last_login_time TIMESTAMPTZ DEFAULT NULL,
  last_login_ip VARCHAR(50) DEFAULT NULL,
  created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
  deleted SMALLINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_sys_user_status ON sys_user(status);

COMMENT ON TABLE sys_user IS '用户表';
COMMENT ON COLUMN sys_user.id IS '主键ID';
COMMENT ON COLUMN sys_user.username IS '用户名';
COMMENT ON COLUMN sys_user.password IS '密码(加密)';
COMMENT ON COLUMN sys_user.nickname IS '昵称';
COMMENT ON COLUMN sys_user.avatar IS '头像URL';
COMMENT ON COLUMN sys_user.email IS '邮箱';
COMMENT ON COLUMN sys_user.phone IS '手机号';
COMMENT ON COLUMN sys_user.gender IS '性别(0未知 1男 2女)';
COMMENT ON COLUMN sys_user.birthday IS '出生日期';
COMMENT ON COLUMN sys_user.status IS '状态(0禁用 1正常)';
COMMENT ON COLUMN sys_user.last_login_time IS '最后登录时间';
COMMENT ON COLUMN sys_user.last_login_ip IS '最后登录IP';
COMMENT ON COLUMN sys_user.created_at IS '创建时间';
COMMENT ON COLUMN sys_user.updated_at IS '更新时间';
COMMENT ON COLUMN sys_user.deleted IS '删除标记(0正常 1删除)';
```

##### 角色表 (sys_role)

| 字段名 | 类型 | 长度 | 必填 | 默认值 | 说明 |
|--------|------|------|------|--------|------|
| id | BIGINT | - | Y | - | 主键ID |
| role_name | VARCHAR | 50 | Y | - | 角色名称 |
| role_code | VARCHAR | 50 | Y | - | 角色编码 |
| description | VARCHAR | 255 | N | NULL | 角色描述 |
| status | TINYINT | - | Y | 1 | 状态(0禁用 1正常) |
| created_at | DATETIME | - | Y | CURRENT_TIMESTAMP | 创建时间 |
| updated_at | DATETIME | - | Y | CURRENT_TIMESTAMP | 更新时间 |
| deleted | TINYINT | - | Y | 0 | 删除标记 |

```sql
CREATE TABLE sys_role (
  id BIGSERIAL PRIMARY KEY,
  role_name VARCHAR(50) NOT NULL,
  role_code VARCHAR(50) NOT NULL UNIQUE,
  description VARCHAR(255) DEFAULT NULL,
  status SMALLINT NOT NULL DEFAULT 1,
  created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
  deleted SMALLINT NOT NULL DEFAULT 0
);

COMMENT ON TABLE sys_role IS '角色表';
COMMENT ON COLUMN sys_role.role_name IS '角色名称';
COMMENT ON COLUMN sys_role.role_code IS '角色编码';
COMMENT ON COLUMN sys_role.description IS '角色描述';
COMMENT ON COLUMN sys_role.status IS '状态(0禁用 1正常)';
```

##### 用户角色关联表 (sys_user_role)

```sql
CREATE TABLE sys_user_role (
  id BIGSERIAL PRIMARY KEY,
  user_id BIGINT NOT NULL,
  role_id BIGINT NOT NULL,
  created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE (user_id, role_id)
);

CREATE INDEX idx_sys_user_role_user_id ON sys_user_role(user_id);
CREATE INDEX idx_sys_user_role_role_id ON sys_user_role(role_id);

COMMENT ON TABLE sys_user_role IS '用户角色关联表';
```

#### 6.2.2 健康档案表

##### 个人健康档案表 (health_profile)

| 字段名 | 类型 | 长度 | 必填 | 默认值 | 说明 |
|--------|------|------|------|--------|------|
| id | BIGINT | - | Y | - | 主键ID |
| user_id | BIGINT | - | Y | - | 用户ID |
| height | DECIMAL | 5,2 | N | NULL | 身高(cm) |
| weight | DECIMAL | 5,2 | N | NULL | 体重(kg) |
| blood_type | VARCHAR | 5 | N | NULL | 血型(A/B/AB/O) |
| id_card | VARCHAR | 18 | N | NULL | 身份证号 |
| emergency_contact | VARCHAR | 50 | N | NULL | 紧急联系人 |
| emergency_phone | VARCHAR | 20 | N | NULL | 紧急联系电话 |
| address | VARCHAR | 255 | N | NULL | 居住地址 |
| medical_history | TEXT | - | N | NULL | 病史描述 |
| allergy_history | TEXT | - | N | NULL | 过敏史 |
| family_history | TEXT | - | N | NULL | 家族病史 |
| created_at | DATETIME | - | Y | CURRENT_TIMESTAMP | 创建时间 |
| updated_at | DATETIME | - | Y | CURRENT_TIMESTAMP | 更新时间 |

```sql
CREATE TABLE health_profile (
  id BIGSERIAL PRIMARY KEY,
  user_id BIGINT NOT NULL UNIQUE,
  height DECIMAL(5,2) DEFAULT NULL,
  weight DECIMAL(5,2) DEFAULT NULL,
  blood_type VARCHAR(5) DEFAULT NULL,
  id_card VARCHAR(18) DEFAULT NULL,
  emergency_contact VARCHAR(50) DEFAULT NULL,
  emergency_phone VARCHAR(20) DEFAULT NULL,
  address VARCHAR(255) DEFAULT NULL,
  medical_history TEXT DEFAULT NULL,
  allergy_history TEXT DEFAULT NULL,
  family_history TEXT DEFAULT NULL,
  created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE health_profile IS '个人健康档案表';
COMMENT ON COLUMN health_profile.user_id IS '用户ID';
COMMENT ON COLUMN health_profile.height IS '身高(cm)';
COMMENT ON COLUMN health_profile.weight IS '体重(kg)';
COMMENT ON COLUMN health_profile.blood_type IS '血型(A/B/AB/O)';
COMMENT ON COLUMN health_profile.id_card IS '身份证号';
COMMENT ON COLUMN health_profile.emergency_contact IS '紧急联系人';
COMMENT ON COLUMN health_profile.emergency_phone IS '紧急联系电话';
COMMENT ON COLUMN health_profile.address IS '居住地址';
COMMENT ON COLUMN health_profile.medical_history IS '病史描述';
COMMENT ON COLUMN health_profile.allergy_history IS '过敏史';
COMMENT ON COLUMN health_profile.family_history IS '家族病史';
```

#### 6.2.3 健康数据记录表

##### 体重记录表 (health_weight_record)

```sql
CREATE TABLE health_weight_record (
  id BIGSERIAL PRIMARY KEY,
  user_id BIGINT NOT NULL,
  weight DECIMAL(5,2) NOT NULL,
  bmi DECIMAL(4,2) DEFAULT NULL,
  body_fat_rate DECIMAL(4,2) DEFAULT NULL,
  record_date DATE NOT NULL,
  record_time TIME DEFAULT NULL,
  remark VARCHAR(255) DEFAULT NULL,
  created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
  deleted SMALLINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_health_weight_user_date ON health_weight_record(user_id, record_date);

COMMENT ON TABLE health_weight_record IS '体重记录表';
COMMENT ON COLUMN health_weight_record.weight IS '体重(kg)';
COMMENT ON COLUMN health_weight_record.bmi IS 'BMI指数';
COMMENT ON COLUMN health_weight_record.body_fat_rate IS '体脂率(%)';
```

##### 血压记录表 (health_blood_pressure_record)

```sql
CREATE TABLE health_blood_pressure_record (
  id BIGSERIAL PRIMARY KEY,
  user_id BIGINT NOT NULL,
  systolic INT NOT NULL,
  diastolic INT NOT NULL,
  pulse INT DEFAULT NULL,
  status SMALLINT DEFAULT 0,
  measure_position SMALLINT DEFAULT 1,
  record_date DATE NOT NULL,
  record_time TIME NOT NULL,
  remark VARCHAR(255) DEFAULT NULL,
  created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
  deleted SMALLINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_health_bp_user_date ON health_blood_pressure_record(user_id, record_date);

COMMENT ON TABLE health_blood_pressure_record IS '血压记录表';
COMMENT ON COLUMN health_blood_pressure_record.systolic IS '收缩压(高压mmHg)';
COMMENT ON COLUMN health_blood_pressure_record.diastolic IS '舒张压(低压mmHg)';
COMMENT ON COLUMN health_blood_pressure_record.pulse IS '脉搏(次/分)';
COMMENT ON COLUMN health_blood_pressure_record.status IS '状态(0正常 1偏高 2偏低)';
COMMENT ON COLUMN health_blood_pressure_record.measure_position IS '测量部位(1左臂 2右臂)';
```

##### 血糖记录表 (health_blood_sugar_record)

```sql
CREATE TABLE health_blood_sugar_record (
  id BIGSERIAL PRIMARY KEY,
  user_id BIGINT NOT NULL,
  blood_sugar DECIMAL(4,1) NOT NULL,
  measure_type SMALLINT NOT NULL,
  status SMALLINT DEFAULT 0,
  record_date DATE NOT NULL,
  record_time TIME NOT NULL,
  remark VARCHAR(255) DEFAULT NULL,
  created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
  deleted SMALLINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_health_bs_user_date ON health_blood_sugar_record(user_id, record_date);

COMMENT ON TABLE health_blood_sugar_record IS '血糖记录表';
COMMENT ON COLUMN health_blood_sugar_record.blood_sugar IS '血糖值(mmol/L)';
COMMENT ON COLUMN health_blood_sugar_record.measure_type IS '测量类型(1空腹 2餐后2小时 3随机)';
COMMENT ON COLUMN health_blood_sugar_record.status IS '状态(0正常 1偏高 2偏低)';
```

##### 睡眠记录表 (health_sleep_record)

```sql
CREATE TABLE health_sleep_record (
  id BIGSERIAL PRIMARY KEY,
  user_id BIGINT NOT NULL,
  sleep_time TIMESTAMPTZ NOT NULL,
  wake_time TIMESTAMPTZ NOT NULL,
  duration INT NOT NULL,
  quality SMALLINT DEFAULT 3,
  deep_sleep_duration INT DEFAULT NULL,
  light_sleep_duration INT DEFAULT NULL,
  wake_count INT DEFAULT 0,
  record_date DATE NOT NULL,
  remark VARCHAR(255) DEFAULT NULL,
  created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
  deleted SMALLINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_health_sleep_user_date ON health_sleep_record(user_id, record_date);

COMMENT ON TABLE health_sleep_record IS '睡眠记录表';
COMMENT ON COLUMN health_sleep_record.sleep_time IS '入睡时间';
COMMENT ON COLUMN health_sleep_record.wake_time IS '醒来时间';
COMMENT ON COLUMN health_sleep_record.duration IS '睡眠时长(分钟)';
COMMENT ON COLUMN health_sleep_record.quality IS '睡眠质量(1很差 2较差 3一般 4较好 5很好)';
COMMENT ON COLUMN health_sleep_record.deep_sleep_duration IS '深睡时长(分钟)';
COMMENT ON COLUMN health_sleep_record.light_sleep_duration IS '浅睡时长(分钟)';
COMMENT ON COLUMN health_sleep_record.wake_count IS '醒来次数';
```

#### 6.2.4 运动相关表

##### 运动记录表 (health_sport_record)

```sql
CREATE TABLE health_sport_record (
  id BIGSERIAL PRIMARY KEY,
  user_id BIGINT NOT NULL,
  sport_type VARCHAR(50) NOT NULL,
  duration INT NOT NULL,
  calories DECIMAL(8,2) DEFAULT NULL,
  distance DECIMAL(8,2) DEFAULT NULL,
  steps INT DEFAULT NULL,
  heart_rate_avg INT DEFAULT NULL,
  heart_rate_max INT DEFAULT NULL,
  intensity SMALLINT DEFAULT 2,
  record_date DATE NOT NULL,
  start_time TIME DEFAULT NULL,
  remark VARCHAR(255) DEFAULT NULL,
  created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
  deleted SMALLINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_health_sport_user_date ON health_sport_record(user_id, record_date);

COMMENT ON TABLE health_sport_record IS '运动记录表';
COMMENT ON COLUMN health_sport_record.sport_type IS '运动类型';
COMMENT ON COLUMN health_sport_record.duration IS '运动时长(分钟)';
COMMENT ON COLUMN health_sport_record.calories IS '消耗卡路里(kcal)';
COMMENT ON COLUMN health_sport_record.distance IS '运动距离(km)';
COMMENT ON COLUMN health_sport_record.steps IS '步数';
COMMENT ON COLUMN health_sport_record.heart_rate_avg IS '平均心率';
COMMENT ON COLUMN health_sport_record.heart_rate_max IS '最大心率';
COMMENT ON COLUMN health_sport_record.intensity IS '运动强度(1低 2中 3高)';
```

##### 运动计划表 (health_sport_plan)

```sql
CREATE TABLE health_sport_plan (
  id BIGSERIAL PRIMARY KEY,
  user_id BIGINT NOT NULL,
  plan_name VARCHAR(100) NOT NULL,
  sport_type VARCHAR(50) NOT NULL,
  target_duration INT DEFAULT NULL,
  target_calories DECIMAL(8,2) DEFAULT NULL,
  target_steps INT DEFAULT NULL,
  frequency VARCHAR(50) DEFAULT NULL,
  start_date DATE NOT NULL,
  end_date DATE DEFAULT NULL,
  status SMALLINT DEFAULT 1,
  reminder_enabled SMALLINT DEFAULT 1,
  reminder_time TIME DEFAULT NULL,
  created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
  deleted SMALLINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_health_sport_plan_user_status ON health_sport_plan(user_id, status);

COMMENT ON TABLE health_sport_plan IS '运动计划表';
COMMENT ON COLUMN health_sport_plan.plan_name IS '计划名称';
COMMENT ON COLUMN health_sport_plan.sport_type IS '运动类型';
COMMENT ON COLUMN health_sport_plan.target_duration IS '目标时长(分钟)';
COMMENT ON COLUMN health_sport_plan.target_calories IS '目标卡路里';
COMMENT ON COLUMN health_sport_plan.target_steps IS '目标步数';
COMMENT ON COLUMN health_sport_plan.frequency IS '运动频率';
COMMENT ON COLUMN health_sport_plan.start_date IS '开始日期';
COMMENT ON COLUMN health_sport_plan.end_date IS '结束日期';
COMMENT ON COLUMN health_sport_plan.status IS '状态(0已结束 1进行中 2已暂停)';
COMMENT ON COLUMN health_sport_plan.reminder_enabled IS '是否开启提醒';
COMMENT ON COLUMN health_sport_plan.reminder_time IS '提醒时间';
```

#### 6.2.5 饮食相关表

##### 饮食记录表 (health_diet_record)

```sql
CREATE TABLE health_diet_record (
  id BIGSERIAL PRIMARY KEY,
  user_id BIGINT NOT NULL,
  meal_type SMALLINT NOT NULL,
  food_name VARCHAR(100) NOT NULL,
  food_amount DECIMAL(8,2) DEFAULT NULL,
  calories DECIMAL(8,2) DEFAULT NULL,
  protein DECIMAL(8,2) DEFAULT NULL,
  fat DECIMAL(8,2) DEFAULT NULL,
  carbohydrate DECIMAL(8,2) DEFAULT NULL,
  fiber DECIMAL(8,2) DEFAULT NULL,
  record_date DATE NOT NULL,
  record_time TIME DEFAULT NULL,
  image_url VARCHAR(500) DEFAULT NULL,
  remark VARCHAR(255) DEFAULT NULL,
  created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
  deleted SMALLINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_health_diet_user_date ON health_diet_record(user_id, record_date);

COMMENT ON TABLE health_diet_record IS '饮食记录表';
COMMENT ON COLUMN health_diet_record.meal_type IS '餐次类型(1早餐 2午餐 3晚餐 4加餐)';
COMMENT ON COLUMN health_diet_record.food_name IS '食物名称';
COMMENT ON COLUMN health_diet_record.food_amount IS '食物份量(g)';
COMMENT ON COLUMN health_diet_record.calories IS '热量(kcal)';
COMMENT ON COLUMN health_diet_record.protein IS '蛋白质(g)';
COMMENT ON COLUMN health_diet_record.fat IS '脂肪(g)';
COMMENT ON COLUMN health_diet_record.carbohydrate IS '碳水化合物(g)';
COMMENT ON COLUMN health_diet_record.fiber IS '膳食纤维(g)';
COMMENT ON COLUMN health_diet_record.image_url IS '食物图片';
```

##### 饮水记录表 (health_water_record)

```sql
CREATE TABLE health_water_record (
  id BIGSERIAL PRIMARY KEY,
  user_id BIGINT NOT NULL,
  amount INT NOT NULL,
  record_date DATE NOT NULL,
  record_time TIME NOT NULL,
  created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
  deleted SMALLINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_health_water_user_date ON health_water_record(user_id, record_date);

COMMENT ON TABLE health_water_record IS '饮水记录表';
COMMENT ON COLUMN health_water_record.amount IS '饮水量(ml)';
```

#### 6.2.6 提醒相关表

##### 健康提醒表 (health_reminder)

```sql
CREATE TABLE health_reminder (
  id BIGSERIAL PRIMARY KEY,
  user_id BIGINT NOT NULL,
  reminder_type SMALLINT NOT NULL,
  title VARCHAR(100) NOT NULL,
  content VARCHAR(500) DEFAULT NULL,
  reminder_time TIME NOT NULL,
  repeat_type SMALLINT DEFAULT 0,
  repeat_days VARCHAR(50) DEFAULT NULL,
  start_date DATE DEFAULT NULL,
  end_date DATE DEFAULT NULL,
  status SMALLINT DEFAULT 1,
  notification_type SMALLINT DEFAULT 1,
  last_execute_time TIMESTAMPTZ DEFAULT NULL,
  created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
  deleted SMALLINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_health_reminder_user_status ON health_reminder(user_id, status);

COMMENT ON TABLE health_reminder IS '健康提醒表';
COMMENT ON COLUMN health_reminder.reminder_type IS '提醒类型(1用药 2体检 3运动 4饮食 5其他)';
COMMENT ON COLUMN health_reminder.title IS '提醒标题';
COMMENT ON COLUMN health_reminder.content IS '提醒内容';
COMMENT ON COLUMN health_reminder.reminder_time IS '提醒时间';
COMMENT ON COLUMN health_reminder.repeat_type IS '重复类型(0不重复 1每天 2每周 3每月)';
COMMENT ON COLUMN health_reminder.repeat_days IS '重复日期(周几,逗号分隔)';
COMMENT ON COLUMN health_reminder.start_date IS '开始日期';
COMMENT ON COLUMN health_reminder.end_date IS '结束日期';
COMMENT ON COLUMN health_reminder.status IS '状态(0禁用 1启用)';
COMMENT ON COLUMN health_reminder.notification_type IS '通知方式(1站内 2短信 3邮件)';
COMMENT ON COLUMN health_reminder.last_execute_time IS '上次执行时间';
```

#### 6.2.7 健康报告表

##### 健康报告表 (health_report)

```sql
CREATE TABLE health_report (
  id BIGSERIAL PRIMARY KEY,
  user_id BIGINT NOT NULL,
  report_type SMALLINT NOT NULL,
  report_name VARCHAR(100) NOT NULL,
  start_date DATE NOT NULL,
  end_date DATE NOT NULL,
  health_score DECIMAL(5,2) DEFAULT NULL,
  summary TEXT DEFAULT NULL,
  suggestions TEXT DEFAULT NULL,
  report_data JSONB DEFAULT NULL,
  file_url VARCHAR(500) DEFAULT NULL,
  created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
  deleted SMALLINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_health_report_user_date ON health_report(user_id, start_date, end_date);

COMMENT ON TABLE health_report IS '健康报告表';
COMMENT ON COLUMN health_report.report_type IS '报告类型(1周报 2月报 3季报 4年报)';
COMMENT ON COLUMN health_report.report_name IS '报告名称';
COMMENT ON COLUMN health_report.start_date IS '统计开始日期';
COMMENT ON COLUMN health_report.end_date IS '统计结束日期';
COMMENT ON COLUMN health_report.health_score IS '健康评分(0-100)';
COMMENT ON COLUMN health_report.summary IS '健康总结';
COMMENT ON COLUMN health_report.suggestions IS '健康建议';
COMMENT ON COLUMN health_report.report_data IS '报告详细数据';
COMMENT ON COLUMN health_report.file_url IS '报告文件URL';
```

#### 6.2.8 消息相关表

##### 消息表 (sys_message)

```sql
CREATE TABLE sys_message (
  id BIGSERIAL PRIMARY KEY,
  user_id BIGINT NOT NULL,
  title VARCHAR(100) NOT NULL,
  content TEXT NOT NULL,
  message_type SMALLINT NOT NULL,
  is_read SMALLINT DEFAULT 0,
  read_time TIMESTAMPTZ DEFAULT NULL,
  related_id BIGINT DEFAULT NULL,
  related_type VARCHAR(50) DEFAULT NULL,
  created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
  deleted SMALLINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_sys_message_user_read ON sys_message(user_id, is_read);

COMMENT ON TABLE sys_message IS '消息表';
COMMENT ON COLUMN sys_message.title IS '消息标题';
COMMENT ON COLUMN sys_message.content IS '消息内容';
COMMENT ON COLUMN sys_message.message_type IS '消息类型(1系统 2健康提醒 3预警)';
COMMENT ON COLUMN sys_message.is_read IS '是否已读(0未读 1已读)';
COMMENT ON COLUMN sys_message.read_time IS '阅读时间';
COMMENT ON COLUMN sys_message.related_id IS '关联业务ID';
COMMENT ON COLUMN sys_message.related_type IS '关联业务类型';
```

### 6.3 表关系图

```
┌─────────────┐       ┌─────────────┐       ┌─────────────┐
│  sys_user   │───┬───│sys_user_role│───┬───│  sys_role   │
└─────────────┘   │   └─────────────┘   │   └─────────────┘
      │           │                     │
      │ 1:1       │                     │
      ▼           │                     │
┌─────────────┐   │                     │
│health_profile│  │                     │
└─────────────┘   │                     │
      │           │                     │
      │ 1:N       │                     │
      ▼           │                     │
┌───────────────────────────────────────────────────────┐
│                                                       │
│  ┌───────────────────┐  ┌───────────────────┐       │
│  │health_weight_record│  │health_blood_pressure│     │
│  └───────────────────┘  └───────────────────┘       │
│                                                       │
│  ┌───────────────────┐  ┌───────────────────┐       │
│  │health_blood_sugar │  │ health_sleep_record│      │
│  └───────────────────┘  └───────────────────┘       │
│                                                       │
│  ┌───────────────────┐  ┌───────────────────┐       │
│  │ health_sport_record│  │ health_diet_record │      │
│  └───────────────────┘  └───────────────────┘       │
│                                                       │
│  ┌───────────────────┐  ┌───────────────────┐       │
│  │ health_reminder   │  │   health_report    │      │
│  └───────────────────┘  └───────────────────┘       │
│                                                       │
│  ┌───────────────────┐                               │
│  │   sys_message     │                               │
│  └───────────────────┘                               │
│                                                       │
└───────────────────────────────────────────────────────┘
```

---

## 7. 接口设计规范

### 7.1 RESTful API 规范

#### 7.1.1 URL 命名规范

- 使用小写字母
- 使用连字符(-)分隔单词
- 使用名词复数形式
- 版本号放在URL开头

```
示例：
GET    /api/v1/users                    # 获取用户列表
POST   /api/v1/users                    # 创建用户
GET    /api/v1/users/{id}               # 获取单个用户
PUT    /api/v1/users/{id}               # 更新用户
DELETE /api/v1/users/{id}               # 删除用户

GET    /api/v1/users/{id}/health-records # 获取用户健康记录
POST   /api/v1/health-records           # 创建健康记录
```

#### 7.1.2 HTTP 状态码规范

| 状态码 | 说明 | 使用场景 |
|--------|------|---------|
| 200 | 成功 | GET/PUT/PATCH 成功 |
| 201 | 已创建 | POST 成功创建资源 |
| 204 | 无内容 | DELETE 成功 |
| 400 | 错误请求 | 参数校验失败 |
| 401 | 未授权 | 未登录或Token失效 |
| 403 | 禁止访问 | 无权限访问 |
| 404 | 未找到 | 资源不存在 |
| 429 | 请求过多 | 触发限流 |
| 500 | 服务器错误 | 系统内部错误 |

#### 7.1.3 统一响应格式

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    // 业务数据
  },
  "timestamp": 1708700000000
}
```

分页响应格式：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "list": [],
    "total": 100,
    "pageNum": 1,
    "pageSize": 10,
    "pages": 10
  },
  "timestamp": 1708700000000
}
```

### 7.2 认证授权

- 使用 JWT Token 进行身份认证
- Token 放在请求头 `Authorization: Bearer {token}`
- Token 有效期：Access Token 2小时，Refresh Token 7天

---

## 8. 部署架构

### 8.1 开发环境部署

```
┌─────────────────────────────────────────────────────┐
│                   开发服务器                          │
├─────────────────────────────────────────────────────┤
│                                                     │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐         │
│  │PostgreSQL│  │  Redis   │  │ Nacos    │         │
│  │  :5432   │  │  :6379   │  │ :8848    │         │
│  └──────────┘  └──────────┘  └──────────┘         │
│                                                     │
│  ┌──────────────────────────────────────────┐      │
│  │        Spring Boot Services (多端口)      │      │
│  │  :8080, :8081, :8082, ...                │      │
│  └──────────────────────────────────────────┘      │
│                                                     │
│  ┌──────────────────────────────────────────┐      │
│  │        Vue Dev Server (:5173)            │      │
│  └──────────────────────────────────────────┘      │
│                                                     │
└─────────────────────────────────────────────────────┘
```

### 8.2 生产环境部署

```
                    ┌─────────────┐
                    │   用户请求   │
                    └──────┬──────┘
                           │
                           ▼
                    ┌─────────────┐
                    │    CDN      │
                    │ (静态资源)   │
                    └──────┬──────┘
                           │
            ┌──────────────┼──────────────┐
            │              │              │
            ▼              ▼              ▼
     ┌──────────┐   ┌──────────┐   ┌──────────┐
     │  Nginx 1 │   │  Nginx 2 │   │  Nginx 3 │
     │ (主节点)  │   │ (备节点)  │   │ (备节点)  │
     └────┬─────┘   └────┬─────┘   └────┬─────┘
          │              │              │
          └──────────────┼──────────────┘
                         │
                         ▼
              ┌──────────────────┐
              │  API Gateway集群  │
              │  (K8s Service)   │
              └────────┬─────────┘
                       │
        ┌──────────────┼──────────────┐
        │              │              │
        ▼              ▼              ▼
   ┌─────────┐   ┌─────────┐   ┌─────────┐
   │User Svc │   │Health Svc│   │Report Svc│
   │ (Pod x3)│   │ (Pod x3) │   │ (Pod x3) │
   └────┬────┘   └────┬────┘   └────┬────┘
        │              │              │
        └──────────────┼──────────────┘
                       │
        ┌──────────────┼──────────────┐
        │              │              │
        ▼              ▼              ▼
   ┌─────────┐   ┌─────────┐   ┌─────────┐
   │PostgreSQL│   │  Redis  │   │  MinIO  │
   │ (主从)  │   │ (集群)  │   │ (分布式) │
   └─────────┘   └─────────┘   └─────────┘
```

### 8.3 Docker Compose 部署示例

```yaml
version: '3.8'

services:
  postgres:
    image: postgres:16-alpine
    container_name: health-postgres
    environment:
      POSTGRES_USER: root
      POSTGRES_PASSWORD: root123
      POSTGRES_DB: health_manager
    ports:
      - "5432:5432"
    volumes:
      - ./postgres/data:/var/lib/postgresql/data
      - ./sql:/docker-entrypoint-initdb.d

  redis:
    image: redis:7.2-alpine
    container_name: health-redis
    ports:
      - "6379:6379"
    volumes:
      - ./redis/data:/data

  nacos:
    image: nacos/nacos-server:v2.3.0
    container_name: health-nacos
    environment:
      MODE: standalone
    ports:
      - "8848:8848"

  nginx:
    image: nginx:latest
    container_name: health-nginx
    ports:
      - "80:80"
    volumes:
      - ./nginx/nginx.conf:/etc/nginx/nginx.conf
      - ./frontend/dist:/usr/share/nginx/html
    depends_on:
      - gateway

  gateway:
    build: ./backend/health-gateway
    container_name: health-gateway
    ports:
      - "8080:8080"
    depends_on:
      - nacos
      - redis
```

---

## 附录

### A. 技术术语表

| 术语 | 全称 | 说明 |
|------|------|------|
| JWT | JSON Web Token | 用于身份认证的令牌标准 |
| ORM | Object-Relational Mapping | 对象关系映射 |
| DTO | Data Transfer Object | 数据传输对象 |
| VO | View Object | 视图对象 |
| REST | Representational State Transfer | 表述性状态转移 |
| CI/CD | Continuous Integration/Deployment | 持续集成/持续部署 |

### B. 参考资料

- Spring Boot 官方文档: https://spring.io/projects/spring-boot
- Vue.js 官方文档: https://vuejs.org/
- Element Plus 官方文档: https://element-plus.org/
- PostgreSQL 官方文档: https://www.postgresql.org/docs/

---

**文档变更历史**

| 版本 | 日期 | 变更内容 | 作者 |
|------|------|---------|------|
| v1.0 | 2026-02-23 | 初始版本 | AI Assistant |

---

*本文档由架构设计师智能体生成，如有疑问请联系项目负责人。*
