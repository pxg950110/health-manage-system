# 容灾备份方案设计文档

## 1. 容灾架构

### 1.1 容灾等级

| 等级 | RTO | RPO | 说明 |
|------|-----|-----|------|
| Tier 1 | < 5分钟 | < 1分钟 | 核心业务（预警） |
| Tier 2 | < 30分钟 | < 15分钟 | 重要业务（用户、数据） |
| Tier 3 | < 4小时 | < 1小时 | 一般业务（报表、分析） |

### 1.2 容灾架构图

```
┌─────────────────────────────────────────────────────────────────┐
│                        主数据中心 (IDC-A)                         │
│  ┌────────────────────────────────────────────────────────────┐ │
│  │                    应用服务集群                             │ │
│  │  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐  │ │
│  │  │Gateway×3│  │Services×N│  │Services×N│  │Services×N│  │ │
│  │  └──────────┘  └──────────┘  └──────────┘  └──────────┘  │ │
│  └────────────────────────────────────────────────────────────┘ │
│  ┌────────────────────────────────────────────────────────────┐ │
│  │                      数据层                                  │ │
│  │  ┌────────────┐  ┌────────────┐  ┌────────────┐           │ │
│  │  │PostgreSQL  │  │   Redis    │  │   Kafka    │           │ │
│  │  │ Master+Slave│  │ 3主3从    │  │  3 Broker  │           │ │
│  │  └────────────┘  └────────────┘  └────────────┘           │ │
│  └────────────────────────────────────────────────────────────┘ │
└─────────────────────────────────────────────────────────────────┘
                                  │
                         ┌─────────┴─────────┐
                         │  数据同步(实时)    │
                         └─────────┬─────────┘
                                   │
┌─────────────────────────────────────────────────────────────────┐
│                      备数据中心 (IDC-B)                          │
│  ┌────────────────────────────────────────────────────────────┐ │
│  │                    应用服务集群(热备)                        │ │
│  │  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐  │ │
│  │  │Gateway×2│  │Services×N│  │Services×N│  │Services×N│  │ │
│  │  └──────────┘  └──────────┘  └──────────┘  └──────────┘  │ │
│  └────────────────────────────────────────────────────────────┘ │
│  ┌────────────────────────────────────────────────────────────┐ │
│  │                      数据层                                  │ │
│  │  ┌────────────┐  ┌────────────┐  ┌────────────┐           │ │
│  │  │PostgreSQL  │  │   Redis    │  │   Kafka    │           │ │
│  │  │  Slave     │  │ 3主3从    │  │  2 Broker  │           │ │
│  │  └────────────┘  └────────────┘  └────────────┘           │ │
│  └────────────────────────────────────────────────────────────┘ │
└─────────────────────────────────────────────────────────────────┘
```

## 2. 数据备份策略

### 2.1 备份类型

| 备份类型 | 频率 | 保留期 | 存储位置 |
|----------|------|--------|----------|
| 全量备份 | 每天 | 30天 | 本地 + 云端 |
| 增量备份 | 每小时 | 7天 | 本地 + 云端 |
| 日志归档 | 实时 | 180天 | 云端对象存储 |
| 配置备份 | 每周 | 90天 | Git仓库 + 云端 |

### 2.2 PostgreSQL备份

```bash
#!/bin/bash
# postgres_backup.sh

BACKUP_DIR="/backup/postgres"
CLOUD_BACKUP="s3://health-backup/postgres"
DATE=$(date +%Y%m%d)
RETENTION_DAYS=30

# 全量备份
pg_dumpall -U postgres -h localhost | gzip > ${BACKUP_DIR}/all_${DATE}.sql.gz

# 单库备份
pg_dump -U postgres -h localhost -Fc health_system > ${BACKUP_DIR}/health_system_${DATE}.dump

# 上传到云端
aws s3 cp ${BACKUP_DIR}/health_system_${DATE}.dump ${CLOUD_BACKUP}/${DATE}/

# 清理旧备份
find ${BACKUP_DIR} -name "*.dump" -mtime +${RETENTION_DAYS} -delete

# 验证备份
pg_restore -l ${BACKUP_DIR}/health_system_${DATE}.dump > /dev/null
if [ $? -eq 0 ]; then
    echo "备份验证成功"
else
    echo "备份验证失败，发送告警"
fi
```

### 2.3 Redis备份

```bash
#!/bin/bash
# redis_backup.sh

BACKUP_DIR="/backup/redis"
DATE=$(date +%Y%m%d_%H%M%S)

# 触发RDB快照
redis-cli -h localhost -p 7000 BGSAVE
redis-cli -h localhost -p 7001 BGSAVE
redis-cli -h localhost -p 7002 BGSAVE

# 等待备份完成
sleep 10

# 复制RDB文件
for port in 7000 7001 7002 7003 7004 7005; do
    cp /var/lib/redis/dump_${port}.rdb ${BACKUP_DIR}/dump_${port}_${DATE}.rdb
done

# 创建AOF备份
for port in 7000 7001 7002 7003 7004 7005; do
    cp /var/lib/redis/appendonly_${port}.aof ${BACKUP_DIR}/appendonly_${port}_${DATE}.aof
done
```

### 2.4 TimescaleDB备份

```bash
#!/bin/bash
# timescaledb_backup.sh

BACKUP_DIR="/backup/timescaledb"
DATE=$(date +%Y%m%d)

# 备份时序数据
pg_dump -U postgres -h localhost -Fc -t health_data -d health_timescale \
    > ${BACKUP_DIR}/health_data_${DATE}.dump

# 备份聚合视图
pg_dump -U postgres -h localhost -Fc -t health_data_hourly -d health_timescale \
    > ${BACKUP_DIR}/health_data_hourly_${DATE}.dump

pg_dump -U postgres -h localhost -Fc -t health_data_daily -d health_timescale \
    > ${BACKUP_DIR}/health_data_daily_${DATE}.dump
```

## 3. 数据同步策略

### 3.1 主从同步配置

```bash
# PostgreSQL主库配置 (postgresql.conf)
wal_level = replica
max_wal_senders = 5
max_replication_slots = 5
synchronous_commit = on
synchronous_standby_names = 'standby1,standby2'

# 从库配置 (recovery.conf)
standby_mode = on
primary_conninfo = 'host=master.example.com port=5432 user=replicator password=xxx'
restore_command = 'cp /wal_archive/%f %p'
```

### 3.2 Redis主从同步

```bash
# Redis主库配置
bind 0.0.0.0
port 7000
requirepass health123
masterauth health123
appendonly yes

# Redis从库配置
bind 0.0.0.0
port 7001
requirepass health123
masterauth health123
slaveof redis-master 7000
slave-read-only yes
```

### 3.3 Kafka副本同步

```properties
# server.properties
broker.id=1
listeners=PLAINTEXT://:9092
zookeeper.connect=zk1:2181,zk2:2181,zk3:2181
num.partitions=6
default.replication.factor=3
min.insync.replicas=2
unclean.leader.election.enable=false
```

## 4. 故障切换方案

### 4.1 自动故障切换

```bash
#!/bin/bash
# failover.sh

CURRENT_MASTER=$1
NEW_MASTER=$2

echo "开始故障切换: ${CURRENT_MASTER} -> ${NEW_MASTER}"

# 1. 检查新主库状态
pg_isready -h ${NEW_MASTER} -U postgres
if [ $? -ne 0 ]; then
    echo "新主库不可用"
    exit 1
fi

# 2. 提升新主库
pg_ctl promote -D ${PGDATA}

# 3. 重建其他从库
for slave in slave2 slave3; do
    ssh ${slave} "pg_rewind -P ${NEW_MASTER} -D ${PGDATA}"
    ssh ${slave} "pg_ctl -D ${PGDATA} start"
done

# 4. 更新应用配置
update_app_config ${NEW_MASTER}

# 5. 验证服务
verify_service_health

echo "故障切换完成"
```

### 4.2 VIP切换

```bash
#!/bin/bash
# vip_failover.sh

VIP="192.168.1.100"
NETMASK="255.255.255.0"
INTERFACE="eth0"

# 添加VIP
ip addr add ${VIP}/${NETMASK} dev ${INTERFACE}

# 发送ARP更新
arping -c 3 -S ${VIP} -I ${INTERFACE}

# 配置Keepalived
vrrp_instance VI_POSTGRES {
    state MASTER
    interface eth0
    virtual_router_id 51
    priority 100
    advert_int 1

    virtual_ipaddress {
        192.168.1.100/24
    }
}
```

### 4.3 应用层切换

```yaml
# application.yml
spring:
  datasource:
    url: jdbc:postgresql://vip:5432/health_system
    hikari:
      connection-timeout: 30000
      connection-test-query: SELECT 1

  # 备用数据源
  datasource:
    failover:
      primary: vip:5432
      fallback:
        - slave1:5432
        - slave2:5432
        - backup:5432
```

## 5. 容灾演练计划

### 5.1 演练场景

| 场景 | 频率 | 验证内容 |
|------|------|----------|
| 数据库主库切换 | 每季度 | RTO/RPO |
| 应用故障切换 | 每月 | 服务可用性 |
| 网络分区恢复 | 每半年 | 数据一致性 |
| 全站灾难恢复 | 每年 | 完整容灾流程 |

### 5.2 演练步骤

```
1. 准备阶段
   ├─ 制定演练计划
   ├─ 确认演练时间窗口
   ├─ 准备回滚方案
   └─ 通知相关人员

2. 执行阶段
   ├─ 模拟故障
   ├─ 触发切换
   ├─ 验证服务
   └─ 记录过程

3. 验证阶段
   ├─ RTO验证
   ├─ RPO验证
   ├─ 数据一致性验证
   └─ 功能验证

4. 总结阶段
   ├─ 编写演练报告
   ├─ 分析问题
   ├─ 优化流程
   └─ 更新预案
```

### 5.3 演练检查清单

```
□ 数据备份完整性
□ 备份数据可恢复性
□ 故障检测及时性
□ 切换流程正确性
□ RTO达标情况
□ RPO达标情况
□ 数据一致性
□ 服务功能完整性
□ 回滚流程可用性
□ 告警通知及时性
```

## 6. 应急响应流程

### 6.1 故障分级

| 级别 | 描述 | 响应时间 | 升级时间 |
|------|------|----------|----------|
| P0 | 核心服务不可用 | 5分钟 | 15分钟 |
| P1 | 重要功能不可用 | 15分钟 | 30分钟 |
| P2 | 部分功能异常 | 30分钟 | 1小时 |
| P3 | 非关键问题 | 2小时 | 4小时 |

### 6.2 应急响应流程图

```
┌─────────────┐
│ 故障检测告警 │
└──────┬──────┘
       │
       ▼
┌─────────────┐
│ 初步评估    │ ←─ 判断故障级别
└──────┬──────┘
       │
       ▼
┌───────────────────────────────────────┐
│            启动应急响应               │
│  ┌─────────┐  ┌─────────┐  ┌────────┐│
│  │P0:立即  │  │P1:30min │  │P2:1hour││
│  │   切换   │  │   分析   │  │   处理  ││
│  └─────────┘  └─────────┘  └────────┘│
└─────────────────┬─────────────────────┘
                  │
                  ▼
         ┌────────────────┐
         │   故障处理    │
         └────────┬───────┘
                  │
                  ▼
         ┌────────────────┐
         │   验证恢复    │
         └────────┬───────┘
                  │
                  ▼
         ┌────────────────┐
         │   编写报告    │
         └────────────────┘
```

### 6.3 应急联系人

| 角色 | 姓名 | 电话 | 负责范围 |
|------|------|------|----------|
| 总指挥 | - | - | 协调资源 |
| 技术负责人 | - | - | 技术决策 |
| DBA | - | - | 数据库问题 |
| 运维负责人 | - | - | 基础设施 |
| 开发负责人 | - | - | 应用问题 |

## 7. 恢复流程

### 7.1 数据恢复

```bash
#!/bin/bash
# restore_postgres.sh

BACKUP_FILE=$1
TARGET_DB=$2

# 验证备份文件
if [ ! -f "${BACKUP_FILE}" ]; then
    echo "备份文件不存在: ${BACKUP_FILE}"
    exit 1
fi

# 创建数据库
createdb -U postgres ${TARGET_DB}

# 恢复数据
pg_restore -U postgres -d ${TARGET_DB} -j 4 ${BACKUP_FILE}

# 验证恢复
psql -U postgres -d ${TARGET_DB} -c "SELECT COUNT(*) FROM health_data"

echo "数据恢复完成"
```

### 7.2 增量恢复

```bash
# 应用WAL日志
cat /wal_archive/* | psql -U postgres -d health_system

# 指定恢复点
recovery_target_time = '2024-01-01 10:00:00'
recovery_target_inclusive = true
```

### 7.3 验证恢复

```bash
#!/bin/bash
# verify_restore.sh

echo "开始验证恢复数据..."

# 1. 表结构验证
pg_dump -U postgres -d health_system --schema-only > /dev/null
if [ $? -eq 0 ]; then
    echo "✓ 表结构验证通过"
else
    echo "✗ 表结构验证失败"
fi

# 2. 数据量验证
HEALTH_COUNT=$(psql -U postgres -d health_system -t -c "SELECT COUNT(*) FROM health_data")
PATIENT_COUNT=$(psql -U postgres -d health_system -t -c "SELECT COUNT(*) FROM pat_patient")
echo "健康数据: ${HEALTH_COUNT} 条"
echo "患者数据: ${PATIENT_COUNT} 条"

# 3. 数据一致性验证
psql -U postgres -d health_system -c "SELECT patient_id, COUNT(*) FROM health_data GROUP BY patient_id HAVING COUNT(*) > 10000"

# 4. 业务功能验证
curl -f http://localhost:8080/actuator/health
```

## 8. 灾难恢复预案

### 8.1 预案文档结构

```
disaster-recovery-plan/
├── 01-应急预案总览.md
├── 02-组织架构与职责.md
├── 03-故障检测与告警.md
├── 04-故障切换流程.md
├── 05-数据恢复流程.md
├── 06-业务恢复验证.md
├── 07-应急联系人.md
└── 08-演练与培训.md
```

### 8.2 预案更新

```
更新时机：
□ 季度定期审查
□ 系统架构变更后
□ 演练发现问题后
□ 实际故障处理后
□ 人员变动后

更新流程：
1. 提出变更建议
2. 技术评审
3. 更新文档
4. 培训相关人员
5. 预案演练验证
```

## 9. 监控告警

### 9.1 容灾监控指标

| 指标 | 告警阈值 | 级别 |
|------|----------|------|
| 数据库主从延迟 | > 10秒 | P1 |
| 备份失败 | - | P1 |
| 同步失败 | - | P1 |
| 数据不一致 | - | P0 |
| 切换操作 | - | P0 |
| VIP漂移 | - | P2 |

### 9.2 监控配置

```yaml
# Prometheus告警规则
groups:
  - name: disaster_recovery
    interval: 30s
    rules:
      # 主从延迟告警
      - alert: PostgreSQLReplicationLag
        expr: pg_replication_lag_seconds > 10
        for: 1m
        labels:
          severity: warning
        annotations:
          summary: "PostgreSQL主从延迟过高"
          description: "主从延迟: {{ $value }}秒"

      # 备份失败告警
      - alert: BackupFailed
        expr: backup_success == 0
        for: 1m
        labels:
          severity: critical
        annotations:
          summary: "数据备份失败"

      # 数据不一致告警
      - alert: DataInconsistency
        expr: data_consistency_check < 1
        for: 5m
        labels:
          severity: critical
        annotations:
          summary: "检测到数据不一致"
```
