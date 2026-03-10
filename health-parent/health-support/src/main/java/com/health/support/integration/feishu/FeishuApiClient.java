package com.health.support.integration.feishu;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

/**
 * 飞书 API 客户端
 * 
 * 提供飞书开放平台 API 的封装
 */
@Slf4j
@Service
public class FeishuApiClient {

    @Value("${feishu.app-id:}")
    private String appId;

    @Value("${feishu.app-secret:}")
    private String appSecret;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    // 缓存的 tenant_access_token
    private String tenantAccessToken;
    private long tokenExpireTime;

    public FeishuApiClient(RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    /**
     * 获取 tenant_access_token
     */
    public String getTenantAccessToken() {
        // 检查缓存是否有效
        if (tenantAccessToken != null && System.currentTimeMillis() < tokenExpireTime) {
            return tenantAccessToken;
        }

        String url = "https://open.feishu.cn/open-apis/auth/v3/tenant_access_token/internal";

        Map<String, String> request = new HashMap<>();
        request.put("app_id", appId);
        request.put("app_secret", appSecret);

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, String>> entity = new HttpEntity<>(request, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);

            JsonNode root = objectMapper.readTree(response.getBody());
            
            if (root.has("code") && root.get("code").asInt() == 0) {
                tenantAccessToken = root.get("tenant_access_token").asText();
                int expire = root.get("expire").asInt();
                tokenExpireTime = System.currentTimeMillis() + (expire - 60) * 1000L; // 提前60秒过期
                log.info("获取飞书 tenant_access_token 成功，有效期: {}秒", expire);
                return tenantAccessToken;
            } else {
                log.error("获取飞书 tenant_access_token 失败: {}", response.getBody());
                throw new RuntimeException("获取飞书访问令牌失败");
            }
        } catch (Exception e) {
            log.error("调用飞书认证 API 失败", e);
            throw new RuntimeException("调用飞书认证 API 失败", e);
        }
    }

    /**
     * 获取多维表格记录列表
     * 
     * @param appToken 多维表格应用 token
     * @param tableId 表格 ID
     * @return 记录列表
     */
    public JsonNode getBitableRecords(String appToken, String tableId) {
        String url = String.format(
            "https://open.feishu.cn/open-apis/bitable/v1/apps/%s/tables/%s/records",
            appToken, tableId
        );

        try {
            HttpHeaders headers = createAuthHeaders();
            HttpEntity<Void> entity = new HttpEntity<>(headers);

            ResponseEntity<String> response = restTemplate.exchange(
                url, HttpMethod.GET, entity, String.class
            );

            JsonNode root = objectMapper.readTree(response.getBody());
            
            if (root.has("code") && root.get("code").asInt() == 0) {
                return root.get("data").get("items");
            } else {
                log.error("获取多维表格记录失败: {}", response.getBody());
                throw new RuntimeException("获取多维表格记录失败");
            }
        } catch (Exception e) {
            log.error("调用飞书多维表格 API 失败", e);
            throw new RuntimeException("调用飞书多维表格 API 失败", e);
        }
    }

    /**
     * 创建多维表格记录
     * 
     * @param appToken 多维表格应用 token
     * @param tableId 表格 ID
     * @param fields 字段值
     * @return 创建的记录
     */
    public JsonNode createBitableRecord(String appToken, String tableId, Map<String, Object> fields) {
        String url = String.format(
            "https://open.feishu.cn/open-apis/bitable/v1/apps/%s/tables/%s/records",
            appToken, tableId
        );

        try {
            HttpHeaders headers = createAuthHeaders();
            
            Map<String, Object> request = new HashMap<>();
            request.put("fields", fields);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(request, headers);

            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);

            JsonNode root = objectMapper.readTree(response.getBody());
            
            if (root.has("code") && root.get("code").asInt() == 0) {
                log.info("创建多维表格记录成功: appToken={}, tableId={}", appToken, tableId);
                return root.get("data").get("record");
            } else {
                log.error("创建多维表格记录失败: {}", response.getBody());
                throw new RuntimeException("创建多维表格记录失败");
            }
        } catch (Exception e) {
            log.error("调用飞书多维表格 API 失败", e);
            throw new RuntimeException("调用飞书多维表格 API 失败", e);
        }
    }

    /**
     * 更新多维表格记录
     * 
     * @param appToken 多维表格应用 token
     * @param tableId 表格 ID
     * @param recordId 记录 ID
     * @param fields 字段值
     * @return 更新后的记录
     */
    public JsonNode updateBitableRecord(String appToken, String tableId, String recordId, Map<String, Object> fields) {
        String url = String.format(
            "https://open.feishu.cn/open-apis/bitable/v1/apps/%s/tables/%s/records/%s",
            appToken, tableId, recordId
        );

        try {
            HttpHeaders headers = createAuthHeaders();
            
            Map<String, Object> request = new HashMap<>();
            request.put("fields", fields);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(request, headers);

            ResponseEntity<String> response = restTemplate.exchange(
                url, HttpMethod.PUT, entity, String.class
            );

            JsonNode root = objectMapper.readTree(response.getBody());
            
            if (root.has("code") && root.get("code").asInt() == 0) {
                log.info("更新多维表格记录成功: recordId={}", recordId);
                return root.get("data").get("record");
            } else {
                log.error("更新多维表格记录失败: {}", response.getBody());
                throw new RuntimeException("更新多维表格记录失败");
            }
        } catch (Exception e) {
            log.error("调用飞书多维表格 API 失败", e);
            throw new RuntimeException("调用飞书多维表格 API 失败", e);
        }
    }

    /**
     * 删除多维表格记录
     * 
     * @param appToken 多维表格应用 token
     * @param tableId 表格 ID
     * @param recordId 记录 ID
     * @return 是否成功
     */
    public boolean deleteBitableRecord(String appToken, String tableId, String recordId) {
        String url = String.format(
            "https://open.feishu.cn/open-apis/bitable/v1/apps/%s/tables/%s/records/%s",
            appToken, tableId, recordId
        );

        try {
            HttpHeaders headers = createAuthHeaders();
            HttpEntity<Void> entity = new HttpEntity<>(headers);

            ResponseEntity<String> response = restTemplate.exchange(
                url, HttpMethod.DELETE, entity, String.class
            );

            JsonNode root = objectMapper.readTree(response.getBody());
            
            if (root.has("code") && root.get("code").asInt() == 0) {
                log.info("删除多维表格记录成功: recordId={}", recordId);
                return true;
            } else {
                log.error("删除多维表格记录失败: {}", response.getBody());
                return false;
            }
        } catch (Exception e) {
            log.error("调用飞书多维表格 API 失败", e);
            return false;
        }
    }

    /**
     * 创建认证请求头
     */
    private HttpHeaders createAuthHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(getTenantAccessToken());
        return headers;
    }
}
