# 健康管理系统 - 测试数据版本管理方案

> **文档版本**: 1.0.0
> **创建日期**: 2026-03-04
> **任务编号**: TEST-DATA-001-01-04

## 1. 概述

本文档定义测试数据的版本管理策略，确保测试数据与系统版本同步，便于追踪变更和回滚。

## 2. 版本号规范

### 2.1 版本号格式

```
v{major}.{minor}.{patch}-{data_variant}

示例:
v1.0.0-base        # 基础版本
v1.0.1-enhanced    # 增强版本
v1.1.0-minimal     # 精简版本
v2.0.0-base        # 重大更新
```

### 2.2 版本变更规则

| 变更类型 | 版本变化 | 说明 |
|----------|----------|------|
| 新增模块 | minor+1 | 新增业务模块的测试数据 |
| 数据结构变更 | minor+1 | 字段增删改 |
| 数据量调整 | patch+1 | 数量增减 |
| Bug修复 | patch+1 | 修复数据错误 |
| 重大重构 | major+1 | 完全重新设计 |
| 删除废弃数据 | patch+1 | 清理过时数据 |

## 3. 版本目录结构

```
tests/test-data/
├── versions/                    # 历史版本归档
│   ├── v1.0.0-base/
│   │   ├── 00-foundational/
│   │   ├── 01-users/
│   │   └── ...
│   │   └── metadata.json
│   ├── v1.0.1-enhanced/
│   └── v1.1.0-minimal/
│
├── current -> v1.0.1-enhanced   # 当前版本符号链接
│
├── migrations/                  # 版本迁移脚本
│   ├── v1.0.0_to_v1.0.1.sql
│   ├── v1.0.1_to_v1.1.0.sql
│   └── ...
│
├── 00-foundational/             # 当前版本数据
├── 01-users/
└── ...
│
└── metadata.json                # 当前版本元数据
```

## 4. 版本元数据

### 4.1 metadata.json 格式

```json
{
  "version": "v1.0.1-enhanced",
  "created_at": "2026-03-04T10:00:00Z",
  "created_by": "测试团队",
  "description": "基础测试数据增强版，新增边界测试场景",
  "schema_version": "1.2.0",
  "data_statistics": {
    "total_records": 51050,
    "by_module": {
      "users": 100,
      "patients": 500,
      "health_records": 10000,
      "cdr_data": 3000,
      "alerts": 1000,
      "gamification": 2000
    }
  },
  "modules": [
    "foundational",
    "users",
    "patients",
    "health-data",
    "cdr",
    "alerts",
    "gamification",
    "questionnaire",
    "knowledge"
  ],
  "dependencies": [
    {
      "module": "patients",
      "requires": ["users"]
    },
    {
      "module": "health-data",
      "requires": ["users", "patients"]
    }
  ],
  "checksums": {
    "00-foundational": "sha256:abc123...",
    "01-users": "sha256:def456..."
  },
  "changelog": [
    {
      "version": "v1.0.1",
      "date": "2026-03-04",
      "changes": [
        "新增边界测试数据",
        "增加慢病数据多样性",
        "修复CDR数据外键问题"
      ]
    },
    {
      "version": "v1.0.0",
      "date": "2026-02-01",
      "changes": [
        "初始版本发布",
        "基础用户和患者数据",
        "CDR核心数据"
      ]
    }
  ]
}
```

## 5. 迁移脚本

### 5.1 迁移脚本命名规范

```
{from_version}_to_{to_version}.sql

示例:
v1.0.0_to_v1.0.1.sql
v1.0.1_to_v1.1.0.sql
v1.1.0_to_v2.0.0.sql
```

### 5.2 迁移脚本模板

```sql
-- ============================================================================
-- 测试数据迁移脚本: v1.0.0 -> v1.0.1
-- ============================================================================
-- 说明:
--   1. 新增边界测试用户
--   2. 增加慢病患者数据
--   3. 修复CDR诊断数据类型问题
-- ============================================================================

SET @old_version = 'v1.0.0';
SET @new_version = 'v1.0.1';
SET @migration_date = NOW();

-- 记录迁移开始
INSERT INTO test_data_migrations (version, status, started_at)
VALUES (@new_version, 'running', @migration_date);

-- ============================================================================
-- 1. 新增边界测试用户
-- ============================================================================
INSERT INTO sys_user (username, email, hashed_password, is_active) VALUES
('disabled_user', 'disabled@test.com', '$2a$10$xxx', 0),
('expired_user', 'expired@test.com', '$2a$10$xxx', 1),
('no_permission_user', 'noperm@test.com', '$2a$10$xxx', 1);

-- ============================================================================
-- 2. 增加慢病患者数据
-- ============================================================================
INSERT INTO chronic_disease_records (patient_id, disease_name, severity, status)
SELECT
    p.id,
    '糖尿病',
    CASE WHEN RAND() < 0.3 THEN 'mild' WHEN RAND() < 0.6 THEN 'moderate' ELSE 'severe' END,
    'active'
FROM patient_profiles p
WHERE p.id > 100
LIMIT 100;

-- ============================================================================
-- 3. 修复CDR诊断数据类型
-- ============================================================================
UPDATE cdr_diagnosis
SET diagnosis_type = 'secondary'
WHERE diagnosis_type = '2';

-- ============================================================================
-- 迁移完成
-- ============================================================================
UPDATE test_data_migrations
SET status = 'completed', completed_at = NOW()
WHERE version = @new_version;

-- 更新当前版本标记
UPDATE test_data_version SET current_version = @new_version;
```

## 6. 版本管理工具

### 6.1 版本检查脚本

```bash
#!/bin/bash
# check-version.sh - 检查测试数据版本

DB_NAME="health_test"

current_version=$(mysql -N -e "
    SELECT current_version FROM test_data_version
" $DB_NAME)

expected_version=$(cat tests/test-data/metadata.json | grep version | head -1 | cut -d'"' -f4)

echo "数据库版本: $current_version"
echo "预期版本: $expected_version"

if [ "$current_version" != "$expected_version" ]; then
    echo "警告: 版本不匹配!"
    echo "请运行迁移脚本: ./migrate.sh $current_version $expected_version"
    exit 1
fi

echo "版本检查通过"
```

### 6.2 版本迁移脚本

```bash
#!/bin/bash
# migrate.sh - 执行版本迁移

OLD_VERSION=${1:-"v1.0.0"}
NEW_VERSION=${2:-"v1.0.1"}
DB_NAME="health_test"

echo "开始迁移: $OLD_VERSION -> $NEW_VERSION"

MIGRATION_FILE="tests/test-data/migrations/${OLD_VERSION}_to_${NEW_VERSION}.sql"

if [ ! -f "$MIGRATION_FILE" ]; then
    echo "错误: 迁移脚本不存在: $MIGRATION_FILE"
    exit 1
fi

# 备份数据库
mysqldump $DB_NAME > backup_${OLD_VERSION}_$(date +%Y%m%d_%H%M%S).sql

# 执行迁移
mysql $DB_NAME < $MIGRATION_FILE

# 验证迁移结果
if [ $? -eq 0 ]; then
    echo "迁移完成: $NEW_VERSION"
else
    echo "迁移失败，请检查日志"
    exit 1
fi
```

### 6.3 版本回滚脚本

```bash
#!/bin/bash
# rollback.sh - 回滚到指定版本

TARGET_VERSION=${1:-"v1.0.0"}
DB_NAME="health_test"

echo "回滚到版本: $TARGET_VERSION"

# 1. 清空当前数据
mysql $DB_NAME < tests/test-data/99-cleanup/00_cleanup_all.sql

# 2. 加载目标版本数据
for file in tests/test-data/versions/$TARGET_VERSION/*/*.sql; do
    echo "加载: $file"
    mysql $DB_NAME < $file
done

# 3. 更新版本标记
mysql $DB_NAME -e "UPDATE test_data_version SET current_version = '$TARGET_VERSION'"

echo "回滚完成"
```

## 7. 数据校验

### 7.1 校验和检查

```bash
#!/bin/bash
# verify-checksums.sh - 验证数据校验和

echo "计算数据校验和..."

for dir in tests/test-data/*/; do
    dirname=$(basename $dir)
    checksum=$(find $dir -name "*.sql" -exec sha256sum {} \; | sort | sha256sum | cut -d' ' -f1)

    echo "$dirname: sha256:$checksum"

    # 与元数据中的校验和比对
    expected=$(cat tests/test-data/metadata.json | grep "\"$dirname\"" | cut -d':' -f2 | cut -d'"' -f1)

    if [ "$checksum" != "${expected#sha256:}" ]; then
        echo "  警告: 校验和不匹配!"
    fi
done
```

### 7.2 记录数验证

```sql
-- verify-record-counts.sql
SELECT
    'users' as table_name,
    COUNT(*) as actual_count,
    100 as expected_count,
    CASE WHEN COUNT(*) = 100 THEN 'OK' ELSE 'MISMATCH' END as status
FROM sys_user WHERE is_test_data = 1
UNION ALL
SELECT
    'patients',
    COUNT(*),
    500,
    CASE WHEN COUNT(*) = 500 THEN 'OK' ELSE 'MISMATCH' END
FROM patient_profiles
UNION ALL
SELECT
    'chronic_diseases',
    COUNT(*),
    200,
    CASE WHEN COUNT(*) = 200 THEN 'OK' ELSE 'MISMATCH' END
FROM chronic_disease_records;
```

## 8. 版本发布流程

```mermaid
graph LR
    A[开发测试数据] --> B[更新metadata.json]
    B --> C[计算校验和]
    C --> D[创建迁移脚本]
    D --> E[测试迁移]
    E --> F{测试通过?}
    F -->|是| G[发布新版本]
    F -->|否| A
    G --> H[归档旧版本]
    H --> I[更新current链接]
```

### 8.1 发布检查清单

- [ ] 版本号符合规范
- [ ] 元数据文件完整
- [ ] 所有SQL文件可正常执行
- [ ] 数据完整性检查通过
- [ ] 迁移脚本测试通过
- [ ] 校验和计算正确
- [ ] 变更日志更新
- [ ] 文档同步更新

## 9. 版本表结构

```sql
-- 测试数据版本管理表
CREATE TABLE IF NOT EXISTS test_data_version (
    id INT PRIMARY KEY AUTO_INCREMENT,
    current_version VARCHAR(50) NOT NULL,
    schema_version VARCHAR(20),
    applied_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 测试数据迁移历史表
CREATE TABLE IF NOT EXISTS test_data_migrations (
    id INT PRIMARY KEY AUTO_INCREMENT,
    version VARCHAR(50) NOT NULL,
    status ENUM('pending', 'running', 'completed', 'failed') DEFAULT 'pending',
    started_at DATETIME,
    completed_at DATETIME,
    error_message TEXT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 初始化版本记录
INSERT INTO test_data_version (current_version, schema_version)
VALUES ('v1.0.0', '1.0.0');
```
