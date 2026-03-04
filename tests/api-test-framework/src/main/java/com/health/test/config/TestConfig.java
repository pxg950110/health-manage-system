package com.health.test.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * API测试配置类
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "test.config")
public class TestConfig {

    /**
     * 测试环境基础URL
     */
    private String baseUrl = "http://localhost:9100/api";

    /**
     * 认证服务URL
     */
    private String authServiceUrl = "http://localhost:8081";

    /**
     * 用户服务URL
     */
    private String userServiceUrl = "http://localhost:8082";

    /**
     * 数据服务URL
     */
    private String dataServiceUrl = "http://localhost:8083";

    /**
     * 预警服务URL
     */
    private String alertServiceUrl = "http://localhost:8088";

    /**
     * 管理服务URL
     */
    private String managementServiceUrl = "http://localhost:8084";

    /**
     * 激励服务URL
     */
    private String gamificationServiceUrl = "http://localhost:8086";

    /**
     * 知识库服务URL
     */
    private String knowledgeServiceUrl = "http://localhost:8087";

    /**
     * 问卷服务URL
     */
    private String questionnaireServiceUrl = "http://localhost:8085";

    /**
     * 测试用户名
     */
    private String testUsername = "admin";

    /**
     * 测试密码
     */
    private String testPassword = "admin123";

    /**
     * 超时时间(毫秒)
     */
    private int timeout = 30000;

    /**
     * 是否启用Mock
     */
    private boolean mockEnabled = false;

    /**
     * Mock服务URL
     */
    private String mockServiceUrl = "http://localhost:9090";

    /**
     * 测试报告输出目录
     */
    private String reportPath = "test-results/reports";
}
