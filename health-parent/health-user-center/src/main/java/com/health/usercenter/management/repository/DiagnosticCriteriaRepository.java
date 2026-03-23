package com.health.usercenter.management.repository;

import com.health.usercenter.management.entity.DiagnosticCriteria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 诊断标准 Repository
 */
@Repository
public interface DiagnosticCriteriaRepository extends JpaRepository<DiagnosticCriteria, Long>, JpaSpecificationExecutor<DiagnosticCriteria> {

    /**
     * 根据专病类型ID查询所有诊断标准(按优先级排序)
     */
    List<DiagnosticCriteria> findByDiseaseTypeIdOrderByPriorityAsc(Long diseaseTypeId);

    /**
     * 根据专病类型ID和状态查询诊断标准(按优先级排序)
     */
    List<DiagnosticCriteria> findByDiseaseTypeIdAndStatusOrderByPriorityAsc(Long diseaseTypeId, String status);

    /**
     * 根据标准类型和状态查询
     */
    List<DiagnosticCriteria> findByCriteriaTypeAndStatus(String criteriaType, String status);

    /**
     * 根据标准编码查询
     */
    Optional<DiagnosticCriteria> findByCriteriaCode(String criteriaCode);

    /**
     * 检查标准编码是否存在
     */
    boolean existsByCriteriaCode(String criteriaCode);

    /**
     * 检查标准编码是否存在(排除指定ID)
     */
    boolean existsByCriteriaCodeAndIdNot(String criteriaCode, Long id);

    /**
     * 查询专病类型的必须诊断标准
     */
    @Query("SELECT dc FROM DiagnosticCriteria dc WHERE dc.diseaseTypeId = :diseaseTypeId " +
           "AND dc.isRequired = true AND dc.status = 'active' ORDER BY dc.priority ASC")
    List<DiagnosticCriteria> findRequiredCriteriaByDiseaseTypeId(@Param("diseaseTypeId") Long diseaseTypeId);

    /**
     * 根据专病类型ID和标准类型查询
     */
    @Query("SELECT dc FROM DiagnosticCriteria dc WHERE dc.diseaseTypeId = :diseaseTypeId " +
           "AND dc.criteriaType = :criteriaType AND dc.status = 'active' ORDER BY dc.priority ASC")
    List<DiagnosticCriteria> findByDiseaseTypeIdAndCriteriaType(
            @Param("diseaseTypeId") Long diseaseTypeId,
            @Param("criteriaType") String criteriaType);

    /**
     * 统计专病类型下的诊断标准数量
     */
    long countByDiseaseTypeId(Long diseaseTypeId);

    /**
     * 删除专病类型下的所有诊断标准
     */
    void deleteByDiseaseTypeId(Long diseaseTypeId);
}
