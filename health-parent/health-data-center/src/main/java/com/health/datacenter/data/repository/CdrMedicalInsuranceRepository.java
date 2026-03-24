package com.health.datacenter.data.repository;

import com.health.datacenter.data.entity.CdrMedicalInsurance;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * CDR医保信息Repository
 */
@Repository
public interface CdrMedicalInsuranceRepository extends JpaRepository<CdrMedicalInsurance, Long> {

    Optional<CdrMedicalInsurance> findByEmpi(String empi);

    List<CdrMedicalInsurance> findByPatientId(String patientId);

    List<CdrMedicalInsurance> findByVisitId(String visitId);

    List<CdrMedicalInsurance> findByInsuranceType(String insuranceType);

    Optional<CdrMedicalInsurance> findByInsurancePolicyNo(String insurancePolicyNo);

    Page<CdrMedicalInsurance> findByInsuranceType(String insuranceType, Pageable pageable);

    @Query("SELECT mi FROM CdrMedicalInsurance mi WHERE mi.empi = :empi ORDER BY mi.createdAt DESC")
    List<CdrMedicalInsurance> findLatestByEmpi(@Param("empi") String empi);

    @Query("SELECT COUNT(mi) FROM CdrMedicalInsurance mi WHERE mi.insuranceType = :type")
    long countByInsuranceType(@Param("type") String type);

    @Query("SELECT mi.insuranceType, COUNT(mi) FROM CdrMedicalInsurance mi GROUP BY mi.insuranceType")
    List<Object[]> countGroupByInsuranceType();
}
