package com.health.health.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.web.client.ClientHttpRequestFactories;
import org.springframework.boot.web.client.ClientHttpRequestFactorySettings;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.util.CollectionUtils;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;
import java.util.Collections;

/**
 * CDR系统RestClient配置
 * 配置与CDR系统通信的RestTemplate
 */
@Configuration
@RequiredArgsConstructor
public class CdrRestClientConfig {

    private final CdrSyncConfig cdrSyncConfig;

    @Bean(name = "cdrRestTemplate")
    public RestTemplate cdrRestTemplate() {
        RestTemplate restTemplate = new RestTemplate();

        // 配置超时
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(cdrSyncConfig.getConnectTimeout()).toMillis());
        requestFactory.setReadTimeout(Duration.ofSeconds(cdrSyncConfig.getReadTimeout()).toMillis());

        restTemplate.setRequestFactory(requestFactory);

        // 添加认证拦截器
        restTemplate.setInterceptors(Collections.singletonList(new CdrAuthInterceptor(cdrSyncConfig)));

        return restTemplate;
    }

    /**
     * CDR认证拦截器
     */
    private static class CdrAuthInterceptor implements ClientHttpRequestInterceptor {
        private final CdrSyncConfig config;

        public CdrAuthInterceptor(CdrSyncConfig config) {
            this.config = config;
        }

        @Override
        public org.springframework.http.client.ClientHttpRequest intercept(
                org.springframework.http.client.ClientHttpRequest request,
                byte[] body,
                org.springframework.http.client.ClientHttpRequestExecution execution) throws java.io.IOException {

            // 添加认证头
            HttpHeaders headers = request.getHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));

            switch (config.getAuthType()) {
                case API_KEY:
                    CdrSyncConfig.ApiKeyConfig apiKeyConfig = config.getApiKey();
                    if (apiKeyConfig.getKeyValue() != null) {
                        headers.set(apiKeyConfig.getHeaderName(), apiKeyConfig.getKeyValue());
                    }
                    break;
                case OAUTH2:
                    String token = getOAuthToken();
                    if (token != null) {
                        headers.setBearerAuth(token);
                    }
                    break;
                case NONE:
                default:
                    // 不添加认证
                    break;
            }

            return execution.execute(request, body);
        }

        private String getOAuthToken() {
            // TODO: 实现OAuth2 token获取逻辑
            // 这里可以集成OAuth2客户端或从缓存获取token
            return null;
        }
    }
}
