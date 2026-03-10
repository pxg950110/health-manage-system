package com.health.datacenter.data.service;

import com.health.datacenter.data.dto.*;
import com.health.datacenter.data.entity.*;
import com.health.datacenter.data.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PatientRecordService {

    private final HealthExamRepository healthExamRepository;
    private final HealthExamExamResultRepository examResultRepository;
    private final HealthExamLabResultRepository labResultRepository;
    private final OutpatientVisitRepository outpatientVisitRepository;
    private final InpatientAdmissionRepository inpatientAdmissionRepository;

    public List<HealthExamDTO> getExamsByEmpiId(Long empiId) {
        return healthExamRepository.findByEmpiIdOrderByExamDateDesc(empiId).stream()
                .map(this::convertToExamDTO)
                .collect(Collectors.toList());
    }

    public HealthExamDTO getExamById(Long id) {
        return healthExamRepository.findById(id)
                .map(this::convertToExamDTO)
                .orElse(null);
    }

    public List<HealthExamExamResultDTO> getExamResults(Long examId) {
        return examResultRepository.findByExamId(examId).stream()
                .map(this::convertToExamResultDTO)
                .collect(Collectors.toList());
    }

    public List<HealthExamLabResultDTO> getLabResults(Long examId) {
        return labResultRepository.findByExamId(examId).stream()
                .map(this::convertToLabResultDTO)
                .collect(Collectors.toList());
    }

    public List<OutpatientVisitDTO> getVisitsByEmpiId(Long empiId) {
        return outpatientVisitRepository.findByEmpiIdOrderByVisitDateDesc(empiId).stream()
                .map(this::convertToVisitDTO)
                .collect(Collectors.toList());
    }

    public OutpatientVisitDTO getVisitById(Long id) {
        return outpatientVisitRepository.findById(id)
                .map(this::convertToVisitDTO)
                .orElse(null);
    }

    public List<InpatientAdmissionDTO> getAdmissionsByEmpiId(Long empiId) {
        return inpatientAdmissionRepository.findByEmpiIdOrderByAdmissionDateDesc(empiId).stream()
                .map(this::convertToAdmissionDTO)
                .collect(Collectors.toList());
    }

    public InpatientAdmissionDTO getCurrentAdmission(Long empiId) {
        return inpatientAdmissionRepository.findByEmpiIdAndStatus(empiId, "admitted")
                .map(this::convertToAdmissionDTO)
                .orElse(null);
    }

    private HealthExamDTO convertToExamDTO(HealthExam exam) {
        HealthExamDTO dto = new HealthExamDTO();
        dto.setId(exam.getId());
        dto.setEmpiId(exam.getEmpiId());
        dto.setExamNo(exam.getExamNo());
        dto.setExamDate(exam.getExamDate());
        dto.setExamType(exam.getExamType());
        dto.setExamOrg(exam.getExamOrg());
        dto.setTotalPrice(exam.getTotalPrice());
        dto.setStatus(exam.getStatus());
        dto.setConclusion(exam.getConclusion());
        dto.setSuggestion(exam.getSuggestion());
        dto.setExaminer(exam.getExaminer());
        return dto;
    }

    private HealthExamExamResultDTO convertToExamResultDTO(HealthExamExamResult result) {
        HealthExamExamResultDTO dto = new HealthExamExamResultDTO();
        dto.setId(result.getId());
        dto.setExamId(result.getExamId());
        dto.setExamItemCode(result.getExamItemCode());
        dto.setExamItemName(result.getExamItemName());
        dto.setExamCategory(result.getExamCategory());
        dto.setExamPart(result.getExamPart());
        dto.setResult(result.getResult());
        dto.setResultUnit(result.getResultUnit());
        dto.setIsAbnormal(result.getIsAbnormal());
        dto.setAbnormalFlag(result.getAbnormalFlag());
        dto.setRefRange(result.getRefRange());
        dto.setDescription(result.getDescription());
        return dto;
    }

    private HealthExamLabResultDTO convertToLabResultDTO(HealthExamLabResult result) {
        HealthExamLabResultDTO dto = new HealthExamLabResultDTO();
        dto.setId(result.getId());
        dto.setExamId(result.getExamId());
        dto.setLabItemCode(result.getLabItemCode());
        dto.setLabItemName(result.getLabItemName());
        dto.setLabCategory(result.getLabCategory());
        dto.setResult(result.getResult());
        dto.setResultUnit(result.getResultUnit());
        dto.setIsAbnormal(result.getIsAbnormal());
        dto.setAbnormalFlag(result.getAbnormalFlag());
        dto.setRefRangeLow(result.getRefRangeLow());
        dto.setRefRangeHigh(result.getRefRangeHigh());
        dto.setDescription(result.getDescription());
        return dto;
    }

    private OutpatientVisitDTO convertToVisitDTO(OutpatientVisit visit) {
        OutpatientVisitDTO dto = new OutpatientVisitDTO();
        dto.setId(visit.getId());
        dto.setEmpiId(visit.getEmpiId());
        dto.setVisitNo(visit.getVisitNo());
        dto.setVisitDate(visit.getVisitDate());
        dto.setVisitType(visit.getVisitType());
        dto.setDeptName(visit.getDeptName());
        dto.setDoctorName(visit.getDoctorName());
        dto.setChiefComplaint(visit.getChiefComplaint());
        dto.setDiagnosisText(visit.getDiagnosisText());
        dto.setTreatmentPlan(visit.getTreatmentPlan());
        dto.setStatus(visit.getStatus());
        return dto;
    }

    private InpatientAdmissionDTO convertToAdmissionDTO(InpatientAdmission admission) {
        InpatientAdmissionDTO dto = new InpatientAdmissionDTO();
        dto.setId(admission.getId());
        dto.setEmpiId(admission.getEmpiId());
        dto.setAdmissionNo(admission.getAdmissionNo());
        dto.setAdmissionDate(admission.getAdmissionDate());
        dto.setDischargeDate(admission.getDischargeDate());
        dto.setDeptName(admission.getDeptName());
        dto.setWard(admission.getWard());
        dto.setBedNo(admission.getBedNo());
        dto.setAttendingDoctorName(admission.getAttendingDoctorName());
        dto.setAdmissionDiagnosis(admission.getAdmissionDiagnosis());
        dto.setDischargeDiagnosis(admission.getDischargeDiagnosis());
        dto.setStatus(admission.getStatus());
        dto.setTotalDays(admission.getTotalDays());
        return dto;
    }
}
