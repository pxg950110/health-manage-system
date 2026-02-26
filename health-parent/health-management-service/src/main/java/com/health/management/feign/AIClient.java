package com.health.management.feign;

import com.health.management.dto.AISearchRequest;
import com.health.management.dto.AISearchResult;
import com.health.health.common.dto.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

/**
 * AI服务Feign客户端
 */
@FeignClient(name = "ai-service", url = "${ai.service.url:http://localhost:9105}")
public interface AIClient {

    /**
     * AI语义搜索患者
     */
    @PostMapping("/api/ai/search/patient")
    Result<AISearchResult> semanticSearchPatient(@RequestBody AISearchRequest request);

    /**
     * AI查询解析
     * 解析自然语言查询，提取意图和实体
     */
    @PostMapping("/api/ai/parse-query")
    Result<Map<String, Object>> parseQuery(@RequestBody Map<String, String> request);

    /**
     * 获取患者向量相似度
     */
    @PostMapping("/api/ai/similarity/patient")
    Result<Map<String, Object>> getPatientSimilarity(@RequestBody Map<String, Object> request);
}
