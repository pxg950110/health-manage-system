package com.health.knowledge;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 知识图谱服务启动类
 * 
 * 注意：知识图谱服务使用Neo4j图数据库，不需要关系型数据库
 *
 * @author Health System
 */
@SpringBootApplication(
    scanBasePackages = "com.health",
    exclude = {DataSourceAutoConfiguration.class}
)
@EnableDiscoveryClient
@EnableCaching
@EnableKafka
@EnableScheduling
public class KnowledgeApplication {

    public static void main(String[] args) {
        SpringApplication.run(KnowledgeApplication.class, args);
    }
}
