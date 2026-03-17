package com.health.usercenter.management.repository;

import com.health.usercenter.management.entity.SpecialDiseaseAssessment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * 专病评估记录 Repository
 */
@Repository
public interface SpecialDiseaseAssessmentRepository extends JpaRepository<SpecialDiseaseAssessment, Long>, JpaSpecificationExecutor<SpecialDiseaseAssessment> {

    /**
     * 根据专病档案ID查询列表
     */
    List<SpecialDiseaseAssessment> findByRecordIdOrderByAssessmentDateDesc(Long recordId);

    /**
     * 根据专病档案ID分页查询
     */
    Page<SpecialDiseaseAssessment> findByRecordIdOrderByAssessmentDateDesc(Long recordId, Pageable pageable);

    /**
     * 根据患者ID查询
     */
    List<SpecialDiseaseAssessment> findByPatientIdOrderByAssessmentDateDesc(Long patientId);

    /**
     * 根据患者ID和专病类型ID查询
     */
    List<SpecialDiseaseAssessment> findByPatientIdAndDiseaseTypeIdOrderByAssessmentDateDesc(Long patientId, Long diseaseTypeId);

    /**
     * 根据评估类型查询
     */
    List<SpecialDiseaseAssessment> findByAssessmentType(String assessmentType);

    /**
     * 根据风险等级查询
     */
    List<SpecialDiseaseAssessment> findByRiskLevel(String riskLevel);

    /**
     * 查询指定日期范围内的评估记录
     */
    @Query("SELECT a FROM SpecialDiseaseAssessment a WHERE a.assessmentDate BETWEEN :start AND :end ORDER BY a.assessmentDate DESC")
    List<SpecialDiseaseAssessment> findByAssessmentDateBetween(
        @Param("start") LocalDate start,
        @Param("end") LocalDate end
    );

    /**
     * 获取专病档案的最新评估记录
     */
    Optional<SpecialDiseaseAssessment> findFirstByRecordIdOrderByAssessmentDateDesc(Long recordId);

    /**
     * 获取患者的最新评估记录
     */
    Optional<SpecialDiseaseAssessment> findFirstByPatientIdAndDiseaseTypeIdOrderByAssessmentDateDesc(Long patientId, Long diseaseTypeId);

    /**
     * 统计指定专病档案的评估次数
     */
    long countByRecordId(Long recordId);

    /**
     * 统计指定患者的评估次数
     */
    long countByPatientId(Long patientId);

    /**
     * 统计各风险等级数量
     */
    @Query("SELECT a.riskLevel, COUNT(a) FROM SpecialDiseaseAssessment a WHERE a.assessmentDate >= :startDate GROUP BY a.riskLevel")
    List<Object[]> countByRiskLevelSince(@Param("startDate") LocalDate startDate);

    /**
     * 查询评估人列表
     */
    @Query("SELECT DISTINCT a.assessorName FROM SpecialDiseaseAssessment a WHERE a.assessorName IS NOT NULL")
    List<String> findAllAssessors();
}
