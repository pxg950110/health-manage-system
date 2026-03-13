package com.health.usercenter.management.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Spring Security 配置 - health-user-center
 *
 * 配置说明：
 * - 禁用CSRF（使用JWT认证）
 * - 禁用CORS（由Gateway处理）
 * - 公开API路径允许匿名访问（用于健康检查等）
 * - 其他请求需要JWT认证（由JwtAuthenticationFilter处理）
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // 禁用 CSRF（使用JWT认证）
            .csrf(AbstractHttpConfigurer::disable)

            // 禁用 CORS（由Gateway单独处理）
            .cors(AbstractHttpConfigurer::disable)

            // 禁用 form 登录
            .formLogin(AbstractHttpConfigurer::disable)

            // 禁用 HTTP Basic
            .httpBasic(AbstractHttpConfigurer::disable)

            // 禁用 logout
            .logout(AbstractHttpConfigurer::disable)

            // 配置权限规则
            .authorizeHttpRequests(authorize -> authorize
                // 公开API路径 - 健康检查
                .requestMatchers("/actuator/health").permitAll()
                .requestMatchers("/actuator/info").permitAll()

                // 公开API路径 - 公开访问端点
                .requestMatchers("/public/**").permitAll()

                // 其他所有请求 - 由 JwtAuthenticationFilter 处理JWT认证
                .anyRequest().permitAll()
            );

        return http.build();
    }
}
