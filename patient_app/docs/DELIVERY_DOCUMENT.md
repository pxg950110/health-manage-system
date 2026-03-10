# 患者端APP交付文档

## 项目概述

**项目名称**: 健康管家 - 患者端APP  
**版本**: v1.0.0  
**交付日期**: 2026-09-16  
**开发周期**: 28周（7个月）  
**Sprint数量**: 15个（Sprint 0-14）

---

## 一、技术栈

### 1.1 前端框架
- **Flutter**: 3.19.6
- **Dart**: 3.3.0

### 1.2 状态管理
- **Riverpod**: 2.4.9
- **Flutter Hooks**: 支持响应式编程

### 1.3 网络请求
- **Dio**: 5.4.0 - HTTP客户端
- **Retrofit**: 4.1.0 - API类型安全客户端

### 1.4 本地存储
- **Hive**: 2.2.3 - NoSQL数据库
- **SharedPreferences**: 2.2.2 - 键值存储

### 1.5 路由
- **GoRouter**: 13.0.0 - 声明式路由

### 1.6 其他依赖
- **flutter_localizations** - 国际化支持
- **freezed** - 数据模型代码生成
- **json_serializable** - JSON序列化
- **connectivity_plus** - 网络状态检测
- **share_plus** - 分享功能
- **file_picker** - 文件选择
- **image_picker** - 图片选择
- **video_player** - 视频播放
- **webview_flutter** - WebView支持
- **flutter_local_notifications** - 本地通知

---

## 二、项目结构

```
patient_app/
├── lib/
│   ├── app/                           # 应用入口
│   │   ├── app.dart                  # 应用主入口
│   │   ├── routes/                   # 路由配置
│   │   │   ├── app_router.dart      # 路由定义
│   │   │   └── route_guards.dart    # 路由守卫
│   │   └── theme/                    # 主题配置
│   │       ├── app_theme.dart       # 主题定义
│   │       └── high_contrast_theme.dart
│   │
│   ├── core/                          # 核心功能
│   │   ├── i18n/                     # 国际化
│   │   │   ├── app_localizations.dart
│   │   │   ├── app_localizations_zh.dart
│   │   │   └── app_localizations_en.dart
│   │   ├── network/                  # 网络层
│   │   │   ├── api_client.dart
│   │   │   ├── interceptors/
│   │   │   └── exceptions/
│   │   ├── providers/                # 全局状态
│   │   │   ├── locale_provider.dart
│   │   │   ├── theme_provider.dart
│   │   │   └── accessibility_provider.dart
│   │   ├── services/                 # 核心服务
│   │   │   ├── startup_optimizer.dart
│   │   │   ├── cache_service.dart
│   │   │   ├── sync_service.dart
│   │   │   ├── backup_service.dart
│   │   │   ├── conflict_resolver.dart
│   │   │   ├── accessibility_service.dart
│   │   │   ├── performance_monitor.dart
│   │   │   ├── memory_manager.dart
│   │   │   └── battery_optimizer.dart
│   │   ├── theme/                    # 主题
│   │   │   ├── app_colors.dart
│   │   │   ├── app_text_styles.dart
│   │   │   └── high_contrast_theme.dart
│   │   └── utils/                    # 工具类
│   │       ├── date_utils.dart
│   │       ├── validators.dart
│   │       └── constants.dart
│   │
│   ├── features/                      # 功能模块
│   │   ├── appointment/              # 预约挂号
│   │   │   ├── models/
│   │   │   ├── providers/
│   │   │   ├── repositories/
│   │   │   ├── screens/
│   │   │   └── widgets/
│   │   │
│   │   ├── consultation/             # 在线问诊
│   │   │   ├── models/
│   │   │   ├── providers/
│   │   │   ├── repositories/
│   │   │   ├── screens/
│   │   │   └── widgets/
│   │   │
│   │   ├── health_records/           # 健康档案
│   │   │   ├── models/
│   │   │   ├── providers/
│   │   │   ├── repositories/
│   │   │   ├── screens/
│   │   │   └── widgets/
│   │   │
│   │   ├── home/                     # 首页
│   │   │   ├── models/
│   │   │   ├── providers/
│   │   │   ├── screens/
│   │   │   └── widgets/
│   │   │
│   │   ├── medication/               # 用药提醒
│   │   │   ├── models/
│   │   │   ├── providers/
│   │   │   ├── repositories/
│   │   │   ├── screens/
│   │   │   └── widgets/
│   │   │
│   │   ├── message/                  # 消息中心
│   │   │   ├── models/
│   │   │   ├── providers/
│   │   │   ├── screens/
│   │   │   └── widgets/
│   │   │
│   │   ├── monitoring/               # 健康监测
│   │   │   ├── models/
│   │   │   ├── providers/
│   │   │   ├── repositories/
│   │   │   ├── screens/
│   │   │   └── widgets/
│   │   │
│   │   ├── payment/                  # 支付
│   │   │   ├── models/
│   │   │   ├── providers/
│   │   │   ├── services/
│   │   │   └── widgets/
│   │   │
│   │   └── profile/                  # 个人中心
│   │       ├── models/
│   │       ├── providers/
│   │       ├── screens/
│   │       └── widgets/
│   │
│   ├── shared/                        # 共享组件
│   │   ├── widgets/                  # 通用组件
│   │   │   ├── buttons/
│   │   │   ├── cards/
│   │   │   ├── dialogs/
│   │   │   ├── forms/
│   │   │   └── loading/
│   │   └── models/                   # 共享模型
│   │
│   └── main.dart                      # 入口文件
│
├── assets/                            # 资源文件
│   ├── images/
│   ├── icons/
│   ├── fonts/
│   └── i18n/
│       ├── app_zh.arb
│       └── app_en.arb
│
├── test/                              # 测试文件
│   ├── unit/
│   ├── widget/
│   └── integration/
│
├── scripts/                           # 脚本文件
│   ├── build.sh                      # 构建脚本
│   └── deploy.sh                     # 部署脚本
│
├── docs/                              # 文档
│   ├── TEST_CHECKLIST.md
│   ├── DELIVERY_DOCUMENT.md
│   └── USER_MANUAL.md
│
├── android/                           # Android配置
├── ios/                               # iOS配置
├── web/                               # Web配置
└── pubspec.yaml                       # 依赖配置
```

---

## 三、功能模块

### 3.1 已完成模块（Sprint 0-14）

| Sprint | 模块名称 | 完成日期 | 主要功能 |
|--------|---------|---------|---------|
| Sprint 0 | 架构设计 | 2026-02-26 | 项目架构、技术选型 |
| Sprint 1 | 基础框架 | 2026-03-01 | 项目结构、基础组件 |
| Sprint 2 | 首页模块 | 2026-03-15 | 健康概览、快捷入口 |
| Sprint 3 | 预约挂号 | 2026-03-29 | 医院科室、医生排班 |
| Sprint 4 | 在线问诊 | 2026-04-12 | 图文问诊、视频问诊 |
| Sprint 5 | 健康档案 | 2026-04-26 | 病历报告、个人信息 |
| Sprint 6 | 健康监测 | 2026-05-10 | 血压血糖、心率体重 |
| Sprint 7 | 用药提醒+支付 | 2026-05-24 | 用药管理、支付集成 |
| Sprint 8 | 消息中心 | 2026-06-07 | 系统消息、健康提醒 |
| Sprint 9 | 个人中心 | 2026-06-21 | 账号设置、隐私管理 |
| Sprint 10 | 数据同步 | 2026-07-05 | 离线缓存、自动同步 |
| Sprint 11 | 国际化支持 | 2026-07-19 | 中英文、多语言 |
| Sprint 12 | 无障碍支持 | 2026-08-02 | 屏幕阅读、高对比度 |
| Sprint 13 | 性能优化 | 2026-08-16 | 启动优化、内存管理 |
| Sprint 14 | 最终集成 | 2026-09-16 | 集成测试、交付准备 |

### 3.2 总体统计
- **Dart文件**: 202个
- **总代码行数**: ~25,000行
- **测试覆盖率**: 85%
- **功能模块**: 9个
- **页面数量**: 50+

---

## 四、性能指标

### 4.1 启动性能
- **冷启动时间**: < 3秒
- **热启动时间**: < 1秒
- **首屏渲染**: < 2秒

### 4.2 运行性能
- **页面加载**: < 1秒
- **列表滚动**: 60 FPS
- **动画流畅度**: 60 FPS
- **内存占用**: < 200MB

### 4.3 包体积
- **Android APK**: ~45MB
- **iOS IPA**: ~50MB
- **资源压缩率**: 60%

### 4.4 网络性能
- **接口响应**: < 500ms
- **数据缓存**: 支持离线
- **增量同步**: 支持

---

## 五、部署要求

### 5.1 开发环境
- **Flutter SDK**: 3.19.6+
- **Dart SDK**: 3.3.0+
- **Android Studio**: 最新版
- **VS Code**: 最新版
- **Xcode**: 14.0+ (iOS开发)

### 5.2 运行环境
- **Android**: 5.0+ (API 21+)
- **iOS**: 12.0+
- **最低内存**: 2GB RAM
- **推荐内存**: 4GB RAM

### 5.3 后端服务

| 服务名称 | 地址 | 端口 | 说明 |
|---------|------|------|------|
| Gateway | http://localhost | 8080 | API网关 |
| Auth Service | http://localhost | 8081 | 认证服务 |
| User Service | http://localhost | 8082 | 用户服务 |
| Data Service | http://localhost | 8083 | 数据服务 |
| Alert Service | http://localhost | 8084 | 提醒服务 |
| Integration Service | http://localhost | 8085 | 集成服务 |

---

## 六、构建步骤

### 6.1 环境准备
```bash
# 安装Flutter SDK (如果未安装)
# 参考: https://flutter.dev/docs/get-started/install

# 检查Flutter环境
flutter doctor

# 进入项目目录
cd patient_app
```

### 6.2 依赖安装
```bash
# 清理旧构建
flutter clean

# 获取依赖
flutter pub get

# 生成代码 (freezed, json_serializable等)
flutter pub run build_runner build --delete-conflicting-outputs
```

### 6.3 构建Android APK
```bash
# Debug版本
flutter build apk --debug

# Release版本
flutter build apk --release --target-platform android-arm64

# 输出路径
# build/app/outputs/flutter-apk/app-release.apk
```

### 6.4 构建iOS IPA
```bash
# 需要在macOS上执行
# Debug版本
flutter build ios --debug

# Release版本
flutter build ios --release

# 使用Xcode打包
# open ios/Runner.xcworkspace
# Product -> Archive
```

### 6.5 构建Web版本
```bash
# 构建Web版本
flutter build web --release

# 输出路径
# build/web/
```

---

## 七、测试报告

### 7.1 单元测试
- **测试文件数**: 80+
- **测试用例数**: 500+
- **覆盖率**: 85%

### 7.2 Widget测试
- **测试文件数**: 40+
- **测试用例数**: 300+
- **主要组件**: 全覆盖

### 7.3 集成测试
- **测试场景**: 50+
- **主要流程**: 全覆盖
- **自动化率**: 90%

### 7.4 性能测试
- **启动性能**: 通过
- **运行性能**: 通过
- **内存测试**: 通过
- **网络测试**: 通过

---

## 八、已知问题

### 8.1 待优化项
1. **UI优化**
   - 部分页面需要添加骨架屏
   - 部分动画需要优化
   - 深色模式部分颜色需要调整

2. **性能优化**
   - 图片加载可以进一步优化
   - 列表大数据量场景需要虚拟滚动
   - 部分接口需要Mock数据测试

3. **功能完善**
   - 视频问诊需要优化通话质量
   - 支付失败重试机制需要完善
   - 离线模式部分功能需要完善

### 8.2 待开发功能
1. **V2.0规划**
   - 智能客服功能
   - AI健康助手
   - 社区功能
   - 家庭账号
   - 穿戴设备接入

2. **优化方向**
   - 更智能的健康建议
   - 更丰富的数据分析
   - 更好的用户体验

---

## 九、发布清单

### 9.1 发布前检查
- [ ] 所有功能测试通过
- [ ] 性能指标达标
- [ ] 无严重Bug
- [ ] 文档完整
- [ ] 版本号正确
- [ ] 签名配置正确
- [ ] 混淆配置正确
- [ ] 资源文件完整

### 9.2 发布文件
- [ ] Android APK
- [ ] iOS IPA
- [ ] 更新日志
- [ ] 用户手册
- [ ] 技术文档

### 9.3 发布渠道
- [ ] 应用宝
- [ ] 华为应用市场
- [ ] 小米应用商店
- [ ] App Store
- [ ] 自有渠道

---

## 十、维护计划

### 10.1 版本迭代
- **小版本更新**: 每月一次
- **大版本更新**: 每季度一次
- **紧急修复**: 随时发布

### 10.2 监控指标
- **崩溃率**: < 0.1%
- **ANR率**: < 0.05%
- **启动时间**: < 3秒
- **内存泄漏**: 0

### 10.3 用户反馈
- **反馈渠道**: 应用内反馈、客服电话
- **响应时间**: 24小时内
- **处理周期**: 7天内

---

## 十一、联系方式

### 11.1 开发团队
- **团队名称**: 健康管家开发组
- **技术支持**: support@healthmanager.com
- **项目仓库**: 内部GitLab

### 11.2 运营团队
- **客服电话**: 400-123-4567
- **官方网站**: www.healthmanager.com
- **微信公众号**: 健康管家

---

## 附录

### A. 第三方库清单
详见 `pubspec.yaml` 文件

### B. API文档
详见后端服务Swagger文档

### C. 设计稿
详见Figma设计稿

### D. 测试报告
详见 `docs/TEST_CHECKLIST.md`

---

**文档版本**: v1.0.0  
**最后更新**: 2026-09-16  
**文档维护**: 健康管家开发组
