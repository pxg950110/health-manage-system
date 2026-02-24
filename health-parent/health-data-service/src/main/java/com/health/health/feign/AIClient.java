package com.health.health.feign;

import com.health.health.common.dto.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

/**
 * AI服务Feign客户端
 */
@FeignClient(name = "ai-service", url = "${ai.service.url:http://ai-service:8085}")
public interface AIClient {

    /**
     * 风险评估
     */
    @PostMapping("/api/ai/analyze/risk")
    Result<Map<String, Object>> analyzeRisk(@RequestBody Map<String, Object> request);

    /**
     * 诊断建议
     */
    @PostMapping("/api/ai/analyze/diagnosis")
    Result<Map<String, Object>> analyzeDiagnosis(@RequestBody Map<String, Object> request);

    /**
     * 问卷分析
     */
    @PostMapping("/api/ai/analyze/questionnaire")
    Result<Map<String, Object>> analyzeQuestionnaire(@RequestBody Map<String, Object> request);
}

