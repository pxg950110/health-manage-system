# 术语字典管理系统设计文档

## 一、概述

### 1.1 背景

在医疗健康管理系统中，需要建立统一的术语字典管理体系，支持多种国际标准术语系统（如 ICD-10、SNOMED CT、LOINC 等）和自定义术语的管理。

### 1.2 目标

- 建立标准化的医学术语管理体系
- 支持多种术语系统的并存和映射
- 提供术语的层级分类和检索功能
- 支持术语的版本管理和生命周期管理

---

## 二、概念模型

### 2.1 层级结构

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                           术语字典管理体系                                    │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                             │
│  ┌─────────────────────────────────────────────────────────────────────┐   │
│  │                        概念域 (Code Domain)                          │   │
│  │                        最高层级分类单元                               │   │
│  └───────────────────────────────┬─────────────────────────────────────┘   │
│                                  │ 1:N                                      │
│                                  ▼                                          │
│  ┌─────────────────────────────────────────────────────────────────────┐   │
│  │                       术语系统 (Code System)                         │   │
│  │                    概念域下的具体术语体系                             │   │
│  │              如：ICD-10、SNOMED CT、LOINC、自定义术语                  │   │
│  └───────────────────────────────┬─────────────────────────────────────┘   │
│                                  │ 1:N                                      │
│                                  ▼                                          │
│  ┌─────────────────────────────────────────────────────────────────────┐   │
│  │                          术语 (Code Set)                             │   │
│  │                      术语系统中的具体条目                             │   │
│  │              如：高血压(I10)、糖尿病(E11)、血常规检查等                 │   │
│  └─────────────────────────────────────────────────────────────────────┘   │
│                                                                             │
└─────────────────────────────────────────────────────────────────────────────┘
```

### 2.2 概念说明

| 概念     | 英文        | 说明                                           | 示例                              |
| -------- | ----------- | ---------------------------------------------- | --------------------------------- |
| 概念域   | Code Domain | 术语的最高层级分类，定义术语的领域范围         | 诊断术语、检验术语、药物术语      |
| 术语系统 | Code System | 概念域下的具体术语体系，可以是国际标准或自定义 | ICD-10、SNOMED CT、医院自定义诊断 |
| 术语     | Code Set    | 术语系统中的具体条目，包含编码和描述           | I10-原发性高血压、E11-2型糖尿病   |

---

## 三、功能设计

### 3.1 概念域管理

#### 功能列表

| 功能       | 说明                         |
| ---------- | ---------------------------- |
| 创建概念域 | 创建新的概念域，定义领域范围 |
| 编辑概念域 | 修改概念域名称、描述、状态   |
| 删除概念域 | 删除无关联术语系统的概念域   |
| 查看概念域 | 查看概念域详情及下属术语系统 |
| 概念域列表 | 分页查询概念域列表           |
| 概念域搜索 | 按名称、编码搜索概念域       |

#### 属性定义

| 属性     | 类型     | 必填 | 说明                             |
| -------- | -------- | ---- | -------------------------------- |
| 编码     | String   | 是   | 唯一标识，如 DIAGNOSIS、LAB_TEST |
| 名称     | String   | 是   | 概念域名称                       |
| 英文名称 | String   | 否   | 英文名称                         |
| 描述     | Text     | 否   | 详细描述                         |
| 父概念域 | Long     | 否   | 支持层级嵌套                     |
| 排序号   | Integer  | 否   | 显示排序                         |
| 状态     | Enum     | 是   | 启用/禁用                        |
| 创建时间 | DateTime | 是   | 创建时间                         |
| 更新时间 | DateTime | 是   | 更新时间                         |

### 3.2 术语系统管理

#### 功能列表

| 功能         | 说明                       |
| ------------ | -------------------------- |
| 创建术语系统 | 在概念域下创建新的术语系统 |
| 编辑术语系统 | 修改术语系统信息、版本     |
| 删除术语系统 | 删除无关联术语的术语系统   |
| 查看术语系统 | 查看术语系统详情及下属术语 |
| 术语系统列表 | 按概念域查询术语系统列表   |
| 版本管理     | 管理术语系统的多个版本     |
| 导入术语     | 批量导入术语数据           |
| 导出术语     | 导出术语数据               |

#### 属性定义

| 属性     | 类型     | 必填 | 说明                               |
| -------- | -------- | ---- | ---------------------------------- |
| 概念域ID | Long     | 是   | 所属概念域                         |
| 编码     | String   | 是   | 系统唯一标识，如 ICD-10、SNOMED_CT |
| 名称     | String   | 是   | 术语系统名称                       |
| 英文名称 | String   | 否   | 英文名称                           |
| 描述     | Text     | 否   | 详细描述                           |
| 版本     | String   | 否   | 版本号，如 2024版                  |
| 发布机构 | String   | 否   | 如 WHO、LOINC.org                  |
| 官方网址 | String   | 否   | 官方网站                           |
| 版权信息 | Text     | 否   | 版权声明                           |
| 语言     | String   | 否   | 主要语言，如 zh-CN、en-US          |
| 排序号   | Integer  | 否   | 显示排序                           |
| 状态     | Enum     | 是   | 草稿/发布/归档                     |
| 创建时间 | DateTime | 是   | 创建时间                           |
| 更新时间 | DateTime | 是   | 更新时间                           |

### 3.3 术语管理

#### 功能列表

| 功能     | 说明                         |
| -------- | ---------------------------- |
| 创建术语 | 在术语系统下创建新术语       |
| 编辑术语 | 修改术语信息                 |
| 删除术语 | 删除术语（软删除）           |
| 查看术语 | 查看术语详情                 |
| 术语列表 | 按术语系统查询术语列表       |
| 术语搜索 | 按编码、名称搜索术语         |
| 术语映射 | 建立与其他术语系统的映射关系 |
| 批量导入 | 批量导入术语数据             |
| 批量导出 | 导出术语数据                 |
| 版本管理 | 管理术语的历史版本           |

#### 属性定义

| 属性       | 类型     | 必填 | 说明                  |
| ---------- | -------- | ---- | --------------------- |
| 术语系统ID | Long     | 是   | 所属术语系统          |
| 父术语ID   | Long     | 否   | 支持层级嵌套          |
| 编码       | String   | 是   | 术语编码，如 I10、E11 |
| 名称       | String   | 是   | 术语名称              |
| 英文名称   | String   | 否   | 英文名称              |
| 缩写       | String   | 否   | 缩写                  |
| 定义       | Text     | 否   | 术语定义              |
| 描述       | Text     | 否   | 详细描述              |
| 同义词     | JSON     | 否   | 同义词列表            |
| 相关术语   | JSON     | 否   | 相关术语引用          |
| 层级路径   | String   | 否   | 如 A/B/C/I10          |
| 层级级别   | Integer  | 否   | 层级深度              |
| 状态       | Enum     | 是   | 活跃/废弃/待审核      |
| 生效日期   | Date     | 否   | 生效日期              |
| 失效日期   | Date     | 否   | 失效日期              |
| 创建时间   | DateTime | 是   | 创建时间              |
| 更新时间   | DateTime | 是   | 更新时间              |

---

## 四、数据库设计

### 4.1 表结构

#### 概念域表 (code_domain)

```sql
CREATE TABLE code_domain (
    id SERIAL PRIMARY KEY,
    code VARCHAR(50) UNIQUE NOT NULL,           -- 编码
    name VARCHAR(200) NOT NULL,                 -- 名称
    english_name VARCHAR(200),                  -- 英文名称
    description TEXT,                           -- 描述
    parent_id INTEGER REFERENCES code_domain(id), -- 父概念域
    sort_order INTEGER DEFAULT 0,               -- 排序号
    is_active BOOLEAN DEFAULT TRUE,             -- 是否启用
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE code_domain IS '概念域表';
COMMENT ON COLUMN code_domain.code IS '概念域编码，如 DIAGNOSIS、LAB_TEST';
COMMENT ON COLUMN code_domain.name IS '概念域名称';
```

#### 术语系统表 (code_system)

```sql
CREATE TABLE code_system (
    id SERIAL PRIMARY KEY,
    domain_id INTEGER NOT NULL REFERENCES code_domain(id), -- 概念域ID
    code VARCHAR(100) UNIQUE NOT NULL,         -- 系统编码
    name VARCHAR(200) NOT NULL,                -- 系统名称
    english_name VARCHAR(200),                 -- 英文名称
    description TEXT,                          -- 描述
    version VARCHAR(50),                       -- 版本号
    publisher VARCHAR(200),                    -- 发布机构
    official_url VARCHAR(500),                 -- 官方网址
    copyright TEXT,                            -- 版权信息
    language VARCHAR(20) DEFAULT 'zh-CN',      -- 语言
    sort_order INTEGER DEFAULT 0,              -- 排序号
    status VARCHAR(20) DEFAULT 'draft',        -- 状态: draft/published/archived
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE code_system IS '术语系统表';
COMMENT ON COLUMN code_system.code IS '术语系统编码，如 ICD-10、SNOMED_CT';
COMMENT ON COLUMN code_system.status IS '状态: draft-草稿, published-发布, archived-归档';
```

#### 术语表 (code_set)

```sql
CREATE TABLE code_set (
    id SERIAL PRIMARY KEY,
    system_id INTEGER NOT NULL REFERENCES code_system(id), -- 术语系统ID
    parent_id INTEGER REFERENCES code_set(id), -- 父术语ID
    code VARCHAR(100) NOT NULL,                -- 术语编码
    name VARCHAR(500) NOT NULL,                -- 术语名称
    english_name VARCHAR(500),                 -- 英文名称
    abbreviation VARCHAR(100),                 -- 缩写
    definition TEXT,                           -- 定义
    description TEXT,                          -- 描述
    synonyms JSONB DEFAULT '[]'::jsonb,        -- 同义词
    related_terms JSONB DEFAULT '[]'::jsonb,   -- 相关术语
    hierarchy_path VARCHAR(500),               -- 层级路径
    hierarchy_level INTEGER DEFAULT 0,         -- 层级级别
    status VARCHAR(20) DEFAULT 'active',       -- 状态: active/deprecated/pending
    effective_date DATE,                       -- 生效日期
    expiry_date DATE,                          -- 失效日期
    extra_attributes JSONB DEFAULT '{}'::jsonb, -- 扩展属性
    created_by INTEGER,                        -- 创建人
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    
    UNIQUE(system_id, code)                    -- 同一系统内编码唯一
);

COMMENT ON TABLE code_set IS '术语表';
COMMENT ON COLUMN code_set.code IS '术语编码，如 I10、E11';
COMMENT ON COLUMN code_set.status IS '状态: active-活跃, deprecated-废弃, pending-待审核';
```

#### 术语映射表 (code_set_mapping)

```sql
CREATE TABLE code_set_mapping (
    id SERIAL PRIMARY KEY,
    source_code_set_id INTEGER NOT NULL REFERENCES code_set(id), -- 源术语
    target_code_set_id INTEGER NOT NULL REFERENCES code_set(id), -- 目标术语
    mapping_type VARCHAR(50),                  -- 映射类型: exact/broader/narrower/related
    confidence DECIMAL(3,2),                   -- 置信度 0-1
    description TEXT,                          -- 映射说明
    created_by INTEGER,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    
    UNIQUE(source_code_set_id, target_code_set_id)
);

COMMENT ON TABLE code_set_mapping IS '术语映射表';
COMMENT ON COLUMN code_set_mapping.mapping_type IS '映射类型: exact-精确, broader-更宽泛, narrower-更窄, related-相关';
```

### 4.2 索引设计

```sql
-- 概念域索引
CREATE INDEX idx_code_domain_code ON code_domain(code);
CREATE INDEX idx_code_domain_parent ON code_domain(parent_id);

-- 术语系统索引
CREATE INDEX idx_code_system_domain ON code_system(domain_id);
CREATE INDEX idx_code_system_code ON code_system(code);
CREATE INDEX idx_code_system_status ON code_system(status);

-- 术语索引
CREATE INDEX idx_code_set_system ON code_set(system_id);
CREATE INDEX idx_code_set_parent ON code_set(parent_id);
CREATE INDEX idx_code_set_code ON code_set(code);
CREATE INDEX idx_code_set_name ON code_set USING gin(to_tsvector('simple', name));
CREATE INDEX idx_code_set_status ON code_set(status);
CREATE INDEX idx_code_set_hierarchy ON code_set(hierarchy_path);

-- 术语映射索引
CREATE INDEX idx_mapping_source ON code_set_mapping(source_code_set_id);
CREATE INDEX idx_mapping_target ON code_set_mapping(target_code_set_id);
```

---

## 五、API 接口设计

### 5.1 概念域接口

| 方法   | 路径                                      | 说明                   |
| ------ | ----------------------------------------- | ---------------------- |
| GET    | `/api/terminology/domains`              | 获取概念域列表         |
| GET    | `/api/terminology/domains/{id}`         | 获取概念域详情         |
| POST   | `/api/terminology/domains`              | 创建概念域             |
| PUT    | `/api/terminology/domains/{id}`         | 更新概念域             |
| DELETE | `/api/terminology/domains/{id}`         | 删除概念域             |
| GET    | `/api/terminology/domains/{id}/systems` | 获取概念域下的术语系统 |

### 5.2 术语系统接口

| 方法   | 路径                                     | 说明                 |
| ------ | ---------------------------------------- | -------------------- |
| GET    | `/api/terminology/systems`             | 获取术语系统列表     |
| GET    | `/api/terminology/systems/{id}`        | 获取术语系统详情     |
| POST   | `/api/terminology/systems`             | 创建术语系统         |
| PUT    | `/api/terminology/systems/{id}`        | 更新术语系统         |
| DELETE | `/api/terminology/systems/{id}`        | 删除术语系统         |
| GET    | `/api/terminology/systems/{id}/terms`  | 获取术语系统下的术语 |
| POST   | `/api/terminology/systems/{id}/import` | 导入术语             |
| GET    | `/api/terminology/systems/{id}/export` | 导出术语             |

### 5.3 术语接口

| 方法   | 路径                                         | 说明         |
| ------ | -------------------------------------------- | ------------ |
| GET    | `/api/terminology/code-sets`               | 获取术语列表 |
| GET    | `/api/terminology/code-sets/{id}`          | 获取术语详情 |
| POST   | `/api/terminology/code-sets`               | 创建术语     |
| PUT    | `/api/terminology/code-sets/{id}`          | 更新术语     |
| DELETE | `/api/terminology/code-sets/{id}`          | 删除术语     |
| GET    | `/api/terminology/code-sets/search`        | 搜索术语     |
| GET    | `/api/terminology/code-sets/{id}/mappings` | 获取术语映射 |
| POST   | `/api/terminology/code-sets/{id}/mappings` | 添加术语映射 |

---

## 六、示例数据

### 6.1 概念域示例

```sql
INSERT INTO code_domain (code, name, english_name, description, sort_order) VALUES
('DIAGNOSIS', '诊断术语', 'Diagnosis', '疾病诊断相关术语', 1),
('PROCEDURE', '操作术语', 'Procedure', '医疗操作相关术语', 2),
('LAB_TEST', '检验术语', 'Laboratory Test', '医学检验相关术语', 3),
('MEDICATION', '药物术语', 'Medication', '药物相关术语', 4),
('SYMPTOM', '症状术语', 'Symptom', '临床症状描述术语', 5),
('BODY_STRUCTURE', '身体结构', 'Body Structure', '人体解剖结构术语', 6);
```

### 6.2 术语系统示例

```sql
INSERT INTO code_system (domain_id, code, name, english_name, description, version, publisher, status) VALUES
((SELECT id FROM code_domain WHERE code = 'DIAGNOSIS'), 
 'ICD-10', '国际疾病分类第十版', 'International Classification of Diseases 10th Revision', 
 'WHO发布的疾病分类标准', '2019版', 'WHO', 'published'),

((SELECT id FROM code_domain WHERE code = 'DIAGNOSIS'), 
 'ICD-11', '国际疾病分类第十一版', 'International Classification of Diseases 11th Revision', 
 'WHO发布的最新疾病分类标准', '2022版', 'WHO', 'published'),

((SELECT id FROM code_domain WHERE code = 'DIAGNOSIS'), 
 'SNOMED_CT', 'SNOMED CT', 'Systematized Nomenclature of Medicine Clinical Terms', 
 '最全面的临床医学术语系统', '2024版', 'SNOMED International', 'published'),

((SELECT id FROM code_domain WHERE code = 'LAB_TEST'), 
 'LOINC', 'LOINC', 'Logical Observation Identifiers Names and Codes', 
 '检验项目编码标准', '2.77', 'LOINC.org', 'published'),

((SELECT id FROM code_domain WHERE code = 'PROCEDURE'), 
 'ICD-9-CM-3', 'ICD-9-CM-3', 'International Classification of Diseases 9th Revision Clinical Modification Volume 3', 
 '手术操作分类编码', '2015版', 'CDC', 'published'),

((SELECT id FROM code_domain WHERE code = 'DIAGNOSIS'), 
 'HOSPITAL_DIAG', '医院自定义诊断', 'Hospital Custom Diagnosis', 
 '医院内部使用的诊断术语', '1.0', '本院', 'published');
```

### 6.3 术语示例

```sql
-- ICD-10 术语示例
INSERT INTO code_set (system_id, code, name, english_name, hierarchy_path, hierarchy_level, status) VALUES
((SELECT id FROM code_system WHERE code = 'ICD-10'), 
 'I10', '原发性高血压', 'Essential (primary) hypertension', 'I/I10', 1, 'active'),

((SELECT id FROM code_system WHERE code = 'ICD-10'), 
 'E11', '2型糖尿病', 'Type 2 diabetes mellitus', 'E/E11', 1, 'active'),

((SELECT id FROM code_system WHERE code = 'ICD-10'), 
 'I21', '急性心肌梗死', 'Acute myocardial infarction', 'I/I21', 1, 'active'),

((SELECT id FROM code_system WHERE code = 'ICD-10'), 
 'J45', '哮喘', 'Asthma', 'J/J45', 1, 'active');

-- SNOMED CT 术语示例
INSERT INTO code_set (system_id, code, name, english_name, status) VALUES
((SELECT id FROM code_system WHERE code = 'SNOMED_CT'), 
 '38341003', '原发性高血压', 'Essential hypertension (disorder)', 'active'),

((SELECT id FROM code_system WHERE code = 'SNOMED_CT'), 
 '44054006', '2型糖尿病', 'Type 2 diabetes mellitus (disorder)', 'active');
```

---

## 七、前端页面设计

### 7.1 页面结构

```
术语字典管理
├── 概念域管理
│   ├── 概念域列表
│   ├── 新增/编辑概念域
│   └── 概念域详情
│
├── 术语系统管理
│   ├── 术语系统列表
│   ├── 新增/编辑术语系统
│   ├── 术语系统详情
│   ├── 术语导入
│   └── 术语导出
│
└── 术语管理 (Code Set)
    ├── 术语列表（树形结构）
    ├── 新增/编辑术语
    ├── 术语详情
    ├── 术语搜索
    └── 术语映射
```

### 7.2 界面布局

#### 概念域列表页面

```
┌─────────────────────────────────────────────────────────────────┐
│  术语字典管理 > 概念域管理                                        │
├─────────────────────────────────────────────────────────────────┤
│  ┌─────────────────────────────────────────────────────────┐   │
│  │ 搜索: [________] [搜索] [重置]           [+ 新增概念域]  │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                 │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │ 编码     │ 名称     │ 英文名称      │ 术语系统数 │ 操作 │   │
│  ├─────────────────────────────────────────────────────────┤   │
│  │ DIAGNOSIS│ 诊断术语 │ Diagnosis     │ 3         │ ...  │   │
│  │ LAB_TEST │ 检验术语 │ Laboratory    │ 1         │ ...  │   │
│  │ MEDICATION│ 药物术语│ Medication    │ 2         │ ...  │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                 │
│  共 6 条记录                              [<] 1 2 3 [>]        │
└─────────────────────────────────────────────────────────────────┘
```

#### 术语系统详情页面

```
┌─────────────────────────────────────────────────────────────────┐
│  术语字典管理 > 诊断术语 > ICD-10                                │
├─────────────────────────────────────────────────────────────────┤
│  ┌─────────────────────────────────────────────────────────┐   │
│  │ 基本信息                                                │   │
│  │ 编码: ICD-10        名称: 国际疾病分类第十版             │   │
│  │ 版本: 2019版        发布机构: WHO                       │   │
│  │ 状态: 已发布         术语数量: 68,000+                  │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                 │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │ 术语列表                              [+ 新增] [导入]    │   │
│  ├─────────────────────────────────────────────────────────┤   │
│  │ ▼ I 某些传染病和寄生虫病                                 │   │
│  │   ▼ A00-A09 肠道传染病                                  │   │
│  │     • A00 霍乱                                          │   │
│  │     • A01 伤寒和副伤寒                                  │   │
│  │ ▼ E 内分泌、营养和代谢疾病                               │   │
│  │   • E10 1型糖尿病                                       │   │
│  │   • E11 2型糖尿病                                       │   │
│  └─────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────┘
```

---

## 八、实施计划

### 8.1 开发阶段

| 阶段     | 内容                         | 预计工时 |
| -------- | ---------------------------- | -------- |
| 第一阶段 | 数据库表创建、后端实体和接口 | 8h       |
| 第二阶段 | 概念域管理前端页面           | 4h       |
| 第三阶段 | 术语系统管理前端页面         | 6h       |
| 第四阶段 | 术语管理前端页面（树形结构） | 8h       |
| 第五阶段 | 术语导入导出功能             | 4h       |
| 第六阶段 | 术语映射功能                 | 4h       |

### 8.2 优先级

1. **P0 - 必须完成**

   - 概念域 CRUD
   - 术语系统 CRUD
   - 术语 CRUD
   - 术语树形展示
2. **P1 - 重要功能**

   - 术语搜索
   - 术语导入导出
   - 术语映射
3. **P2 - 后续优化**

   - 版本管理
   - 审核流程
   - 统计报表

---

## 九、附录

### 9.1 常见术语系统

| 术语系统   | 领域     | 发布机构             | 说明                 |
| ---------- | -------- | -------------------- | -------------------- |
| ICD-10/11  | 诊断     | WHO                  | 国际疾病分类         |
| SNOMED CT  | 临床     | SNOMED International | 最全面的临床术语     |
| LOINC      | 检验     | LOINC.org            | 检验项目编码         |
| ICD-9-CM-3 | 手术     | CDC                  | 手术操作编码         |
| ATC        | 药物     | WHO                  | 药物解剖治疗化学分类 |
| CPT        | 操作     | AMA                  | 当前操作术语         |
| MeSH       | 医学主题 | NLM                  | 医学主题词表         |

### 9.2 术语映射类型

| 类型     | 英文     | 说明                 |
| -------- | -------- | -------------------- |
| 精确映射 | exact    | 两个术语含义完全相同 |
| 更宽泛   | broader  | 目标术语含义更宽泛   |
| 更窄     | narrower | 目标术语含义更窄     |
| 相关     | related  | 两个术语有某种关联   |

---

## 十、版本记录

| 版本   | 日期       | 说明     |
| ------ | ---------- | -------- |
| v1.0.0 | 2026-02-14 | 初始版本 |
