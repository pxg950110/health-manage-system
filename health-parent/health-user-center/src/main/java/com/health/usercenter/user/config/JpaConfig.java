package com.health.usercenter.user.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.boot.autoconfigure.domain.EntityScan;

/**
 * JPA配置类 - User模块
 * 仅扫描user模块的repository和entity
 */
@Configuration
@Profile("!test")
@EntityScan(basePackages = {
    "com.health.usercenter.user.entity"
})
@EnableJpaRepositories(basePackages = {
    "com.health.usercenter.user.repository"
})
public class JpaConfig {
}


