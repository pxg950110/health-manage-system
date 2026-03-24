package com.health.usercenter.management.repository;

import com.health.usercenter.management.entity.PatientAllergy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 患者过敏史Repository
 */
@Repository
public interface PatientAllergyRepository extends JpaRepository<PatientAllergy, Long> {

    /**
     * 根据患者ID查询过敏史，按严重程度降序
     */
    @Query("SELECT pa FROM PatientAllergy pa WHERE pa.patientId = :patientId AND pa.isActive = true ORDER BY " +
           "CASE pa.severity WHEN 'severe' THEN 1 WHEN 'moderate' THEN 2 ELSE 3 END, pa.updatedAt DESC")
    List<PatientAllergy> findByPatientIdOrderBySeverity(@Param("patientId") Long patientId);

    /**
     * 根据患者ID和过敏原类型查询
     */
    List<PatientAllergy> findByPatientIdAndAllergenTypeAndIsActiveTrue(Long patientId, String allergenType);

    /**
     * 根据患者ID查询所有过敏史
     */
    List<PatientAllergy> findByPatientId(Long patientId);

    /**
     * 查询严重过敏史
     */
    List<PatientAllergy> findByPatientIdAndSeverityAndIsActiveTrue(Long patientId, String severity);

    /**
     * 根据过敏原名称模糊查询
     */
    @Query("SELECT pa FROM PatientAllergy pa WHERE pa.patientId = :patientId AND pa.allergenName LIKE %:allergenName%")
    List<PatientAllergy> findByPatientIdAndAllergenNameContaining(
            @Param("patientId") Long patientId,
            @Param("allergenName") String allergenName);

    /**
     * 统计患者过敏史数量
     */
    long countByPatientIdAndIsActiveTrue(Long patientId);

    /**
     * 删除患者的所有过敏史
     */
    void deleteByPatientId(Long patientId);

    /**
     * 检查患者是否对某种过敏原过敏
     */
    boolean existsByPatientIdAndAllergenNameAndIsActiveTrue(Long patientId, String allergenName);
}
