package com.health.config.dto;

import lombok.Data;
import java.io.Serializable;

/**
 * AI模型DTO
 */
@Data
public class AiModelDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String modelName;
    private String modelCode;
    private String modelType;
    private String provider;
    private String modelVersion;
    private String description;
    private String status;
    private String configVersion;

    /**
     * 模型参数
     */
    private AiModelParamsDTO params;

    /**
     * System Prompt
     */
    private String systemPrompt;

    /**
     * User Prompt模板
     */
    private String userPromptTemplate;
}
