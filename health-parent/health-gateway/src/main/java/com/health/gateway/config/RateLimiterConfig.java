package com.health.gateway.config;

import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * 限流配置
 */
@Configuration
public class RateLimiterConfig {

    /**
     * IP限流 - 根据请求IP进行限流
     */
    @Bean("ipKeyResolver")
    public KeyResolver ipKeyResolver() {
        return new KeyResolver() {
            @Override
            public Mono<String> resolve(ServerWebExchange exchange) {
                String ip = getClientIp(exchange);
                return Mono.just(ip);
            }

            private String getClientIp(ServerWebExchange exchange) {
                String ip = exchange.getRequest().getHeaders().getFirst("X-Forwarded-For");
                if (ip == null || ip.isEmpty()) {
                    ip = exchange.getRequest().getHeaders().getFirst("X-Real-IP");
                }
                if (ip == null || ip.isEmpty()) {
                    ip = exchange.getRequest().getRemoteAddress() != null
                            ? exchange.getRequest().getRemoteAddress().getAddress().getHostAddress()
                            : "unknown";
                }
                // 如果有多个IP，取第一个
                if (ip.contains(",")) {
                    ip = ip.split(",")[0].trim();
                }
                return ip;
            }
        };
    }

    /**
     * 用户ID限流 - 根据用户ID进行限流 (默认)
     */
    @Bean
    @Primary
    public KeyResolver userKeyResolver() {
        return exchange -> {
            String userId = exchange.getRequest().getHeaders().getFirst("X-User-Id");
            if (userId == null || userId.isEmpty()) {
                // 如果没有用户ID，使用IP限流
                String ip = exchange.getRequest().getHeaders().getFirst("X-Forwarded-For");
                if (ip == null || ip.isEmpty()) {
                    ip = exchange.getRequest().getRemoteAddress() != null
                            ? exchange.getRequest().getRemoteAddress().getAddress().getHostAddress()
                            : "unknown";
                }
                return Mono.just("ip:" + ip);
            }
            return Mono.just("user:" + userId);
        };
    }

    /**
     * API路径限流 - 根据API路径进行限流
     */
    @Bean("apiKeyResolver")
    public KeyResolver apiKeyResolver() {
        return exchange -> {
            String path = exchange.getRequest().getURI().getPath();
            return Mono.just("api:" + path);
        };
    }
}
