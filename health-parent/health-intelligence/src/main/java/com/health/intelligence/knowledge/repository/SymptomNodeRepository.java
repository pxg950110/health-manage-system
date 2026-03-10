package com.health.intelligence.knowledge.repository;

import com.health.intelligence.knowledge.entity.SymptomNode;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 症状节点Repository
 */
@Repository
public interface SymptomNodeRepository extends Neo4jRepository<SymptomNode, Long> {

    /**
     * 根据症状编码查找
     */
    Optional<SymptomNode> findByCode(String code);

    /**
     * 根据症状名称模糊查询
     */
    List<SymptomNode> findByNameContaining(String name);

    /**
     * 根据症状类别查找
     */
    List<SymptomNode> findByCategory(String category);

    /**
     * 根据身体部位查找症状
     */
    List<SymptomNode> findByBodyPart(String bodyPart);

    /**
     * 根据严重程度查找症状
     */
    List<SymptomNode> findBySeverity(String severity);

    /**
     * 查找特定疾病引起的症状
     */
    @Query("MATCH (d:Disease)-[:CAUSES_SYMPTOM]->(s:Symptom) WHERE d.name CONTAINS $diseaseName RETURN s")
    List<SymptomNode> findByDiseaseName(@Param("diseaseName") String diseaseName);

    /**
     * 查找相关症状（常伴随出现）
     */
    @Query("MATCH (s1:Symptom)-[:RELATED_TO]->(s2:Symptom) WHERE s1.name CONTAINS $symptomName RETURN s2")
    List<SymptomNode> findRelatedSymptoms(@Param("symptomName") String symptomName);

    /**
     * 搜索症状（名称或描述）
     */
    @Query("MATCH (s:Symptom) WHERE s.name CONTAINS $keyword OR s.description CONTAINS $keyword RETURN s")
    List<SymptomNode> searchSymptoms(@Param("keyword") String keyword);
}
