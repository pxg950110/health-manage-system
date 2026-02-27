package com.health.config.dto;

import lombok.Data;
import java.util.List;

/**
 * 批量测试请求DTO
 */
@Data
public class BatchTestRequest {
    /**
     * 模型ID
     */
    private Long modelId;

    /**
     * 测试用例列表
     */
    private List<TestCase> testCases;

    /**
     * 是否并行执行
     */
    private Boolean parallel = true;

    /**
     * 最大并发数
     */
    private Integer maxConcurrency = 5;
}
