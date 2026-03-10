package com.health.usercenter.user.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * JPA配置类
 * 仅在非测试环境下启用JPA仓库
 */
@Configuration
@Profile("!test")
@EnableJpaRepositories(basePackages = "com.health.usercenter.user.repository")
public class JpaConfig {
}


