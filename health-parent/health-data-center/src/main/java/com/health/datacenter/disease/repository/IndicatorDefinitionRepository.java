package com.health.datacenter.disease.repository;

import com.health.datacenter.disease.entity.IndicatorDefinition;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 指标定义Repository
 */
@Repository
public interface IndicatorDefinitionRepository extends JpaRepository<IndicatorDefinition, Long> {

    Optional<IndicatorDefinition> findByIndicatorCode(String indicatorCode);

    List<IndicatorDefinition> findByDiseaseId(Long diseaseId);

    List<IndicatorDefinition> findByDiseaseIdAndStatus(Long diseaseId, String status);

    List<IndicatorDefinition> findByIndicatorType(String indicatorType);

    List<IndicatorDefinition> findByCategory(String category);

    Page<IndicatorDefinition> findByDiseaseId(Long diseaseId, Pageable pageable);

    boolean existsByIndicatorCode(String indicatorCode);

    @Query("SELECT i FROM IndicatorDefinition i WHERE i.diseaseId = :diseaseId AND i.status = 'active' ORDER BY i.sortOrder")
    List<IndicatorDefinition> findActiveByDiseaseId(@Param("diseaseId") Long diseaseId);

    @Query("SELECT i FROM IndicatorDefinition i WHERE i.indicatorType = :type AND i.status = 'active'")
    List<IndicatorDefinition> findActiveByType(@Param("type") String type);

    @Query("SELECT i.indicatorType, COUNT(i) FROM IndicatorDefinition i WHERE i.diseaseId = :diseaseId GROUP BY i.indicatorType")
    List<Object[]> countGroupByType(@Param("diseaseId") Long diseaseId);

    @Query("SELECT i.category, COUNT(i) FROM IndicatorDefinition i WHERE i.diseaseId = :diseaseId GROUP BY i.category")
    List<Object[]> countGroupByCategory(@Param("diseaseId") Long diseaseId);

    @Query("SELECT i FROM IndicatorDefinition i WHERE i.diseaseId = :diseaseId AND i.collectionFrequency = :frequency AND i.status = 'active'")
    List<IndicatorDefinition> findByDiseaseIdAndFrequency(@Param("diseaseId") Long diseaseId, @Param("frequency") String frequency);
}
