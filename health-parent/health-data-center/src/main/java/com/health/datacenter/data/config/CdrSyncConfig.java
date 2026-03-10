package com.health.datacenter.data.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

/**
 * CDR系统同步配置
 * 配置与医院CDR系统的连接信息、超时、重试策略
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "cdr.sync")
public class CdrSyncConfig {

    /**
     * 是否启用CDR同步
     */
    private boolean enabled = true;

    /**
     * CDR系统基础URL
     */
    private String baseUrl = "http://localhost:8080/cdr";

    /**
     * 认证类型: oauth2, api-key, none
     */
    private AuthType authType = AuthType.API_KEY;

    /**
     * OAuth2配置
     */
    private OAuth2Config oauth2 = new OAuth2Config();

    /**
     * API Key配置
     */
    private ApiKeyConfig apiKey = new ApiKeyConfig();

    /**
     * 连接超时时间（秒）
     */
    private int connectTimeout = 10;

    /**
     * 读取超时时间（秒）
     */
    private int readTimeout = 30;

    /**
     * 写入超时时间（秒）
     */
    private int writeTimeout = 30;

    /**
     * 重试配置
     */
    private RetryConfig retry = new RetryConfig();

    /**
     * 批量同步配置
     */
    private BatchConfig batch = new BatchConfig();

    /**
     * 同步频率配置（分钟）
     */
    private ScheduleConfig schedule = new ScheduleConfig();

    /**
     * 数据源组织编码
     */
    private String orgCode = "ORG001";

    /**
     * 数据源系统编码
     */
    private String sourceSystem = "HEALTH_MGMT";

    @Data
    public static class OAuth2Config {
        private String tokenUrl;
        private String clientId;
        private String clientSecret;
        private String scope = "read write";
    }

    @Data
    public static class ApiKeyConfig {
        private String headerName = "X-API-Key";
        private String keyValue;
    }

    @Data
    public static class RetryConfig {
        private boolean enabled = true;
        private int maxAttempts = 3;
        private long initialInterval = 1000; // 毫秒
        private double multiplier = 2.0;
    }

    @Data
    public static class BatchConfig {
        private int pageSize = 100;
        private int maxRecordsPerSync = 10000;
    }

    @Data
    public static class ScheduleConfig {
        private boolean enabled = true;
        private String cronFullSync = "0 0 2 * * ?"; // 每天凌晨2点
        private String cronIncrementalSync = "0 */30 * * * ?"; // 每30分钟
    }

    public enum AuthType {
        OAUTH2, API_KEY, NONE
    }
}
