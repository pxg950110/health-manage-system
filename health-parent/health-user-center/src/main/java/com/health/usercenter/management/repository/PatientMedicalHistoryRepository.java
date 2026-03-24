package com.health.usercenter.management.repository;

import com.health.usercenter.management.entity.PatientMedicalHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * 患者病史Repository
 */
@Repository
public interface PatientMedicalHistoryRepository extends JpaRepository<PatientMedicalHistory, Long> {

    /**
     * 根据患者ID查询病史列表，按诊断日期降序
     */
    List<PatientMedicalHistory> findByPatientIdOrderByDiagnosisDateDesc(Long patientId);

    /**
     * 根据患者ID和病史类型查询
     */
    List<PatientMedicalHistory> findByPatientIdAndHistoryTypeOrderByDiagnosisDateDesc(Long patientId, String historyType);

    /**
     * 根据患者ID查询所有病史
     */
    List<PatientMedicalHistory> findByPatientId(Long patientId);

    /**
     * 根据患者ID和康复状态查询
     */
    List<PatientMedicalHistory> findByPatientIdAndRecoveryStatus(Long patientId, String recoveryStatus);

    /**
     * 查询患者在指定日期之后诊断的病史
     */
    @Query("SELECT pmh FROM PatientMedicalHistory pmh WHERE pmh.patientId = :patientId AND pmh.diagnosisDate >= :startDate")
    List<PatientMedicalHistory> findByPatientIdAndDiagnosisDateAfter(
            @Param("patientId") Long patientId,
            @Param("startDate") LocalDate startDate);

    /**
     * 根据疾病名称模糊查询
     */
    @Query("SELECT pmh FROM PatientMedicalHistory pmh WHERE pmh.patientId = :patientId AND pmh.diseaseName LIKE %:diseaseName%")
    List<PatientMedicalHistory> findByPatientIdAndDiseaseNameContaining(
            @Param("patientId") Long patientId,
            @Param("diseaseName") String diseaseName);

    /**
     * 统计患者的病史数量
     */
    long countByPatientId(Long patientId);

    /**
     * 统计患者指定类型的病史数量
     */
    long countByPatientIdAndHistoryType(Long patientId, String historyType);

    /**
     * 删除患者的所有病史
     */
    void deleteByPatientId(Long patientId);

    /**
     * 根据患者ID和病史类型查询，按诊断日期降序
     */
    List<PatientMedicalHistory> findByPatientIdAndHistoryTypeOrderByDiagnosisDateDesc(Long patientId, String historyType);
}
