package com.health.usercenter.management.service.impl;

import com.health.usercenter.management.entity.*;
import com.health.usercenter.management.repository.*;
import com.health.usercenter.management.service.HealthDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class HealthDataServiceImpl implements HealthDataService {

    private final HealthExamRepository healthExamRepository;
    private final HealthExamExamResultRepository examResultRepository;
    private final HealthExamLabResultRepository labResultRepository;
    private final OutpatientVisitRepository outpatientVisitRepository;
    private final OutpatientDiagnosisRepository outpatientDiagnosisRepository;
    private final InpatientAdmissionRepository inpatientAdmissionRepository;

    @Override
    public List<HealthExam> getExamsByEmpi(Long empiId) {
        // 将 Long 类型的 empiId 转为 String
        return healthExamRepository.findByEmpiOrderByExamDateDesc(String.valueOf(empiId));
    }

    @Override
    public List<HealthExam> getExamsByDateRange(LocalDate startDate, LocalDate endDate) {
        return healthExamRepository.findByExamDateBetween(startDate, endDate);
    }

    @Override
    public Optional<HealthExam> getExamById(Long id) {
        return healthExamRepository.findById(id);
    }

    @Override
    @Transactional
    public HealthExam createExam(HealthExam exam) {
        if (healthExamRepository.existsByExamNo(exam.getExamNo())) {
            throw new RuntimeException("体检编号已存在");
        }
        return healthExamRepository.save(exam);
    }

    @Override
    @Transactional
    public HealthExam updateExam(Long id, HealthExam exam) {
        HealthExam existing = healthExamRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("体检记录不存在"));

        // 使用实际存在的字段
        existing.setHealthAssessment(exam.getHealthAssessment());
        existing.setSuggestions(exam.getSuggestions());
        existing.setUpdatedAt(LocalDateTime.now());

        return healthExamRepository.save(existing);
    }

    @Override
    @Transactional
    public void deleteExam(Long id) {
        healthExamRepository.deleteById(id);
    }

    @Override
    public List<HealthExamExamResult> getExamResults(Long examId) {
        return examResultRepository.findByExamId(examId);
    }

    @Override
    public List<HealthExamLabResult> getLabResults(Long examId) {
        return labResultRepository.findByExamId(examId);
    }

    @Override
    @Transactional
    public HealthExamExamResult addExamResult(HealthExamExamResult result) {
        return examResultRepository.save(result);
    }

    @Override
    @Transactional
    public HealthExamLabResult addLabResult(HealthExamLabResult result) {
        return labResultRepository.save(result);
    }

    @Override
    public List<OutpatientVisit> getVisitsByEmpi(Long empiId) {
        return outpatientVisitRepository.findByEmpiIdOrderByVisitDateDesc(empiId);
    }

    @Override
    public List<OutpatientVisit> getVisitsByDateRange(LocalDate startDate, LocalDate endDate) {
        return outpatientVisitRepository.findByVisitDateBetween(startDate, endDate);
    }

    @Override
    public Optional<OutpatientVisit> getVisitById(Long id) {
        return outpatientVisitRepository.findById(id);
    }

    @Override
    @Transactional
    public OutpatientVisit createVisit(OutpatientVisit visit) {
        if (outpatientVisitRepository.existsByVisitNo(visit.getVisitNo())) {
            throw new RuntimeException("就诊编号已存在");
        }
        OutpatientVisit savedVisit = outpatientVisitRepository.save(visit);
        return savedVisit;
    }

    @Override
    @Transactional
    public OutpatientVisit updateVisit(Long id, OutpatientVisit visit) {
        OutpatientVisit existing = outpatientVisitRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("就诊记录不存在"));
        
        existing.setChiefComplaint(visit.getChiefComplaint());
        existing.setPresentIllness(visit.getPresentIllness());
        existing.setPastHistory(visit.getPastHistory());
        existing.setPhysicalExam(visit.getPhysicalExam());
        existing.setDiagnosisText(visit.getDiagnosisText());
        existing.setTreatmentPlan(visit.getTreatmentPlan());
        
        return outpatientVisitRepository.save(existing);
    }

    @Override
    @Transactional
    public void deleteVisit(Long id) {
        outpatientVisitRepository.deleteById(id);
    }

    @Override
    public List<OutpatientDiagnosis> getDiagnosesByVisit(Long visitId) {
        return outpatientDiagnosisRepository.findByVisitId(visitId);
    }

    @Override
    @Transactional
    public OutpatientDiagnosis addDiagnosis(OutpatientDiagnosis diagnosis) {
        return outpatientDiagnosisRepository.save(diagnosis);
    }

    @Override
    public List<InpatientAdmission> getAdmissionsByEmpi(Long empiId) {
        return inpatientAdmissionRepository.findByEmpiIdOrderByAdmissionDateDesc(empiId);
    }

    @Override
    public Optional<InpatientAdmission> getCurrentAdmission(Long empiId) {
        return inpatientAdmissionRepository.findCurrentAdmission(empiId);
    }

    @Override
    public Optional<InpatientAdmission> getAdmissionById(Long id) {
        return inpatientAdmissionRepository.findById(id);
    }

    @Override
    @Transactional
    public InpatientAdmission createAdmission(InpatientAdmission admission) {
        if (inpatientAdmissionRepository.existsByAdmissionNo(admission.getAdmissionNo())) {
            throw new RuntimeException("住院编号已存在");
        }
        return inpatientAdmissionRepository.save(admission);
    }

    @Override
    @Transactional
    public InpatientAdmission dischargePatient(Long id, String dischargeDiagnosis) {
        InpatientAdmission admission = inpatientAdmissionRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("住院记录不存在"));
        
        if (!"admitted".equals(admission.getStatus())) {
            throw new RuntimeException("患者已出院");
        }
        
        admission.setDischargeDate(LocalDateTime.now());
        admission.setDischargeDiagnosis(dischargeDiagnosis);
        admission.setStatus("discharged");
        
        return inpatientAdmissionRepository.save(admission);
    }

    @Override
    public Long countExamsByDateRange(LocalDate startDate, LocalDate endDate) {
        return healthExamRepository.countByDateRange(startDate, endDate);
    }

    @Override
    public Long countVisitsByDateRange(LocalDate startDate, LocalDate endDate) {
        return outpatientVisitRepository.countByDateRange(startDate, endDate);
    }

    @Override
    public Long countAdmissionsByDateRange(LocalDate startDate, LocalDate endDate) {
        return inpatientAdmissionRepository.countByDateRange(
            startDate.atStartOfDay(), 
            endDate.atTime(23, 59, 59)
        );
    }
}

