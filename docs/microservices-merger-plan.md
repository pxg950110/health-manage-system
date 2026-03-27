# 微服务合并计划

> ⚠️ **已废弃 - DEPRECATED**
>
> **废弃日期**: 2026-03-28
> **废弃原因**: 历史任务清理
> **状态**: 此计划已停止执行，不再维护
>
> ---

**创建时间**: 2026-03-11 00:24  
**负责人**: 架构团队  
**优先级**: P0（高优先级）

---

## 📊 现状分析

### 当前微服务列表（12个）

| # | 服务名称 | 功能描述 | 端口 | 状态 |
|---|---------|---------|------|------|
| 1 | health-gateway | API网关 | 8080 | 核心服务 |
| 2 | health-auth-service | 认证授权 | 8081 | 核心服务 |
| 3 | health-user-service | 用户管理 | 8082 | 独立服务 |
| 4 | health-data-service | 健康数据 | 8083 | 独立服务 |
| 5 | health-alert-service | 告警服务 | 8084 | 独立服务 |
| 6 | health-metadata-service | 元数据管理 | 8085 | 独立服务 |
| 7 | health-ai-service | AI服务 | 8086 | 独立服务 |
| 8 | health-knowledge-service | 知识图谱 | 8087 | 独立服务 |
| 9 | health-management-service | 医疗管理 | 8088 | 独立服务 |
| 10 | health-integration-service | 外部集成 | 8089 | 独立服务 |
| 11 | health-gamification-service | 游戏化 | 8090 | 独立服务 |
| 12 | health-questionnaire-service | 问卷管理 | 8091 | 独立服务 |

**问题**:
- ❌ 服务过多（12个），管理复杂
- ❌ 部分服务功能重叠
- ❌ 运维成本高
- ❌ 资源消耗大

---

## 🎯 合并目标

### 目标架构（5个服务）

| # | 新服务名称 | 功能描述 | 包含原服务 | 端口 |
|---|-----------|---------|-----------|------|
| 1 | **health-gateway** | API网关 | health-gateway | 8080 |
| 2 | **health-auth-service** | 认证授权 | health-auth-service | 8081 |
| 3 | **health-user-center** | 用户中心 | health-user-service + health-management-service | 8082 |
| 4 | **health-data-center** | 数据中心 | health-data-service + health-alert-service + health-questionnaire-service | 8083 |
| 5 | **health-intelligence** | 智能中心 | health-ai-service + health-knowledge-service | 8084 |
| 6 | **health-support** | 支持服务 | health-integration-service + health-metadata-service + health-gamification-service | 8085 |

**收益**:
- ✅ 服务数量减少 58%（12 → 5）
- ✅ 简化架构，降低复杂度
- ✅ 减少运维成本
- ✅ 提高资源利用率

---

## 📋 合并方案详细设计

### 1️⃣ health-user-center（用户中心服务）

**合并服务**:
- health-user-service（用户管理）
- health-management-service（医疗管理）

**合并理由**:
- 都是用户相关管理
- 用户和医生/护士信息紧密关联
- 减少服务间调用

**模块结构**:
```
health-user-center/
├── user-module/          # 用户管理
│   ├── controller/
│   ├── service/
│   └── repository/
├── management-module/    # 医疗管理
│   ├── controller/
│   ├── service/
│   └── repository/
└── common/
```

**端口**: 8082  
**数据库**: 共享PostgreSQL

---

### 2️⃣ health-data-center（数据中心服务）

**合并服务**:
- health-data-service（健康数据）
- health-alert-service（告警服务）
- health-questionnaire-service（问卷管理）

**合并理由**:
- 都是健康数据相关
- 数据、告警、问卷紧密关联
- 便于数据统一管理

**模块结构**:
```
health-data-center/
├── data-module/          # 健康数据
│   ├── controller/
│   ├── service/
│   └── repository/
├── alert-module/         # 告警服务
│   ├── controller/
│   ├── service/
│   └── repository/
├── questionnaire-module/ # 问卷管理
│   ├── controller/
│   ├── service/
│   └── repository/
└── common/
```

**端口**: 8083  
**数据库**: 共享PostgreSQL

---

### 3️⃣ health-intelligence（智能中心服务）

**合并服务**:
- health-ai-service（AI服务）
- health-knowledge-service（知识图谱）

**合并理由**:
- 都是AI和知识相关
- AI服务依赖知识图谱
- 智能功能统一管理

**模块结构**:
```
health-intelligence/
├── ai-module/            # AI服务
│   ├── controller/
│   ├── service/
│   └── client/
├── knowledge-module/     # 知识图谱
│   ├── controller/
│   ├── service/
│   └── repository/
└── common/
```

**端口**: 8084  
**数据库**: Neo4j（知识图谱）+ AI模型

---

### 4️⃣ health-support（支持服务）

**合并服务**:
- health-integration-service（外部集成）
- health-metadata-service（元数据）
- health-gamification-service（游戏化）

**合并理由**:
- 都是辅助功能
- 功能相对独立
- 使用频率较低

**模块结构**:
```
health-support/
├── integration-module/   # 外部集成
│   ├── controller/
│   ├── service/
│   └── client/
├── metadata-module/      # 元数据
│   ├── controller/
│   ├── service/
│   └── repository/
├── gamification-module/  # 游戏化
│   ├── controller/
│   ├── service/
│   └── repository/
└── common/
```

**端口**: 8085  
**数据库**: 共享PostgreSQL

---

## 🔄 迁移步骤

### 阶段1: 准备阶段（1-2天）

**任务**:
1. ✅ 创建新的Maven模块
2. ✅ 配置pom.xml依赖
3. ✅ 设计模块结构
4. ✅ 准备数据库迁移脚本

**验证**:
- [ ] 所有新模块编译通过
- [ ] 数据库脚本测试通过

---

### 阶段2: 代码迁移（3-5天）

**按优先级执行**:

#### 优先级1: health-user-center
**时间**: 1天  
**任务**:
- [ ] 迁移health-user-service代码
- [ ] 迁移health-management-service代码
- [ ] 整合API接口
- [ ] 单元测试

#### 优先级2: health-data-center
**时间**: 2天  
**任务**:
- [ ] 迁移health-data-service代码
- [ ] 迁移health-alert-service代码
- [ ] 迁移health-questionnaire-service代码
- [ ] 整合API接口
- [ ] 单元测试

#### 优先级3: health-intelligence
**时间**: 1天  
**任务**:
- [ ] 迁移health-ai-service代码
- [ ] 迁移health-knowledge-service代码
- [ ] 整合API接口
- [ ] 单元测试

#### 优先级4: health-support
**时间**: 1天  
**任务**:
- [ ] 迁移health-integration-service代码
- [ ] 迁移health-metadata-service代码
- [ ] 迁移health-gamification-service代码
- [ ] 整合API接口
- [ ] 单元测试

---

### 阶段3: 集成测试（2-3天）

**任务**:
1. ✅ 服务间调用测试
2. ✅ API网关配置更新
3. ✅ Nacos服务注册更新
4. ✅ 端到端测试

**验证**:
- [ ] 所有API接口正常
- [ ] 服务间调用正常
- [ ] 数据一致性验证

---

### 阶段4: 灰度发布（1-2天）

**策略**:
1. 保留旧服务（不停止）
2. 启动新服务
3. 通过网关切换流量（10% → 50% → 100%）
4. 监控性能和错误
5. 确认无问题后停止旧服务

**回滚计划**:
- 如发现问题，立即切回旧服务
- 保留旧服务1周，确保稳定

---

### 阶段5: 清理和优化（1天）

**任务**:
1. ✅ 删除旧服务代码
2. ✅ 更新文档
3. ✅ 优化配置
4. ✅ 性能调优

---

## 📊 风险评估

### 高风险

**风险1**: 服务间依赖复杂  
**应对**: 详细梳理依赖关系，提前测试

**风险2**: 数据迁移问题  
**应对**: 数据库事务保证，备份机制

### 中风险

**风险3**: 性能下降  
**应对**: 性能测试，优化热点代码

**风险4**: API不兼容  
**应对**: 保持API兼容性，版本管理

---

## 📈 预期收益

### 运维成本

**当前**:
- 12个服务 × 平均CPU 0.5核 = 6核
- 12个服务 × 平均内存 512MB = 6GB
- 运维复杂度: 高

**合并后**:
- 5个服务 × 平均CPU 1核 = 5核
- 5个服务 × 平均内存 1GB = 5GB
- 运维复杂度: 中

**节省**: 
- CPU: 1核（17%）
- 内存: 1GB（17%）
- 运维成本: 50%↓

---

### 开发效率

**当前**:
- 修改需要了解多个服务
- 调试跨服务问题复杂
- 部署流程繁琐

**合并后**:
- 相关功能集中在一个服务
- 调试更简单
- 部署更快速

**提升**: 开发效率 30%↑

---

## 📋 时间表

| 阶段 | 任务 | 时间 | 开始日期 | 结束日期 |
|------|------|------|----------|----------|
| 阶段1 | 准备 | 1-2天 | 2026-03-11 | 2026-03-12 |
| 阶段2 | 代码迁移 | 3-5天 | 2026-03-13 | 2026-03-17 |
| 阶段3 | 集成测试 | 2-3天 | 2026-03-18 | 2026-03-20 |
| 阶段4 | 灰度发布 | 1-2天 | 2026-03-21 | 2026-03-22 |
| 阶段5 | 清理优化 | 1天 | 2026-03-23 | 2026-03-23 |

**总计**: 8-13天

---

## ✅ 验收标准

### 功能验收

- [ ] 所有原有API接口正常
- [ ] 数据一致性验证通过
- [ ] 性能不低于原有水平
- [ ] 错误率 < 0.1%

### 技术验收

- [ ] 所有单元测试通过
- [ ] 所有集成测试通过
- [ ] 代码覆盖率 > 70%
- [ ] 文档更新完成

---

## 📞 联系人

**架构师**: [待定]  
**技术负责人**: [待定]  
**测试负责人**: [待定]

---

## 📝 备注

1. **优先级**: P0（高优先级）
2. **风险等级**: 中
3. **建议**: 优先合并关联度高的服务
4. **时间窗口**: 建议在业务低峰期进行

---

**文档版本**: v1.0  
**最后更新**: 2026-03-11 00:24
