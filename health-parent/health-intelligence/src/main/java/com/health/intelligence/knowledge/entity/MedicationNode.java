package com.health.intelligence.knowledge.entity;

import lombok.Data;
import org.springframework.data.neo4j.core.schema.*;

import java.util.HashSet;
import java.util.Set;

/**
 * 药物节点 - 知识图谱中的药物实体
 */
@Data
@Node("Medication")
public class MedicationNode {

    @Id
    @GeneratedValue
    private Long id;

    /**
     * 药物编码
     */
    @Property(name = "code")
    private String code;

    /**
     * 药物名称（通用名）
     */
    @Property(name = "generic_name")
    private String genericName;

    /**
     * 商品名
     */
    @Property(name = "brand_name")
    private String brandName;

    /**
     * 药物类别
     */
    @Property(name = "category")
    private String category;

    /**
     * 剂型（片剂/胶囊/注射液等）
     */
    @Property(name = "dosage_form")
    private String dosageForm;

    /**
     * 药物描述
     */
    @Property(name = "description")
    private String description;

    /**
     * 适应症
     */
    @Property(name = "indications")
    private String indications;

    /**
     * 禁忌症
     */
    @Property(name = "contraindications")
    private String contraindications;

    /**
     * 常见副作用
     */
    @Property(name = "side_effects")
    private String sideEffects;

    /**
     * 用法用量
     */
    @Property(name = "dosage")
    private String dosage;

    /**
     * 注意事项
     */
    @Property(name = "precautions")
    private String precautions;

    /**
     * 是否处方药
     */
    @Property(name = "is_prescription")
    private Boolean isPrescription;

    /**
     * 治疗的疾病
     */
    @Relationship(type = "TREATS_DISEASE", direction = Relationship.Direction.OUTGOING)
    private Set<DiseaseNode> diseases = new HashSet<>();

    /**
     * 缓解的症状
     */
    @Relationship(type = "RELIEVES_SYMPTOM", direction = Relationship.Direction.OUTGOING)
    private Set<SymptomNode> symptoms = new HashSet<>();

    /**
     * 药物相互作用（与哪些药物有相互作用）
     */
    @Relationship(type = "INTERACTS_WITH", direction = Relationship.Direction.OUTGOING)
    private Set<MedicationNode> interactions = new HashSet<>();
}
