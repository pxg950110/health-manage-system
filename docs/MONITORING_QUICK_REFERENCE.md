# 健康管理系统监控快速参考

## 快速启动

```bash
# 启动监控服务
cd E:\appData\health-manager-system\docker
docker-compose -f docker-compose.monitoring.yml up -d

# 查看服务状态
docker-compose -f docker-compose.monitoring.yml ps

# 查看日志
docker-compose -f docker-compose.monitoring.yml logs -f
```

## 访问地址

| 服务 | 地址 | 凭据 |
|------|------|------|
| Prometheus | http://localhost:9090 | - |
| Grafana | http://localhost:3000 | admin / admin123 |
| AlertManager | http://localhost:9093 | - |

## 监控的服务

| 服务 | 端口 | 健康检查 |
|------|------|---------|
| health-gateway | 8080 | http://localhost:8080/actuator/health |
| health-auth-service | 8081 | http://localhost:8081/actuator/health |
| health-user-service | 8082 | http://localhost:8082/actuator/health |
| health-data-service | 8083 | http://localhost:8083/actuator/health |
| health-alert-service | 8084 | http://localhost:8084/actuator/health |
| health-integration-service | 8085 | http://localhost:8085/actuator/health |

## 关键告警规则

| 告警名称 | 触发条件 | 级别 |
|---------|---------|------|
| HealthServiceDown | 服务离线超过 2 分钟 | Critical |
| HealthHighHeapMemory | 堆内存使用率 > 85% | Warning |
| HealthCriticalHeapMemory | 堆内存使用率 > 95% | Critical |
| HealthHighErrorRate | 5xx 错误率 > 5% | Warning |
| HealthHighResponseTime | P95 响应时间 > 2 秒 | Warning |
| HealthHighDbConnectionUsage | 连接池使用率 > 80% | Warning |
| HealthHighThreadCount | 活跃线程数 > 500 | Warning |

## 常用 PromQL 查询

```promql
# 服务健康状态
up{job=~"health-.*"}

# 堆内存使用率
jvm_memory_used_bytes{area="heap", job=~"health-.*"} / jvm_memory_max_bytes{area="heap", job=~"health-.*"}

# HTTP 请求速率
rate(http_server_requests_seconds_count{job=~"health-.*"}[5m])

# P95 响应时间
histogram_quantile(0.95, rate(http_server_requests_seconds_bucket{job=~"health-.*"}[5m]))

# 5xx 错误率
rate(http_server_requests_seconds_count{status=~"5..", job=~"health-.*"}[5m]) / rate(http_server_requests_seconds_count{job=~"health-.*"}[5m])

# 数据库连接池使用率
hikaricp_connections_active{job=~"health-.*"} / hikaricp_connections_max{job=~"health-.*"}

# GC 时间
rate(jvm_gc_pause_seconds_sum{job=~"health-.*"}[5m])

# 活跃线程数
jvm_threads_live{job=~"health-.*"}
```

## 故障排查命令

```bash
# 检查服务健康状态
curl http://localhost:8080/actuator/health

# 检查 Prometheus 目标
curl http://localhost:9090/api/v1/targets

# 检查告警状态
curl http://localhost:9090/api/v1/alerts

# 查看日志
docker logs -f health_prometheus
docker logs -f health_grafana
docker logs -f health_alertmanager

# 重载 Prometheus 配置
curl -X POST http://localhost:9090/-/reload
```

## 配置文件位置

| 文件 | 路径 |
|------|------|
| Prometheus 配置 | `docker/config/prometheus/prometheus.yml` |
| 告警规则 | `docker/config/prometheus/alerts.yml` |
| Grafana 仪表板 | `docker/config/grafana/dashboards/health-manager-system.json` |
| Docker Compose | `docker/docker-compose.monitoring.yml` |

## 停止监控服务

```bash
# 停止服务
docker-compose -f docker-compose.monitoring.yml down

# 停止并删除数据卷
docker-compose -f docker-compose.monitoring.yml down -v
```

## 配置 Spring Boot 应用

添加以下依赖:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-actuator</artifactId>
</dependency>
<dependency>
    <groupId>io.micrometer</groupId>
    <artifactId>micrometer-registry-prometheus</artifactId>
</dependency>
```

配置 application.yml:

```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,info,prometheus,metrics
  metrics:
    export:
      prometheus:
        enabled: true
```

---

**更新时间**: 2026-03-09
