package com.health.datacenter.data.service;

import com.health.common.context.UserContext;
import com.health.common.exception.BusinessException;
import com.health.datacenter.data.dto.CreatePatientDiseaseRequest;
import com.health.datacenter.data.dto.PatientDiseaseDTO;
import com.health.datacenter.data.entity.DiseaseType;
import com.health.datacenter.data.entity.PatientDisease;
import com.health.datacenter.data.repository.DiseaseTypeRepository;
import com.health.datacenter.data.repository.PatientDiseaseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PatientDiseaseService {

    private final PatientDiseaseRepository patientDiseaseRepository;
    private final DiseaseTypeRepository diseaseTypeRepository;

    public List<PatientDiseaseDTO> getPatientDiseases() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        List<PatientDisease> patientDiseases = patientDiseaseRepository.findByUserId(userId);
        return patientDiseases.stream()
                .map(pd -> convertToDTO(pd, diseaseTypeRepository.findById(pd.getDiseaseId()).orElse(null)))
                .toList();
    }

    public List<PatientDiseaseDTO> getActiveDiseases() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        List<PatientDisease> patientDiseases = patientDiseaseRepository.findByUserIdAndIsActiveTrue(userId);
        return patientDiseases.stream()
                .map(pd -> convertToDTO(pd, diseaseTypeRepository.findById(pd.getDiseaseId()).orElse(null)))
                .toList();
    }

    @Transactional
    public PatientDiseaseDTO addPatientDisease(CreatePatientDiseaseRequest request) {
        DiseaseType diseaseType = diseaseTypeRepository.findById(request.getDiseaseId())
                .orElseThrow(() -> new BusinessException("疾病类型不存在"));

        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        List<PatientDisease> existing = patientDiseaseRepository.findByUserIdAndIsActiveTrue(userId)
                .stream()
                .filter(pd -> pd.getDiseaseId().equals(request.getDiseaseId()))
                .toList();
        
        if (!existing.isEmpty()) {
            throw new BusinessException("该疾病记录已存在且为活动性疾病");
        }

        PatientDisease patientDisease = new PatientDisease();
        patientDisease.setUserId(userId);
        patientDisease.setDiseaseId(request.getDiseaseId());
        patientDisease.setDiagnosisDate(request.getDiagnosisDate());
        patientDisease.setDiagnosisStatus(request.getDiagnosisStatus() != null ? request.getDiagnosisStatus() : "confirmed");
        patientDisease.setSeverity(request.getSeverity());
        patientDisease.setStage(request.getStage());
        patientDisease.setIsActive(true);
        patientDisease.setNotes(request.getNotes());
        patientDisease.setDiagnosedBy(request.getDiagnosedBy());
        patientDisease.setFirstDiagnosedAt(LocalDateTime.now());

        patientDiseaseRepository.save(patientDisease);

        log.info("患者疾病记录已创建，userId: {}, diseaseId: {}", userId, request.getDiseaseId());

        return convertToDTO(patientDisease, diseaseType);
    }

    @Transactional
    public PatientDiseaseDTO updatePatientDisease(Long id, CreatePatientDiseaseRequest request) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        PatientDisease patientDisease = patientDiseaseRepository.findById(id)
                .orElseThrow(() -> new BusinessException("疾病记录不存在"));

        if (!patientDisease.getUserId().equals(userId)) {
            throw new BusinessException("无权修改该疾病记录");
        }

        DiseaseType diseaseType = diseaseTypeRepository.findById(request.getDiseaseId())
                .orElseThrow(() -> new BusinessException("疾病类型不存在"));

        if (request.getDiagnosisDate() != null) {
            patientDisease.setDiagnosisDate(request.getDiagnosisDate());
        }
        if (request.getDiagnosisStatus() != null) {
            patientDisease.setDiagnosisStatus(request.getDiagnosisStatus());
        }
        if (request.getSeverity() != null) {
            patientDisease.setSeverity(request.getSeverity());
        }
        if (request.getStage() != null) {
            patientDisease.setStage(request.getStage());
        }
        if (request.getNotes() != null) {
            patientDisease.setNotes(request.getNotes());
        }
        if (request.getDiagnosedBy() != null) {
            patientDisease.setDiagnosedBy(request.getDiagnosedBy());
        }

        patientDisease.setDiseaseId(request.getDiseaseId());

        patientDiseaseRepository.save(patientDisease);

        log.info("患者疾病记录已更新，id: {}", id);

        return convertToDTO(patientDisease, diseaseType);
    }

    @Transactional
    public void deactivatePatientDisease(Long id) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        PatientDisease patientDisease = patientDiseaseRepository.findById(id)
                .orElseThrow(() -> new BusinessException("疾病记录不存在"));

        if (!patientDisease.getUserId().equals(userId)) {
            throw new BusinessException("无权修改该疾病记录");
        }

        patientDisease.setIsActive(false);
        patientDiseaseRepository.save(patientDisease);

        log.info("患者疾病记录已停用，id: {}", id);
    }

    private PatientDiseaseDTO convertToDTO(PatientDisease patientDisease, DiseaseType diseaseType) {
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
