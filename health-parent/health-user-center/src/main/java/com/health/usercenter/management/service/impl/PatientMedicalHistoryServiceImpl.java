package com.health.usercenter.management.service.impl;

import com.health.usercenter.management.dto.MedicalHistoryDTO;
import com.health.usercenter.management.entity.PatientMedicalHistory;
import com.health.usercenter.management.repository.PatientMedicalHistoryRepository;
import com.health.usercenter.management.service.PatientMedicalHistoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 患者病史服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PatientMedicalHistoryServiceImpl implements PatientMedicalHistoryService {

    private final PatientMedicalHistoryRepository medicalHistoryRepository;

    @Override
    public List<MedicalHistoryDTO> getByPatientId(Long patientId) {
        List<PatientMedicalHistory> histories = medicalHistoryRepository
                .findByPatientIdOrderByDiagnosisDateDesc(patientId);
        return histories.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<MedicalHistoryDTO> getByPatientIdAndType(Long patientId, String historyType) {
        List<PatientMedicalHistory> histories = medicalHistoryRepository
                .findByPatientIdAndHistoryTypeOrderByDiagnosisDateDesc(patientId, historyType);
        return histories.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public MedicalHistoryDTO getById(Long id) {
        PatientMedicalHistory history = medicalHistoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("病史记录不存在: " + id));
        return convertToDTO(history);
    }

    @Override
    @Transactional
    public MedicalHistoryDTO create(Long patientId, MedicalHistoryDTO dto) {
        PatientMedicalHistory history = convertToEntity(dto);
        history.setPatientId(patientId);
        history.setCreatedBy(dto.getCreatedBy());
        history = medicalHistoryRepository.save(history);
        log.info("创建病史记录成功, patientId={}, historyId={}", patientId, history.getId());
        return convertToDTO(history);
    }

    @Override
    @Transactional
    public MedicalHistoryDTO update(Long id, MedicalHistoryDTO dto) {
        PatientMedicalHistory history = medicalHistoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("病史记录不存在: " + id));

        // 更新字段
        if (dto.getHistoryType() != null) {
            history.setHistoryType(dto.getHistoryType());
        }
        if (dto.getDiseaseName() != null) {
            history.setDiseaseName(dto.getDiseaseName());
        }
        if (dto.getIcdCode() != null) {
            history.setIcdCode(dto.getIcdCode());
        }
        if (dto.getDiagnosisDate() != null) {
            history.setDiagnosisDate(dto.getDiagnosisDate());
        }
        if (dto.getTreatmentHospital() != null) {
            history.setTreatmentHospital(dto.getTreatmentHospital());
        }
        if (dto.getTreatmentSummary() != null) {
            history.setTreatmentSummary(dto.getTreatmentSummary());
        }
        if (dto.getRecoveryStatus() != null) {
            history.setRecoveryStatus(dto.getRecoveryStatus());
        }
        if (dto.getComplications() != null) {
            history.setComplications(dto.getComplications());
        }
        if (dto.getNotes() != null) {
            history.setNotes(dto.getNotes());
        }

        history = medicalHistoryRepository.save(history);
        log.info("更新病史记录成功, historyId={}", id);
        return convertToDTO(history);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        medicalHistoryRepository.deleteById(id);
        log.info("删除病史记录成功, historyId={}", id);
    }

    @Override
    @Transactional
    public void deleteByPatientId(Long patientId) {
        medicalHistoryRepository.deleteByPatientId(patientId);
        log.info("删除患者所有病史记录成功, patientId={}", patientId);
    }

    @Override
    public long countByPatientId(Long patientId) {
        return medicalHistoryRepository.countByPatientId(patientId);
    }

    /**
     * 实体转DTO
     */
    private MedicalHistoryDTO convertToDTO(PatientMedicalHistory entity) {
        return MedicalHistoryDTO.builder()
                .id(entity.getId())
                .patientId(entity.getPatientId())
                .historyType(entity.getHistoryType())
                .diseaseName(entity.getDiseaseName())
                .icdCode(entity.getIcdCode())
                .diagnosisDate(entity.getDiagnosisDate())
                .treatmentHospital(entity.getTreatmentHospital())
                .treatmentSummary(entity.getTreatmentSummary())
                .recoveryStatus(entity.getRecoveryStatus())
                .complications(entity.getComplications())
                .notes(entity.getNotes())
                .createdBy(entity.getCreatedBy())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    /**
     * DTO转实体
     */
    private PatientMedicalHistory convertToEntity(MedicalHistoryDTO dto) {
        PatientMedicalHistory entity = new PatientMedicalHistory();
        entity.setHistoryType(dto.getHistoryType());
        entity.setDiseaseName(dto.getDiseaseName());
        entity.setIcdCode(dto.getIcdCode());
        entity.setDiagnosisDate(dto.getDiagnosisDate());
        entity.setTreatmentHospital(dto.getTreatmentHospital());
        entity.setTreatmentSummary(dto.getTreatmentSummary());
        entity.setRecoveryStatus(dto.getRecoveryStatus());
        entity.setComplications(dto.getComplications());
        entity.setNotes(dto.getNotes());
        entity.setCreatedBy(dto.getCreatedBy());
        return entity;
    }
}
