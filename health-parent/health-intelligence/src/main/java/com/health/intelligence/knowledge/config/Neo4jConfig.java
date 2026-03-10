package com.health.intelligence.knowledge.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.neo4j.repository.config.EnableNeo4jRepositories;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * Neo4j配置
 * 
 * 注意：Spring Boot会自动配置Neo4j Driver
 * 只需要在application.yml中配置：
 * spring.neo4j.uri=bolt://localhost:7687
 * spring.neo4j.authentication.username=neo4j
 * spring.neo4j.authentication.password=password
 */
@Configuration
@EnableNeo4jRepositories(basePackages = "com.health.intelligence.knowledge.repository")
@EnableTransactionManagement
public class Neo4jConfig {
    // Spring Boot自动配置Neo4j连接
}
