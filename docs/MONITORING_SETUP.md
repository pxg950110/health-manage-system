# 健康管理系统监控配置文档

## 目录
- [概述](#概述)
- [架构说明](#架构说明)
- [服务监控配置](#服务监控配置)
- [Prometheus 配置](#prometheus-配置)
- [Grafana 仪表板](#grafana-仪表板)
- [告警规则](#告警规则)
- [服务健康检查](#服务健康检查)
- [启动监控服务](#启动监控服务)
- [访问地址](#访问地址)
- [故障排查](#故障排查)

---

## 概述

本监控系统为健康管理系统提供完整的监控和告警能力，包括：
- 实时性能指标监控
- JVM 监控（内存、GC、线程）
- HTTP 请求监控（速率、响应时间、错误率）
- 数据库连接池监控
- 系统资源监控
- 自定义告警规则

### 监控服务列表

| 服务名称 | 端口 | 说明 |
|---------|------|------|
| Prometheus | 9090 | 指标采集和存储 |
| Grafana | 3000 | 可视化仪表板 |
| AlertManager | 9093 | 告警管理和通知 |
| Node Exporter | 9100 | 系统指标采集 |
| cAdvisor | 8080 | 容器指标采集 |
| Redis Exporter | 9121 | Redis 指标采集 |
| Kafka Exporter | 9308 | Kafka 指标采集 |

### 应用服务监控

| 服务名称 | 端口 | 说明 |
|---------|------|------|
| health-gateway | 8080 | API 网关 |
| health-auth-service | 8081 | 认证服务 |
| health-user-service | 8082 | 用户服务 |
| health-data-service | 8083 | 数据服务 |
| health-alert-service | 8084 | 告警服务 |
| health-integration-service | 8085 | 集成服务 |

---

## 架构说明

```
┌─────────────────────────────────────────────────────────────────┐
│                      Health Manager System                        │
└─────────────────────────────────────────────────────────────────┘
                                │
                                ▼
┌─────────────────────────────────────────────────────────────────┐
│                    Monitoring Stack                              │
│  ┌─────────────┐    ┌─────────────┐    ┌─────────────────────┐  │
│  │ Prometheus  │◄───┤ AlertManager│◄───┤   Grafana            │  │
│  │   :9090     │    │   :9093     │    │   :3000              │  │
│  └─────────────┘    └─────────────┘    └─────────────────────┘  │
│         ▲                  ▲                     ▲               │
│         │                  │                     │               │
│  ┌──────┴──────┐   ┌──────┴──────┐   ┌─────────┴──────────┐   │
│  │   Services  │   │  Exporters │   │     Dashboard      │   │
│  │             │   │            │   │                     │   │
│  │ - Gateway   │   │ - Node     │   │ - JVM Metrics      │   │
│  │ - Auth      │   │ - cAdvisor │   │ - HTTP Requests     │   │
│  │ - User      │   │ - Redis    │   │ - DB Connections    │   │
│  │ - Data      │   │ - Kafka    │   │ - System Resources  │   │
│  │ - Alert     │   │            │   │                     │   │
│  │ - Integration│  │            │   │                     │   │
│  └─────────────┘   └────────────┘   └─────────────────────┘   │
└─────────────────────────────────────────────────────────────────┘
```

---

## 服务监控配置

### Spring Boot Actuator 配置

所有 Spring Boot 服务需要添加 Spring Boot Actuator 依赖并配置暴露端点：

#### Maven 依赖

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-actuator</artifactId>
</dependency>

<dependency>
    <groupId>io.micrometer</groupId>
    <artifactId>micrometer-registry-prometheus</artifactId>
</dependency>

<dependency>
    <groupId>com.github.loki4j</groupId>
    <artifactId>loki-logback-appender</artifactId>
</dependency>
```

#### application.yml 配置

```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,info,prometheus,metrics,loggers
      base-path: /actuator
  metrics:
    export:
      prometheus:
        enabled: true
    tags:
      application: ${spring.application.name}
      environment: ${spring.profiles.active}
    enable:
      jvm: true
      process: true
      system: true
      tomcat: true
      hikaricp: true
      http: true
  endpoint:
    health:
      show-details: always
      probes:
        enabled: true
  health:
    livenessstate:
      enabled: true
    readinessstate:
      enabled: true
    redis:
      enabled: true
    db:
      enabled: true
```

### HikariCP 连接池配置

```yaml
spring:
  datasource:
    hikari:
      maximum-pool-size: 20
      minimum-idle: 5
      connection-timeout: 30000
      idle-timeout: 600000
      max-lifetime: 1800000
      pool-name: HealthHikariCP
      metrics-tracker: true
```

---

## Prometheus 配置

### 配置文件位置

```
E:\appData\health-manager-system\docker\config\prometheus\prometheus.yml
```

### 关键配置说明

```yaml
global:
  scrape_interval: 15s              # 采集间隔
  scrape_timeout: 10s               # 采集超时
  evaluation_interval: 15s          # 规则评估间隔
  external_labels:
    cluster: 'health-manager-system'
    environment: 'production'
```

### 监控目标配置

```yaml
# 健康管理系统服务
- job_name: 'health-gateway'
  metrics_path: '/actuator/prometheus'
  scrape_interval: 30s
  static_configs:
    - targets: ['host.docker.internal:8080']
      labels:
        service: 'health-gateway'
        component: 'api-gateway'

- job_name: 'health-auth-service'
  metrics_path: '/actuator/prometheus'
  scrape_interval: 30s
  static_configs:
    - targets: ['host.docker.internal:8081']
      labels:
        service: 'health-auth-service'
        component: 'auth-service'

# ... 其他服务配置类似
```

---

## Grafana 仪表板

### 仪表板文件位置

```
E:\appData\health-manager-system\docker\config\grafana\dashboards\health-manager-system.json
```

### 仪表板内容

#### 1. 服务概览
- 各服务在线状态
- 服务健康度检查

#### 2. JVM 监控
- **堆内存使用**: 已使用和最大堆内存
- **GC 监控**: GC 时间速率和次数
- **线程数监控**: 活跃线程数趋势
- **JVM CPU 使用率**: 进程 CPU 占用

#### 3. HTTP 请求监控
- **请求速率**: 每秒请求数 (QPS)
- **响应时间**: P50/P95/P99 响应时间
- **错误率**: 4xx 和 5xx 错误率
- **按状态码统计**: 各状态码请求数

#### 4. 数据库连接池监控
- **连接数统计**: 活跃连接数和空闲连接数
- **连接池使用率**: 活跃连接占总连接的百分比
- **等待连接的线程数**: 等待获取连接的线程
- **连接创建速率**: 新连接创建的频率

### 访问 Grafana

1. 打开浏览器访问: http://localhost:3000
2. 默认登录凭据:
   - 用户名: `admin`
   - 密码: `admin123`
3. 导入仪表板:
   - 进入 Dashboards → Import
   - 上传 `health-manager-system.json` 或粘贴 JSON 内容

---

## 告警规则

### 告警规则文件位置

```
E:\appData\health-manager-system\docker\config\prometheus\alerts.yml
```

### 健康管理系统告警规则

#### 服务可用性告警

```yaml
- alert: HealthServiceDown
  expr: up{job=~"health-.*"} == 0
  for: 2m
  labels:
    severity: critical
    category: health-system
  annotations:
    summary: "健康管理系统服务离线"
    description: "服务 {{ $labels.job }} 实例 {{ $labels.instance }} 已离线"
```

#### JVM 内存告警

```yaml
- alert: HealthHighHeapMemory
  expr: jvm_memory_used_bytes{area="heap", job=~"health-.*"} / jvm_memory_max_bytes{area="heap", job=~"health-.*"} > 0.85
  for: 5m
  labels:
    severity: warning
    category: health-system
  annotations:
    summary: "健康管理系统堆内存使用率过高"
    description: "服务 {{ $labels.job }} 堆内存使用率超过85% (当前值: {{ $value | humanizePercentage }})"

- alert: HealthCriticalHeapMemory
  expr: jvm_memory_used_bytes{area="heap", job=~"health-.*"} / jvm_memory_max_bytes{area="heap", job=~"health-.*"} > 0.95
  for: 2m
  labels:
    severity: critical
    category: health-system
  annotations:
    summary: "健康管理系统堆内存使用率严重过高"
    description: "服务 {{ $labels.job }} 堆内存使用率超过95% (当前值: {{ $value | humanizePercentage }})"
```

#### HTTP 错误率告警

```yaml
- alert: HealthHighErrorRate
  expr: rate(http_server_requests_seconds_count{status=~"5..", job=~"health-.*"}[5m]) > 0.05
  for: 5m
  labels:
    severity: warning
    category: health-system
  annotations:
    summary: "健康管理系统HTTP错误率过高"
    description: "服务 {{ $labels.job }} 5xx错误率过高 (当前值: {{ $value | humanize }}/s)"
```

#### 响应时间告警

```yaml
- alert: HealthHighResponseTime
  expr: histogram_quantile(0.95, rate(http_server_requests_seconds_bucket{job=~"health-.*"}[5m])) > 2
  for: 5m
  labels:
    severity: warning
    category: health-system
  annotations:
    summary: "健康管理系统响应时间过长"
    description: "服务 {{ $labels.job }} P95响应时间超过2秒 (当前值: {{ $value | humanize }}s)"
```

#### GC 时间告警

```yaml
- alert: HealthLongGcTime
  expr: rate(jvm_gc_pause_seconds_sum{job=~"health-.*"}[5m]) > 0.1
  for: 5m
  labels:
    severity: warning
    category: health-system
  annotations:
    summary: "健康管理系统GC时间过长"
    description: "服务 {{ $labels.job }} GC时间占比过高 (当前值: {{ $value | humanizePercentage }})"
```

#### 数据库连接池告警

```yaml
- alert: HealthHighDbConnectionUsage
  expr: hikaricp_connections_active{job=~"health-.*"} / hikaricp_connections_max{job=~"health-.*"} > 0.8
  for: 5m
  labels:
    severity: warning
    category: health-system
  annotations:
    summary: "健康管理系统数据库连接池使用率过高"
    description: "服务 {{ $labels.job }} 数据库连接池使用率超过80% (当前值: {{ $value | humanizePercentage }})"

- alert: HealthLongDbConnectionWait
  expr: hikaricp_connections_pending{job=~"health-.*"} > 10
  for: 3m
  labels:
    severity: warning
    category: health-system
  annotations:
    summary: "健康管理系统数据库连接等待时间过长"
    description: "服务 {{ $labels.job }} 等待数据库连接数超过10 (当前值: {{ $value }})"
```

#### 线程数告警

```yaml
- alert: HealthHighThreadCount
  expr: jvm_threads_live{job=~"health-.*"} > 500
  for: 5m
  labels:
    severity: warning
    category: health-system
  annotations:
    summary: "健康管理系统线程数过高"
    description: "服务 {{ $labels.job }} 活跃线程数超过500 (当前值: {{ $value }})"
```

#### Gateway 请求速率告警

```yaml
- alert: HealthGatewayLowRequestRate
  expr: rate(http_server_requests_seconds_count{job="health-gateway"}[5m]) < 1
  for: 10m
  labels:
    severity: info
    category: health-system
  annotations:
    summary: "健康管理系统Gateway请求速率过低"
    description: "Gateway 请求速率低于1 req/s，可能影响用户访问 (当前值: {{ $value | humanize }}/s)"
```

### 告警级别说明

| 级别 | 说明 | 响应时间 |
|------|------|---------|
| critical | 严重故障，需要立即处理 | < 15 分钟 |
| warning | 警告，需要关注 | < 1 小时 |
| info | 信息性告警 | 根据情况 |

---

## 服务健康检查

### 健康检查端点

每个 Spring Boot 服务提供以下健康检查端点：

```
GET /actuator/health
```

### 健康检查响应示例

```json
{
  "status": "UP",
  "components": {
    "diskSpace": {
      "status": "UP",
      "details": {
        "total": 100000000000,
        "free": 50000000000,
        "threshold": 10485760,
        "path": "C:\\",
        "exists": true
      }
    },
    "ping": {
      "status": "UP"
    },
    "db": {
      "status": "UP",
      "details": {
        "database": "PostgreSQL",
        "validationQuery": "isValid()"
      }
    },
    "redis": {
      "status": "UP",
      "details": {
        "version": "7.0.0"
      }
    },
    "livenessState": {
      "status": "UP"
    },
    "readinessState": {
      "status": "UP"
    }
  }
}
```

### 配置健康检查探针

#### Liveness Probe (存活探针)

检测服务是否还在运行，如果失败则重启容器。

```yaml
livenessProbe:
  httpGet:
    path: /actuator/health/liveness
    port: 8080
  initialDelaySeconds: 60
  periodSeconds: 10
  timeoutSeconds: 5
  failureThreshold: 3
```

#### Readiness Probe (就绪探针)

检测服务是否准备好接收流量，如果失败则停止转发流量。

```yaml
readinessProbe:
  httpGet:
    path: /actuator/health/readiness
    port: 8080
  initialDelaySeconds: 30
  periodSeconds: 5
  timeoutSeconds: 3
  failureThreshold: 3
```

---

## 启动监控服务

### 启动所有监控服务

```bash
# 进入项目目录
cd E:\appData\health-manager-system\docker

# 启动监控栈
docker-compose -f docker-compose.monitoring.yml up -d

# 查看日志
docker-compose -f docker-compose.monitoring.yml logs -f

# 停止服务
docker-compose -f docker-compose.monitoring.yml down

# 停止并删除数据卷
docker-compose -f docker-compose.monitoring.yml down -v
```

### 单独启动特定服务

```bash
# 只启动 Prometheus
docker-compose -f docker-compose.monitoring.yml up -d prometheus

# 只启动 Grafana
docker-compose -f docker-compose.monitoring.yml up -d grafana

# 启动 Prometheus 和 Grafana
docker-compose -f docker-compose.monitoring.yml up -d prometheus grafana
```

### 检查服务状态

```bash
# 查看所有服务状态
docker-compose -f docker-compose.monitoring.yml ps

# 查看 Prometheus 日志
docker logs -f health_prometheus

# 查看 Grafana 日志
docker logs -f health_grafana

# 查看 AlertManager 日志
docker logs -f health_alertmanager
```

### 重载 Prometheus 配置

无需重启服务，可以热重载配置：

```bash
# 方式 1: 使用 Prometheus API
curl -X POST http://localhost:9090/-/reload

# 方式 2: 重启 Prometheus
docker-compose -f docker-compose.monitoring.yml restart prometheus
```

---

## 访问地址

### Prometheus

- **Web UI**: http://localhost:9090
- **Target 状态**: http://localhost:9090/targets
- **规则查询**: http://localhost:9090/rules
- **告警列表**: http://localhost:9090/alerts

### Grafana

- **Web UI**: http://localhost:3000
- **登录凭据**: admin / admin123
- **仪表板**: 登录后导入 `health-manager-system.json`

### AlertManager

- **Web UI**: http://localhost:9093
- **API**: http://localhost:9093/api/v1/alerts

### 其他 Exporters

- **Node Exporter**: http://localhost:9100/metrics
- **cAdvisor**: http://localhost:8080/metrics
- **Redis Exporter**: http://localhost:9121/metrics
- **Kafka Exporter**: http://localhost:9308/metrics

---

## 故障排查

### Prometheus 无法采集数据

#### 问题: Target 显示 DOWN

**检查步骤:**

1. 确认服务是否正在运行:
   ```bash
   curl http://localhost:8080/actuator/health
   ```

2. 检查 Prometheus 配置文件:
   ```bash
   docker exec health_prometheus cat /etc/prometheus/prometheus.yml
   ```

3. 查看 Prometheus 日志:
   ```bash
   docker logs health_prometheus
   ```

4. 测试指标端点是否可访问:
   ```bash
   curl http://localhost:8080/actuator/prometheus
   ```

**解决方案:**

- 确保应用服务已启动并暴露 `/actuator/prometheus` 端点
- 检查防火墙设置
- 验证配置文件中的 host.docker.internal 是否正确

### Grafana 无法连接到 Prometheus

**检查步骤:**

1. 在 Grafana 中添加 Prometheus 数据源:
   - Configuration → Data Sources → Add data source
   - 选择 Prometheus
   - URL: `http://prometheus:9090`
   - 点击 "Save & Test"

2. 检查网络连接:
   ```bash
   docker exec health_grafana curl http://prometheus:9090/-/healthy
   ```

**解决方案:**

- 确保两个容器在同一个网络中
- 检查数据源 URL 是否正确
- 验证 Prometheus 服务是否正常运行

### 告警未触发

**检查步骤:**

1. 查看 Prometheus 规则状态:
   ```bash
   curl http://localhost:9090/api/v1/rules
   ```

2. 查看当前告警状态:
   ```bash
   curl http://localhost:9090/api/v1/alerts
   ```

3. 查看规则评估日志:
   ```bash
   docker logs health_prometheus | grep "Alert"
   ```

**解决方案:**

- 检查规则表达式是否正确
- 验证 for 持续时间是否已满足
- 确认标签匹配是否正确

### 告警未发送通知

**检查步骤:**

1. 查看 AlertManager 日志:
   ```bash
   docker logs health_alertmanager
   ```

2. 查看 AlertManager 配置:
   ```bash
   docker exec health_alertmanager cat /etc/alertmanager/alertmanager.yml
   ```

3. 测试 AlertManager API:
   ```bash
   curl http://localhost:9093/api/v1/status
   ```

**解决方案:**

- 检查通知配置（邮件、钉钉、企业微信等）
- 验证 AlertManager 与 Prometheus 的连接
- 确认路由规则配置正确

### Grafana 仪表板显示 No Data

**检查步骤:**

1. 在 Grafana 中手动执行查询:
   - 进入 Explore 页面
   - 输入 PromQL 查询语句
   - 查看是否有数据返回

2. 检查时间范围是否合适

**解决方案:**

- 确保查询的时间范围有数据
- 验证 PromQL 语法是否正确
- 检查数据源配置

### 内存使用过高

**检查步骤:**

1. 查看容器资源使用:
   ```bash
   docker stats
   ```

2. 查看 Prometheus 存储:
   ```bash
   docker exec health_prometheus du -sh /prometheus
   ```

**解决方案:**

- 调整数据保留时间（`--storage.tsdb.retention.time`）
- 增加 Prometheus 容器内存限制
- 清理旧数据

---

## 附录

### PromQL 查询示例

#### 查看所有健康服务

```promql
up{job=~"health-.*"}
```

#### 查看堆内存使用率

```promql
jvm_memory_used_bytes{area="heap", job=~"health-.*"} / jvm_memory_max_bytes{area="heap", job=~"health-.*"}
```

#### 查看 HTTP 请求速率

```promql
rate(http_server_requests_seconds_count{job=~"health-.*"}[5m])
```

#### 查看 P95 响应时间

```promql
histogram_quantile(0.95, rate(http_server_requests_seconds_bucket{job=~"health-.*"}[5m]))
```

#### 查看 5xx 错误率

```promql
rate(http_server_requests_seconds_count{status=~"5..", job=~"health-.*"}[5m]) / rate(http_server_requests_seconds_count{job=~"health-.*"}[5m])
```

### 配置文件路径汇总

| 配置文件 | 路径 |
|---------|------|
| Prometheus 配置 | `docker/config/prometheus/prometheus.yml` |
| 告警规则 | `docker/config/prometheus/alerts.yml` |
| Grafana 仪表板 | `docker/config/grafana/dashboards/health-manager-system.json` |
| AlertManager 配置 | `docker/config/alertmanager/alertmanager.yml` |
| Docker Compose | `docker/docker-compose.monitoring.yml` |

### 参考文档

- [Prometheus 官方文档](https://prometheus.io/docs/)
- [Grafana 官方文档](https://grafana.com/docs/)
- [Spring Boot Actuator](https://docs.spring.io/spring-boot/docs/current/reference/html/actuator.html)
- [Micrometer 文档](https://micrometer.io/docs)

---

**文档版本**: 1.0
**最后更新**: 2026-03-09
**维护者**: DevOps Team
