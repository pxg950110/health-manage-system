package com.health.intelligence.knowledge.repository;

import com.health.intelligence.knowledge.entity.MedicationNode;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 药物节点Repository
 */
@Repository
public interface MedicationNodeRepository extends Neo4jRepository<MedicationNode, Long> {

    /**
     * 根据药物编码查找
     */
    Optional<MedicationNode> findByCode(String code);

    /**
     * 根据通用名模糊查询
     */
    List<MedicationNode> findByGenericNameContaining(String genericName);

    /**
     * 根据商品名模糊查询
     */
    List<MedicationNode> findByBrandNameContaining(String brandName);

    /**
     * 根据药物类别查找
     */
    List<MedicationNode> findByCategory(String category);

    /**
     * 查找处方药
     */
    List<MedicationNode> findByIsPrescriptionTrue();

    /**
     * 查找非处方药
     */
    List<MedicationNode> findByIsPrescriptionFalse();

    /**
     * 查找治疗特定疾病的药物
     */
    @Query("MATCH (m:Medication)-[:TREATS_DISEASE]->(d:Disease) WHERE d.name CONTAINS $diseaseName RETURN m")
    List<MedicationNode> findMedicationsForDisease(@Param("diseaseName") String diseaseName);

    /**
     * 查找缓解特定症状的药物
     */
    @Query("MATCH (m:Medication)-[:RELIEVES_SYMPTOM]->(s:Symptom) WHERE s.name CONTAINS $symptomName RETURN m")
    List<MedicationNode> findMedicationsForSymptom(@Param("symptomName") String symptomName);

    /**
     * 查找药物的相互作用
     */
    @Query("MATCH (m1:Medication)-[:INTERACTS_WITH]->(m2:Medication) WHERE m1.generic_name CONTAINS $medicationName RETURN m2")
    List<MedicationNode> findInteractions(@Param("medicationName") String medicationName);

    /**
     * 查找药物可治疗的疾病
     */
    @Query("MATCH (m:Medication)-[:TREATS_DISEASE]->(d:Disease) WHERE m.generic_name CONTAINS $medicationName RETURN d")
    List<?> findDiseasesTreatedBy(@Param("medicationName") String medicationName);

    /**
     * 搜索药物（通用名或商品名）
     */
    @Query("MATCH (m:Medication) WHERE m.generic_name CONTAINS $keyword OR m.brand_name CONTAINS $keyword RETURN m")
    List<MedicationNode> searchMedications(@Param("keyword") String keyword);
}
