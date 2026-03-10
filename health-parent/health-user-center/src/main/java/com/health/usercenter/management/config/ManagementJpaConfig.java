package com.health.usercenter.management.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.boot.autoconfigure.domain.EntityScan;

/**
 * JPA配置类 - Management模块
 * 扫描management模块的repository和entity
 */
@Configuration
@Profile("!test")
@EntityScan(basePackages = {
    "com.health.usercenter.management.entity"
})
@EnableJpaRepositories(basePackages = {
    "com.health.usercenter.management.repository"
})
public class ManagementJpaConfig {
}
