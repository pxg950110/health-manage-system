# Sprint 8 - 消息中心模块文件结构

```
patient_app/
├── lib/
│   ├── app/
│   │   └── routes/
│   │       └── app_router.dart ✏️ (已修改 - 添加消息中心路由)
│   │
│   ├── core/
│   │   └── network/
│   │       └── api/
│   │           └── message_api.dart ✨ (新增 - 消息API)
│   │
│   └── features/
│       └── message/ 📁 (新增模块)
│           ├── models/
│           │   └── message.dart ✨ (新增 - 消息模型)
│           │
│           ├── providers/
│           │   └── message_provider.dart ✨ (新增 - 状态管理)
│           │
│           ├── screens/
│           │   ├── message_center_screen.dart ✨ (新增 - 消息中心首页)
│           │   ├── system_message_screen.dart ✨ (新增 - 系统通知列表)
│           │   ├── health_message_screen.dart ✨ (新增 - 健康提醒列表)
│           │   ├── appointment_message_screen.dart ✨ (新增 - 预约提醒列表)
│           │   └── message_detail_screen.dart ✨ (新增 - 消息详情)
│           │
│           ├── widgets/
│           │   ├── message_category_card.dart ✨ (新增 - 分类卡片组件)
│           │   └── message_tile.dart ✨ (新增 - 消息列表项组件)
│           │
│           └── services/ 📁 (预留 - 未来扩展)
│
└── docs/
    └── sprint8_completion_report.md ✨ (新增 - 完成报告)
```

## 图例说明

- ✨ 新增文件
- ✏️ 修改文件
- 📁 目录

## 统计信息

- **新增文件**: 10个
- **修改文件**: 1个
- **新增目录**: 5个
- **总代码行数**: 约 1500+ 行

## 文件功能说明

### 1. 模型层 (Models)
- `message.dart`: 消息数据模型，包含消息类型、已读状态、时间格式化等

### 2. 状态管理层 (Providers)
- `message_provider.dart`: Riverpod状态管理，提供消息列表、详情、统计等Provider

### 3. UI层 (Screens & Widgets)

#### 页面 (Screens)
- `message_center_screen.dart`: 消息中心首页，展示分类卡片和最近消息
- `system_message_screen.dart`: 系统通知列表页面
- `health_message_screen.dart`: 健康提醒列表页面
- `appointment_message_screen.dart`: 预约提醒列表页面
- `message_detail_screen.dart`: 消息详情页面

#### 组件 (Widgets)
- `message_category_card.dart`: 消息分类卡片组件
- `message_tile.dart`: 消息列表项组件

### 4. API层
- `message_api.dart`: 消息相关API接口定义

### 5. 路由配置
- `app_router.dart`: 添加消息中心相关路由

## 依赖关系

```
message_api.dart
      ↓
message_provider.dart
      ↓
┌─────┴─────┐
│           │
screens   widgets
```

## 技术特点

1. **分层架构**: 清晰的模型-状态-UI分层
2. **响应式设计**: 使用Riverpod实现响应式状态管理
3. **组件复用**: 可复用的UI组件
4. **错误处理**: 完善的错误处理机制
5. **空状态处理**: 友好的空状态提示
6. **分页加载**: 支持上拉加载更多
7. **路由管理**: 使用go_router进行路由管理

## 下一步扩展建议

1. **服务层 (Services)**
   - 消息推送服务
   - 消息缓存服务
   - 消息同步服务

2. **工具类 (Utils)**
   - 消息工具类
   - 时间格式化工具

3. **测试 (Tests)**
   - 单元测试
   - Widget测试
   - 集成测试
