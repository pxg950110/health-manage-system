# 数据库架构设计文档

## 1. 数据库选型

| 数据库 | 版本 | 用途 | 数据规模 |
|--------|------|------|----------|
| PostgreSQL | 16 | 业务数据主库 | ~100GB |
| TimescaleDB | 2.12 (基于PG) | 时序健康数据 | ~1TB |
| Redis | 7.2 | 缓存/会话/排行榜 | ~10GB |
| Neo4j | 5.0 | 知识图谱 | ~50GB |
| MinIO | latest | 对象存储 | ~500GB |

## 2. PostgreSQL 表结构设计

### 2.1 用户与权限模块

```sql
-- 用户表
CREATE TABLE sys_user (
    id              BIGSERIAL PRIMARY KEY,
    username        VARCHAR(50) NOT NULL UNIQUE,
    email           VARCHAR(100) NOT NULL UNIQUE,
    phone           VARCHAR(20),
    password_hash   VARCHAR(255) NOT NULL,
    salt            VARCHAR(100),
    status          SMALLINT DEFAULT 1, -- 0:禁用 1:正常 2:锁定
    avatar          VARCHAR(500),
    last_login_at   TIMESTAMP,
    last_login_ip   VARCHAR(50),
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted_at      TIMESTAMP
);

-- 角色表
CREATE TABLE sys_role (
    id              BIGSERIAL PRIMARY KEY,
    role_code       VARCHAR(50) NOT NULL UNIQUE,
    role_name       VARCHAR(100) NOT NULL,
    description     VARCHAR(500),
    sort_order      INT DEFAULT 0,
    status          SMALLINT DEFAULT 1,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 用户角色关联表
CREATE TABLE sys_user_role (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT NOT NULL REFERENCES sys_user(id),
    role_id         BIGINT NOT NULL REFERENCES sys_role(id),
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(user_id, role_id)
);

-- 权限表
CREATE TABLE sys_permission (
    id              BIGSERIAL PRIMARY KEY,
    parent_id       BIGINT DEFAULT 0,
    permission_code VARCHAR(100) NOT NULL UNIQUE,
    permission_name VARCHAR(100) NOT NULL,
    resource_type   VARCHAR(20), -- menu/button/api
    resource_path   VARCHAR(500),
    method          VARCHAR(10), -- GET/POST/PUT/DELETE
    sort_order      INT DEFAULT 0,
    status          SMALLINT DEFAULT 1,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 角色权限关联表
CREATE TABLE sys_role_permission (
    id              BIGSERIAL PRIMARY KEY,
    role_id         BIGINT NOT NULL REFERENCES sys_role(id),
    permission_id   BIGINT NOT NULL REFERENCES sys_permission(id),
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(role_id, permission_id)
);

CREATE INDEX idx_user_username ON sys_user(username);
CREATE INDEX idx_user_email ON sys_user(email);
CREATE INDEX idx_user_status ON sys_user(status);
```

### 2.2 患者档案模块

```sql
-- 患者基本信息表
CREATE TABLE pat_patient (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT NOT NULL REFERENCES sys_user(id),
    patient_no      VARCHAR(50) NOT NULL UNIQUE,
    name            VARCHAR(50) NOT NULL,
    gender          SMALLINT NOT NULL, -- 0:女 1:男 2:其他
    birth_date      DATE,
    id_card         VARCHAR(18) UNIQUE,
    phone           VARCHAR(20),
    emergency_contact VARCHAR(50),
    emergency_phone VARCHAR(20),
    blood_type      VARCHAR(5), -- A/B/O/AB + Rh
    height          DECIMAL(5,2), -- cm
    weight          DECIMAL(5,2), -- kg
    bmi             DECIMAL(5,2),
    medical_history TEXT, -- 既往病史JSON
    allergies       TEXT, -- 过敏史JSON
    address         VARCHAR(500),
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted_at      TIMESTAMP
);

-- 患者标签表
CREATE TABLE pat_patient_tag (
    id              BIGSERIAL PRIMARY KEY,
    patient_id      BIGINT NOT NULL REFERENCES pat_patient(id),
    tag_name        VARCHAR(50) NOT NULL,
    tag_color       VARCHAR(20),
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 家庭关系表
CREATE TABLE pat_family_relation (
    id              BIGSERIAL PRIMARY KEY,
    patient_id      BIGINT NOT NULL REFERENCES pat_patient(id),
    relative_id     BIGINT NOT NULL REFERENCES pat_patient(id),
    relation_type   VARCHAR(20) NOT NULL, -- spouse/parent/child/sibling
    is_emergency    BOOLEAN DEFAULT FALSE,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_patient_user ON pat_patient(user_id);
CREATE INDEX idx_patient_no ON pat_patient(patient_no);
CREATE INDEX idx_patient_name ON pat_patient(name);
```

### 2.3 预警配置模块

```sql
-- 预警规则表
CREATE TABLE ale_alert_rule (
    id              BIGSERIAL PRIMARY KEY,
    rule_name       VARCHAR(100) NOT NULL,
    rule_code       VARCHAR(50) NOT NULL UNIQUE,
    data_type       VARCHAR(50) NOT NULL, -- BLOOD_PRESSURE/BLOOD_SUGAR/HEART_RATE等
    condition_type  VARCHAR(20) NOT NULL, -- threshold/range/change/combination
    min_value       DECIMAL(10,2),
    max_value       DECIMAL(10,2),
    duration        INT, -- 持续时间(秒)
    severity        VARCHAR(20) NOT NULL, -- info/warning/critical
    notification_channels VARCHAR(200), -- 通知渠道JSON
    enabled         BOOLEAN DEFAULT TRUE,
    created_by      BIGINT REFERENCES sys_user(id),
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 预警记录表
CREATE TABLE ale_alert_record (
    id              BIGSERIAL PRIMARY KEY,
    patient_id      BIGINT NOT NULL REFERENCES pat_patient(id),
    rule_id         BIGINT REFERENCES ale_alert_rule(id),
    alert_level     VARCHAR(20) NOT NULL,
    alert_message   TEXT NOT NULL,
    alert_data      JSONB, -- 触发时的数据
    status          VARCHAR(20) DEFAULT 'pending', -- pending/processing/resolved/ignored
    handled_by      BIGINT REFERENCES sys_user(id),
    handled_at      TIMESTAMP,
    handled_remark  TEXT,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 预警通知记录表
CREATE TABLE ale_alert_notification (
    id              BIGSERIAL PRIMARY KEY,
    alert_record_id BIGINT NOT NULL REFERENCES ale_alert_record(id),
    channel         VARCHAR(20) NOT NULL, -- push/email/sms/phone
    receiver        VARCHAR(100) NOT NULL,
    content         TEXT NOT NULL,
    send_status     VARCHAR(20) DEFAULT 'pending', -- pending/sending/success/failed
    send_time       TIMESTAMP,
    error_message   TEXT,
    retry_count     INT DEFAULT 0,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_alert_patient ON ale_alert_record(patient_id);
CREATE INDEX idx_alert_status ON ale_alert_record(status);
CREATE INDEX idx_alert_created ON ale_alert_record(created_at);
```

### 2.4 激励系统模块

```sql
-- 积分账户表
CREATE TABLE gm_point_account (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT NOT NULL REFERENCES sys_user(id),
    total_points    BIGINT DEFAULT 0,
    available_points BIGINT DEFAULT 0,
    frozen_points   BIGINT DEFAULT 0,
    version         INT DEFAULT 0, -- 乐观锁版本号
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(user_id)
);

-- 积分流水表
CREATE TABLE gm_point_log (
    id              BIGSERIAL PRIMARY KEY,
    account_id      BIGINT NOT NULL REFERENCES gm_point_account(id),
    change_type     VARCHAR(20) NOT NULL, -- earn/consume/expire/refund
    points          INT NOT NULL,
    balance_after   BIGINT NOT NULL,
    source_type     VARCHAR(50) NOT NULL, -- 签到/测量/任务/活动等
    source_id       BIGINT,
    description     VARCHAR(200),
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 勋章表
CREATE TABLE gm_medal (
    id              BIGSERIAL PRIMARY KEY,
    medal_code      VARCHAR(50) NOT NULL UNIQUE,
    medal_name      VARCHAR(100) NOT NULL,
    medal_icon      VARCHAR(500),
    description     VARCHAR(500),
    unlock_condition JSONB, -- 解锁条件JSON
    sort_order      INT DEFAULT 0,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 用户勋章表
CREATE TABLE gm_user_medal (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT NOT NULL REFERENCES sys_user(id),
    medal_id        BIGINT NOT NULL REFERENCES gm_medal(id),
    earn_time       TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(user_id, medal_id)
);

-- 任务表
CREATE TABLE gm_task (
    id              BIGSERIAL PRIMARY KEY,
    task_code       VARCHAR(50) NOT NULL UNIQUE,
    task_name       VARCHAR(100) NOT NULL,
    task_type       VARCHAR(20) NOT NULL, -- daily/weekly/monthly/achievement
    description     VARCHAR(500),
    target_condition JSONB, -- 完成条件JSON
    reward_points   INT DEFAULT 0,
    reward_medal_id BIGINT REFERENCES gm_medal(id),
    sort_order      INT DEFAULT 0,
    enabled         BOOLEAN DEFAULT TRUE,
    start_date      DATE,
    end_date        DATE,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 用户任务进度表
CREATE TABLE gm_user_task_progress (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT NOT NULL REFERENCES sys_user(id),
    task_id         BIGINT NOT NULL REFERENCES gm_task(id),
    progress        INT DEFAULT 0, -- 进度百分比
    current_value   INT DEFAULT 0, -- 当前值
    target_value    INT NOT NULL, -- 目标值
    completed       BOOLEAN DEFAULT FALSE,
    completed_at    TIMESTAMP,
    reward_claimed  BOOLEAN DEFAULT FALSE,
    claimed_at      TIMESTAMP,
    version         INT DEFAULT 0,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(user_id, task_id)
);

CREATE INDEX idx_point_account ON gm_point_account(user_id);
CREATE INDEX idx_point_log ON gm_point_log(account_id, created_at);
CREATE INDEX idx_user_medal ON gm_user_medal(user_id);
CREATE INDEX idx_user_task ON gm_user_task_progress(user_id, completed);
```

### 2.5 数据分析模块

```sql
-- 数据分析任务表
CREATE TABLE da_analysis_task (
    id              BIGSERIAL PRIMARY KEY,
    task_name       VARCHAR(100) NOT NULL,
    task_type       VARCHAR(50) NOT NULL,
    query_config    JSONB NOT NULL,
    schedule_cron   VARCHAR(100),
    last_run_time   TIMESTAMP,
    next_run_time   TIMESTAMP,
    status          VARCHAR(20) DEFAULT 'ready', -- ready/running/completed/failed
    created_by      BIGINT REFERENCES sys_user(id),
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 分析结果表
CREATE TABLE da_analysis_result (
    id              BIGSERIAL PRIMARY KEY,
    task_id         BIGINT NOT NULL REFERENCES da_analysis_task(id),
    result_data     JSONB NOT NULL,
    result_summary  TEXT,
    executed_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 报告配置表
CREATE TABLE da_report_config (
    id              BIGSERIAL PRIMARY KEY,
    report_name     VARCHAR(100) NOT NULL,
    report_type     VARCHAR(50) NOT NULL,
    template_config JSONB NOT NULL,
    data_sources    JSONB NOT NULL,
    created_by      BIGINT REFERENCES sys_user(id),
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 报告生成记录表
CREATE TABLE da_report_record (
    id              BIGSERIAL PRIMARY KEY,
    config_id       BIGINT NOT NULL REFERENCES da_report_config(id),
    patient_id      BIGINT REFERENCES pat_patient(id),
    report_period   VARCHAR(50),
    file_url        VARCHAR(500),
    status          VARCHAR(20) DEFAULT 'generating',
    generated_at    TIMESTAMP,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_analysis_task ON da_analysis_task(status);
CREATE INDEX idx_report_record ON da_report_record(patient_id, created_at);
```

## 3. TimescaleDB 时序表设计

### 3.1 健康数据超表

```sql
-- 创建健康数据超表
CREATE TABLE health_data (
    time            TIMESTAMPTZ NOT NULL,
    patient_id      BIGINT NOT NULL,
    data_type       VARCHAR(50) NOT NULL, -- BLOOD_PRESSURE/BLOOD_SUGAR/HEART_RATE等
    device_id       VARCHAR(100),
    source_type     VARCHAR(20), -- manual/device/integration
    value_value     DECIMAL(10,2),
    value_unit      VARCHAR(20),
    value_json      JSONB, -- 复杂数据结构
    tags            TEXT[], -- 标签数组
    created_at      TIMESTAMPTZ DEFAULT NOW()
);

-- 创建索引
CREATE INDEX idx_health_time ON health_data(time DESC);
CREATE INDEX idx_health_patient ON health_data(patient_id, time DESC);
CREATE INDEX idx_health_type ON health_data(data_type, time DESC);

-- 转换为超表 (按天分区)
SELECT create_hypertable('health_data', 'time', chunk_time_interval => INTERVAL '1 day');

-- 创建压缩策略 (30天后压缩)
SELECT add_compression_policy('health_data', INTERVAL '30 days');

-- 创建保留策略 (2年后删除)
SELECT add_retention_policy('health_data', INTERVAL '2 years');
```

### 3.2 健康数据类型定义

| 数据类型 | 代码 | 单位 | 结构说明 |
|----------|------|------|----------|
| 血压 | BLOOD_PRESSURE | mmHg | value_json: {systolic, diastolic, pulse} |
| 血糖 | BLOOD_SUGAR | mmol/L | value_json: {value, timing:空腹/餐后2h} |
| 心率 | HEART_RATE | bpm | 直接存储 |
| 血氧 | BLOOD_OXYGEN | % | 直接存储 |
| 体温 | BODY_TEMPERATURE | ℃ | 直接存储 |
| 体重 | WEIGHT | kg | 直接存储 |
| 步数 | STEPS | 步 | value_json: {steps, distance, calories} |
| 睡眠 | SLEEP | min | value_json: {deep, light, rem, awake} |

### 3.3 连续聚合视图

```sql
-- 每小时健康数据聚合
CREATE MATERIALIZED VIEW health_data_hourly
WITH (timescaledb.continuous) AS
SELECT
    time_bucket('1 hour', time) AS bucket,
    patient_id,
    data_type,
    AVG(value_value) AS avg_value,
    MIN(value_value) AS min_value,
    MAX(value_value) AS max_value,
    COUNT(*) AS count
FROM health_data
GROUP BY patient_id, data_type, bucket;

-- 每日健康数据聚合
CREATE MATERIALIZED VIEW health_data_daily
WITH (timescaledb.continuous) AS
SELECT
    time_bucket('1 day', time) AS bucket,
    patient_id,
    data_type,
    AVG(value_value) AS avg_value,
    MIN(value_value) AS min_value,
    MAX(value_value) AS max_value,
    STDDEV(value_value) AS stddev_value,
    COUNT(*) AS count
FROM health_data
GROUP BY patient_id, data_type, bucket;

-- 刷新策略
SELECT add_continuous_aggregate_policy('health_data_hourly',
    start_offset => INTERVAL '2 hours',
    end_offset => INTERVAL '1 hour',
    schedule_interval => INTERVAL '1 hour');
```

## 4. Redis 数据结构设计

### 4.1 缓存命名规范

```
格式: {应用}:{模块}:{类型}:{标识}
示例: health:user:session:abc123
```

### 4.2 会话管理

```
# JWT Token黑名单
Key: health:auth:blacklist:{token_jti}
Type: String
TTL: Token剩余有效期
Value: {user_id}

# 用户会话
Key: health:user:session:{user_id}
Type: Hash
TTL: 7200 (2小时)
Fields: {
    token: "xxx",
    login_time: "2024-01-01 10:00:00",
    last_active: "2024-01-01 10:30:00",
    ip: "192.168.1.1"
}
```

### 4.3 数据缓存

```
# 用户信息缓存
Key: health:user:info:{user_id}
Type: Hash
TTL: 3600 (1小时)
Fields: {
    id: "123",
    username: "zhangsan",
    email: "zhangsan@example.com",
    avatar: "https://..."
}

# 患者基本信息缓存
Key: health:patient:info:{patient_id}
Type: Hash
TTL: 1800 (30分钟)
Fields: { ... }

# 最新健康数据缓存
Key: health:data:latest:{patient_id}:{data_type}
Type: String
TTL: 300 (5分钟)
Value: JSON字符串
```

### 4.4 排行榜

```
# 积分排行榜
Key: health:rank:points:all
Type: ZSet
Score: 积分数
Member: user_id

# 每日步数排行榜
Key: health:rank:steps:daily:{yyyy-MM-dd}
Type: ZSet
Score: 步数
Member: patient_id

# 勋章获取进度榜
Key: health:rank:medal:count
Type: ZSet
Score: 勋章数量
Member: user_id
```

### 4.5 分布式锁

```
# 预警处理锁
Key: health:lock:alert:{patient_id}:{rule_id}
Type: String
TTL: 60 (秒)
Value: {request_id}

# 任务执行锁
Key: health:lock:task:{task_id}
Type: String
TTL: 300 (秒)
Value: {worker_id}
```

### 4.6 计数器

```
# 用户今日测量次数
Key: health:counter:measure:daily:{user_id}:{yyyy-MM-dd}
Type: String
TTL: 86400 (秒)
Value: 计数值

# API调用限流
Key: health:limit:api:{user_id}:{endpoint}
Type: String
TTL: 60 (秒)
Value: 调用次数
```

## 5. Neo4j 图结构设计

### 5.1 节点类型

```cypher
// 疾病节点
CREATE (d:Disease {
    id: 'D001',
    name: '高血压',
    nameEn: 'Hypertension',
    icd10: 'I10',
    category: '慢性病',
    description: '动脉血压持续升高'
})

// 症状节点
CREATE (s:Symptom {
    id: 'S001',
    name: '头痛',
    severity: 'moderate'
})

// 检查项目节点
CREATE (e:Examination {
    id: 'E001',
    name: '血压测量',
    normalRange: '90-140/60-90mmHg',
    unit: 'mmHg'
})

// 药品节点
CREATE (m:Medication {
    id: 'M001',
    name: '氨氯地平',
    genericName: 'Amlodipine',
    dosageForm: '片剂',
    specification: '5mg'
})

// 食品节点
CREATE (f:Food {
    id: 'F001',
    name: '芹菜',
    category: '蔬菜',
    nutrition: {钾: 260, 钠: 150}
})

// 运动节点
CREATE (ex:Exercise {
    id: 'EX001',
    name: '慢跑',
    category: '有氧运动',
    caloriesPerHour: 400
})
```

### 5.2 关系类型

```cypher
// 疾病 -> 症状: HAS_SYMPTOM
CREATE (d:Disease {name: '高血压'})-[:HAS_SYMPTOM {frequency: 'common'}]->(s:Symptom {name: '头痛'})

// 疾病 -> 检查: REQUIRES_EXAM
CREATE (d:Disease {name: '高血压'})-[:REQUIRES_EXAM {necessity: 'essential'}]->(e:Examination {name: '血压测量'})

// 疾病 -> 药品: TREATS_WITH
CREATE (m:Medication {name: '氨氯地平'})-[:TREATS_WITH {usage: '口服'}]->(d:Disease {name: '高血压'})

// 食品 -> 疾病: BENEFICIAL_FOR / HARMFUL_FOR
CREATE (f:Food {name: '芹菜'})-[:BENEFICIAL_FOR {reason: '含钾丰富'}]->(d:Disease {name: '高血压'})

// 运动 -> 疾病: RECOMMENDED_FOR
CREATE (ex:Exercise {name: '慢跑'})-[:RECOMMENDED_FOR {duration: '30min'}]->(d:Disease {name: '高血压'})

// 疾病 -> 疾病: COMORBID / COMPLICATION
CREATE (d1:Disease {name: '高血压'})-[:COMPLICATION {risk: 'high'}]->(d2:Disease {name: '冠心病'})
```

### 5.3 常用查询模式

```cypher
// 根据症状查询可能疾病
MATCH (d:Disease)-[:HAS_SYMPTOM]->(s:Symptom)
WHERE s.name IN ['头痛', '头晕']
RETURN d, COUNT(s) AS symptom_count
ORDER BY symptom_count DESC

// 查询疾病的治疗方案
MATCH (d:Disease {name: '高血压'})-[r:TREATS_WITH]->(m:Medication)
RETURN m.name AS medicine, r.usage AS usage

// 查询疾病推荐的生活建议
MATCH (d:Disease {name: '高血压'})<-[:BENEFICIAL_FOR]-(f:Food)
RETURN f.name AS food, f.category AS category
LIMIT 10

// 查询疾病相关知识
MATCH path = (d:Disease {name: '高血压'})-[:HAS_SYMPTOM|REQUIRES_EXAM|TREATS_WITH|COMPLICATION*1..2]-(related)
RETURN path
```

## 6. 索引策略

### 6.1 PostgreSQL 索引

| 表名 | 索引类型 | 字段 | 说明 |
|------|----------|------|------|
| sys_user | B-tree | username | 登录查询 |
| sys_user | B-tree | email | 邮箱查询 |
| sys_user | Partial | status WHERE deleted_at IS NULL | 有效用户 |
| pat_patient | B-tree | user_id | 用户关联 |
| pat_patient | B-tree | patient_no | 病历号 |
| ale_alert_record | B-tree | (patient_id, created_at) | 患者预警查询 |
| ale_alert_record | B-tree | status | 状态筛选 |
| gm_point_account | B-tree | user_id | 唯一索引 |
| gm_point_log | B-tree | (account_id, created_at) | 流水查询 |
| gm_user_task_progress | B-tree | (user_id, completed) | 任务查询 |

### 6.2 TimescaleDB 索引

```sql
-- 复合索引（常用查询组合）
CREATE INDEX idx_health_composite ON health_data(patient_id, data_type, time DESC);

--GIN索引（JSONB查询）
CREATE INDEX idx_health_json ON health_data USING GIN (value_json);
CREATE INDEX idx_health_tags ON health_data USING GIN (tags);

-- 压缩后自动创建的索引
CREATE INDEX idx_health_data_compressed ON health_data (time, patient_id);
```

## 7. 分库分表方案

### 7.1 分片策略

当前阶段不需要分库分表，采用读写分离方案：

```
主库: 写操作
├── PostgreSQL Master (192.168.1.10)
│
从库: 读操作
├── PostgreSQL Slave 1 (192.168.1.11) -- 用于报表查询
├── PostgreSQL Slave 2 (192.168.1.12) -- 用于API查询
└── PostgreSQL Slave 3 (192.168.1.13) -- 用于数据分析
```

### 7.2 未来分片规划

当数据量达到以下阈值时考虑分片：

| 表 | 分片阈值 | 分片键 | 分片数量 |
|----|----------|--------|----------|
| health_data | 单表 > 10亿 | patient_id | 16 |
| ale_alert_record | 单表 > 1亿 | patient_id | 8 |
| gm_point_log | 单表 > 5亿 | account_id | 16 |

## 8. 数据迁移方案

### 8.1 初始化脚本

```bash
#!/bin/bash
# init-database.sh

# 1. 创建数据库
psql -U postgres -c "CREATE DATABASE health_system;"
psql -U postgres -c "CREATE DATABASE health_timescale;"

# 2. 启用TimescaleDB扩展
psql -U postgres -d health_timescale -c "CREATE EXTENSION IF NOT EXISTS timescaledb;"

# 3. 执行建表脚本
psql -U postgres -d health_system -f schema/postgresql.sql
psql -U postgres -d health_timescale -f schema/timescaledb.sql

# 4. 初始化基础数据
psql -U postgres -d health_system -f data/init-data.sql
```

### 8.2 版本管理

```bash
# 使用 Flyway 进行数据库版本管理
flyway migrate \
  -url=jdbc:postgresql://localhost:5432/health_system \
  -user=postgres \
  -password=xxx \
  -locations=filesystem:db/migration
```

## 9. 备份策略

### 9.1 PostgreSQL 备份

```bash
# 每日全量备份
pg_dump -U postgres -Fc health_system > backup/health_system_$(date +%Y%m%d).dump

# 每小时增量备份 (WAL归档)
archive_mode = on
archive_command = 'cp %p /backup/wal/%f'
```

### 9.2 Redis 备份

```bash
# RDB快照 (默认)
save 900 1
save 300 10
save 60 10000

# AOF持久化
appendonly yes
appendfsync everysec
```

### 9.3 Neo4j 备份

```bash
# 使用 neo4j-admin 备份
neo4j-admin backup --from=* --backup-dir=/backup --name=graph.db-backup
```
