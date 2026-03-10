package com.health.usercenter.management.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * AI服务解析查询响应
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "AI解析查询响应")
public class AIParseResponse {

    @Schema(description = "原始查询")
    private String originalQuery;

    @Schema(description = "意图类型")
    private String intent;

    @Schema(description = "解析的条件列表")
    private List<SearchCondition> conditions;

    @Schema(description = "识别的实体")
    private List<Map<String, Object>> entities;

    @Schema(description = "置信度")
    private Double confidence;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "搜索条件")
    public static class SearchCondition {

        @Schema(description = "字段名")
        private String field;

        @Schema(description = "操作符")
        private String operator;

        @Schema(description = "值")
        private String value;

        @Schema(description = "显示文本")
        private String displayText;
    }
}

