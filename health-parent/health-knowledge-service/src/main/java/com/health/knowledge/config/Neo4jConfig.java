package com.health.knowledge.config;

import org.neo4j.driver.Driver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.neo4j.config.AbstractNeo4jConfig;
import org.springframework.data.neo4j.repository.config.EnableNeo4jRepositories;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * Neo4j配置
 */
@Configuration
@EnableNeo4jRepositories(basePackages = "com.health.knowledge.repository")
@EnableTransactionManagement
public class Neo4jConfig extends AbstractNeo4jConfig {

    @Bean
    @Override
    public Driver neo4jDriver() {
        // 配置将从application.yml中读取
        // spring.neo4j.uri=bolt://localhost:7687
        // spring.neo4j.authentication.username=neo4j
        // spring.neo4j.authentication.password=password
        return super.neo4jDriver();
    }
}
