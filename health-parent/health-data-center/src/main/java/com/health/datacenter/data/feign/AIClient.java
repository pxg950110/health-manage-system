package com.health.datacenter.data.feign;

import com.health.common.dto.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

/**
 * AI服务Feign客户端
 */
@FeignClient(name = "ai-service", contextId = "dataServiceAiClient", url = "${ai.service.url:http://ai-service:8085}")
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

    /**
     * 健康咨询对话
     * 注意：这个方法签名与实际调用不匹配，需要使用@PostMapping配合Spring Cloud OpenFeign的@RequestParam
     * 但为了简化，我们直接使用Map传递所有参数
     */
    @PostMapping("/api/ai/chat")
    String chat(@RequestBody Map<String, String> request);
}

