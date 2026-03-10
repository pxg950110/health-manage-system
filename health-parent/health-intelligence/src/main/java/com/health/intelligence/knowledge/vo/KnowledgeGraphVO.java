package com.health.intelligence.knowledge.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 知识图谱数据VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "知识图谱数据")
public class KnowledgeGraphVO {

    @Schema(description = "节点列表")
    private java.util.List<Node> nodes;

    @Schema(description = "关系列表")
    private java.util.List<Link> links;

    @Schema(description = "图统计数据")
    private GraphStats stats;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class Node {
        @Schema(description = "节点ID")
        private String id;

        @Schema(description = "节点标签")
        private String label;

        @Schema(description = "节点类型")
        private String type;

        @Schema(description = "节点属性")
        private Map<String, Object> properties;

        @Schema(description = "节点大小（用于可视化）")
        private Integer size;

        @Schema(description = "节点颜色（用于可视化）")
        private String color;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class Link {
        @Schema(description = "源节点ID")
        private String source;

        @Schema(description = "目标节点ID")
        private String target;

        @Schema(description = "关系类型")
        private String label;

        @Schema(description = "关系属性")
        private Map<String, Object> properties;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class GraphStats {
        @Schema(description = "总节点数")
        private Integer totalNodes;

        @Schema(description = "总关系数")
        private Integer totalLinks;

        @Schema(description = "各类型节点统计")
        private Map<String, Integer> nodeTypeStats;

        @Schema(description = "各类型关系统计")
        private Map<String, Integer> linkTypeStats;
    }
}
