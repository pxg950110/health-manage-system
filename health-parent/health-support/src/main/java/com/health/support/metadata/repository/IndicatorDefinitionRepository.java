package com.health.support.metadata.repository;

import com.health.support.metadata.entity.IndicatorDefinition;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 指标定义 Repository
 */
@Repository
public interface IndicatorDefinitionRepository extends JpaRepository<IndicatorDefinition, Long> {

    /**
     * 根据指标编码查找
     */
    Optional<IndicatorDefinition> findByIndicatorCode(String indicatorCode);

    /**
     * 根据专病ID查找指标
     */
    List<IndicatorDefinition> findByDiseaseId(Long diseaseId);

    /**
     * 根据指标类型查找
     */
    List<IndicatorDefinition> findByIndicatorType(String indicatorType);

    /**
     * 根据专病ID和指标类型查找
     */
    List<IndicatorDefinition> findByDiseaseIdAndIndicatorType(Long diseaseId, String indicatorType);

    /**
     * 根据分类查找指标
     */
    List<IndicatorDefinition> findByCategory(String category);

    /**
     * 根据名称模糊查询
     */
    List<IndicatorDefinition> findByIndicatorNameContaining(String keyword);
}
