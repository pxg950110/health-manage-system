package com.health.intelligence.knowledge.repository;

import com.health.intelligence.knowledge.entity.IndicatorNode;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 指标节点Repository
 */
@Repository
public interface IndicatorNodeRepository extends Neo4jRepository<IndicatorNode, Long> {

    /**
     * 根据指标编码查找
     */
    Optional<IndicatorNode> findByCode(String code);

    /**
     * 根据指标名称模糊查询
     */
    List<IndicatorNode> findByNameContaining(String name);

    /**
     * 根据指标类别查找
     */
    List<IndicatorNode> findByCategory(String category);

    /**
     * 根据单位查找
     */
    List<IndicatorNode> findByUnit(String unit);

    /**
     * 查找检测特定指标的检查
     */
    @Query("MATCH (e:Examination)-[:MEASURES_INDICATOR]->(i:Indicator) WHERE i.name CONTAINS $indicatorName RETURN e")
    List<?> findExaminationsForIndicator(@Param("indicatorName") String indicatorName);

    /**
     * 搜索指标（中文名称或英文名称）
     */
    @Query("MATCH (i:Indicator) WHERE i.name CONTAINS $keyword OR i.english_name CONTAINS $keyword RETURN i")
    List<IndicatorNode> searchIndicators(@Param("keyword") String keyword);
}
