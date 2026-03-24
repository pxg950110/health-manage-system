package com.health.datacenter.data.service.impl;

import com.health.datacenter.data.entity.CdrMedicalInsurance;
import com.health.datacenter.data.repository.CdrMedicalInsuranceRepository;
import com.health.datacenter.data.service.CdrMedicalInsuranceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * CDR医保信息服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CdrMedicalInsuranceServiceImpl implements CdrMedicalInsuranceService {

    private final CdrMedicalInsuranceRepository repository;

    @Override
    @Transactional
    public CdrMedicalInsurance save(CdrMedicalInsurance insurance) {
        log.debug("保存医保信息: empi={}", insurance.getEmpi());
        return repository.save(insurance);
    }

    @Override
    public Optional<CdrMedicalInsurance> findById(Long id) {
        return repository.findById(id);
    }

    @Override
    public Optional<CdrMedicalInsurance> findByEmpi(String empi) {
        return repository.findByEmpi(empi);
    }

    @Override
    public List<CdrMedicalInsurance> findByPatientId(String patientId) {
        return repository.findByPatientId(patientId);
    }

    @Override
    public List<CdrMedicalInsurance> findByVisitId(String visitId) {
        return repository.findByVisitId(visitId);
    }

    @Override
    public List<CdrMedicalInsurance> findByInsuranceType(String insuranceType) {
        return repository.findByInsuranceType(insuranceType);
    }

    @Override
    public Page<CdrMedicalInsurance> findByInsuranceType(String insuranceType, Pageable pageable) {
        return repository.findByInsuranceType(insuranceType, pageable);
    }

    @Override
    public List<CdrMedicalInsurance> findAll() {
        return repository.findAll();
    }

    @Override
    public Page<CdrMedicalInsurance> findAll(Pageable pageable) {
        return repository.findAll(pageable);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        log.debug("删除医保信息: id={}", id);
        repository.deleteById(id);
    }

    @Override
    public List<Object[]> getInsuranceTypeStatistics() {
        return repository.countGroupByInsuranceType();
    }
}
