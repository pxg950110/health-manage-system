package com.health.test.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.test.config.TestConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;
import java.util.Map;

/**
 * HTTP客户端工具类
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class HttpClient {

    private final TestConfig testConfig;
    private final ObjectMapper objectMapper;

    private RestTemplate restTemplate;

    /**
     * 获取RestTemplate实例
     */
    private RestTemplate getRestTemplate() {
        if (restTemplate == null) {
            restTemplate = new RestTemplateBuilder()
                    .setConnectTimeout(Duration.ofMillis(testConfig.getTimeout()))
                    .setReadTimeout(Duration.ofMillis(testConfig.getTimeout()))
                    .build();
        }
        return restTemplate;
    }

    /**
     * 发送GET请求
     */
    public <T> HttpResponse<T> get(String url, Class<T> responseType) {
        return get(url, null, null, responseType);
    }

    /**
     * 发送GET请求(带Token)
     */
    public <T> HttpResponse<T> get(String url, String token, Class<T> responseType) {
        return get(url, token, null, responseType);
    }

    /**
     * 发送GET请求(带Token和参数)
     */
    public <T> HttpResponse<T> get(String url, String token, Map<String, String> params, Class<T> responseType) {
        if (params != null && !params.isEmpty()) {
            StringBuilder queryBuilder = new StringBuilder("?");
            params.forEach((key, value) -> queryBuilder.append(key).append("=").append(value).append("&"));
            url += queryBuilder.toString();
            url = url.substring(0, url.length() - 1); // 移除最后的&
        }

        HttpHeaders headers = createHeaders(token);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        log.info("GET请求: {}", url);
        ResponseEntity<String> response = getRestTemplate().exchange(
                url,
                HttpMethod.GET,
                entity,
                String.class
        );

        return parseResponse(response, responseType);
    }

    /**
     * 发送POST请求
     */
    public <T> HttpResponse<T> post(String url, Object body, Class<T> responseType) {
        return post(url, null, body, responseType);
    }

    /**
     * 发送POST请求(带Token)
     */
    public <T> HttpResponse<T> post(String url, String token, Object body, Class<T> responseType) {
        HttpHeaders headers = createHeaders(token);
        HttpEntity<Object> entity = new HttpEntity<>(body, headers);

        log.info("POST请求: {}", url);
        ResponseEntity<String> response = getRestTemplate().exchange(
                url,
                HttpMethod.POST,
                entity,
                String.class
        );

        return parseResponse(response, responseType);
    }

    /**
     * 发送PUT请求
     */
    public <T> HttpResponse<T> put(String url, String token, Object body, Class<T> responseType) {
        HttpHeaders headers = createHeaders(token);
        HttpEntity<Object> entity = new HttpEntity<>(body, headers);

        log.info("PUT请求: {}", url);
        ResponseEntity<String> response = getRestTemplate().exchange(
                url,
                HttpMethod.PUT,
                entity,
                String.class
        );

        return parseResponse(response, responseType);
    }

    /**
     * 发送DELETE请求
     */
    public <T> HttpResponse<T> delete(String url, String token, Class<T> responseType) {
        HttpHeaders headers = createHeaders(token);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        log.info("DELETE请求: {}", url);
        ResponseEntity<String> response = getRestTemplate().exchange(
                url,
                HttpMethod.DELETE,
                entity,
                String.class
        );

        return parseResponse(response, responseType);
    }

    /**
     * 发送PATCH请求
     */
    public <T> HttpResponse<T> patch(String url, String token, Object body, Class<T> responseType) {
        HttpHeaders headers = createHeaders(token);
        HttpEntity<Object> entity = new HttpEntity<>(body, headers);

        log.info("PATCH请求: {}", url);
        ResponseEntity<String> response = getRestTemplate().exchange(
                url,
                HttpMethod.PATCH,
                entity,
                String.class
        );

        return parseResponse(response, responseType);
    }

    /**
     * 发送POST请求(带自定义头)
     */
    public <T> HttpResponse<T> postWithHeaders(String url, Object body, Class<T> responseType, Map<String, String> customHeaders) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        if (customHeaders != null) {
            customHeaders.forEach(headers::add);
        }
        HttpEntity<Object> entity = new HttpEntity<>(body, headers);

        log.info("POST请求(带自定义头): {}", url);
        ResponseEntity<String> response = getRestTemplate().exchange(
                url,
                HttpMethod.POST,
                entity,
                String.class
        );

        return parseResponse(response, responseType);
    }

    /**
     * 创建请求头
     */
    private HttpHeaders createHeaders(String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        if (token != null && !token.isEmpty()) {
            headers.setBearerAuth(token);
        }
        return headers;
    }

    /**
     * 解析响应
     */
    private <T> HttpResponse<T> parseResponse(ResponseEntity<String> response, Class<T> responseType) {
        HttpResponse<T> httpResponse = new HttpResponse<>();
        httpResponse.setStatusCode(response.getStatusCode().value());
        httpResponse.setHeaders(response.getHeaders().toSingleValueMap());

        try {
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                if (responseType == String.class) {
                    httpResponse.setData((T) response.getBody());
                } else {
                    T data = objectMapper.readValue(response.getBody(), responseType);
                    httpResponse.setData(data);
                }
            }
            httpResponse.setRawBody(response.getBody());
        } catch (Exception e) {
            log.error("解析响应失败", e);
            httpResponse.setError(e.getMessage());
        }

        return httpResponse;
    }

    /**
     * HTTP响应封装类
     */
    @lombok.Data
    public static class HttpResponse<T> {
        private int statusCode;
        private Map<String, String> headers;
        private T data;
        private String rawBody;
        private String error;

        public boolean isSuccess() {
            return statusCode >= 200 && statusCode < 300;
        }

        public boolean isUnauthorized() {
            return statusCode == 401;
        }

        public boolean isBadRequest() {
            return statusCode == 400;
        }

        public boolean isNotFound() {
            return statusCode == 404;
        }
    }
}
