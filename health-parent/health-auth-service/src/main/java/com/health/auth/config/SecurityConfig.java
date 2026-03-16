package com.health.auth.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

/**
 * Spring Security 配置
 * 
 * 权限说明：
 * - /api/auth/** : 公开接口，无需认证
 * - /api/admin/** : 管理员接口，需要 ADMIN 角色
 * - /api/approval/** : 审批接口，需要 ADMIN 角色
 * - 其他接口 : 需要认证（由 Gateway 的 JWT Filter 处理）
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // 禁用 CSRF（使用 JWT 认证）
            .csrf(AbstractHttpConfigurer::disable)
            
            // 启用 CORS
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            
            // 禁用 Security Context（使用 JWT）
            .securityContext(security -> security.disable())
            
            // 禁用 Session（使用 JWT）
            .sessionManagement(session -> session.disable())
            
            // 配置权限规则
            .authorizeHttpRequests(auth -> auth
                // 公开接口 - 认证相关
                .requestMatchers("/api/auth/login").permitAll()
                .requestMatchers("/api/auth/register").permitAll()
                .requestMatchers("/api/auth/refresh").permitAll()
                .requestMatchers("/auth/login").permitAll()
                .requestMatchers("/auth/register").permitAll()
                .requestMatchers("/auth/refresh").permitAll()
                
                // Swagger/OpenAPI 文档
                .requestMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll()
                
                // 健康检查
                .requestMatchers("/actuator/health").permitAll()
                
                // 管理员接口 - 需要 ADMIN 角色
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                
                // 审批接口 - 需要 ADMIN 角色
                .requestMatchers("/api/approval/**").hasRole("ADMIN")
                
                // 其他所有接口 - 需要认证
                .anyRequest().authenticated()
            );

        return http.build();
    }
    
    /**
     * CORS 配置
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        
        // 允许的源 - 开发环境支持多个端口
        configuration.setAllowedOrigins(Arrays.asList(
            "http://localhost:3000",
            "http://localhost:3001",
            "http://localhost:3002",
            "http://localhost:3003",
            "http://localhost:3004",
            "http://localhost:3005",
            "http://localhost:3006",
            "http://localhost:8080",
            "http://127.0.0.1:3000",
            "http://127.0.0.1:3001",
            "http://127.0.0.1:3002",
            "http://127.0.0.1:3003",
            "http://127.0.0.1:3004",
            "http://127.0.0.1:3005",
            "http://127.0.0.1:3006"
        ));
        
        // 允许的方法
        configuration.setAllowedMethods(Arrays.asList(
            "GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"
        ));
        
        // 允许的头
        configuration.setAllowedHeaders(Arrays.asList("*"));
        
        // 允许携带凭证
        configuration.setAllowCredentials(true);
        
        // 预检请求缓存时间（秒）
        configuration.setMaxAge(3600L);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        
        return source;
    }
}
