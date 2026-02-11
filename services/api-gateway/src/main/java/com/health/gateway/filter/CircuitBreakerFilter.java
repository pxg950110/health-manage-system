package com.health.gateway.filter;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * 熔断器过滤器
 * 实现服务调用失败时的自动熔断和降级处理
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CircuitBreakerFilter extends AbstractGatewayFilterFactory<CircuitBreakerFilter.Config> {

    private final CircuitBreakerRegistry circuitBreakerRegistry;

    public CircuitBreakerFilter() {
        super(Config.class);
    }

    @Override
    public GatewayFilter apply(Config config) {
        return new GatewayFilter() {
            @Override
            public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
                String circuitBreakerName = config.getName();
                CircuitBreaker circuitBreaker = circuitBreakerRegistry.circuitBreaker(circuitBreakerName);

                // 记录熔断器状态
                CircuitBreaker.State state = circuitBreaker.getState();
                log.debug("熔断器 {} 状态: {}", circuitBreakerName, state);

                // 如果熔断器打开，直接返回降级响应
                if (state == CircuitBreaker.State.OPEN) {
                    log.warn("熔断器 {} 已打开，触发降级", circuitBreakerName);
                    return fallbackResponse(exchange, config);
                }

                // 使用熔断器装饰过滤器链
                return Mono.fromCallable(() -> circuitBreaker.acquirePermission())
                        .flatMap(permissionGranted -> {
                            if (Boolean.TRUE.equals(permissionGranted)) {
                                // 执行请求
                                return chain.filter(exchange)
                                        .doOnSuccess(v -> circuitBreaker.onSuccess(0, null))
                                        .doOnError(e -> {
                                            log.error("服务调用失败: {}", e.getMessage());
                                            circuitBreaker.onError(0, e);
                                        });
                            } else {
                                // 获取许可失败，返回降级响应
                                log.warn("无法获取熔断器 {} 许可，触发降级", circuitBreakerName);
                                return fallbackResponse(exchange, config);
                            }
                        })
                        .onErrorResume(e -> {
                            log.error("熔断器处理异常: {}", e.getMessage());
                            return fallbackResponse(exchange, config);
                        });
            }
        };
    }

    /**
     * 返回降级响应
     */
    private Mono<Void> fallbackResponse(ServerWebExchange exchange, Config config) {
        exchange.getResponse().setStatusCode(config.getFallbackStatus());
        exchange.getResponse().getHeaders().add("Content-Type", "application/json");

        String fallbackMessage = config.getFallbackMessage();
        String body = String.format("{\"code\":%d,\"message\":\"%s\",\"data\":null,\"timestamp\":%d}",
                config.getFallbackCode(),
                fallbackMessage,
                System.currentTimeMillis());

        return exchange.getResponse().writeWith(
                Mono.just(exchange.getResponse().bufferFactory().wrap(body.getBytes()))
        );
    }

    /**
     * 配置类
     */
    public static class Config {
        private String name;
        private int fallbackCode = 503;
        private String fallbackMessage = "服务暂时不可用，请稍后再试";
        private HttpStatus fallbackStatus = HttpStatus.SERVICE_UNAVAILABLE;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getFallbackCode() {
            return fallbackCode;
        }

        public void setFallbackCode(int fallbackCode) {
            this.fallbackCode = fallbackCode;
        }

        public String getFallbackMessage() {
            return fallbackMessage;
        }

        public void setFallbackMessage(String fallbackMessage) {
            this.fallbackMessage = fallbackMessage;
        }

        public HttpStatus getFallbackStatus() {
            return fallbackStatus;
        }

        public void setFallbackStatus(HttpStatus fallbackStatus) {
            this.fallbackStatus = fallbackStatus;
        }
    }
}
