package com.health.datacenter.questionnaire.feign;

import com.health.common.dto.Result;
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
     * 问卷分析
     */
    @PostMapping("/api/ai/analyze/questionnaire")
    Result<Map<String, Object>> analyzeQuestionnaire(@RequestBody Map<String, Object> request);
}
