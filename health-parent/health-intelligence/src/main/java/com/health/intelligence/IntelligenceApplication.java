package com.health.intelligence;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * 智能中心服务启动类
 * 合并了原 health-ai-service 和 health-knowledge-service
 * 
 * @author Health Manager System
 * @version 1.0.0
 */
@SpringBootApplication
@EnableDiscoveryClient
public class IntelligenceApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(IntelligenceApplication.class, args);
    }
}
