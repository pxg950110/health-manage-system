package com.health.datacenter.data.config;

import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Configuration;

/**
 * Feign配置 - 数据服务
 */
@Configuration
@EnableFeignClients(basePackages = "com.health.datacenter.data.feign")
public class DataFeignConfig {
}
