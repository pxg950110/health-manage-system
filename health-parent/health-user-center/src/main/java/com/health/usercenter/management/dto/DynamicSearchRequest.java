package com.health.usercenter.management.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 动态搜索请求 - 支持任意字段组合查询
 */
@Data
@Schema(description = "动态搜索请求")
public class DynamicSearchRequest {

    @Schema(description = "页码", defaultValue = "0")
    private Integer page = 0;

    @Schema(description = "每页数量", defaultValue = "10")
    private Integer size = 10;

    @Schema(description = "排序字段", defaultValue = "createdAt")
    private String sortBy = "createdAt";

    @Schema(description = "排序方向 (asc/desc)", defaultValue = "desc")
    private String sortDir = "desc";

    @Schema(description = "搜索条件列表")
    private List<SearchCondition> conditions;

    /**
     * 搜索条件
     */
    @Data
    @Schema(description = "搜索条件")
    public static class SearchCondition {

        @Schema(description = "字段名", example = "gender")
        private String field;

        @Schema(description = "操作符 (=, !=, >, >=, <, <=, like, in, between, isNull, isNotNull)", example = "=")
        private String operator;

        @Schema(description = "字段值 (字符串、数字或数组)", example = "female")
        private Object value;

        @Schema(description = "逻辑连接符 (AND/OR)", example = "AND")
        private String logic = "AND";

        @Schema(description = "表别名 (用于多表查询)", example = "p")
        private String tableAlias = "p";
    }

    /**
     * 连接器 - 用于连接多个条件组
     */
    @Data
    @Schema(description = "条件组")
    public static class ConditionGroup {

        @Schema(description = "组内逻辑连接符 (AND/OR)")
        private String logic = "AND";

        @Schema(description = "条件列表")
        private List<SearchCondition> conditions;
    }
}

