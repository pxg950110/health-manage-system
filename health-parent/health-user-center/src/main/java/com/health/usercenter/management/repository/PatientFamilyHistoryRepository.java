package com.health.usercenter.management.repository;

import com.health.usercenter.management.entity.PatientFamilyHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 患者家族史Repository
 */
@Repository
public interface PatientFamilyHistoryRepository extends JpaRepository<PatientFamilyHistory, Long> {

    /**
     * 根据患者ID查询家族史
     */
    List<PatientFamilyHistory> findByPatientIdOrderByCreatedAtDesc(Long patientId);

    /**
     * 根据患者ID和亲属关系查询
     */
    List<PatientFamilyHistory> findByPatientIdAndRelationship(Long patientId, String relationship);

    /**
     * 根据患者ID和疾病名称模糊查询
     */
    @Query("SELECT pfh FROM PatientFamilyHistory pfh WHERE pfh.patientId = :patientId AND pfh.diseaseName LIKE %:diseaseName%")
    List<PatientFamilyHistory> findByPatientIdAndDiseaseNameContaining(
            @Param("patientId") Long patientId,
            @Param("diseaseName") String diseaseName);

    /**
     * 查询有遗传病史的家族成员
     */
    @Query("SELECT pfh FROM PatientFamilyHistory pfh WHERE pfh.patientId = :patientId AND pfh.diseaseName IN " +
           "(SELECT dt.diseaseName FROM DiseaseType dt WHERE dt.isHereditary = true)")
    List<PatientFamilyHistory> findHereditaryDiseases(@Param("patientId") Long patientId);

    /**
     * 统计患者家族史数量
     */
    long countByPatientId(Long patientId);

    /**
     * 删除患者的所有家族史
     */
    void deleteByPatientId(Long patientId);

    /**
     * 查询患者的一级亲属家族史
     */
    @Query("SELECT pfh FROM PatientFamilyHistory pfh WHERE pfh.patientId = :patientId AND pfh.relationship IN ('father', 'mother', 'brother', 'sister', 'child')")
    List<PatientFamilyHistory> findFirstDegreeRelatives(@Param("patientId") Long patientId);
}
