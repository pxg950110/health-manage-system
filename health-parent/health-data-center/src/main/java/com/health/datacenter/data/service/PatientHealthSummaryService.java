package com.health.datacenter.data.service;

import com.health.common.context.UserContext;
import com.health.common.exception.BusinessException;
import com.health.datacenter.data.dto.PatientDiseaseDTO;
import com.health.datacenter.data.dto.PatientHealthSummaryDTO;
import com.health.datacenter.data.entity.PatientDisease;
import com.health.datacenter.data.entity.PatientProfile;
import com.health.datacenter.data.entity.DiseaseType;
import com.health.datacenter.data.repository.PatientDiseaseRepository;
import com.health.datacenter.data.repository.PatientProfileRepository;
import com.health.datacenter.data.repository.DiseaseTypeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PatientHealthSummaryService {

    private final PatientDiseaseRepository patientDiseaseRepository;
    private final PatientProfileRepository patientProfileRepository;
    private final DiseaseTypeRepository diseaseTypeRepository;

    public PatientHealthSummaryDTO generateHealthSummary() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        PatientProfile profile = patientProfileRepository.findByUserId(userId).orElse(null);

        List<PatientDisease> patientDiseases = patientDiseaseRepository.findByUserIdOrderByDiagnosisDateDesc(userId);

        PatientHealthSummaryDTO summary = new PatientHealthSummaryDTO();
        summary.setUserId(userId);
        summary.setUsername(null);

        if (profile != null) {
            summary.setProfile(null);
        } else {
            summary.setProfile(new PatientHealthSummaryDTO.PatientProfileDTO());
        }

        List<PatientDiseaseDTO> activeDiseases = patientDiseases.stream()
                .filter(PatientDisease::getIsActive)
                .map(this::convertToDTOWithDiseaseName)
                .collect(Collectors.toList());
        summary.setActiveDiseases(activeDiseases);

        PatientHealthSummaryDTO.DiseaseStatistics stats = new PatientHealthSummaryDTO.DiseaseStatistics();

        long totalDiseases = patientDiseases.size();
        long activeDiseaseCount = activeDiseases.size();

        Map<String, Long> categoryCount = patientDiseases.stream()
                .filter(PatientDisease::getIsActive)
                .collect(Collectors.groupingBy(
                    pd -> getDiseaseCategory(pd.getDiseaseId()),
                    Collectors.counting()
                ));

        stats.setTotalDiseases(totalDiseases);
        stats.setActiveDiseases(activeDiseaseCount);
        stats.setCardiovascularDiseases(categoryCount.getOrDefault("cardiovascular", 0L));
        stats.setEndocrineDiseases(categoryCount.getOrDefault("endocrine", 0L));
        stats.setRespiratoryDiseases(categoryCount.getOrDefault("respiratory", 0L));

        summary.setDiseaseStatistics(stats);

        log.info("患者健康摘要已生成，userId: {}, activeDiseases: {}", userId, activeDiseaseCount);

        return summary;
    }

    public Map<String, Object> getHealthDashboard() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        PatientHealthSummaryDTO summary = generateHealthSummary();

        return Map.of(
            "totalDiseases", summary.getDiseaseStatistics().getTotalDiseases(),
            "activeDiseases", summary.getDiseaseStatistics().getActiveDiseases(),
            "cardiovascularDiseases", summary.getDiseaseStatistics().getCardiovascularDiseases(),
            "endocrineDiseases", summary.getDiseaseStatistics().getEndocrineDiseases(),
            "respiratoryDiseases", summary.getDiseaseStatistics().getRespiratoryDiseases(),
            "profile", summary.getProfile()
        );
    }

    private String getDiseaseCategory(Long diseaseId) {
        if (diseaseId == null) {
            return "other";
        }
        return diseaseTypeRepository.findById(diseaseId)
                .map(DiseaseType::getCategory)
                .orElse("other");
    }

    private PatientDiseaseDTO convertToDTOWithDiseaseName(PatientDisease patientDisease) {
        DiseaseType diseaseType = patientDisease.getDiseaseId() != null 
                ? diseaseTypeRepository.findById(patientDisease.getDiseaseId()).orElse(null) 
                : null;
        PatientDiseaseDTO dto = new PatientDiseaseDTO();
        dto.setId(patientDisease.getId());
        dto.setUserId(patientDisease.getUserId());
        dto.setDiseaseId(patientDisease.getDiseaseId());
        dto.setDiseaseName(diseaseType != null ? diseaseType.getName() : "");
        dto.setCategory(diseaseType != null ? diseaseType.getCategory() : "");
        dto.setDiagnosisDate(patientDisease.getDiagnosisDate());
        dto.setDiagnosisStatus(patientDisease.getDiagnosisStatus());
        dto.setSeverity(patientDisease.getSeverity());
        dto.setStage(patientDisease.getStage());
        dto.setIsActive(patientDisease.getIsActive());
        dto.setNotes(patientDisease.getNotes());
        dto.setDiagnosedBy(patientDisease.getDiagnosedBy());
        dto.setFirstDiagnosedAt(patientDisease.getFirstDiagnosedAt());
        dto.setCreatedAt(patientDisease.getCreatedAt());
        dto.setUpdatedAt(patientDisease.getUpdatedAt());
        return dto;
    }
}
