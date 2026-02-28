package com.health.config.dto;

import lombok.Data;
import java.io.Serializable;

/**
 * AI模型参数DTO
 */
@Data
public class AiModelParamsDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private Long modelId;
    private String apiEndpoint;
    private String apiKey;
    private String parameters;
    private Integer timeout;
    private Integer retryCount;
    private Integer retryDelay;
    private Integer rateLimit;
}
