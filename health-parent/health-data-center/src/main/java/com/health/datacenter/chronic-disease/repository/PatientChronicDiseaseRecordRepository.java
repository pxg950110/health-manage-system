package com.health.datacenter.chronicdisease.repository;

import com.health.datacenter.chronicdisease.entity.PatientChronicDiseaseRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 患者专病记录 Repository
 */
@Repository
public interface PatientChronicDiseaseRecordRepository extends JpaRepository<PatientChronicDiseaseRecord, Long> {

    /**
     * 根据 recordId 查找
     */
    Optional<PatientChronicDiseaseRecord> findByRecordId(String recordId);

    /**
     * 根据 EMPI 和疾病代码查找
     */
    Optional<PatientChronicDiseaseRecord> findByEmpiAndDiseaseCode(String empi, String diseaseCode);

    /**
     * 检查记录是否存在
     */
    boolean existsByEmpiAndDiseaseCode(String empi, String diseaseCode);

    /**
     * 根据疾病代码查找所有患者
     */
    List<PatientChronicDiseaseRecord> findByDiseaseCode(String diseaseCode);

    /**
     * 根据疾病代码分页查找
     */
    Page<PatientChronicDiseaseRecord> findByDiseaseCode(String diseaseCode, Pageable pageable);

    /**
     * 根据疾病代码和风险等级查找
     */
    List<PatientChronicDiseaseRecord> findByDiseaseCodeAndRiskLevel(
            String diseaseCode,
            PatientChronicDiseaseRecord.RiskLevel riskLevel);

    /**
     * 搜索患者记录
     */
    @Query("SELECT p FROM PatientChronicDiseaseRecord p WHERE " +
           "p.diseaseCode = :diseaseCode AND " +
           "p.status = 'ACTIVE' AND " +
           "(:keyword IS NULL OR :keyword = '' OR p.patientName LIKE %:keyword% OR p.empi LIKE %:keyword% OR p.phone LIKE %:keyword%) AND " +
           "(:riskLevel IS NULL OR p.riskLevel = :riskLevel)")
    Page<PatientChronicDiseaseRecord> searchPatientRecords(
            @Param("diseaseCode") String diseaseCode,
            @Param("keyword") String keyword,
            @Param("riskLevel") PatientChronicDiseaseRecord.RiskLevel riskLevel,
            Pageable pageable);

    /**
     * 统计疾病患者数量
     */
    @Query("SELECT COUNT(p) FROM PatientChronicDiseaseRecord p WHERE p.diseaseCode = :diseaseCode AND p.status = 'ACTIVE'")
    Long countByDiseaseCode(@Param("diseaseCode") String diseaseCode);

    /**
     * 按风险等级统计
     */
    @Query("SELECT p.riskLevel, COUNT(p) FROM PatientChronicDiseaseRecord p " +
           "WHERE p.diseaseCode = :diseaseCode AND p.status = 'ACTIVE' " +
           "GROUP BY p.riskLevel")
    List<Object[]> countByRiskLevel(@Param("diseaseCode") String diseaseCode);

    /**
     * 按性别统计
     */
    @Query("SELECT p.gender, COUNT(p) FROM PatientChronicDiseaseRecord p " +
           "WHERE p.diseaseCode = :diseaseCode AND p.status = 'ACTIVE' " +
           "GROUP BY p.gender")
    List<Object[]> countByGender(@Param("diseaseCode") String diseaseCode);

    /**
     * 按年龄段统计
     */
    @Query(value = "SELECT " +
           "CASE " +
           "  WHEN TIMESTAMPDIFF(YEAR, STR_TO_DATE(p.birth_date, '%Y-%m-%d'), CURDATE()) < 30 THEN '0-29' " +
           "  WHEN TIMESTAMPDIFF(YEAR, STR_TO_DATE(p.birth_date, '%Y-%m-%d'), CURDATE()) < 45 THEN '30-44' " +
           "  WHEN TIMESTAMPDIFF(YEAR, STR_TO_DATE(p.birth_date, '%Y-%m-%d'), CURDATE()) < 60 THEN '45-59' " +
           "  WHEN TIMESTAMPDIFF(YEAR, STR_TO_DATE(p.birth_date, '%Y-%m-%d'), CURDATE()) < 75 THEN '60-74' " +
           "  ELSE '75+' " +
           "END as age_group, COUNT(*) " +
           "FROM patient_chronic_disease_record p " +
           "WHERE p.disease_code = :diseaseCode AND p.status = 'ACTIVE' " +
           "GROUP BY age_group", nativeQuery = true)
    List<Object[]> countByAgeGroup(@Param("diseaseCode") String diseaseCode);

    /**
     * 查找待随访患者
     */
    @Query("SELECT p FROM PatientChronicDiseaseRecord p WHERE " +
           "p.diseaseCode = :diseaseCode AND " +
           "p.status = 'ACTIVE' AND " +
           "p.followUpStatus.nextFollowUpDate <= :date")
    List<PatientChronicDiseaseRecord> findPatientsWithDueFollowUp(
            @Param("diseaseCode") String diseaseCode,
            @Param("date") String date);

    /**
     * 查找过期随访患者
     */
    @Query("SELECT p FROM PatientChronicDiseaseRecord p WHERE " +
           "p.diseaseCode = :diseaseCode AND " +
           "p.status = 'ACTIVE' AND " +
           "p.followUpStatus.nextFollowUpDate < :today")
    List<PatientChronicDiseaseRecord> findOverdueFollowUpPatients(
            @Param("diseaseCode") String diseaseCode,
            @Param("today") String today);

    /**
     * 统计新增患者
     */
    @Query("SELECT COUNT(p) FROM PatientChronicDiseaseRecord p WHERE " +
           "p.diseaseCode = :diseaseCode AND " +
           "p.createdAt >= :startDate")
    Long countNewPatients(
            @Param("diseaseCode") String diseaseCode,
            @Param("startDate") LocalDateTime startDate);

    /**
     * 批量更新风险等级
     */
    @Query("UPDATE PatientChronicDiseaseRecord p SET p.riskLevel = :riskLevel, p.updatedAt = CURRENT_TIMESTAMP WHERE p.diseaseCode = :diseaseCode AND p.riskScore BETWEEN :minScore AND :maxScore")
    int updateRiskLevelByScore(
            @Param("diseaseCode") String diseaseCode,
            @Param("minScore") Integer minScore,
            @Param("maxScore") Integer maxScore,
            @Param("riskLevel") PatientChronicDiseaseRecord.RiskLevel riskLevel);

    /**
     * 查找最近同步的记录
     */
    @Query("SELECT p FROM PatientChronicDiseaseRecord p WHERE p.lastSyncedAt >= :since ORDER BY p.lastSyncedAt DESC")
    List<PatientChronicDiseaseRecord> findRecentlySynced(@Param("since") LocalDateTime since);
}
