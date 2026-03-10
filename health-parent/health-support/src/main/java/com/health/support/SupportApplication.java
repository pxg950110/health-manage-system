package com.health.support;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * 支持服务启动类
 * 合并了原 health-integration-service、health-metadata-service 和 health-gamification-service
 * 
 * @author Health Manager System
 * @version 1.0.0
 */
@SpringBootApplication
@EnableDiscoveryClient
public class SupportApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(SupportApplication.class, args);
    }
}
