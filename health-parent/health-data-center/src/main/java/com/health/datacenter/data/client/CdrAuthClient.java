package com.health.datacenter.data.client;

import com.health.datacenter.data.config.CdrSyncConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * CDR系统认证客户端
 * 实现OAuth2.0/API Key认证
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CdrAuthClient {

    private final CdrSyncConfig cdrSyncConfig;
    private final RestTemplate cdrRestTemplate;

    private String cachedToken;
    private LocalDateTime tokenExpireTime;

    /**
     * 获取访问令牌
     *
     * @return 访问令牌
     */
    public String getAccessToken() {
        switch (cdrSyncConfig.getAuthType()) {
            case OAUTH2:
                return getOAuthToken();
            case API_KEY:
                return cdrSyncConfig.getApiKey().getKeyValue();
            case NONE:
            default:
                return null;
        }
    }

    /**
     * 获取OAuth2令牌
     *
     * @return OAuth2令牌
     */
    private String getOAuthToken() {
        // 如果有缓存且未过期，返回缓存的token
        if (cachedToken != null && tokenExpireTime != null
                && LocalDateTime.now().isBefore(tokenExpireTime)) {
            return cachedToken;
        }

        try {
            CdrSyncConfig.OAuth2Config oauth2Config = cdrSyncConfig.getOauth2();
            String tokenUrl = oauth2Config.getTokenUrl();

            // 构建请求参数
            Map<String, String> params = new HashMap<>();
            params.put("grant_type", "client_credentials");
            params.put("client_id", oauth2Config.getClientId());
            params.put("client_secret", oauth2Config.getClientSecret());
            params.put("scope", oauth2Config.getScope());

            // 发送请求获取token
            Map<String, Object> response = cdrRestTemplate.postForObject(tokenUrl, params, Map.class);

            if (response != null && response.containsKey("access_token")) {
                cachedToken = (String) response.get("access_token");

                // 设置过期时间（提前5分钟刷新）
                int expiresIn = response.containsKey("expires_in")
                        ? (int) response.get("expires_in") : 3600;
                tokenExpireTime = LocalDateTime.now().plusSeconds(expiresIn - 300);

                log.info("OAuth2 token获取成功, 过期时间: {}", tokenExpireTime);
                return cachedToken;
            }
        } catch (Exception e) {
            log.error("获取OAuth2 token失败", e);
        }

        return null;
    }

    /**
     * 刷新令牌
     */
    public void refreshToken() {
        cachedToken = null;
        tokenExpireTime = null;
        getOAuthToken();
    }

    /**
     * 验证令牌是否有效
     *
     * @return 是否有效
     */
    public boolean isTokenValid() {
        if (cachedToken == null || tokenExpireTime == null) {
            return false;
        }
        return LocalDateTime.now().isBefore(tokenExpireTime);
    }
}
