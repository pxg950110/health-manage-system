package com.health.intelligence.knowledge.entity;

import lombok.Data;
import org.springframework.data.neo4j.core.schema.*;

import java.util.HashSet;
import java.util.Set;

/**
 * 检查节点 - 知识图谱中的医学检查实体
 */
@Data
@Node("Examination")
public class ExaminationNode {

    @Id
    @GeneratedValue
    private Long id;

    /**
     * 检查编码
     */
    @Property(name = "code")
    private String code;

    /**
     * 检查名称
     */
    @Property(name = "name")
    private String name;

    /**
     * 检查类别（实验室检查/影像学检查/功能检查等）
     */
    @Property(name = "category")
    private String category;

    /**
     * 检查类型
     */
    @Property(name = "type")
    private String type;

    /**
     * 检查描述
     */
    @Property(name = "description")
    private String description;

    /**
     * 检查目的
     */
    @Property(name = "purpose")
    private String purpose;

    /**
     * 检查方法
     */
    @Property(name = "method")
    private String method;

    /**
     * 正常参考范围
     */
    @Property(name = "normal_range")
    private String normalRange;

    /**
     * 注意事项
     */
    @Property(name = "precautions")
    private String precautions;

    /**
     * 检查费用（参考）
     */
    @Property(name = "cost")
    private Double cost;

    /**
     * 检查耗时（分钟）
     */
    @Property(name = "duration")
    private Integer duration;

    /**
     * 相关疾病（用于诊断这些疾病）
     */
    @Relationship(type = "DIAGNOSES_DISEASE", direction = Relationship.Direction.OUTGOING)
    private Set<DiseaseNode> diseases = new HashSet<>();

    /**
     * 检测的指标
     */
    @Relationship(type = "MEASURES_INDICATOR", direction = Relationship.Direction.OUTGOING)
    private Set<IndicatorNode> indicators = new HashSet<>();
}
