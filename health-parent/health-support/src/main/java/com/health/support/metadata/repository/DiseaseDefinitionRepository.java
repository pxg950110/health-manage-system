package com.health.support.metadata.repository;

import com.health.support.metadata.entity.DiseaseDefinition;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 专病定义 Repository
 */
@Repository
public interface DiseaseDefinitionRepository extends JpaRepository<DiseaseDefinition, Long> {

    /**
     * 根据专病编码查找
     */
    Optional<DiseaseDefinition> findByDiseaseCode(String diseaseCode);

    /**
     * 根据状态查找
     */
    List<DiseaseDefinition> findByStatus(String status);

    /**
     * 根据分类查找
     */
    List<DiseaseDefinition> findByCategory(String category);

    /**
     * 根据名称模糊查询
     */
    List<DiseaseDefinition> findByDiseaseNameContaining(String keyword);

    /**
     * 根据ICD-10编码查找
     */
    @Query("SELECT d FROM DiseaseDefinition d WHERE d.icd10Codes LIKE %:icdCode%")
    List<DiseaseDefinition> findByIcd10Code(@Param("icdCode") String icdCode);

    /**
     * 查询活跃的专病定义
     */
    @Query("SELECT d FROM DiseaseDefinition d WHERE d.status = 'active' ORDER BY d.diseaseName")
    List<DiseaseDefinition> findActiveDiseases();
}
