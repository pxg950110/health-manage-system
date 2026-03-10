package com.health.usercenter.management.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.usercenter.management.dto.AIParseResponse;
import com.health.usercenter.management.dto.ChatMessage;
import com.health.usercenter.management.dto.AISearchResult;
import com.health.usercenter.management.entity.AIUsageLog;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * AI服务调用
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AIService {

    private final RestTemplate restTemplate;
    private final AIUsageLogService logService;
    private final ObjectMapper objectMapper;

    @Value("${ai.service.url:http://localhost:8085}")
    private String aiServiceUrl;

    @Value("${ai.service.model:glm-4-flash}")
    private String defaultModel;

    /**
     * 调用AI服务解析自然语言查询
     *
     * @param query 自然语言查询
     * @return 解析结果
     */
    public AIParseResponse parseSearchQuery(String query) {
        return parseSearchQuery(query, null, null, null, null);
    }

    /**
     * 调用AI服务解析自然语言查询（带日志记录）
     *
     * @param query 自然语言查询
     * @param userId 用户ID
     * @param sessionId 会话ID
     * @return 解析结果
     */
    public AIParseResponse parseSearchQuery(String query, Long userId, String sessionId) {
        return parseSearchQuery(query, userId, sessionId, null, null);
    }

    /**
     * 调用AI服务解析自然语言查询（支持连续对话）
     *
     * @param query 自然语言查询
     * @param userId 用户ID
     * @param sessionId 会话ID
     * @param conversationHistory 对话历史
     * @return 解析结果
     */
    public AIParseResponse parseSearchQuery(String query, Long userId, String sessionId,
                                           List<ChatMessage> conversationHistory) {
        return parseSearchQuery(query, userId, sessionId, conversationHistory, null);
    }

    /**
     * 调用AI服务解析自然语言查询（完整版，支持连续对话和已有条件）
     *
     * @param query 自然语言查询
     * @param userId 用户ID
     * @param sessionId 会话ID
     * @param conversationHistory 对话历史
     * @param existingConditions 已有的搜索条件
     * @return 解析结果
     */
    public AIParseResponse parseSearchQuery(String query, Long userId, String sessionId,
                                           List<ChatMessage> conversationHistory,
                                           List<AISearchResult.QueryIntent.Condition> existingConditions) {
        long startTime = System.currentTimeMillis();

        try {
            String url = aiServiceUrl + "/api/smart-search/parse";

            log.info("调用AI服务解析查询: {}, 会话: {}, 历史消息数: {}, 已有条件数: {}",
                    query, sessionId,
                    conversationHistory != null ? conversationHistory.size() : 0,
                    existingConditions != null ? existingConditions.size() : 0);

            // 创建请求体
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("query", query);

            // 添加对话历史
            if (conversationHistory != null && !conversationHistory.isEmpty()) {
                requestBody.put("conversation_history", conversationHistory);
            }

            // 添加已有条件
            if (existingConditions != null && !existingConditions.isEmpty()) {
                requestBody.put("existing_conditions", existingConditions);
            }

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);

            AIParseResponse response = restTemplate.postForObject(
                    url,
                    request,
                    AIParseResponse.class
            );

            long duration = System.currentTimeMillis() - startTime;

            if (response != null) {
                log.info("AI解析成功: 条件数={}, 置信度={}",
                        response.getConditions() != null ? response.getConditions().size() : 0,
                        response.getConfidence());

                // 记录成功的使用日志
                String responseContent = objectMapper.writeValueAsString(response);
                logService.logSuccess(
                        "parse_search",
                        query,
                        responseContent,
                        defaultModel,
                        estimateTokens(query, responseContent),
                        duration,
                        userId,
                        sessionId
                );
            } else {
                log.warn("AI服务返回空响应");
                logService.logFailure("parse_search", query, "AI服务返回空响应", duration, userId, sessionId);
            }

            return response;

        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            log.error("调用AI服务失败: {}", e.getMessage(), e);

            // 记录失败的使用日志
            logService.logFailure("parse_search", query, e.getMessage(), duration, userId, sessionId);

            // 返回空响应而不是抛出异常，允许降级到本地解析
            return null;
        }
    }

    /**
     * 估算token使用量
     */
    private Integer estimateTokens(String input, String output) {
        // 简单估算：中文字符约1.5 tokens，英文单词约1 token
        int inputTokens = (int) (input.length() * 1.5);
        int outputTokens = (int) (output.length() * 1.5);
        return inputTokens + outputTokens;
    }

    /**
     * 检查AI服务是否可用
     */
    public boolean isAvailable() {
        try {
            String url = aiServiceUrl + "/health";
            Map<String, Object> response = restTemplate.getForObject(url, Map.class);
            return response != null && "running".equals(response.get("status"));
        } catch (Exception e) {
            log.debug("AI服务不可用: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 获取AI使用统计
     */
    public AIUsageLogService.UsageStatistics getStatistics(Long userId) {
        return logService.getStatistics(userId);
    }
}

