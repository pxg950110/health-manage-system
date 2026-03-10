package com.health.intelligence.knowledge.repository;

import com.health.intelligence.knowledge.entity.ExaminationNode;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 检查节点Repository
 */
@Repository
public interface ExaminationNodeRepository extends Neo4jRepository<ExaminationNode, Long> {

    /**
     * 根据检查编码查找
     */
    Optional<ExaminationNode> findByCode(String code);

    /**
     * 根据检查名称模糊查询
     */
    List<ExaminationNode> findByNameContaining(String name);

    /**
     * 根据检查类别查找
     */
    List<ExaminationNode> findByCategory(String category);

    /**
     * 根据检查类型查找
     */
    List<ExaminationNode> findByType(String type);

    /**
     * 查找诊断特定疾病的检查
     */
    @Query("MATCH (e:Examination)-[:DIAGNOSES_DISEASE]->(d:Disease) WHERE d.name CONTAINS $diseaseName RETURN e")
    List<ExaminationNode> findExaminationsForDisease(@Param("diseaseName") String diseaseName);

    /**
     * 查找检测特定指标的检查
     */
    @Query("MATCH (e:Examination)-[:MEASURES_INDICATOR]->(i:Indicator) WHERE i.name CONTAINS $indicatorName RETURN e")
    List<ExaminationNode> findExaminationsForIndicator(@Param("indicatorName") String indicatorName);

    /**
     * 搜索检查（名称或描述）
     */
    @Query("MATCH (e:Examination) WHERE e.name CONTAINS $keyword OR e.description CONTAINS $keyword RETURN e")
    List<ExaminationNode> searchExaminations(@Param("keyword") String keyword);
}
