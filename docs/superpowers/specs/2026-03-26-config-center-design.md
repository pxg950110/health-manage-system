# 统一配置中心设计文档

> 版本: 1.0.0
> 日期: 2026-03-26
> 状态: 待审核

## 1. 概述

### 1.1 背景

当前系统存在多个独立的配置模块（AiModel、CdrModel、ChronicDiseaseConfig、TableModel），分散在不同位置，缺乏统一管理入口。同时，数据字典仅以 JSON 文件形式存在，缺少可视化管理界面；指南文件管理功能完全缺失。

### 1.2 目标

构建统一配置平台，整合现有配置模块，新增数据字典管理和指南文件管理功能，实现：

- 统一的配置管理入口和导航
- 数据字典的可视化管理、版本控制、多租户支持
- 指南文件（临床指南 + 操作手册）的全生命周期管理
- 配置项之间的业务联动

### 1.3 范围

| 模块 | 说明 | 类型 |
|------|------|------|
| 配置中心框架 | 统一入口、侧边导航、概览仪表盘 | 新增 |
| 数据字典管理 | 分类结构、可视化管理、版本控制、多租户、业务联动 | 新增 |
| 指南文件管理 | 临床指南 + 操作手册、富文本编辑、审核流程、版本控制 | 新增 |
| 专病配置 | 迁移整合 | 迁移 |
| CDR模型配置 | 迁移整合 | 迁移 |
| 表模型配置 | 迁移整合 | 迁移 |
| AI模型配置 | 迁移整合 | 迁移 |

## 2. 架构设计

### 2.1 整体架构

采用模块化配置中心架构，统一的配置中心入口 + 独立的子模块。

```
配置中心
├── 数据字典管理（重构）
│   ├── 疾病字典（ICD-10/11）
│   ├── 手术操作字典（ICD-9-CM-3）
│   ├── 检验项目字典
│   ├── 药品字典
│   └── 自定义字典
├── 指南文件管理（新增）
│   ├── 临床指南库
│   └── 操作手册库
├── 业务配置（整合现有）
│   ├── 专病配置
│   ├── CDR模型配置
│   ├── 表模型配置
│   └── AI模型配置
└── 系统设置
    ├── 字典版本管理
    └── 多租户配置
```

### 2.2 模块依赖关系

```
                    ┌─────────────┐
                    │   数据字典   │  ← 基础数据
                    └──────┬──────┘
                           │
           ┌───────────────┼───────────────┐
           ▼               ▼               ▼
    ┌─────────────┐ ┌─────────────┐ ┌─────────────┐
    │   专病配置   │ │  CDR模型    │ │  指南文件   │
    └──────┬──────┘ └─────────────┘ └─────────────┘
           │
           ▼
    ┌─────────────┐
    │   表模型    │
    └─────────────┘
           │
           ▼
    ┌─────────────┐
    │   AI模型    │
    └─────────────┘
```

### 2.3 前端路由结构

```
/config-center
├── /                           # 概览仪表盘
├── /dictionary                 # 数据字典列表
├── /dictionary/:code           # 字典详情
├── /guideline                  # 指南文件列表
├── /guideline/:id              # 文档详情
├── /guideline/:id/edit         # 编辑文档
├── /chronic-disease            # 专病配置
├── /cdr-model                  # CDR模型配置
├── /table-model                # 表模型配置
├── /ai-model                   # AI模型配置
└── /settings                   # 全局设置
```

## 3. 数据字典管理模块

### 3.1 字典分类结构

```
数据字典
├── 标准字典（只读/继承）
│   ├── 疾病编码（ICD-10/11）
│   ├── 手术操作（ICD-9-CM-3）
│   ├── 检验项目（LOINC/自定义）
│   ├── 药品目录（国家基药/集采）
│   └── 影像检查
│
├── 业务字典
│   ├── 患者属性（EMPI字段）
│   ├── 科室字典
│   ├── 诊断类型
│   ├── 人群标签
│   └── 风险等级
│
├── 专病字典（按专病隔离）
│   ├── COPD专病字典
│   ├── 糖尿病专病字典
│   └── ...（每个专病可独立维护）
│
└── 自定义字典
    └── 用户自定义枚举值
```

### 3.2 字典管理界面

- 字典列表页：分类筛选、搜索、状态管理
- 字典详情页：条目管理、版本历史、使用统计、导入导出、设置
- 条目支持树形结构（分类树 + 条目列表）

### 3.3 版本控制机制

- 语义化版本号（1.0.0）
- 状态：DRAFT → PUBLISHED → DEPRECATED
- 快照存储：每个发布版本生成 JSON 快照
- 变更记录：记录新增、修改、删除的条目数量和详情

### 3.4 多租户支持

```
租户字典继承模型：

           ┌─────────────┐
           │  平台标准字典 │  （全局只读）
           └──────┬──────┘
                  │ 继承
    ┌─────────────┼─────────────┐
    ▼             ▼             ▼
┌────────┐  ┌────────┐  ┌────────┐
│ 租户A  │  │ 租户B  │  │ 租户C  │
│ 扩展字典│  │ 扩展字典│  │ 扩展字典│
└────────┘  └────────┘  └────────┘
```

规则：
- 租户可继承平台标准字典
- 租户可添加自定义条目（扩展）
- 租户不可修改标准条目，可禁用
- 专病字典按租户隔离

### 3.5 与业务联动

- 专病配置 `patientIdentification.icdRanges` → 引用 ICD-10 字典
- 专病配置 `indicators[].code` → 引用检验字典
- CDR模型字段映射 → 引用患者属性字典
- 表模型枚举字段 → 引用业务字典
- 字典条目被引用时显示"使用中"标识
- 禁用/删除被引用的条目需二次确认

## 4. 指南文件管理模块

### 4.1 文档分类体系

```
指南文件库
├── 临床指南
│   ├── 诊疗规范
│   ├── 临床路径
│   ├── 用药指南
│   └── 检查检验
│
├── 操作手册
│   ├── 系统操作
│   ├── 配置指南
│   └── 培训材料
│
└── 政策文件
    ├── 管理制度
    └── 合规要求
```

### 4.2 文档管理功能

- 文档列表：分类筛选、类型筛选、状态筛选、搜索
- 文档编辑：富文本编辑器 + Markdown 支持
- 文档属性：标题、分类、子分类、关联专病
- 附件管理：支持上传附件

### 4.3 文档状态流转

```
┌────────┐     保存      ┌────────┐
│  新建  │ ───────────→ │  草稿  │
└────────┘              └───┬────┘
                            │ 提交审核
                            ▼
                       ┌────────┐
                       │ 审核中  │ ←─────┐
                       └───┬────┘       │
                           │ 通过       │ 驳回
                           ▼            │
                       ┌────────┐       │
                       │ 已发布  │ ──────┘
                       └───┬────┘
                           │ 归档
                           ▼
                       ┌────────┐
                       │ 已归档  │
                       └────────┘
```

### 4.4 版本控制

- 每次保存生成新版本
- 版本变更说明（changeLog）
- 内容快照存储
- 支持查看历史版本

### 4.5 与业务联动

- 专病配置页显示关联的临床指南
- 患者详情页根据患者专病显示相关诊疗指南入口
- 系统操作时可弹出相关操作手册

## 5. 现有模块整合

### 5.1 整合策略

渐进式迁移：

1. **阶段 1**：搭建配置中心框架（统一布局、导航、概览仪表盘）
2. **阶段 2**：新模块开发（数据字典、指南文件，可并行）
3. **阶段 3**：现有模块迁移（专病配置 → CDR模型 → 表模型 → AI模型）

### 5.2 迁移原则

- 保持现有 API 兼容性
- 路由重定向兼容旧路径
- 前端组件复用，仅调整路由和布局

## 6. 数据库设计

### 6.1 字典相关表

```sql
-- 字典主表
CREATE TABLE sys_dictionary (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    code VARCHAR(64) NOT NULL UNIQUE COMMENT '字典代码',
    name VARCHAR(128) NOT NULL COMMENT '字典名称',
    type VARCHAR(32) NOT NULL COMMENT '类型：STANDARD/BUSINESS/DISEASE/CUSTOM',
    description TEXT COMMENT '描述',
    parent_code VARCHAR(64) COMMENT '父字典代码（继承用）',
    tenant_id BIGINT COMMENT '租户ID',
    status VARCHAR(16) DEFAULT 'DRAFT' COMMENT '状态',
    current_version VARCHAR(32) COMMENT '当前版本',
    settings JSON COMMENT '配置项',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by VARCHAR(64),
    updated_by VARCHAR(64)
);

-- 字典条目表
CREATE TABLE sys_dictionary_entry (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    dictionary_code VARCHAR(64) NOT NULL COMMENT '所属字典',
    code VARCHAR(128) NOT NULL COMMENT '条目代码',
    name VARCHAR(256) NOT NULL COMMENT '条目名称',
    parent_code VARCHAR(128) COMMENT '父条目代码（树形结构）',
    sort_order INT DEFAULT 0 COMMENT '排序',
    is_enabled BOOLEAN DEFAULT TRUE COMMENT '是否启用',
    is_standard BOOLEAN DEFAULT FALSE COMMENT '是否标准条目（不可修改）',
    attributes JSON COMMENT '扩展属性',
    version VARCHAR(32) NOT NULL COMMENT '所属版本',
    tenant_id BIGINT COMMENT '租户ID',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_dict_code_version (dictionary_code, code, version)
);

-- 字典版本表
CREATE TABLE sys_dictionary_version (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    dictionary_code VARCHAR(64) NOT NULL,
    version VARCHAR(32) NOT NULL,
    status VARCHAR(16) DEFAULT 'DRAFT',
    change_log TEXT COMMENT '变更说明',
    snapshot_url VARCHAR(512) COMMENT '快照文件路径',
    checksum VARCHAR(64) COMMENT '数据校验',
    entry_count INT COMMENT '条目数量',
    published_at TIMESTAMP,
    published_by VARCHAR(64),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_dict_version (dictionary_code, version)
);
```

### 6.2 指南文档相关表

```sql
-- 指南文档表
CREATE TABLE sys_guideline_document (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(256) NOT NULL COMMENT '标题',
    type VARCHAR(32) NOT NULL COMMENT '类型：CLINICAL_GUIDELINE/OPERATION_MANUAL/POLICY',
    category VARCHAR(64) COMMENT '分类',
    sub_category VARCHAR(64) COMMENT '子分类',
    content LONGTEXT COMMENT '内容（Markdown）',
    related_diseases JSON COMMENT '关联专病代码列表',
    current_version VARCHAR(32) COMMENT '当前版本',
    status VARCHAR(16) DEFAULT 'DRAFT' COMMENT '状态',
    author VARCHAR(64) COMMENT '作者',
    reviewer VARCHAR(64) COMMENT '审核人',
    reviewed_at TIMESTAMP COMMENT '审核时间',
    published_at TIMESTAMP COMMENT '发布时间',
    tenant_id BIGINT COMMENT '租户ID',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 指南版本表
CREATE TABLE sys_guideline_version (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    document_id BIGINT NOT NULL,
    version VARCHAR(32) NOT NULL,
    content LONGTEXT COMMENT '内容快照',
    change_log TEXT COMMENT '变更说明',
    status VARCHAR(16) DEFAULT 'DRAFT',
    created_by VARCHAR(64),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_doc_version (document_id, version)
);
```

### 6.3 审计日志表

```sql
-- 配置变更日志表（统一审计）
CREATE TABLE sys_config_change_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    module VARCHAR(32) NOT NULL COMMENT '模块：DICTIONARY/GUIDELINE/CHRONIC_DISEASE/...',
    entity_type VARCHAR(32) NOT NULL COMMENT '实体类型',
    entity_id VARCHAR(64) NOT NULL COMMENT '实体ID',
    action VARCHAR(16) NOT NULL COMMENT '操作：CREATE/UPDATE/DELETE/PUBLISH/...',
    old_value JSON COMMENT '旧值',
    new_value JSON COMMENT '新值',
    operator VARCHAR(64) COMMENT '操作人',
    operated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    tenant_id BIGINT COMMENT '租户ID'
);
```

## 7. API 设计

### 7.1 数据字典 API

```
/api/config-center/dictionaries
├── GET    /                     # 字典列表
├── POST   /                     # 创建字典
├── GET    /:code                # 字典详情
├── PUT    /:code                # 更新字典
├── DELETE /:code                # 删除字典
├── GET    /:code/entries        # 字典条目列表
├── POST   /:code/entries        # 添加条目
├── PUT    /:code/entries/:id    # 更新条目
├── DELETE /:code/entries/:id    # 删除条目
├── POST   /:code/import         # 导入条目
├── GET    /:code/export         # 导出条目
├── GET    /:code/versions       # 版本历史
└── POST   /:code/publish        # 发布新版本
```

### 7.2 指南文件 API

```
/api/config-center/guidelines
├── GET    /                     # 文档列表
├── POST   /                     # 创建文档
├── GET    /:id                  # 文档详情
├── PUT    /:id                  # 更新文档
├── DELETE /:id                  # 删除文档
├── POST   /:id/publish          # 发布文档
├── POST   /:id/submit-review    # 提交审核
├── GET    /:id/versions         # 版本历史
└── POST   /:id/attachments      # 上传附件
```

### 7.3 现有 API 迁移

- `/api/config/*` → 保持兼容，内部重定向到新服务
- 专病配置、CDR模型等 API 保持不变

## 8. 实施计划

### 8.1 阶段划分

| 阶段 | 内容 | 工作量 |
|------|------|--------|
| P1 | 配置中心框架 + 概览仪表盘 | 2天 |
| P2 | 数据字典管理（基础功能） | 3天 |
| P3 | 指南文件管理（基础功能） | 3天 |
| P4 | 现有模块迁移整合 | 2天 |
| P5 | 版本控制 + 多租户 | 2天 |
| P6 | 业务联动 + 优化 | 2天 |

### 8.2 并行开发

- 数据字典模块和指南文件模块可并行开发
- 前端和后端可并行开发（API 先行）

## 9. 风险与缓解

| 风险 | 影响 | 缓解措施 |
|------|------|----------|
| 现有模块迁移影响用户 | 中 | 保持路由兼容，渐进迁移 |
| 数据量大时性能问题 | 中 | 分页、懒加载、索引优化 |
| 多租户数据隔离 | 高 | 所有查询强制带 tenant_id |

## 10. 验收标准

- [ ] 配置中心统一入口可访问
- [ ] 数据字典支持 CRUD、导入导出、版本管理
- [ ] 指南文件支持编辑、审核、发布流程
- [ ] 现有配置模块可从配置中心访问
- [ ] 字典条目与业务配置联动正常
- [ ] 多租户数据隔离验证通过
