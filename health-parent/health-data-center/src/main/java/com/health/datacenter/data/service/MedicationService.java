package com.health.datacenter.data.service;

import com.health.common.exception.BusinessException;
import com.health.datacenter.data.dto.MedicationDTO;
import com.health.datacenter.data.dto.MedicationSearchRequest;
import com.health.datacenter.data.entity.Medication;
import com.health.datacenter.data.repository.MedicationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class MedicationService {

    private final MedicationRepository medicationRepository;

    public List<MedicationDTO> getAllMedications() {
        List<Medication> medications = medicationRepository.findAll();
        return medications.stream()
                .map(this::convertToDTO)
                .toList();
    }

    public List<MedicationDTO> getMedicationsByCategory(String category) {
        List<Medication> medications = medicationRepository.findByCategory(category);
        return medications.stream()
                .map(this::convertToDTO)
                .toList();
    }

    public List<MedicationDTO> searchMedications(MedicationSearchRequest request) {
        List<Medication> medications;
        
        if (request.getName() != null && !request.getName().isEmpty()) {
            medications = medicationRepository.findByNameContaining(request.getName());
        } else if (request.getCategory() != null && !request.getCategory().isEmpty()) {
            medications = medicationRepository.findByCategory(request.getCategory());
        } else if (request.getActiveOnly() != null && request.getActiveOnly()) {
            medications = medicationRepository.findByIsActiveTrue();
        } else {
            medications = medicationRepository.findAll(Sort.by(Sort.Direction.ASC, "name"));
        }

        return medications.stream()
                .map(this::convertToDTO)
                .toList();
    }

    public MedicationDTO getMedicationById(Long id) {
        Medication medication = medicationRepository.findById(id)
                .orElseThrow(() -> new BusinessException("药品不存在"));
        return convertToDTO(medication);
    }

    private MedicationDTO convertToDTO(Medication medication) {
        MedicationDTO dto = new MedicationDTO();
        BeanUtils.copyProperties(medication, dto);
        return dto;
    }
}
