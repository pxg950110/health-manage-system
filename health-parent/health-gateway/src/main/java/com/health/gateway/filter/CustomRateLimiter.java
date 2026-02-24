package com.health.gateway.filter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 自定义限流过滤器
 * 支持基于Redis的分布式限流
 */
@Component
@RequiredArgsConstructor
public class CustomRateLimiter implements GlobalFilter, Ordered {

    private static final Logger log = LoggerFactory.getLogger(CustomRateLimiter.class);

    private final ReactiveStringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    // 限流配置
    private static final Map<String, RateLimitRule> RATE_LIMIT_RULES = Map.of(
            // 登录接口 - 每分钟5次
            "/api/auth/login", new RateLimitRule(5, Duration.ofMinutes(1)),
            // 注册接口 - 每小时10次
            "/api/auth/register", new RateLimitRule(10, Duration.ofHours(1)),
            // AI分析接口 - 每分钟10次
            "/api/ai/analyze", new RateLimitRule(10, Duration.ofMinutes(1)),
            // 默认限流规则（用于其他未明确配置的API）- 每秒20次
            "default", new RateLimitRule(20, Duration.ofSeconds(1))
    );

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();
        String ip = getClientIp(request);
        String userId = request.getHeaders().getFirst("X-User-Id");

        // 查找适用的限流规则
        RateLimitRule rule = findRateLimitRule(path);

        // 确定限流键
        String rateLimitKey = buildRateLimitKey(path, ip, userId);

        return checkRateLimit(rateLimitKey, rule)
                .flatMap(allowed -> {
                    if (allowed) {
                        return chain.filter(exchange);
                    } else {
                        log.warn("请求被限流 - 路径: {}, IP: {}, 用户: {}", path, ip, userId);
                        return rateLimitExceeded(exchange.getResponse());
                    }
                });
    }

    @Override
    public int getOrder() {
        return -99; // 在JWT认证之后执行
    }

    /**
     * 查找适用的限流规则
     */
    private RateLimitRule findRateLimitRule(String path) {
        // 精确匹配
        if (RATE_LIMIT_RULES.containsKey(path)) {
            return RATE_LIMIT_RULES.get(path);
        }

        // 前缀匹配（例如 /api/ai/ 开头的路径）
        for (String key : RATE_LIMIT_RULES.keySet()) {
            if (!key.equals("default") && path.startsWith(key)) {
                return RATE_LIMIT_RULES.get(key);
            }
        }

        // 使用默认规则
        return RATE_LIMIT_RULES.get("default");
    }

    /**
     * 构建限流键
     */
    private String buildRateLimitKey(String path, String ip, String userId) {
        // 如果有用户ID，按用户限流；否则按IP限流
        String identifier = (userId != null && !userId.isEmpty())
                ? "user:" + userId
                : "ip:" + ip;

        return "rate_limit:" + path + ":" + identifier;
    }

    /**
     * 检查限流
     */
    private Mono<Boolean> checkRateLimit(String key, RateLimitRule rule) {
        return redisTemplate.opsForValue()
                .increment(key)
                .flatMap(count -> {
                    if (count == 1) {
                        // 首次请求，设置过期时间
                        return redisTemplate.expire(key, rule.getDuration())
                                .thenReturn(true);
                    }
                    // 检查是否超过限制
                    return Mono.just(count <= rule.getLimit());
                })
                .onErrorResume(e -> {
                    log.error("Redis限流检查失败: {}", e.getMessage());
                    // Redis失败时放行
                    return Mono.just(true);
                });
    }

    /**
     * 获取客户端IP
     */
    private String getClientIp(ServerHttpRequest request) {
        String ip = request.getHeaders().getFirst("X-Forwarded-For");
        if (ip == null || ip.isEmpty()) {
            ip = request.getHeaders().getFirst("X-Real-IP");
        }
        if (ip == null || ip.isEmpty()) {
            ip = request.getRemoteAddress() != null
                    ? request.getRemoteAddress().getAddress().getHostAddress()
                    : "unknown";
        }
        if (ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }

    /**
     * 返回限流超出响应
     */
    private Mono<Void> rateLimitExceeded(ServerHttpResponse response) {
        response.setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> result = new HashMap<>();
        result.put("code", 429);
        result.put("message", "请求过于频繁，请稍后再试");
        result.put("data", null);
        result.put("timestamp", System.currentTimeMillis());

        try {
            byte[] bytes = objectMapper.writeValueAsBytes(result);
            DataBuffer buffer = response.bufferFactory().wrap(bytes);
            return response.writeWith(Mono.just(buffer));
        } catch (JsonProcessingException e) {
            log.error("JSON序列化失败", e);
            return response.setComplete();
        }
    }

    /**
     * 限流规则
     */
    private static class RateLimitRule {
        private final long limit;
        private final Duration duration;

        public RateLimitRule(long limit, Duration duration) {
            this.limit = limit;
            this.duration = duration;
        }

        public long getLimit() {
            return limit;
        }

        public Duration getDuration() {
            return duration;
        }
    }
}
