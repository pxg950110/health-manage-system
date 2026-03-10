package com.health.intelligence.knowledge.entity;

import lombok.Data;
import org.springframework.data.neo4j.core.schema.*;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * 患者节点 - 知识图谱中的患者实体
 */
@Data
@Node("Patient")
public class PatientNode {

    @Id
    @GeneratedValue
    private Long id;

    /**
     * 患者ID（与主系统的患者ID关联）
     */
    @Property(name = "patient_id")
    private Long patientId;

    /**
     * 患者姓名
     */
    @Property(name = "name")
    private String name;

    /**
     * 年龄
     */
    @Property(name = "age")
    private Integer age;

    /**
     * 性别
     */
    @Property(name = "gender")
    private String gender;

    /**
     * 血型
     */
    @Property(name = "blood_type")
    private String bloodType;

    /**
     * 过敏史
     */
    @Property(name = "allergies")
    private String allergies;

    /**
     * 家族病史
     */
    @Property(name = "family_history")
    private String familyHistory;

    /**
     * 创建时间
     */
    @Property(name = "created_at")
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @Property(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * 关联的疾病
     */
    @Relationship(type = "HAS_DISEASE", direction = Relationship.Direction.OUTGOING)
    private Set<DiseaseNode> diseases = new HashSet<>();

    /**
     * 服用的药物
     */
    @Relationship(type = "TAKES_MEDICATION", direction = Relationship.Direction.OUTGOING)
    private Set<MedicationNode> medications = new HashSet<>();

    /**
     * 出现的症状
     */
    @Relationship(type = "HAS_SYMPTOM", direction = Relationship.Direction.OUTGOING)
    private Set<SymptomNode> symptoms = new HashSet<>();

    /**
     * 做过的检查
     */
    @Relationship(type = "UNDERWENT_EXAMINATION", direction = Relationship.Direction.OUTGOING)
    private Set<ExaminationNode> examinations = new HashSet<>();
}
