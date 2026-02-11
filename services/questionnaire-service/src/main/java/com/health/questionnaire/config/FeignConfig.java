package com.health.questionnaire.config;

import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Configuration;

/**
 * Feign配置
 */
@Configuration
@EnableFeignClients(basePackages = "com.health.questionnaire.feign")
public class FeignConfig {
}
