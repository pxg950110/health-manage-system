package com.health.usercenter.management.service.impl;

import com.health.usercenter.management.dto.FamilyHistoryDTO;
import com.health.usercenter.management.entity.PatientFamilyHistory;
import com.health.usercenter.management.repository.PatientFamilyHistoryRepository;
import com.health.usercenter.management.service.PatientFamilyHistoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 患者家族史服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PatientFamilyHistoryServiceImpl implements PatientFamilyHistoryService {

    private final PatientFamilyHistoryRepository familyHistoryRepository;

    @Override
    public List<FamilyHistoryDTO> getByPatientId(Long patientId) {
        List<PatientFamilyHistory> histories = familyHistoryRepository
                .findByPatientIdOrderByCreatedAtDesc(patientId);
        return histories.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<FamilyHistoryDTO> getFirstDegreeRelatives(Long patientId) {
        List<PatientFamilyHistory> histories = familyHistoryRepository
                .findFirstDegreeRelatives(patientId);
        return histories.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<FamilyHistoryDTO> getByPatientIdAndRelationship(Long patientId, String relationship) {
        List<PatientFamilyHistory> histories = familyHistoryRepository
                .findByPatientIdAndRelationship(patientId, relationship);
        return histories.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public FamilyHistoryDTO getById(Long id) {
        PatientFamilyHistory history = familyHistoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("家族史记录不存在: " + id));
        return convertToDTO(history);
    }

    @Override
    @Transactional
    public FamilyHistoryDTO create(Long patientId, FamilyHistoryDTO dto) {
        PatientFamilyHistory history = convertToEntity(dto);
        history.setPatientId(patientId);
        history = familyHistoryRepository.save(history);
        log.info("创建家族史记录成功, patientId={}, historyId={}", patientId, history.getId());
        return convertToDTO(history);
    }

    @Override
    @Transactional
    public FamilyHistoryDTO update(Long id, FamilyHistoryDTO dto) {
        PatientFamilyHistory history = familyHistoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("家族史记录不存在: " + id));

        // 更新字段
        if (dto.getRelationship() != null) {
            history.setRelationship(dto.getRelationship());
        }
        if (dto.getRelativeName() != null) {
            history.setRelativeName(dto.getRelativeName());
        }
        if (dto.getDiseaseName() != null) {
            history.setDiseaseName(dto.getDiseaseName());
        }
        if (dto.getIcdCode() != null) {
            history.setIcdCode(dto.getIcdCode());
        }
        if (dto.getDiagnosisAge() != null) {
            history.setDiagnosisAge(dto.getDiagnosisAge());
        }
        if (dto.getIsDeceased() != null) {
            history.setIsDeceased(dto.getIsDeceased());
        }
        if (dto.getDeathAge() != null) {
            history.setDeathAge(dto.getDeathAge());
        }
        if (dto.getDeathCause() != null) {
            history.setDeathCause(dto.getDeathCause());
        }
        if (dto.getNotes() != null) {
            history.setNotes(dto.getNotes());
        }

        history = familyHistoryRepository.save(history);
        log.info("更新家族史记录成功, historyId={}", id);
        return convertToDTO(history);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        familyHistoryRepository.deleteById(id);
        log.info("删除家族史记录成功, historyId={}", id);
    }

    @Override
    @Transactional
    public void deleteByPatientId(Long patientId) {
        familyHistoryRepository.deleteByPatientId(patientId);
        log.info("删除患者所有家族史记录成功, patientId={}", patientId);
    }

    @Override
    public long countByPatientId(Long patientId) {
        return familyHistoryRepository.countByPatientId(patientId);
    }

    @Override
    public List<FamilyHistoryDTO> searchByDiseaseName(Long patientId, String diseaseName) {
        List<PatientFamilyHistory> histories = familyHistoryRepository
                .findByPatientIdAndDiseaseNameContaining(patientId, diseaseName);
        return histories.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * 实体转DTO
     */
    private FamilyHistoryDTO convertToDTO(PatientFamilyHistory entity) {
        return FamilyHistoryDTO.builder()
                .id(entity.getId())
                .patientId(entity.getPatientId())
                .relationship(entity.getRelationship())
                .relativeName(entity.getRelativeName())
                .diseaseName(entity.getDiseaseName())
                .icdCode(entity.getIcdCode())
                .diagnosisAge(entity.getDiagnosisAge())
                .isDeceased(entity.getIsDeceased())
                .deathAge(entity.getDeathAge())
                .deathCause(entity.getDeathCause())
                .notes(entity.getNotes())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    /**
     * DTO转实体
     */
    private PatientFamilyHistory convertToEntity(FamilyHistoryDTO dto) {
        PatientFamilyHistory entity = new PatientFamilyHistory();
        entity.setRelationship(dto.getRelationship());
        entity.setRelativeName(dto.getRelativeName());
        entity.setDiseaseName(dto.getDiseaseName());
        entity.setIcdCode(dto.getIcdCode());
        entity.setDiagnosisAge(dto.getDiagnosisAge());
        entity.setIsDeceased(dto.getIsDeceased() != null ? dto.getIsDeceased() : false);
        entity.setDeathAge(dto.getDeathAge());
        entity.setDeathCause(dto.getDeathCause());
        entity.setNotes(dto.getNotes());
        return entity;
    }
}
