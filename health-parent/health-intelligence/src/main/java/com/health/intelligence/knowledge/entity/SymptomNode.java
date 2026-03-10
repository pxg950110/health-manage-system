package com.health.intelligence.knowledge.entity;

import lombok.Data;
import org.springframework.data.neo4j.core.schema.*;

import java.util.HashSet;
import java.util.Set;

/**
 * 症状节点 - 知识图谱中的症状实体
 */
@Data
@Node("Symptom")
public class SymptomNode {

    @Id
    @GeneratedValue
    private Long id;

    /**
     * 症状编码
     */
    @Property(name = "code")
    private String code;

    /**
     * 症状名称
     */
    @Property(name = "name")
    private String name;

    /**
     * 症状类别（全身性/局部性/特异性等）
     */
    @Property(name = "category")
    private String category;

    /**
     * 症状描述
     */
    @Property(name = "description")
    private String description;

    /**
     * 严重程度
     */
    @Property(name = "severity")
    private String severity;

    /**
     * 持续时间类型（急性/慢性/间歇性）
     */
    @Property(name = "duration_type")
    private String durationType;

    /**
     * 部位（头部/胸部/腹部等）
     */
    @Property(name = "body_part")
    private String bodyPart;

    /**
     * 可能的疾病
     */
    @Relationship(type = "SYMPTOM_OF", direction = Relationship.Direction.OUTGOING)
    private Set<DiseaseNode> diseases = new HashSet<>();

    /**
     * 相关症状（常伴随出现的症状）
     */
    @Relationship(type = "RELATED_TO", direction = Relationship.Direction.OUTGOING)
    private Set<SymptomNode> relatedSymptoms = new HashSet<>();
}
