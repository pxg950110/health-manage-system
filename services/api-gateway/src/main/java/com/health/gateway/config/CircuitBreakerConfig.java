package com.health.gateway.config;

import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.timelimiter.TimeLimiterConfig;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

/**
 * 熔断器配置
 * 使用Resilience4j实现服务熔断保护
 */
@Configuration
public class CircuitBreakerConfig {

    /**
     * 熔断器注册表
     */
    @Bean
    public CircuitBreakerRegistry circuitBreakerRegistry() {
        // 配置默认熔断器
        CircuitBreakerConfig defaultConfig = CircuitBreakerConfig.custom()
                // 滑动窗口大小：100次请求
                .slidingWindowSize(100)
                // 滑动窗口类型：基于调用次数
                .slidingWindowType(CircuitBreakerConfig.SlidingWindowType.COUNT_BASED)
                // 失败率阈值：超过50%失败时打开熔断器
                .failureRateThreshold(50)
                // 慢调用阈值：超过3秒视为慢调用
                .slowCallDurationThreshold(Duration.ofSeconds(3))
                // 慢调用率阈值：超过50%慢调用时打开熔断器
                .slowCallRateThreshold(50)
                // 最小调用次数：至少10次调用后才计算失败率
                .minimumNumberOfCalls(10)
                // 半开状态允许的调用数：允许3次调用尝试恢复
                .permittedNumberOfCallsInHalfOpenState(3)
                // 自动从打开到半开的过渡时间：60秒
                .waitDurationInOpenState(Duration.ofSeconds(60))
                // 启用慢调用熔断
                .slowCallRateThresholdEnabled(true)
                .build();

        // 认证服务熔断器配置（更严格）
        CircuitBreakerConfig authCircuitBreakerConfig = CircuitBreakerConfig.custom()
                .slidingWindowSize(50)
                .slidingWindowType(CircuitBreakerConfig.SlidingWindowType.COUNT_BASED)
                .failureRateThreshold(40)
                .slowCallDurationThreshold(Duration.ofSeconds(2))
                .slowCallRateThreshold(40)
                .minimumNumberOfCalls(5)
                .permittedNumberOfCallsInHalfOpenState(2)
                .waitDurationInOpenState(Duration.ofSeconds(30))
                .slowCallRateThresholdEnabled(true)
                .build();

        // AI服务熔断器配置（更宽松，因为AI API可能较慢）
        CircuitBreakerConfig aiCircuitBreakerConfig = CircuitBreakerConfig.custom()
                .slidingWindowSize(100)
                .slidingWindowType(CircuitBreakerConfig.SlidingWindowType.COUNT_BASED)
                .failureRateThreshold(60)
                .slowCallDurationThreshold(Duration.ofSeconds(10))
                .slowCallRateThreshold(30)
                .minimumNumberOfCalls(10)
                .permittedNumberOfCallsInHalfOpenState(3)
                .waitDurationInOpenState(Duration.ofSeconds(120))
                .slowCallRateThresholdEnabled(true)
                .build();

        // 创建注册表并添加配置
        CircuitBreakerRegistry registry = CircuitBreakerRegistry.of(defaultConfig);
        registry.circuitBreaker("authServiceCircuitBreaker", authCircuitBreakerConfig);
        registry.circuitBreaker("userServiceCircuitBreaker", defaultConfig);
        registry.circuitBreaker("healthServiceCircuitBreaker", defaultConfig);
        registry.circuitBreaker("aiServiceCircuitBreaker", aiCircuitBreakerConfig);
        registry.circuitBreaker("questionnaireServiceCircuitBreaker", defaultConfig);

        return registry;
    }

    /**
     * 超时时间限制器配置
     */
    @Bean
    public TimeLimiterConfig timeLimiterConfig() {
        return TimeLimiterConfig.custom()
                // 默认超时时间：5秒
                .timeoutDuration(Duration.ofSeconds(5))
                // AI服务超时时间：30秒（AI调用可能较慢）
                .build();
    }
}
