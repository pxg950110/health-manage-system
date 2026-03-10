package com.health.usercenter.management.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "AI检索请求")
public class AISearchRequest {

    @NotBlank(message = "搜索内容不能为空")
    @Schema(description = "搜索关键词或自然语言描述", example = "查找有高血压的老年患者")
    private String query;

    @Schema(description = "搜索类型", example = "semantic", allowableValues = {"semantic", "keyword", "hybrid"})
    private String searchType = "hybrid";

    @Schema(description = "每页数量", example = "10")
    private Integer size = 10;

    @Schema(description = "是否返回详细信息", example = "false")
    private Boolean includeDetails = false;
}

