package com.health.integration;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * 健康集成服务主应用
 * 负责与外部系统（飞书等）的集成
 */
@SpringBootApplication
@EnableDiscoveryClient
public class IntegrationApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(IntegrationApplication.class, args);
    }
}
