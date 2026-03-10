package com.health.usercenter.management.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "AI检索结果")
public class AISearchResult {

    @Schema(description = "原始查询")
    private String originalQuery;

    @Schema(description = "解析后的查询意图")
    private QueryIntent intent;

    @Schema(description = "匹配的患者列表")
    private List<PatientMatchDTO> patients;

    @Schema(description = "总数")
    private Integer total;

    @Schema(description = "搜索耗时（毫秒）")
    private Long duration;

    @Schema(description = "是否有更多结果")
    private Boolean hasMore;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "查询意图")
    public static class QueryIntent {
        @Schema(description = "意图类型", example = "search_by_condition")
        private String type;

        @Schema(description = "提取的实体")
        private List<Entity> entities;

        @Schema(description = "条件列表")
        private List<Condition> conditions;

        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        @Schema(description = "提取的实体")
        public static class Entity {
            @Schema(description = "实体类型")
            private String type;

            @Schema(description = "实体值")
            private String value;

            @Schema(description = "置信度")
            private Double confidence;
        }

        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        @Schema(description = "查询条件")
        public static class Condition {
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
}

