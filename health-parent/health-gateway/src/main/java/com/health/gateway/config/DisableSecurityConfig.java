package com.health.gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;

/**
 * 完全禁用Gateway的安全配置
 * 
 * Gateway不处理认证，所有认证由下游服务处理
 */
@Configuration
@EnableWebFluxSecurity
public class DisableSecurityConfig {

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        // 完全禁用所有安全功能
        http
            .csrf().disable()
            .cors().disable()
            .formLogin().disable()
            .httpBasic().disable()
            .logout().disable()
            .headers().disable()
            .requestCache().disable()
            .anonymous().disable();

        return http.build();
    }
}
