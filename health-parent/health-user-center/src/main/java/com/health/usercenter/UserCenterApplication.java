package com.health.usercenter;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * 用户中心服务启动类
 * 合并了原 health-user-service 和 health-management-service
 * 
 * @author Health Manager System
 * @version 1.0.0
 */
@SpringBootApplication
@EnableDiscoveryClient
public class UserCenterApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(UserCenterApplication.class, args);
    }
}
