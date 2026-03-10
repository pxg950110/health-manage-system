package com.health.usercenter.management.service;

import com.health.usercenter.management.entity.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface HealthDataService {
    
    List<HealthExam> getExamsByEmpi(Long empiId);
    
    List<HealthExam> getExamsByDateRange(LocalDate startDate, LocalDate endDate);
    
    Optional<HealthExam> getExamById(Long id);
    
    HealthExam createExam(HealthExam exam);
    
    HealthExam updateExam(Long id, HealthExam exam);
    
    void deleteExam(Long id);
    
    List<HealthExamExamResult> getExamResults(Long examId);
    
    List<HealthExamLabResult> getLabResults(Long examId);
    
    HealthExamExamResult addExamResult(HealthExamExamResult result);
    
    HealthExamLabResult addLabResult(HealthExamLabResult result);
    
    List<OutpatientVisit> getVisitsByEmpi(Long empiId);
    
    List<OutpatientVisit> getVisitsByDateRange(LocalDate startDate, LocalDate endDate);
    
    Optional<OutpatientVisit> getVisitById(Long id);
    
    OutpatientVisit createVisit(OutpatientVisit visit);
    
    OutpatientVisit updateVisit(Long id, OutpatientVisit visit);
    
    void deleteVisit(Long id);
    
    List<OutpatientDiagnosis> getDiagnosesByVisit(Long visitId);
    
    OutpatientDiagnosis addDiagnosis(OutpatientDiagnosis diagnosis);
    
    List<InpatientAdmission> getAdmissionsByEmpi(Long empiId);
    
    Optional<InpatientAdmission> getCurrentAdmission(Long empiId);
    
    Optional<InpatientAdmission> getAdmissionById(Long id);
    
    InpatientAdmission createAdmission(InpatientAdmission admission);
    
    InpatientAdmission dischargePatient(Long id, String dischargeDiagnosis);
    
    Long countExamsByDateRange(LocalDate startDate, LocalDate endDate);
    
    Long countVisitsByDateRange(LocalDate startDate, LocalDate endDate);
    
    Long countAdmissionsByDateRange(LocalDate startDate, LocalDate endDate);
}

