package com.health.usercenter.management.repository;

import com.health.usercenter.management.entity.SpecialDiseaseRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * 专病档案 Repository
 */
@Repository
public interface SpecialDiseaseRecordRepository extends JpaRepository<SpecialDiseaseRecord, Long>, JpaSpecificationExecutor<SpecialDiseaseRecord> {

    /**
     * 根据患者ID查询
     */
    List<SpecialDiseaseRecord> findByPatientId(Long patientId);

    /**
     * 根据患者ID分页查询
     */
    Page<SpecialDiseaseRecord> findByPatientId(Long patientId, Pageable pageable);

    /**
     * 根据专病类型ID查询
     */
    List<SpecialDiseaseRecord> findByDiseaseTypeId(Long diseaseTypeId);

    /**
     * 根据状态查询
     */
    List<SpecialDiseaseRecord> findByStatus(String status);

    /**
     * 根据患者ID和状态查询
     */
    @Query("SELECT r FROM SpecialDiseaseRecord r WHERE r.patientId = :patientId AND r.status = :status")
    List<SpecialDiseaseRecord> findByPatientIdAndStatus(
        @Param("patientId") Long patientId,
        @Param("status") String status
    );

    /**
     * 查询待随访记录
     */
    @Query("SELECT r FROM SpecialDiseaseRecord r WHERE r.nextFollowUp BETWEEN :start AND :end AND r.status = 'active'")
    List<SpecialDiseaseRecord> findUpcomingFollowUps(
        @Param("start") LocalDate start,
        @Param("end") LocalDate end
    );

    /**
     * 根据风险等级查询
     */
    List<SpecialDiseaseRecord> findByRiskLevel(String riskLevel);

    /**
     * 统计指定状态的记录数
     */
    @Query("SELECT COUNT(r) FROM SpecialDiseaseRecord r WHERE r.status = :status")
    long countByStatus(@Param("status") String status);

    /**
     * 统计活跃患者数
     */
    @Query("SELECT COUNT(DISTINCT r.patientId) FROM SpecialDiseaseRecord r WHERE r.status = 'active'")
    long countDistinctActivePatients();

    /**
     * 统计指定专病类型的活跃记录数
     */
    @Query("SELECT COUNT(r) FROM SpecialDiseaseRecord r WHERE r.diseaseTypeId = :diseaseTypeId AND r.status = 'active'")
    long countByDiseaseTypeIdAndStatusActive(@Param("diseaseTypeId") Long diseaseTypeId);

    /**
     * 统计各风险等级数量
     */
    @Query("SELECT r.riskLevel, COUNT(r) FROM SpecialDiseaseRecord r WHERE r.status = 'active' GROUP BY r.riskLevel")
    List<Object[]> countByRiskLevel();

    /**
     * 统计各严重程度数量
     */
    @Query("SELECT r.severity, COUNT(r) FROM SpecialDiseaseRecord r WHERE r.status = 'active' GROUP BY r.severity")
    List<Object[]> countBySeverity();

    /**
     * 统计各专病类型数量
     */
    @Query("SELECT r.diseaseTypeId, r.diseaseName, COUNT(r) FROM SpecialDiseaseRecord r WHERE r.status = 'active' GROUP BY r.diseaseTypeId, r.diseaseName")
    List<Object[]> countByDiseaseType();

    /**
     * 更新评估信息
     */
    @Modifying
    @Query("UPDATE SpecialDiseaseRecord r SET r.lastAssessmentDate = :date, r.assessmentScore = :score, r.riskLevel = :riskLevel, r.updatedAt = CURRENT_TIMESTAMP WHERE r.id = :id")
    void updateAssessmentInfo(@Param("id") Long id, @Param("date") LocalDate date, @Param("score") Integer score, @Param("riskLevel") String riskLevel);

    /**
     * 根据患者ID和专病类型ID查询
     */
    @Query("SELECT r FROM SpecialDiseaseRecord r WHERE r.patientId = :patientId AND r.diseaseTypeId = :diseaseTypeId AND r.status = 'active'")
    List<SpecialDiseaseRecord> findByPatientIdAndDiseaseTypeId(
        @Param("patientId") Long patientId,
        @Param("diseaseTypeId") Long diseaseTypeId
    );

    /**
     * 查询逾期未随访的记录
     */
    @Query("SELECT r FROM SpecialDiseaseRecord r WHERE r.nextFollowUp < :date AND r.status = 'active'")
    List<SpecialDiseaseRecord> findOverdueFollowUps(@Param("date") LocalDate date);
}
