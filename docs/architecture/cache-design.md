# 缓存架构设计文档

## 1. 缓存架构概述

### 1.1 缓存层级

```
┌─────────────────────────────────────────────────────────────────┐
│                           应用层                                 │
├─────────────────────────────────────────────────────────────────┤
│  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐       │
│  │  L1缓存  │  │  L2缓存  │  │  L3缓存  │  │ 分布式   │       │
│  │(本地Caffeine)│ (本地Caffeine)│ (本地Caffeine)│  Redis   │       │
│  │ TTL:1min │  │ TTL:5min │  │ TTL:30min│  │ TTL:2hour│       │
│  └──────────┘  └──────────┘  └──────────┘  └──────────┘       │
│       │              │              │              │           │
│       └──────────────┴──────────────┴──────────────┘           │
│                              │                                  │
│  ┌───────────────────────────────────────────────────────────┐ │
│  │                      缓存抽象层                            │ │
│  │         CacheManager (多级缓存自动管理)                    │ │
│  └───────────────────────────────────────────────────────────┘ │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                          数据层                                 │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐       │
│  │PostgreSQL│  │TimescaleDB│ │  Neo4j   │  │  MinIO   │       │
│  └──────────┘  └──────────┘  └──────────┘  └──────────┘       │
└─────────────────────────────────────────────────────────────────┘
```

### 1.2 缓存策略选择

| 数据类型 | 缓存位置 | TTL | 更新策略 | 说明 |
|----------|----------|-----|----------|------|
| 用户会话 | Redis | 2h | 写后删除 | 登录状态 |
| 用户信息 | L1+Redis | 1h/2h | 写后失效 | 基础信息 |
| 患者档案 | L1+L2+Redis | 30min/2h | 定时刷新 | 档案数据 |
| 最新健康数据 | L1+Redis | 5min/30min | 写后更新 | 实时数据 |
| 健康数据统计 | Redis | 1h | 定时计算 | 聚合数据 |
| 排行榜 | Redis Sorted Set | 10min | 实时更新 | 热点数据 |
| 配置信息 | L1+L2 | 永久 | 版本控制 | 系统配置 |

## 2. 缓存命名规范

### 2.1 Key命名格式

```
格式: {应用}:{模块}:{类型}:{标识}[:{附加信息}]

示例:
health:user:info:12345              # 用户信息
health:patient:info:101             # 患者信息
health:data:latest:101:BP           # 最新血压数据
health:rank:points:all              # 积分排行榜
health:lock:alert:101:1             # 预警处理锁
health:limit:api:12345:/api/v1/data # API限流
```

### 2.2 Key长度限制

```
- 最大长度: 250字节
- 建议长度: < 100字节
- Hash Tag: 使用{}确保相同Key在同一节点
```

## 3. 缓存数据结构

### 3.1 String类型

```
用途: 简单KV存储、计数器

# 用户信息缓存
Key: health:user:info:{userId}
Type: String
TTL: 7200s
Value: {"id":123,"username":"zhangsan",...}

# API限流计数
Key: health:limit:api:{userId}:{endpoint}
Type: String
TTL: 60s
Value: "5" (调用次数)
```

### 3.2 Hash类型

```
用途: 对象属性存储

# 用户会话
Key: health:user:session:{userId}
Type: Hash
TTL: 7200s
Fields: {
    "token": "eyJhbG...",
    "loginTime": "1704096000",
    "lastActive": "1704099600",
    "ip": "192.168.1.1"
}

# 患者基本信息
Key: health:patient:info:{patientId}
Type: Hash
TTL: 1800s
Fields: {
    "id": "101",
    "name": "张三",
    "gender": "1",
    "age": "44"
}
```

### 3.3 List类型

```
用途: 消息队列、最近访问

# 用户最近访问
Key: health:user:recent:{userId}
Type: List
TTL: 86400s
Value: ["patient:101", "patient:102", ...]
操作: LPUSH + LTRIM (保留最近20条)
```

### 3.4 Set类型

```
用途: 去重、交集并集

# 用户标签
Key: health:user:tags:{userId}
Type: Set
TTL: 3600s
Value: {"VIP", "慢性病", "高血压"}

# 在线用户
Key: health:online:users
Type: Set
TTL: 无
Value: {12345, 12346, ...}
```

### 3.5 Sorted Set类型

```
用途: 排行榜、时间线

# 积分排行榜
Key: health:rank:points:all
Type: ZSet
TTL: 600s
Score: 积分数
Member: userId

# 每日步数排行榜
Key: health:rank:steps:daily:{yyyy-MM-dd}
Type: ZSet
TTL: 86400s * 7
Score: 步数
Member: patientId

# 任务待办队列
Key: health:task:pending
Type: ZSet
TTL: 无
Score: 执行时间戳
Member: taskId
```

### 3.6 Bitmap类型

```
用途: 签到、状态标记

# 用户签到记录 (按月)
Key: health:checkin:{userId}:{yyyy-MM}
Type: Bitmap
TTL: 31536000s
操作: SETBIT 0 1 (第1天签到)
查询: BITCOUNT 0 30 (统计本月签到天数)
```

## 4. 缓存失效策略

### 4.1 TTL策略

| 数据类型 | TTL | 说明 |
|----------|-----|------|
| 会话数据 | 2h | 用户会话过期时间 |
| 用户信息 | 1h | 用户基础信息 |
| 患者档案 | 30min | 患者档案数据 |
| 实时健康数据 | 5min | 最新测量数据 |
| 统计数据 | 1h | 聚合统计结果 |
| 排行榜 | 10min | 热点排行数据 |
| 配置信息 | 永久 | 系统配置(带版本) |

### 4.2 主动失效

```java
@Service
public class CacheInvalidationService {

    // 数据更新后主动失效缓存
    @CacheEvict(value = "patient:info", key = "#patientId")
    public void updatePatient(Long patientId, UpdatePatientRequest request) {
        // 更新数据库
        patientRepository.update(request);
        // 缓存自动失效
    }

    // 批量失效
    @CacheEvict(value = "patient:info", allEntries = true)
    public void batchUpdatePatients(List<UpdatePatientRequest> requests) {
        // 批量更新
    }
}
```

### 4.3 定时刷新

```java
@Component
public class CacheRefreshScheduler {

    // 每小时刷新热点数据
    @Scheduled(cron = "0 0 * * * ?")
    public void refreshHotData() {
        // 获取热点患者ID
        List<Long> hotPatientIds = getHotPatientIds();

        // 预热缓存
        hotPatientIds.forEach(id -> {
            PatientInfo info = patientRepository.findById(id);
            redisTemplate.opsForHash().putAll(
                "health:patient:info:" + id,
                BeanUtil.beanToMap(info)
            );
            redisTemplate.expire("health:patient:info:" + id, 1, TimeUnit.HOURS);
        });
    }
}
```

## 5. 缓存穿透防护

### 5.1 布隆过滤器

```java
@Component
public class PatientBloomFilter {

    private final BloomFilter<Long> bloomFilter = BloomFilter.create(
        Funnels.longFunnel(),
        1000000,  // 预计元素数量
        0.01      // 误判率
    );

    @PostConstruct
    public void init() {
        // 初始化时加载所有患者ID
        patientRepository.findAllIds().forEach(bloomFilter::put);
    }

    public boolean mightContain(Long patientId) {
        return bloomFilter.mightContain(patientId);
    }
}

// 使用
PatientInfo getPatient(Long patientId) {
    if (!bloomFilter.mightContain(patientId)) {
        return null;  // 直接返回，避免查询数据库
    }
    return patientRepository.findById(patientId);
}
```

### 5.2 空值缓存

```java
PatientInfo getPatient(Long patientId) {
    String cacheKey = "health:patient:info:" + patientId;

    // 先查缓存
    PatientInfo cached = redisTemplate.opsForValue().get(cacheKey);
    if (cached != null) {
        if (cached == NULL_PLACEHOLDER) {
            return null;  // 空值缓存
        }
        return cached;
    }

    // 查数据库
    PatientInfo info = patientRepository.findById(patientId);

    if (info != null) {
        redisTemplate.opsForValue().set(cacheKey, info, 30, TimeUnit.MINUTES);
    } else {
        // 缓存空值，防止穿透
        redisTemplate.opsForValue().set(cacheKey, NULL_PLACEHOLDER, 5, TimeUnit.MINUTES);
    }

    return info;
}
```

## 6. 缓存雪崩防护

### 6.1 TTL随机化

```java
@Component
public class CacheService {

    private Random random = new Random();

    public void set(String key, Object value, long baseTTL) {
        // TTL增加随机偏移，避免同时失效
        long ttl = baseTTL + random.nextInt(300);  // ±5分钟
        redisTemplate.opsForValue().set(key, value, ttl, TimeUnit.SECONDS);
    }
}
```

### 6.2 多级缓存

```java
@Component
public class MultiLevelCacheService {

    private final Cache<String, Object> localCache = Caffeine.newBuilder()
        .maximumSize(10000)
        .expireAfterWrite(5, TimeUnit.MINUTES)
        .build();

    public PatientInfo getPatient(Long patientId) {
        String key = "patient:info:" + patientId;

        // L1: 本地缓存
        PatientInfo info = (PatientInfo) localCache.getIfPresent(key);
        if (info != null) {
            return info;
        }

        // L2: Redis缓存
        info = (PatientInfo) redisTemplate.opsForValue().get("health:" + key);
        if (info != null) {
            localCache.put(key, info);
            return info;
        }

        // L3: 数据库
        info = patientRepository.findById(patientId);
        if (info != null) {
            // 回写缓存
            localCache.put(key, info);
            redisTemplate.opsForValue().set("health:" + key, info, 30, TimeUnit.MINUTES);
        }

        return info;
    }
}
```

## 7. 缓存击穿防护

### 7.1 互斥锁

```java
@Component
public class CacheLockService {

    public PatientInfo getPatient(Long patientId) {
        String key = "health:patient:info:" + patientId;
        String lockKey = "lock:cache:" + key;

        // 先查缓存
        PatientInfo info = redisTemplate.opsForValue().get(key);
        if (info != null) {
            return info;
        }

        // 获取锁
        boolean locked = false;
        try {
            locked = redisTemplate.opsForValue()
                .setIfAbsent(lockKey, "1", 10, TimeUnit.SECONDS);

            if (locked) {
                // 查数据库
                info = patientRepository.findById(patientId);
                if (info != null) {
                    redisTemplate.opsForValue().set(key, info, 30, TimeUnit.MINUTES);
                }
            } else {
                // 等待并重试
                Thread.sleep(100);
                return getPatient(patientId);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            if (locked) {
                redisTemplate.delete(lockKey);
            }
        }

        return info;
    }
}
```

### 7.2 逻辑过期

```java
@Data
@AllArgsConstructor
class CacheValue {
    private Object data;
    private Long expireTime;  // 逻辑过期时间
}

@Component
public class LogicalExpireCache {

    private final ScheduledExecutorService executor = Executors.newScheduledThreadPool(10);

    public PatientInfo getPatient(Long patientId) {
        String key = "health:patient:info:" + patientId;

        CacheValue cacheValue = redisTemplate.opsForValue().get(key);
        if (cacheValue == null) {
            return null;
        }

        // 检查逻辑过期
        if (cacheValue.getExpireTime() < System.currentTimeMillis()) {
            // 异步刷新
            executor.submit(() -> refreshCache(patientId));
        }

        // 返回旧数据
        return (PatientInfo) cacheValue.getData();
    }

    private void refreshCache(Long patientId) {
        String lockKey = "lock:refresh:" + patientId;
        if (redisTemplate.opsForValue().setIfAbsent(lockKey, "1", 10, TimeUnit.SECONDS)) {
            try {
                PatientInfo info = patientRepository.findById(patientId);
                CacheValue newValue = new CacheValue(
                    info,
                    System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(30)
                );
                redisTemplate.opsForValue().set("health:patient:info:" + patientId, newValue, 1, TimeUnit.HOURS);
            } finally {
                redisTemplate.delete(lockKey);
            }
        }
    }
}
```

## 8. 分布式锁

### 8.1 锁实现

```java
@Component
public class DistributedLock {

    @Autowired
    private StringRedisTemplate redisTemplate;

    private static final String LOCK_PREFIX = "health:lock:";
    private static final long LOCK_EXPIRE = 30;  // 秒

    public boolean tryLock(String lockKey, String requestId) {
        return redisTemplate.opsForValue()
            .setIfAbsent(
                LOCK_PREFIX + lockKey,
                requestId,
                LOCK_EXPIRE,
                TimeUnit.SECONDS
            );
    }

    public boolean tryLock(String lockKey, String requestId, long expireTime) {
        return redisTemplate.opsForValue()
            .setIfAbsent(
                LOCK_PREFIX + lockKey,
                requestId,
                expireTime,
                TimeUnit.SECONDS
            );
    }

    public void unlock(String lockKey, String requestId) {
        // Lua脚本确保原子性
        String script = "if redis.call('get', KEYS[1]) == ARGV[1] then return redis.call('del', KEYS[1]) else return 0 end";
        redisTemplate.execute(
            new DefaultRedisScript<>(script, Long.class),
            Collections.singletonList(LOCK_PREFIX + lockKey),
            requestId
        );
    }
}
```

### 8.2 锁使用

```java
@Service
public class AlertProcessService {

    @Autowired
    private DistributedLock distributedLock;

    public void processAlert(Long patientId, Long ruleId) {
        String lockKey = "alert:" + patientId + ":" + ruleId;
        String requestId = UUID.randomUUID().toString();

        // 尝试获取锁
        if (distributedLock.tryLock(lockKey, requestId)) {
            try {
                // 处理预警
                doProcess(patientId, ruleId);
            } finally {
                distributedLock.unlock(lockKey, requestId);
            }
        } else {
            // 获取锁失败，记录日志
            log.warn("预警处理锁获取失败: patientId={}, ruleId={}", patientId, ruleId);
        }
    }
}
```

## 9. 缓存监控

### 9.1 监控指标

```java
@Component
public class CacheMetrics {

    private final MeterRegistry meterRegistry;

    public void recordCacheHit(String cacheName) {
        Counter.builder("cache.hit")
            .tag("cache", cacheName)
            .register(meterRegistry)
            .increment();
    }

    public void recordCacheMiss(String cacheName) {
        Counter.builder("cache.miss")
            .tag("cache", cacheName)
            .register(meterRegistry)
            .increment();
    }

    public void recordCacheEviction(String cacheName) {
        Counter.builder("cache.eviction")
            .tag("cache", cacheName)
            .register(meterRegistry)
            .increment();
    }
}
```

### 9.2 健康检查

```java
@Component
public class CacheHealthIndicator implements HealthIndicator {

    @Autowired
    private RedisTemplate redisTemplate;

    @Override
    public Health health() {
        try {
            redisTemplate.opsForValue().get("health:check");
            return Health.up()
                .withDetail("cache", "Redis")
                .withDetail("status", "connected")
                .build();
        } catch (Exception e) {
            return Health.down()
                .withDetail("cache", "Redis")
                .withDetail("error", e.getMessage())
                .build();
        }
    }
}
```

## 10. 缓存预热

### 10.1 启动预热

```java
@Component
public class CacheWarmupService {

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private RedisTemplate redisTemplate;

    @EventListener(ApplicationReadyEvent.class)
    public void warmupCache() {
        log.info("开始缓存预热...");

        // 预热热点数据
        List<Long> hotPatientIds = patientRepository.findHotPatientIds(PageRequest.of(0, 1000));

        hotPatientIds.parallelStream().forEach(id -> {
            PatientInfo info = patientRepository.findById(id);
            if (info != null) {
                redisTemplate.opsForHash().putAll(
                    "health:patient:info:" + id,
                    BeanUtil.beanToMap(info)
                );
                redisTemplate.expire("health:patient:info:" + id, 1, TimeUnit.HOURS);
            }
        });

        log.info("缓存预热完成，加载{}条数据", hotPatientIds.size());
    }
}
```

### 10.2 定时预热

```java
@Component
public class CacheScheduleWarmup {

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private RedisTemplate redisTemplate;

    // 每天凌晨2点预热
    @Scheduled(cron = "0 0 2 * * ?")
    public void dailyWarmup() {
        log.info("开始每日缓存预热...");

        // 获取昨日访问最多的患者
        LocalDate yesterday = LocalDate.now().minusDays(1);
        List<Long> hotPatientIds = patientRepository.findMostAccessed(
            yesterday.atStartOfDay(),
            yesterday.plusDays(1).atStartOfDay(),
            PageRequest.of(0, 500)
        );

        hotPatientIds.forEach(id -> {
            PatientInfo info = patientRepository.findById(id);
            if (info != null) {
                redisTemplate.opsForHash().putAll(
                    "health:patient:info:" + id,
                    BeanUtil.beanToMap(info)
                );
                redisTemplate.expire("health:patient:info:" + id, 2, TimeUnit.HOURS);
            }
        });

        log.info("每日缓存预热完成");
    }
}
```
