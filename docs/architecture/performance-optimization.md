# 性能优化方案设计文档

## 1. 性能目标

### 1.1 性能指标

| 指标 | 目标值 | 监控方式 |
|------|--------|----------|
| API响应时间 (P95) | < 200ms | Prometheus |
| API响应时间 (P99) | < 500ms | Prometheus |
| 并发用户数 | > 10,000 | 压测 |
| TPS (峰值) | > 5,000 | Prometheus |
| 服务可用性 | > 99.9% | 监控告警 |
| 错误率 | < 0.1% | 日志分析 |

### 1.2 性能基准

| 接口类型 | P50 | P95 | P99 |
|----------|-----|-----|-----|
| 静态资源 | 50ms | 100ms | 200ms |
| 简单查询 | 30ms | 80ms | 150ms |
| 复杂查询 | 100ms | 300ms | 500ms |
| 数据写入 | 50ms | 150ms | 300ms |
| 文件上传 | 500ms | 2s | 5s |

## 2. 性能优化策略

### 2.1 数据库优化

#### 索引优化

```sql
-- 复合索引优化
CREATE INDEX idx_health_patient_time
ON health_data(patient_id, data_type, time DESC)
WHERE time > NOW() - INTERVAL '30 days';

-- 部分索引（仅索引有效数据）
CREATE INDEX idx_user_active
ON sys_user(id, username)
WHERE deleted_at IS NULL AND status = 1;

-- 表达式索引
CREATE INDEX idx_user_email_lower
ON sys_user(LOWER(email));

-- JSONB索引
CREATE INDEX idx_alert_data_gin
ON ale_alert_record USING GIN (alert_data);
```

#### 查询优化

```sql
-- 分页优化（使用游标）
SELECT * FROM health_data
WHERE time < :lastTime
AND patient_id = :patientId
ORDER BY time DESC
LIMIT 50;

-- 覆盖索引优化
CREATE INDEX idx_health_cover
ON health_data(patient_id, data_type, value_value, time);

-- 物化视图
CREATE MATERIALIZED VIEW mv_patient_latest_bp AS
SELECT DISTINCT ON (patient_id)
    patient_id,
    value_value->'systolic' AS systolic,
    value_value->'diastolic' AS diastolic,
    time
FROM health_data
WHERE data_type = 'BLOOD_PRESSURE'
ORDER BY patient_id, time DESC;

-- 定时刷新
CREATE REFRESH MATERIALIZED VIEW CONCURRENTLY mv_patient_latest_bp;
```

#### 连接池配置

```yaml
spring:
  datasource:
    hikari:
      minimum-idle: 10
      maximum-pool-size: 50
      idle-timeout: 300000
      connection-timeout: 30000
      max-lifetime: 1800000
      connection-test-query: SELECT 1
```

### 2.2 缓存优化

```java
// 多级缓存配置
@Configuration
@EnableCaching
public class CacheConfig {

    @Bean
    public CacheManager cacheManager() {
        SimpleCacheManager manager = new SimpleCacheManager();
        manager.setCaches(Arrays.asList(
            new CaffeineCache("users",
                Caffeine.newBuilder()
                    .maximumSize(10000)
                    .expireAfterWrite(1, TimeUnit.HOURS)
                    .build()),
            new CaffeineCache("patients",
                Caffeine.newBuilder()
                    .maximumSize(50000)
                    .expireAfterWrite(30, TimeUnit.MINUTES)
                    .build())
        ));
        return manager;
    }
}

// 缓存预热
@Component
public class CacheWarmup {

    @EventListener(ApplicationReadyEvent.class)
    public void warmup() {
        // 预热热点数据
        List<Long> hotPatientIds = patientService.getHotPatientIds(1000);
        hotPatientIds.parallelStream()
            .forEach(id -> cacheManager.put("patient:" + id, patientService.getById(id)));
    }
}
```

### 2.3 异步处理

```java
// 异步配置
@Configuration
@EnableAsync
public class AsyncConfig {

    @Bean("taskExecutor")
    public Executor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(20);
        executor.setMaxPoolSize(100);
        executor.setQueueCapacity(500);
        executor.setThreadNamePrefix("async-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.initialize();
        return executor;
    }
}

// 异步使用
@Service
public class AlertService {

    @Async("taskExecutor")
    public void processAlertAsync(AlertEvent event) {
        // 异步处理预警
        doProcess(event);
    }

    @Async("taskExecutor")
    public CompletableFuture<Void> sendNotificationAsync(Notification notification) {
        sendNotification(notification);
        return CompletableFuture.completedFuture(null);
    }
}
```

### 2.4 批量处理

```java
@Service
public class BatchDataService {

    @Autowired
    private TimescaleDBTemplate timescaleDBTemplate;

    // 批量插入
    public void batchInsert(List<HealthData> dataList) {
        timescaleDBTemplate.batchInsert(dataList, 1000);
    }

    // 批量查询
    public List<HealthData> batchQuery(List<Long> patientIds, LocalDateTime start, LocalDateTime end) {
        return timescaleDBTemplate.query(
            "SELECT * FROM health_data WHERE patient_id = ANY(:patientIds) AND time BETWEEN :start AND :end",
            Map.of("patientIds", patientIds, "start", start, "end", end)
        );
    }
}
```

## 3. JVM优化

### 3.1 JVM参数配置

```bash
# 生产环境JVM参数
JAVA_OPTS="
-Xms4g -Xmx4g                    # 堆内存
-XX:MetaspaceSize=256m            # 元空间
-XX:MaxMetaspaceSize=512m
-XX:+UseG1GC                      # 使用G1垃圾收集器
-XX:MaxGCPauseMillis=200           # 最大GC暂停时间
-XX:G1HeapRegionSize=16m          # G1区域大小
-XX:InitiatingHeapOccupancyPercent=45  # 触发GC的堆占用比例
-XX:+HeapDumpOnOutOfMemoryError    # OOM时生成堆转储
-XX:HeapDumpPath=/logs/heapdump.hprof
-Djava.awt.headless=true           # 无头模式
-Dfile.encoding=UTF-8
-Duser.timezone=Asia/Shanghai
"
```

### 3.2 GC日志配置

```bash
# GC日志
JAVA_OPTS="${JAVA_OPTS}
-Xlog:gc*:file=/logs/gc-%t.log:time,uptime,level,tags
-Xlog:gc::file=/logs/gc-summary-%t.log:time,uptime:filecount=5,filesize=10m
"
```

## 4. 接口性能优化

### 4.1 查询优化

```java
// 分页优化（游标分页）
@GetMapping("/patients/{id}/health-data")
public PageResult<HealthData> getHealthData(
    @PathVariable Long id,
    @RequestParam(required = false) Long lastId,
    @RequestParam(defaultValue = "50") int size
) {
    return healthDataService.queryByCursor(id, lastId, size);
}

// DTO投影（只查询需要的字段)
@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {

    @Query("SELECT new com.health.dto.PatientSummaryDTO(p.id, p.name, p.gender) FROM Patient p WHERE p.id = :id")
    PatientSummaryDTO findSummaryById(@Param("id") Long id);
}
```

### 4.2 并行查询

```java
@Service
public class PatientDashboardService {

    public PatientDashboard getDashboard(Long patientId) {
        // 并行查询多个数据源
        CompletableFuture<PatientInfo> infoFuture = CompletableFuture.supplyAsync(
            () -> patientService.getInfo(patientId)
        );
        CompletableFuture<List<HealthData>> dataFuture = CompletableFuture.supplyAsync(
            () -> healthDataService.getLatest(patientId)
        );
        CompletableFuture<List<Alert>> alertFuture = CompletableFuture.supplyAsync(
            () -> alertService.getRecent(patientId)
        );

        // 等待所有查询完成
        CompletableFuture.allOf(infoFuture, dataFuture, alertFuture).join();

        return PatientDashboard.builder()
            .info(infoFuture.join())
            .healthData(dataFuture.join())
            .alerts(alertFuture.join())
            .build();
    }
}
```

### 4.3 响应压缩

```yaml
server:
  compression:
    enabled: true
    mime-types: application/json,application/xml,text/html,text/xml,text/plain
    min-response-size: 1024
```

## 5. 数据库性能优化

### 5.1 分区表

```sql
-- TimescaleDB自动分区
SELECT create_hypertable('health_data', 'time', chunk_time_interval => INTERVAL '1 day');

-- 手动分区（PostgreSQL）
CREATE TABLE ale_alert_record (
    id BIGSERIAL,
    created_at TIMESTAMP NOT NULL,
    ...
) PARTITION BY RANGE (created_at);

-- 创建分区
CREATE TABLE ale_alert_record_2024_01 PARTITION OF ale_alert_record
    FOR VALUES FROM ('2024-01-01') TO ('2024-02-01');

CREATE TABLE ale_alert_record_2024_02 PARTITION OF ale_alert_record
    FOR VALUES FROM ('2024-02-01') TO ('2024-03-01');
```

### 5.2 读写分离

```yaml
spring:
  shardingsphere:
    datasource:
      names: master,slave1,slave2
      master:
        type: com.zaxxer.hikari.HikariDataSource
        jdbc-url: jdbc:postgresql://master:5432/health_system
      slave1:
        type: com.zaxxer.hikari.HikariDataSource
        jdbc-url: jdbc:postgresql://slave1:5432/health_system
      slave2:
        type: com.zaxxer.hikari.HikariDataSource
        jdbc-url: jdbc:postgresql://slave2:5432/health_system
    rules:
      readwrite-splitting:
        data-sources:
          health_ds:
            write-data-source-name: master
            read-data-source-names: slave1,slave2
            load-balancer-algorithm-type: ROUND_ROBIN
```

### 5.3 慢查询优化

```sql
-- 启用慢查询日志
ALTER DATABASE health_system SET log_min_duration_statement = 1000;

-- 分析慢查询
SELECT
    query,
    mean_exec_time,
    calls,
    total_exec_time
FROM pg_stat_statements
WHERE mean_exec_time > 1000
ORDER BY mean_exec_time DESC
LIMIT 20;

-- EXPLAIN ANALYZE
EXPLAIN (ANALYZE, BUFFERS, VERBOSE)
SELECT * FROM health_data
WHERE patient_id = 101
    AND data_type = 'BLOOD_PRESSURE'
    AND time > NOW() - INTERVAL '30 days';
```

## 6. 网络优化

### 6.1 HTTP/2配置

```yaml
server:
  http2:
    enabled: true
```

### 6.2 Keep-Alive配置

```yaml
server:
  tomcat:
    threads:
      max: 500
      min-spare: 20
    connection-timeout: 30000
    keep-alive-timeout: 60000
    max-keep-alive-requests: 1000
```

### 6.3 CDN配置

```
静态资源CDN：
- https://cdn.health.com/static/*
  ├─ /css/*
  ├─ /js/*
  ├─ /images/*
  └─ /fonts/*

API请求：
- https://api.health.com/api/v1/*
```

## 7. 监控与调优

### 7.1 性能监控

```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,metrics,prometheus,httptrace
  metrics:
    export:
      prometheus:
        enabled: true
    distribution:
      percentiles-histogram:
        http.server.requests: true
      percentiles:
        http.server.requests: 0.5,0.95,0.99
      sla:
        http.server.requests: 200ms,500ms
```

### 7.2 性能分析

```java
@Component
@Aspect
public class PerformanceMonitorAspect {

    @Around("@annotation(monitorPerformance)")
    public Object monitor(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.nanoTime();
        String methodName = joinPoint.getSignature().toShortString();

        Object result = joinPoint.proceed();

        long duration = System.nanoTime() - start;
        double durationMs = duration / 1_000_000.0;

        // 记录到Metrics
        meterRegistry.timer("method.execution.time",
            "method", methodName
        ).record(duration, TimeUnit.NANOSECONDS);

        // 慢方法告警
        if (durationMs > 1000) {
            log.warn("方法执行超过1秒: {}ms -> {}", durationMs, methodName);
        }

        return result;
    }
}
```

## 8. 压力测试

### 8.1 JMeter测试计划

```xml
<!-- JMeter Test Plan -->
<?xml version="1.0" encoding="UTF-8"?>
<jmeterTestPlan version="1.2">
  <hashTree>
    <TestPlan>
      <elementProp name="TestPlan.user_defined_variables">
        <collectionProp name="Arguments.arguments">
          <elementProp name="BASE_URL" elementType="Argument">
            <stringProp name="Argument.name">BASE_URL</stringProp>
            <stringProp name="Argument.value">https://api.health.com</stringProp>
          </elementProp>
        </collectionProp>
      </elementProp>
    </TestPlan>
  </hashTree>
</jmeterTestPlan>
```

### 8.2 压测指标

| 场景 | 并发数 | TPS目标 | 响应时间(P95) | 成功率 |
|------|--------|---------|---------------|--------|
| 登录 | 500 | 200 | 200ms | > 99% |
| 查询健康数据 | 2000 | 1000 | 100ms | > 99% |
| 上报健康数据 | 1000 | 500 | 150ms | > 99% |
| 查询患者列表 | 500 | 200 | 200ms | > 99% |

### 8.3 性能瓶颈排查

```bash
# 1. CPU分析
top -p $PID

# 2. 内存分析
jmap -heap $PID

# 3. 线程分析
jstack $PID

# 4. GC分析
jstat -gcutil $PID 1000

# 5. 网络分析
netstat -an | grep $PORT | wc -l
```

## 9. 性能优化清单

### 9.1 检查清单

| 检查项 | 状态 | 备注 |
|--------|------|------|
| SQL索引优化 | ⬜ | |
| 查询语句优化 | ⬜ | |
| 连接池配置 | ⬜ | |
| 缓存策略 | ⬜ | |
| 异步处理 | ⬜ | |
| 批量操作 | ⬜ | |
| 分页优化 | ⬜ | |
| 静态资源CDN | ⬜ | |
| HTTP/2启用 | ⬜ | |
| JVM参数调优 | ⬜ | |
| GC日志分析 | ⬜ | |
| 慢查询分析 | ⬜ | |

### 9.2 持续优化

```
性能优化是持续的过程：
1. 监控 → 2. 分析 → 3. 优化 → 4. 验证 → 5. 回到1
```
