package com.health.intelligence.knowledge.repository;

import com.health.intelligence.knowledge.entity.DiseaseNode;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 疾病节点Repository
 */
@Repository
public interface DiseaseNodeRepository extends Neo4jRepository<DiseaseNode, Long> {

    /**
     * 根据疾病编码查找
     */
    Optional<DiseaseNode> findByCode(String code);

    /**
     * 根据疾病名称模糊查询
     */
    List<DiseaseNode> findByNameContaining(String name);

    /**
     * 根据疾病类别查找
     */
    List<DiseaseNode> findByCategory(String category);

    /**
     * 查找慢性病
     */
    List<DiseaseNode> findByIsChronicTrue();

    /**
     * 查找传染病
     */
    List<DiseaseNode> findByIsInfectiousTrue();

    /**
     * 根据严重程度查找
     */
    List<DiseaseNode> findBySeverity(String severity);

    /**
     * 查找有特定症状的疾病
     */
    @Query("MATCH (d:Disease)-[:CAUSES_SYMPTOM]->(s:Symptom) WHERE s.name CONTAINS $symptomName RETURN DISTINCT d")
    List<DiseaseNode> findBySymptomName(@Param("symptomName") String symptomName);

    /**
     * 查找治疗特定疾病的药物
     */
    @Query("MATCH (d:Disease)-[:TREATED_BY]->(m:Medication) WHERE d.name CONTAINS $diseaseName RETURN m")
    List<?> findMedicationsForDisease(@Param("diseaseName") String diseaseName);

    /**
     * 查找诊断特定疾病需要的检查
     */
    @Query("MATCH (d:Disease)-[:REQUIRES_EXAMINATION]->(e:Examination) WHERE d.name CONTAINS $diseaseName RETURN e")
    List<?> findExaminationsForDisease(@Param("diseaseName") String diseaseName);

    /**
     * 查找相关疾病
     */
    @Query("MATCH (d1:Disease)-[:RELATED_TO]->(d2:Disease) WHERE d1.name CONTAINS $diseaseName RETURN d2")
    List<DiseaseNode> findRelatedDiseases(@Param("diseaseName") String diseaseName);

    /**
     * 根据症状组合推荐可能疾病
     */
    @Query("MATCH (d:Disease)-[:CAUSES_SYMPTOM]->(s:Symptom) " +
           "WHERE s.name IN $symptoms " +
           "WITH d, count(s) AS matchedSymptoms " +
           "RETURN d, matchedSymptoms " +
           "ORDER BY matchedSymptoms DESC " +
           "LIMIT 10")
    List<?> findPossibleDiseasesBySymptoms(@Param("symptoms") List<String> symptoms);
}
