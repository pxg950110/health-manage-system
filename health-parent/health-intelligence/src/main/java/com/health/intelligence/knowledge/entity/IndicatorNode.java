package com.health.intelligence.knowledge.entity;

import lombok.Data;
import org.springframework.data.neo4j.core.schema.*;

import java.util.HashSet;
import java.util.Set;

/**
 * 指标节点 - 健康指标实体
 */
@Data
@Node("Indicator")
public class IndicatorNode {

    @Id
    @GeneratedValue
    private Long id;

    /**
     * 指标编码
     */
    @Property(name = "code")
    private String code;

    /**
     * 指标名称（中文）
     */
    @Property(name = "name")
    private String name;

    /**
     * 指标英文名称
     */
    @Property(name = "english_name")
    private String englishName;

    /**
     * 指标类别
     */
    @Property(name = "category")
    private String category;

    /**
     * 指标单位
     */
    @Property(name = "unit")
    private String unit;

    /**
     * 正常参考范围
     */
    @Property(name = "normal_range")
    private String normalRange;

    /**
     * 最小正常值
     */
    @Property(name = "min_normal")
    private Double minNormal;

    /**
     * 最大正常值
     */
    @Property(name = "max_normal")
    private Double maxNormal;

    /**
     * 指标描述
     */
    @Property(name = "description")
    private String description;

    /**
     * 临床意义
     */
    @Property(name = "clinical_significance")
    private String clinicalSignificance;

    /**
     * 异常升高的可能原因
     */
    @Property(name = "high_causes")
    private String highCauses;

    /**
     * 异常降低的可能原因
     */
    @Property(name = "low_causes")
    private String lowCauses;

    /**
     * 检测此指标的检查
     */
    @Relationship(type = "MEASURED_BY", direction = Relationship.Direction.INCOMING)
    private Set<ExaminationNode> examinations = new HashSet<>();
}
