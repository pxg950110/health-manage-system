# CDR系统运维手册

## 目录

- [日常监控](#日常监控)
- [故障排查](#故障排查)
- [性能优化](#性能优化)
- [应急处理](#应急处理)

---

## 日常监控

### 1. 同步状态监控

**监控指标:**

- 增量同步执行频率
- 全量同步执行状态
- 同步成功率
- 同步延迟时间

**监控命令:**

```bash
# 查看最近同步记录
curl http://localhost:8080/api/cdr/schedule/logs?limit=20

# 查看同步健康状态
curl http://localhost:8080/api/cdr/schedule/health
```

### 2. 数据质量监控

**监控指标:**

- 整体质量分数
- 完整性指标
- 准确性指标
- 及时性指标

**告警阈值:**

- 严重: 分数 < 85%
- 警告: 85% <= 分数 < 95%
- 正常: 分数 >= 95%

### 3. Kafka消费监控

**监控命令:**

```bash
# 查看消费者组状态
kafka-consumer-groups.sh --bootstrap-server localhost:9092 \
  --describe --group health-cdr-consumer-cdc

# 查看消费者延迟
kafka-consumer-groups.sh --bootstrap-server localhost:9092 \
  --describe --group health-cdr-consumer-cdc | grep LAG
```

---

## 故障排查

### 问题1: 同步任务不执行

**可能原因:**

1. Quartz调度器未启动
2. 任务配置错误
3. 数据库连接问题

**排查步骤:**

```bash
# 检查调度器状态
curl http://localhost:8080/api/cdr/schedule/jobs/status

# 查看应用日志
tail -f logs/health-data-service.log | grep -i quartz

# 检查数据库连接
psql -h localhost -U postgres -d health_db -c "SELECT * FROM QRTZ_TRIGGERS;"
```

### 问题2: CDC消费延迟

**可能原因:**

1. 消费处理速度慢
2. 消息堆积
3. 消费者实例不足

**排查步骤:**

```bash
# 查看消费延迟
kafka-consumer-groups.sh --bootstrap-server localhost:9092 \
  --describe --group health-cdr-consumer-cdc

# 增加消费者并发度
# 修改 application.yml 中的 concurrency 配置
```

### 问题3: 数据质量下降

**排查步骤:**

```bash
# 执行质量检查
curl -X POST http://localhost:8080/api/cdr/quality/check

# 查看详细指标
curl http://localhost:8080/api/cdr/quality/metrics

# 检查问题数据
# 根据指标定位具体问题字段和记录
```

---

## 性能优化

### 1. 批量同步优化

**配置调整:**

```yaml
cdr:
  sync:
    batch:
      page-size: 200          # 增大批量大小
      max-records-per-sync: 20000
```

### 2. 消费者优化

```yaml
spring:
  kafka:
    consumer:
      max-poll-records: 500
      max-poll-interval-ms: 300000
```

### 3. 数据库优化

```sql
-- 创建索引
CREATE INDEX idx_diagnosis_patient_date ON cdr_diagnosis(patient_id, diagnosis_date);
CREATE INDEX idx_lab_patient_date ON cdr_lab_report(patient_id, report_date);
```

---

## 应急处理

### 场景1: CDR系统不可用

**处理步骤:**

1. 检查CDR系统状态
2. 暂停同步任务
3. 等待CDR系统恢复
4. 恢复同步任务，执行补偿同步

```bash
# 暂停任务
curl -X POST http://localhost:8080/api/cdr/schedule/pause/incrementalSyncJob

# 恢复任务
curl -X POST http://localhost:8080/api/cdr/schedule/resume/incrementalSyncJob
```

### 场景2: 数据异常

**处理步骤:**

1. 识别异常数据范围
2. 暂停相关同步任务
3. 清理异常数据
4. 修复数据源问题
5. 重新同步正确数据

### 场景3: 性能告警

**处理步骤:**

1. 检查系统资源使用情况
2. 检查数据库连接池
3. 检查Kafka消费延迟
4. 必要时扩容或降级服务

---

## 联系方式

- 技术支持: support@health.com
- 值班电话: 400-xxx-xxxx
- 钉钉群: xxxxx
