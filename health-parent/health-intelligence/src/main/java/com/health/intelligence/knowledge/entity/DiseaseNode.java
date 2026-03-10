package com.health.intelligence.knowledge.entity;

import lombok.Data;
import org.springframework.data.neo4j.core.schema.*;

import java.util.HashSet;
import java.util.Set;

/**
 * 疾病节点 - 知识图谱中的疾病实体
 */
@Data
@Node("Disease")
public class DiseaseNode {

    @Id
    @GeneratedValue
    private Long id;

    /**
     * 疾病编码（ICD-10）
     */
    @Property(name = "code")
    private String code;

    /**
     * 疾病名称
     */
    @Property(name = "name")
    private String name;

    /**
     * 疾病类别
     */
    @Property(name = "category")
    private String category;

    /**
     * 疾病描述
     */
    @Property(name = "description")
    private String description;

    /**
     * 严重程度
     */
    @Property(name = "severity")
    private String severity;

    /**
     * 是否慢性病
     */
    @Property(name = "is_chronic")
    private Boolean isChronic;

    /**
     * 是否传染病
     */
    @Property(name = "is_infectious")
    private Boolean isInfectious;

    /**
     * 常见症状
     */
    @Property(name = "common_symptoms")
    private String commonSymptoms;

    /**
     * 治疗方案
     */
    @Property(name = "treatment")
    private String treatment;

    /**
     * 预防措施
     */
    @Property(name = "prevention")
    private String prevention;

    /**
     * 并发症风险
     */
    @Property(name = "complications")
    private String complications;

    /**
     * 关联的症状
     */
    @Relationship(type = "CAUSES_SYMPTOM", direction = Relationship.Direction.OUTGOING)
    private Set<SymptomNode> symptoms = new HashSet<>();

    /**
     * 推荐的药物
     */
    @Relationship(type = "TREATED_BY", direction = Relationship.Direction.OUTGOING)
    private Set<MedicationNode> medications = new HashSet<>();

    /**
     * 需要的检查
     */
    @Relationship(type = "REQUIRES_EXAMINATION", direction = Relationship.Direction.OUTGOING)
    private Set<ExaminationNode> examinations = new HashSet<>();

    /**
     * 相关疾病（并发症、关联疾病等）
     */
    @Relationship(type = "RELATED_TO", direction = Relationship.Direction.OUTGOING)
    private Set<DiseaseNode> relatedDiseases = new HashSet<>();
}
