package com.health.usercenter.management.repository;

import com.health.usercenter.management.entity.SpecialDiseaseFollowTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 专病随访模板 Repository
 */
@Repository
public interface SpecialDiseaseFollowTemplateRepository extends JpaRepository<SpecialDiseaseFollowTemplate, Long>, JpaSpecificationExecutor<SpecialDiseaseFollowTemplate> {

    /**
     * 根据专病类型ID查询
     */
    List<SpecialDiseaseFollowTemplate> findByDiseaseTypeId(Long diseaseTypeId);

    /**
     * 根据专病类型ID和状态查询
     */
    List<SpecialDiseaseFollowTemplate> findByDiseaseTypeIdAndStatus(Long diseaseTypeId, String status);

    /**
     * 根据模板编码查询
     */
    Optional<SpecialDiseaseFollowTemplate> findByTemplateCode(String templateCode);

    /**
     * 根据状态查询列表
     */
    List<SpecialDiseaseFollowTemplate> findByStatusOrderByDiseaseTypeIdAscTemplateNameAsc(String status);

    /**
     * 根据名称模糊查询
     */
    List<SpecialDiseaseFollowTemplate> findByTemplateNameContaining(String templateName);

    /**
     * 检查模板编码是否存在
     */
    boolean existsByTemplateCode(String templateCode);

    /**
     * 检查模板编码是否存在(排除指定ID)
     */
    boolean existsByTemplateCodeAndIdNot(String templateCode, Long id);

    /**
     * 根据专病类型ID获取默认模板
     */
    @Query("SELECT t FROM SpecialDiseaseFollowTemplate t WHERE t.diseaseTypeId = :diseaseTypeId AND t.status = 'active' ORDER BY t.id ASC LIMIT 1")
    Optional<SpecialDiseaseFollowTemplate> findDefaultTemplateByDiseaseTypeId(@Param("diseaseTypeId") Long diseaseTypeId);

    /**
     * 根据分期和风险等级查询适用模板
     */
    @Query("SELECT t FROM SpecialDiseaseFollowTemplate t WHERE t.diseaseTypeId = :diseaseTypeId " +
           "AND t.status = 'active' " +
           "AND (t.applicableStages IS NULL OR t.applicableStages LIKE %:stage%) " +
           "AND (t.applicableRiskLevels IS NULL OR t.applicableRiskLevels LIKE %:riskLevel%)")
    List<SpecialDiseaseFollowTemplate> findApplicableTemplates(
        @Param("diseaseTypeId") Long diseaseTypeId,
        @Param("stage") String stage,
        @Param("riskLevel") String riskLevel
    );

    /**
     * 统计指定专病类型的模板数量
     */
    long countByDiseaseTypeId(Long diseaseTypeId);

    /**
     * 统计指定状态的模板数量
     */
    long countByStatus(String status);
}
