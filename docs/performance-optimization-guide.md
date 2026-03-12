# 性能优化实施指南

## 概述
本文档提供性能优化的详细实施步骤，包括Redis缓存集成、数据库优化、API性能测试和前端优化。

## Phase 1: Redis缓存集成（预计2小时）

### 1.1 验证Redis配置（已完成 ✅）

#### 已配置Redis的服务：
- ✅ health-alert-service
- ✅ health-auth-service
- ✅ health-data-service
- ✅ health-gamification-service
- ✅ health-gateway
- ✅ health-integration-service
- ✅ health-knowledge-service

#### 刚添加Redis配置的服务：
- ✅ health-user-center
- ✅ health-data-center

### 1.2 重启服务使配置生效

```powershell
# 停止所有Java服务
Get-Process java | Stop-Process -Force

# 等待5秒
Start-Sleep -Seconds 5

# 重新启动服务（根据实际启动脚本）
# 方式1: 使用启动脚本
cd E:\appData\health-manager-system\scripts
.\start-local.ps1

# 方式2: 手动启动关键服务
# 按照依赖顺序启动：Gateway -> Auth -> User -> Data -> Alert
```

### 1.3 验证缓存工作

```powershell
# 1. 检查Redis连接
docker exec health_redis redis-cli PING

# 2. 查看缓存键数量（应该>0）
docker exec health_redis redis-cli DBSIZE

# 3. 查看缓存统计信息
docker exec health_redis redis-cli INFO stats | Select-String "keyspace"

# 4. 查看所有缓存键
docker exec health_redis redis-cli KEYS "*"
```

### 1.4 添加缓存监控

创建缓存监控服务：

```java
@Service
public class CacheMonitorService {
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    private static final Logger logger = LoggerFactory.getLogger(CacheMonitorService.class);
    
    /**
     * 每5分钟记录一次缓存统计信息
     */
    @Scheduled(fixedRate = 300000)
    public void logCacheStats() {
        try {
            Properties info = redisTemplate.getRequiredConnectionFactory()
                .getConnection()
                .info("stats");
            
            Long hits = Long.parseLong(info.getProperty("keyspace_hits", "0"));
            Long misses = Long.parseLong(info.getProperty("keyspace_misses", "0"));
            
            if (hits + misses > 0) {
                double hitRate = (double) hits / (hits + misses) * 100;
                logger.info("缓存统计 - 命中: {}, 未命中: {}, 命中率: {}%", 
                    hits, misses, String.format("%.2f", hitRate));
            }
            
            Long dbSize = redisTemplate.getRequiredConnectionFactory()
                .getConnection()
                .dbSize();
            logger.info("当前缓存键数量: {}", dbSize);
            
        } catch (Exception e) {
            logger.error("获取缓存统计信息失败", e);
        }
    }
}
```

## Phase 2: 数据库性能优化（预计1小时）

### 2.1 执行优化脚本

```powershell
# 连接到数据库并执行优化脚本
docker exec -i health_postgres psql -U postgres -d health_manager < E:\appData\health-manager-system\database\performance-optimization.sql
```

### 2.2 监控慢查询

```sql
-- 查看慢查询日志配置
SHOW log_min_duration_statement;

-- 查看当前运行的查询
SELECT pid, query, state, query_start, 
       now() - query_start as duration
FROM pg_stat_activity
WHERE state = 'active' AND now() - query_start > interval '1 second';

-- 查看最慢的查询（需要pg_stat_statements扩展）
SELECT query, calls, total_time, mean_time, rows
FROM pg_stat_statements
ORDER BY mean_time DESC
LIMIT 10;
```

### 2.3 优化建议

1. **索引优化**
   - 为常用查询添加复合索引
   - 删除未使用的索引
   - 使用部分索引减少索引大小

2. **查询优化**
   - 避免SELECT *
   - 使用EXPLAIN ANALYZE分析查询计划
   - 优化JOIN查询
   - 使用批量操作

3. **配置优化**
   - shared_buffers: 建议设置为系统内存的25%
   - work_mem: 根据并发连接数调整
   - effective_cache_size: 建议设置为系统内存的50-75%

## Phase 3: API性能测试（预计1小时）

### 3.1 使用JMeter进行压力测试

```xml
<!-- 创建测试计划 -->
<TestPlan>
  <ThreadGroup>
    <stringProp name="ThreadGroup.num_threads">100</stringProp>
    <stringProp name="ThreadGroup.ramp_time">10</stringProp>
    <stringProp name="ThreadGroup.duration">60</stringProp>
    
    <HTTPSamplerProxy>
      <stringProp name="HTTPSampler.domain">localhost</stringProp>
      <stringProp name="HTTPSampler.port">8080</stringProp>
      <stringProp name="HTTPSampler.path">/api/health/records</stringProp>
      <stringProp name="HTTPSampler.method">GET</stringProp>
    </HTTPSamplerProxy>
  </ThreadGroup>
</TestPlan>
```

### 3.2 测试场景

1. **基准测试**
   - 并发用户: 10
   - 持续时间: 1分钟
   - 目标: 测量平均响应时间

2. **负载测试**
   - 并发用户: 50 -> 100 -> 200
   - 持续时间: 5分钟
   - 目标: 找到系统瓶颈

3. **压力测试**
   - 并发用户: 500
   - 持续时间: 2分钟
   - 目标: 测试系统极限

### 3.3 性能指标

| 指标 | 目标值 | 可接受范围 |
|------|--------|-----------|
| 平均响应时间 | < 200ms | < 500ms |
| 95%响应时间 | < 500ms | < 1000ms |
| 吞吐量 | > 1000 req/s | > 500 req/s |
| 错误率 | < 1% | < 5% |
| 缓存命中率 | > 80% | > 60% |

## Phase 4: 前端性能优化（预计1小时）

### 4.1 性能测试

```powershell
# 使用Chrome DevTools Lighthouse
# 打开Chrome开发者工具 -> Lighthouse -> 生成报告

# 或使用命令行
npx lighthouse http://localhost:3000 --view
```

### 4.2 优化建议

1. **资源优化**
   ```javascript
   // vite.config.ts
   export default defineConfig({
     build: {
       rollupOptions: {
         output: {
           manualChunks: {
             'vendor': ['vue', 'vue-router', 'pinia'],
             'element-plus': ['element-plus'],
             'charts': ['echarts']
           }
         }
       },
       chunkSizeWarningLimit: 1000
     }
   })
   ```

2. **图片优化**
   - 使用WebP格式
   - 实现懒加载
   - 使用CDN

3. **API请求优化**
   ```javascript
   // 使用请求缓存
   const cache = new Map()
   
   export async function fetchWithCache(url, options = {}) {
     const cacheKey = `${url}${JSON.stringify(options)}`
     
     if (cache.has(cacheKey)) {
       return cache.get(cacheKey)
     }
     
     const response = await fetch(url, options)
     const data = await response.json()
     
     cache.set(cacheKey, data)
     
     // 5分钟后过期
     setTimeout(() => cache.delete(cacheKey), 5 * 60 * 1000)
     
     return data
   }
   ```

4. **路由懒加载**
   ```javascript
   // router/index.ts
   const routes = [
     {
       path: '/dashboard',
       component: () => import('@/views/Dashboard.vue')
     }
   ]
   ```

## Phase 5: 监控和告警（预计30分钟）

### 5.1 添加性能监控

```yaml
# application.yml
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus
  metrics:
    export:
      prometheus:
        enabled: true
    tags:
      application: ${spring.application.name}
```

### 5.2 关键指标监控

1. **应用指标**
   - JVM内存使用
   - GC频率和时间
   - HTTP请求响应时间
   - 数据库连接池使用率

2. **缓存指标**
   - 缓存命中率
   - 缓存键数量
   - 内存使用量

3. **数据库指标**
   - 连接数
   - 慢查询数量
   - 事务数量

### 5.3 告警规则

```yaml
# 告警配置示例
alerts:
  - name: high_response_time
    condition: avg_response_time > 500ms
    duration: 5m
    severity: warning
    
  - name: low_cache_hit_rate
    condition: cache_hit_rate < 60%
    duration: 10m
    severity: warning
    
  - name: high_error_rate
    condition: error_rate > 5%
    duration: 2m
    severity: critical
```

## 验证清单

### Redis缓存
- [ ] 所有服务配置了Redis连接
- [ ] 服务重启后缓存键数量 > 0
- [ ] 缓存命中率 > 80%
- [ ] 添加了缓存监控日志

### 数据库
- [ ] 执行了ANALYZE更新统计信息
- [ ] 慢查询日志已启用
- [ ] 添加了必要的索引
- [ ] 缓存命中率 > 95%

### API性能
- [ ] 平均响应时间 < 200ms
- [ ] 95%响应时间 < 500ms
- [ ] 错误率 < 1%
- [ ] 完成压力测试

### 前端性能
- [ ] 首屏加载时间 < 2s
- [ ] Lighthouse评分 > 80
- [ ] 资源大小优化
- [ ] 实现了懒加载

## 常见问题

### Q1: 缓存命中率仍然很低？
**A**: 
1. 检查缓存注解是否正确
2. 验证缓存键生成策略
3. 检查缓存过期时间设置
4. 确认热点数据是否被缓存

### Q2: API响应时间仍然很慢？
**A**: 
1. 检查数据库慢查询日志
2. 使用EXPLAIN ANALYZE分析查询
3. 添加必要的索引
4. 优化N+1查询问题

### Q3: 前端加载慢？
**A**: 
1. 检查资源大小
2. 实现代码分割
3. 使用CDN加速
4. 优化图片资源

## 下一步

1. **立即执行**: 重启所有服务
2. **30分钟后**: 验证缓存命中率
3. **1小时后**: 进行API压力测试
4. **2小时后**: 测试前端性能
5. **4小时后**: 生成最终报告

---
**创建时间**: 2026-03-12 21:50
**负责人**: DevOps Agent
**状态**: 执行中
