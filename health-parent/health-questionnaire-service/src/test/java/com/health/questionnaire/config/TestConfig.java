package com.health.questionnaire.config;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;
import org.springframework.context.annotation.Configuration;

/**
 * 测试配置类
 * 用于替代主应用类，避免加载JPA相关的配置
 */
@Configuration
@AutoConfiguration
@SpringBootApplication(
    scanBasePackages = "com.health.questionnaire.controller",
    exclude = {
        DataSourceAutoConfiguration.class,
        HibernateJpaAutoConfiguration.class
    }
)
public class TestConfig {
    // 仅扫描Controller层，不扫描Repository层
}
