# TraceId 跟踪日志系统

## 📋 概述

本系统实现了完整的分布式追踪日志功能，为每个请求生成唯一的TraceId，实现端到端的请求追踪。

---

## 🏗️ 系统架构

```
┌─────────────────────────────────────────────────────────┐
│                      前端应用                            │
│  - 生成 TraceId                                         │
│  - 请求拦截器添加 X-Trace-Id                            │
│  - 响应拦截器记录日志                                   │
│  - 性能监控                                             │
└──────────────────────┬──────────────────────────────────┘
                       │ HTTP Request with TraceId
                       ↓
┌─────────────────────────────────────────────────────────┐
│                    后端网关层                            │
│  - TraceIdFilter (过滤器)                               │
│  - TraceIdInterceptor (拦截器)                          │
│  - MDC 上下文管理                                       │
└──────────────────────┬──────────────────────────────────┘
                       │
                       ↓
┌─────────────────────────────────────────────────────────┐
│                   业务服务层                             │
│  - TraceLogAspect (AOP日志)                            │
│  - Controller 层日志                                    │
│  - Service 层日志                                       │
│  - 慢查询监控                                           │
└──────────────────────┬──────────────────────────────────┘
                       │
                       ↓
┌─────────────────────────────────────────────────────────┐
│                     日志输出                             │
│  - 控制台日志 (带TraceId)                               │
│  - 文件日志 (异步写入)                                  │
│  - 错误日志 (独立文件)                                  │
│  - 慢查询日志                                           │
└─────────────────────────────────────────────────────────┘
```

---

## 🎯 核心功能

### 1. 后端 TraceId 生成

#### TraceIdFilter
- **优先级**: 最高 (Order=1)
- **功能**: 
  - 从请求头获取或生成 TraceId
  - 设置到 MDC (Mapped Diagnostic Context)
  - 记录请求开始时间
  - 自动计算请求耗时
  - 获取客户端真实IP

#### TraceIdInterceptor
- **功能**:
  - 补充拦截器支持
  - 添加 TraceId 到响应头
  - 清理 MDC 上下文

#### TraceIdContext
- **功能**:
  - TraceId 上下文管理
  - 用户ID关联
  - 租户ID关联

### 2. 日志追踪切面

#### TraceLogAspect
- **Controller层日志**:
  - 记录请求参数
  - 记录返回结果
  - 记录执行时间
  - 记录异常信息

- **Service层日志**:
  - 慢方法监控 (>100ms)
  - 执行时间统计
  - 异常记录

### 3. 前端请求追踪

#### 请求拦截器
- 生成 TraceId
- 添加到请求头 `X-Trace-Id`
- 记录请求开始时间
- 开发环境打印日志

#### 响应拦截器
- 记录响应时间
- 慢请求警告 (>1s)
- 错误日志关联 TraceId

### 4. 日志配置

#### Logback配置
- **日志格式**: 包含 TraceId、用户ID、客户端IP
- **异步日志**: 提升性能
- **文件滚动**: 按天滚动，限制大小
- **分级日志**: 
  - 普通日志
  - 错误日志
  - 慢查询日志

---

## 📊 日志格式

### 控制台日志
```
2024-02-28 12:34:56.789 [http-nio-8080-exec-1] [abc123def456] INFO  c.h.m.controller.PatientController - [CONTROLLER] PatientController.getPatient() called with args: ["1"]
```

### 文件日志
```
2024-02-28 12:34:56.789 [http-nio-8080-exec-1] [abc123def456] [user123] [192.168.1.100] INFO  c.h.m.controller.PatientController - [CONTROLLER] PatientController.getPatient() returned in 45ms
```

---

## 🔧 使用示例

### 后端使用

#### 获取当前 TraceId
```java
import com.health.common.trace.TraceIdContext;

String traceId = TraceIdContext.getTraceId();
log.info("Current traceId: {}", traceId);
```

#### 设置用户ID
```java
TraceIdContext.setUserId("user123");
```

#### 手动创建追踪点
```java
import org.slf4j.MDC;

MDC.put("customKey", "customValue");
// ... 业务逻辑
MDC.remove("customKey");
```

### 前端使用

#### 创建追踪器
```typescript
import { createTracer } from '@/utils/logger'

async function fetchData() {
  const tracer = createTracer('fetchData')
  
  try {
    tracer.info('开始获取数据')
    const result = await api.getData()
    tracer.end('数据获取成功')
    return result
  } catch (error) {
    tracer.error('数据获取失败', error)
    throw error
  }
}
```

#### 使用装饰器自动追踪
```typescript
import { trace } from '@/utils/logger'

class DataService {
  @trace('fetchPatientList')
  async fetchPatientList(params: any) {
    return await api.getPatients(params)
  }
}
```

#### 性能监控
```typescript
import { PerformanceMonitor } from '@/utils/logger'

// 自动记录
// 手动查看
PerformanceMonitor.report()

// 输出示例:
// Performance Report
//   fetchPatientList: { count: 100, avg: "45.23ms", min: "12ms", max: "234ms", p95: "89ms" }
```

---

## 📈 性能优化

### 1. 异步日志
- 使用 AsyncAppender 异步写入
- 避免阻塞业务线程
- 队列大小: 512 (普通日志), 256 (错误日志)

### 2. 慢查询监控
- 自动记录超过100ms的Service方法
- 独立日志文件 `health-slow.log`
- 便于性能优化

### 3. 条件日志
- Service层默认DEBUG级别
- 只记录慢方法 (>100ms)
- 减少日志量

### 4. 日志级别控制
```yaml
# 开发环境
logging:
  level:
    com.health: DEBUG

# 生产环境
logging:
  level:
    com.health: INFO
```

---

## 🔍 日志查询

### 根据TraceId查询
```bash
# Linux/Mac
grep "abc123def456" logs/health-*.log

# Windows
findstr "abc123def456" logs\health-*.log
```

### 查询慢请求
```bash
grep "Slow request" logs/health-slow.log
```

### 查询错误日志
```bash
tail -f logs/health-error.log
```

---

## 🎯 最佳实践

### 1. 日志级别使用
- **DEBUG**: 详细的调试信息
- **INFO**: 重要的业务流程
- **WARN**: 潜在问题（慢请求）
- **ERROR**: 错误和异常

### 2. 敏感信息处理
- 不记录密码、Token等敏感信息
- 身份证号、手机号脱敏
- 使用 `***` 替换敏感字段

### 3. 异常处理
```java
try {
    // 业务逻辑
} catch (Exception e) {
    log.error("[TRACE {}] 操作失败: {}", TraceIdContext.getTraceId(), e.getMessage(), e);
    throw e;
}
```

### 4. 性能考虑
- 使用异步日志
- 避免在循环中记录日志
- 合理设置日志级别
- 定期清理历史日志

---

## 📝 配置说明

### 后端配置

#### application.yml
```yaml
logging:
  pattern:
    console: "%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] [%X{traceId:-NO_TRACE}] %-5level %logger{36} - %msg%n"
  file:
    name: logs/health.log
  logback:
    rollingpolicy:
      max-file-size: 50MB
      max-history: 30
```

### 前端配置

#### .env
```bash
VITE_ENABLE_TRACE=true
VITE_LOG_LEVEL=info
```

---

## 🚀 部署建议

### 1. 日志收集
- 使用 ELK Stack (Elasticsearch + Logstash + Kibana)
- 或使用 Loki + Grafana
- 根据 TraceId 聚合查询

### 2. 日志监控
- 错误日志告警
- 慢请求监控
- 异常流量检测

### 3. 日志归档
- 定期压缩历史日志
- 云存储归档
- 合规要求处理

---

## 📊 监控指标

### 关键指标
- 请求成功率
- 平均响应时间
- P95 响应时间
- 错误率
- 慢请求数量

### Grafana Dashboard
建议创建以下面板:
- 请求趋势图
- 响应时间分布
- 错误日志统计
- TraceId 追踪查询

---

**TraceId 跟踪日志系统已完整实现！** 🎉
