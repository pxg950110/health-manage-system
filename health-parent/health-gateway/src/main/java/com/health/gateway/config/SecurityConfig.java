package com.health.gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;

/**
 * Spring Security 配置 - Gateway使用WebFlux
 *
 * 配置说明：
 * - 禁用CSRF（使用JWT认证）
 * - 禁用CORS（由 CorsConfig 单独处理）
 * - 公开API路径允许匿名访问
 */
@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        http
            // 禁用 CSRF（使用JWT认证）
            .csrf().disable()

            // 禁用 CORS（由 CorsConfig 单独处理）
            .cors().disable()

            // 禁用 form 登录
            .formLogin().disable()

            // 禁用 HTTP Basic
            .httpBasic().disable()

            // 禁用 logout
            .logout().disable()

            // 配置权限规则
            .authorizeExchange(exchanges -> exchanges
                // 公开API路径 - 认证相关
                .pathMatchers("/api/auth/login").permitAll()
                .pathMatchers("/api/auth/register").permitAll()
                .pathMatchers("/api/auth/refresh").permitAll()

                // Swagger/OpenAPI 文档
                .pathMatchers("/swagger-ui/**").permitAll()
                .pathMatchers("/v3/api-docs/**").permitAll()
                .pathMatchers("/swagger-ui.html").permitAll()

                // 健康检查
                .pathMatchers("/actuator/health").permitAll()
                .pathMatchers("/actuator/info").permitAll()

                // 其他所有请求 - 由 JwtAuthenticationFilter 处理
                .anyExchange().permitAll()
            );

        return http.build();
    }
}
