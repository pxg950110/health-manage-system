package com.health.support.metadata.repository;

import com.health.support.metadata.entity.DiseasePatient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 专病患者 Repository
 */
@Repository
public interface DiseasePatientRepository extends JpaRepository<DiseasePatient, Long> {

    /**
     * 根据EMPI查找患者专病记录
     */
    List<DiseasePatient> findByEmpi(String empi);

    /**
     * 根据专病ID查找患者
     */
    List<DiseasePatient> findByDiseaseId(Long diseaseId);

    /**
     * 根据专病ID和状态查找患者
     */
    List<DiseasePatient> findByDiseaseIdAndStatus(Long diseaseId, String status);

    /**
     * 根据EMPI和专病ID查找患者记录
     */
    Optional<DiseasePatient> findByEmpiAndDiseaseId(String empi, Long diseaseId);

    /**
     * 统计专病患者数量
     */
    @Query("SELECT COUNT(dp) FROM DiseasePatient dp WHERE dp.diseaseId = :diseaseId")
    Long countByDiseaseId(@Param("diseaseId") Long diseaseId);

    /**
     * 统计各专病患者数量
     */
    @Query("SELECT dp.diseaseId, COUNT(dp) FROM DiseasePatient dp GROUP BY dp.diseaseId")
    List<Object[]> countPatientsByDisease();

    /**
     * 根据风险等级查找患者
     */
    List<DiseasePatient> findByDiseaseIdAndRiskLevel(Long diseaseId, String riskLevel);

    /**
     * 根据严重程度查找患者
     */
    List<DiseasePatient> findByDiseaseIdAndSeverity(Long diseaseId, String severity);
}
