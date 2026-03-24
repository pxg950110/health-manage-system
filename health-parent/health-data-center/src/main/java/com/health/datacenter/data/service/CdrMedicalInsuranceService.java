package com.health.datacenter.data.service;

import com.health.datacenter.data.entity.CdrMedicalInsurance;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

/**
 * CDR医保信息服务接口
 */
public interface CdrMedicalInsuranceService {

    CdrMedicalInsurance save(CdrMedicalInsurance insurance);

    Optional<CdrMedicalInsurance> findById(Long id);

    Optional<CdrMedicalInsurance> findByEmpi(String empi);

    List<CdrMedicalInsurance> findByPatientId(String patientId);

    List<CdrMedicalInsurance> findByVisitId(String visitId);

    List<CdrMedicalInsurance> findByInsuranceType(String insuranceType);

    Page<CdrMedicalInsurance> findByInsuranceType(String insuranceType, Pageable pageable);

    List<CdrMedicalInsurance> findAll();

    Page<CdrMedicalInsurance> findAll(Pageable pageable);

    void deleteById(Long id);

    List<Object[]> getInsuranceTypeStatistics();
}
