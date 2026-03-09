# 飞书多维表格集成设计文档

**创建日期**: 2026-03-09 16:35
**项目**: 智慧健康管理系统
**优先级**: P0

---

## 1. 集成概述

### 1.1 目标
实现健康管理系统与飞书多维表格的双向数据同步，支持：
- 患者信息同步
- 健康记录同步
- 随访记录同步
- 实时数据更新

### 1.2 当前飞书权限

已授权的权限：
- ✅ `im:message` - 消息权限
- ✅ `im:message.group_at_msg:readonly` - 群消息读取
- ✅ `contact:user.id:readonly` - 用户ID读取
- ✅ `cardkit:card:write` - 卡片写入
- ✅ `contact:contact.base:readonly` - 通讯录读取
- ✅ `im:message:send_as_bot` - 以机器人身份发消息
- ✅ `im:message.p2p_msg:readonly` - 单聊消息读取

**需要新增的权限**：
- ⏳ `bitable:record:read` - 多维表格记录读取
- ⏳ `bitable:record:write` - 多维表格记录写入

---

## 2. 技术架构

### 2.1 整体架构

```
┌─────────────────────┐
│  健康管理系统        │
│  (Health Manager)   │
└──────┬──────────────┘
       │
       ├─→ [同步引擎] ←→ [飞书开放平台 API]
       │                      ↓
       │              ┌───────────────┐
       │              │ 飞书多维表格   │
       │              │ (Bitable)     │
       │              └───────────────┘
       │
       └─→ [Webhook 接收器] ← 飞书事件推送
```

### 2.2 核心组件

1. **同步引擎 (Sync Engine)**
   - 双向数据同步
   - 冲突检测与解决
   - 数据映射与转换

2. **Webhook 接收器**
   - 接收飞书多维表格变更事件
   - 触发数据同步

3. **定时任务**
   - 定期全量同步
   - 数据一致性检查

---

## 3. 数据映射

### 3.1 患者信息表 (patients)

| 健康系统字段 | 飞书多维表格字段 | 类型 | 同步方向 |
|------------|-----------------|------|---------|
| id | 患者ID | Number | 双向 |
| name | 姓名 | Text | 双向 |
| gender | 性别 | SingleSelect | 双向 |
| birth_date | 出生日期 | Date | 双向 |
| phone | 电话 | Text | 双向 |
| id_card | 身份证号 | Text | 双向 |
| status | 状态 | SingleSelect | 双向 |
| created_at | 创建时间 | DateTime | → 飞书 |
| updated_at | 更新时间 | DateTime | → 飞书 |

### 3.2 健康记录表 (health_records)

| 健康系统字段 | 飞书多维表格字段 | 类型 | 同步方向 |
|------------|-----------------|------|---------|
| id | 记录ID | Number | 双向 |
| patient_id | 患者ID | Number | 双向 |
| record_type | 记录类型 | SingleSelect | 双向 |
| record_date | 记录日期 | Date | 双向 |
| content | 数据内容 | Text | 双向 |
| source | 来源 | Text | 双向 |
| created_at | 创建时间 | DateTime | → 飞书 |

### 3.3 随访记录表 (follow_ups)

| 健康系统字段 | 飞书多维表格字段 | 类型 | 同步方向 |
|------------|-----------------|------|---------|
| id | 随访ID | Number | 双向 |
| patient_id | 患者ID | Number | 双向 |
| follow_up_date | 随访日期 | Date | 双向 |
| follow_up_by | 随访人 | Text | 双向 |
| notes | 随访备注 | Text | 双向 |
| created_at | 创建时间 | DateTime | → 飞书 |

---

## 4. API 接口设计

### 4.1 飞书多维表格 API

#### 获取记录列表
```http
GET https://open.feishu.cn/open-apis/bitable/v1/apps/{app_token}/tables/{table_id}/records
Authorization: Bearer {tenant_access_token}
```

#### 新增记录
```http
POST https://open.feishu.cn/open-apis/bitable/v1/apps/{app_token}/tables/{table_id}/records
Authorization: Bearer {tenant_access_token}
Content-Type: application/json

{
  "fields": {
    "姓名": "张三",
    "性别": "男",
    "出生日期": 1609459200000
  }
}
```

#### 更新记录
```http
PUT https://open.feishu.cn/open-apis/bitable/v1/apps/{app_token}/tables/{table_id}/records/{record_id}
Authorization: Bearer {tenant_access_token}
Content-Type: application/json

{
  "fields": {
    "姓名": "李四"
  }
}
```

### 4.2 内部同步 API

#### 触发同步
```http
POST /api/integration/feishu/sync
Content-Type: application/json

{
  "table": "patients",
  "direction": "to_feishu",
  "record_ids": [1, 2, 3]
}
```

#### Webhook 接收
```http
POST /api/integration/feishu/webhook
Content-Type: application/json
X-Feishu-Signature: {signature}

{
  "event": "bitable.record.created",
  "data": {
    "app_token": "xxx",
    "table_id": "xxx",
    "record_id": "xxx"
  }
}
```

---

## 5. 同步策略

### 5.1 同步模式

| 模式 | 说明 | 适用场景 |
|------|------|---------|
| **实时同步** | Webhook 触发，立即同步 | 关键数据变更 |
| **定时同步** | 定期批量同步 | 数据一致性检查 |
| **手动同步** | 管理员触发 | 数据修复、初始化 |

### 5.2 冲突解决

```
策略：最后修改者胜出 (Last Write Wins)

1. 比较更新时间戳
2. 保留最新的修改
3. 记录冲突日志
4. 支持手动干预
```

### 5.3 数据一致性

- **增量同步**: 仅同步变更数据
- **全量校验**: 定期对比数据一致性
- **数据版本**: 记录数据版本号

---

## 6. 实施步骤

### 6.1 准备阶段

- [ ] 申请飞书多维表格权限
- [ ] 创建飞书多维表格
- [ ] 配置 Webhook 回调地址
- [ ] 获取 API 凭证

### 6.2 开发阶段

- [ ] 实现飞书 API 客户端
- [ ] 实现数据映射层
- [ ] 实现同步引擎
- [ ] 实现 Webhook 接收器
- [ ] 实现定时同步任务

### 6.3 测试阶段

- [ ] 单元测试
- [ ] 集成测试
- [ ] 性能测试
- [ ] 冲突场景测试

### 6.4 上线阶段

- [ ] 灰度发布
- [ ] 全量同步
- [ ] 监控告警
- [ ] 文档交付

---

## 7. 风险与应对

### 7.1 技术风险

| 风险 | 影响 | 应对措施 |
|------|------|---------|
| API 限流 | 同步延迟 | 实现限流控制、批量同步 |
| 网络故障 | 同步失败 | 重试机制、离线队列 |
| 数据冲突 | 数据不一致 | 冲突检测、人工干预 |

### 7.2 业务风险

| 风险 | 影响 | 应对措施 |
|------|------|---------|
| 权限不足 | 功能受限 | 提前申请权限 |
| 数据泄露 | 安全风险 | 数据脱敏、权限控制 |
| 同步延迟 | 用户体验 | 异步通知、进度提示 |

---

## 8. 监控与告警

### 8.1 监控指标

- 同步成功率
- 同步延迟时间
- API 调用次数
- 错误日志数量

### 8.2 告警规则

- 同步失败率 > 5% → 告警
- 同步延迟 > 5分钟 → 告警
- API 调用失败 → 立即告警

---

## 9. 预估工作量

| 任务 | 工时 | 负责人 |
|------|------|--------|
| 飞书 API 对接 | 3天 | 后端开发 |
| 数据映射实现 | 2天 | 后端开发 |
| 同步引擎开发 | 4天 | 后端开发 |
| Webhook 处理 | 2天 | 后端开发 |
| 测试与优化 | 3天 | 测试工程师 |
| **总计** | **14天** | - |

---

## 10. 后续规划

### 10.1 第一期（当前）
- 患者信息同步
- 健康记录同步
- 基础同步功能

### 10.2 第二期
- 随访记录同步
- 实时协作
- 数据分析报表

### 10.3 第三期
- 多表格支持
- 自定义映射
- 高级同步策略

---

**文档版本**: v1.0
**创建时间**: 2026-03-09 16:35
**预计完成**: 2026-03-23
