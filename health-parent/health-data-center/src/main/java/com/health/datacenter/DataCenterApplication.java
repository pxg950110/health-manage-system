package com.health.datacenter;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * 数据中心服务启动类
 * 合并了原 health-data-service、health-alert-service 和 health-questionnaire-service
 * 
 * @author Health Manager System
 * @version 1.0.0
 */
@SpringBootApplication
@EnableDiscoveryClient
public class DataCenterApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(DataCenterApplication.class, args);
    }
}
