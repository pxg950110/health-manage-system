package com.health.health.config;

import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Configuration;

/**
 * Feign配置
 */
@Configuration
@EnableFeignClients(basePackages = "com.health.health.feign")
public class FeignConfig {
}
