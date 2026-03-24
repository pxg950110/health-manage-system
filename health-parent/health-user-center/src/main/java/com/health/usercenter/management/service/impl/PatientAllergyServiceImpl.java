package com.health.usercenter.management.service.impl;

import com.health.usercenter.management.dto.AllergyDTO;
import com.health.usercenter.management.entity.PatientAllergy;
import com.health.usercenter.management.repository.PatientAllergyRepository;
import com.health.usercenter.management.service.PatientAllergyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 患者过敏史服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PatientAllergyServiceImpl implements PatientAllergyService {

    private final PatientAllergyRepository allergyRepository;

    @Override
    public List<AllergyDTO> getByPatientId(Long patientId) {
        List<PatientAllergy> allergies = allergyRepository.findByPatientIdOrderBySeverity(patientId);
        return allergies.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<AllergyDTO> getByPatientIdAndType(Long patientId, String allergenType) {
        List<PatientAllergy> allergies = allergyRepository
                .findByPatientIdAndAllergenTypeAndIsActiveTrue(patientId, allergenType);
        return allergies.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public AllergyDTO getById(Long id) {
        PatientAllergy allergy = allergyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("过敏史记录不存在: " + id));
        return convertToDTO(allergy);
    }

    @Override
    @Transactional
    public AllergyDTO create(Long patientId, AllergyDTO dto) {
        // 检查是否已存在相同过敏原
        if (allergyRepository.existsByPatientIdAndAllergenNameAndIsActiveTrue(patientId, dto.getAllergenName())) {
            throw new RuntimeException("该过敏原已存在: " + dto.getAllergenName());
        }

        PatientAllergy allergy = convertToEntity(dto);
        allergy.setPatientId(patientId);
        allergy.setIsActive(true);
        allergy = allergyRepository.save(allergy);
        log.info("创建过敏史记录成功, patientId={}, allergyId={}", patientId, allergy.getId());
        return convertToDTO(allergy);
    }

    @Override
    @Transactional
    public AllergyDTO update(Long id, AllergyDTO dto) {
        PatientAllergy allergy = allergyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("过敏史记录不存在: " + id));

        // 更新字段
        if (dto.getAllergenType() != null) {
            allergy.setAllergenType(dto.getAllergenType());
        }
        if (dto.getAllergenName() != null) {
            allergy.setAllergenName(dto.getAllergenName());
        }
        if (dto.getAllergenCode() != null) {
            allergy.setAllergenCode(dto.getAllergenCode());
        }
        if (dto.getSeverity() != null) {
            allergy.setSeverity(dto.getSeverity());
        }
        if (dto.getReactionSymptoms() != null) {
            allergy.setReactionSymptoms(dto.getReactionSymptoms());
        }
        if (dto.getFirstOccurrenceDate() != null) {
            allergy.setFirstOccurrenceDate(dto.getFirstOccurrenceDate());
        }
        if (dto.getLastOccurrenceDate() != null) {
            allergy.setLastOccurrenceDate(dto.getLastOccurrenceDate());
        }
        if (dto.getConfirmedMethod() != null) {
            allergy.setConfirmedMethod(dto.getConfirmedMethod());
        }
        if (dto.getNotes() != null) {
            allergy.setNotes(dto.getNotes());
        }

        allergy = allergyRepository.save(allergy);
        log.info("更新过敏史记录成功, allergyId={}", id);
        return convertToDTO(allergy);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        allergyRepository.deleteById(id);
        log.info("删除过敏史记录成功, allergyId={}", id);
    }

    @Override
    @Transactional
    public void deleteByPatientId(Long patientId) {
        allergyRepository.deleteByPatientId(patientId);
        log.info("删除患者所有过敏史记录成功, patientId={}", patientId);
    }

    @Override
    public long countByPatientId(Long patientId) {
        return allergyRepository.countByPatientIdAndIsActiveTrue(patientId);
    }

    @Override
    public boolean existsAllergy(Long patientId, String allergenName) {
        return allergyRepository.existsByPatientIdAndAllergenNameAndIsActiveTrue(patientId, allergenName);
    }

    /**
     * 实体转DTO
     */
    private AllergyDTO convertToDTO(PatientAllergy entity) {
        return AllergyDTO.builder()
                .id(entity.getId())
                .patientId(entity.getPatientId())
                .allergenType(entity.getAllergenType())
                .allergenName(entity.getAllergenName())
                .allergenCode(entity.getAllergenCode())
                .severity(entity.getSeverity())
                .reactionSymptoms(entity.getReactionSymptoms())
                .firstOccurrenceDate(entity.getFirstOccurrenceDate())
                .lastOccurrenceDate(entity.getLastOccurrenceDate())
                .confirmedMethod(entity.getConfirmedMethod())
                .notes(entity.getNotes())
                .isActive(entity.getIsActive())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    /**
     * DTO转实体
     */
    private PatientAllergy convertToEntity(AllergyDTO dto) {
        PatientAllergy entity = new PatientAllergy();
        entity.setAllergenType(dto.getAllergenType());
        entity.setAllergenName(dto.getAllergenName());
        entity.setAllergenCode(dto.getAllergenCode());
        entity.setSeverity(dto.getSeverity() != null ? dto.getSeverity() : "mild");
        entity.setReactionSymptoms(dto.getReactionSymptoms());
        entity.setFirstOccurrenceDate(dto.getFirstOccurrenceDate());
        entity.setLastOccurrenceDate(dto.getLastOccurrenceDate());
        entity.setConfirmedMethod(dto.getConfirmedMethod());
        entity.setNotes(dto.getNotes());
        return entity;
    }
}
