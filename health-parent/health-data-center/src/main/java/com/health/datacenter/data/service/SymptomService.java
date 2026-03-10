package com.health.datacenter.data.service;

import com.health.common.exception.BusinessException;
import com.health.datacenter.data.dto.SymptomDTO;
import com.health.datacenter.data.dto.SymptomSearchRequest;
import com.health.datacenter.data.entity.Symptom;
import com.health.datacenter.data.repository.SymptomRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SymptomService {

    private final SymptomRepository symptomRepository;

    public List<SymptomDTO> getAllSymptoms() {
        List<Symptom> symptoms = symptomRepository.findAll();
        return symptoms.stream()
                .map(this::convertToDTO)
                .toList();
    }

    public List<SymptomDTO> getSymptomsByCategory(String category) {
        List<Symptom> symptoms = symptomRepository.findByCategory(category);
        return symptoms.stream()
                .map(this::convertToDTO)
                .toList();
    }

    public List<SymptomDTO> getSymptomsByBodyPart(String bodyPart) {
        List<Symptom> symptoms = symptomRepository.findByBodyPart(bodyPart);
        return symptoms.stream()
                .map(this::convertToDTO)
                .toList();
    }

    public List<SymptomDTO> searchSymptoms(SymptomSearchRequest request) {
        List<Symptom> symptoms;
        
        if (request.getName() != null && !request.getName().isEmpty()) {
            symptoms = symptomRepository.findByNameContaining(request.getName());
        } else if (request.getCategory() != null && !request.getCategory().isEmpty()) {
            symptoms = symptomRepository.findByCategory(request.getCategory());
        } else if (request.getBodyPart() != null && !request.getBodyPart().isEmpty()) {
            symptoms = symptomRepository.findByBodyPart(request.getBodyPart());
        } else {
            symptoms = symptomRepository.findAll(Sort.by(Sort.Direction.ASC, "name"));
        }

        return symptoms.stream()
                .map(this::convertToDTO)
                .toList();
    }

    public SymptomDTO getSymptomById(Long id) {
        Symptom symptom = symptomRepository.findById(id)
                .orElseThrow(() -> new BusinessException("症状不存在"));
        return convertToDTO(symptom);
    }

    private SymptomDTO convertToDTO(Symptom symptom) {
        SymptomDTO dto = new SymptomDTO();
        dto.setId(symptom.getId());
        dto.setName(symptom.getName());
        dto.setNameEn(symptom.getNameEn());
        dto.setCategory(symptom.getCategory());
        dto.setBodyPart(symptom.getBodyPart());
        dto.setDescription(symptom.getDescription());
        dto.setSeverityLevels(symptom.getSeverityLevels());
        dto.setRelatedDiseases(symptom.getRelatedDiseases());
        dto.setCommonCauses(symptom.getCommonCauses());
        dto.setWhenToSeeDoctor(symptom.getWhenToSeeDoctor());
        dto.setCreatedAt(symptom.getCreatedAt());
        dto.setUpdatedAt(symptom.getUpdatedAt());
        return dto;
    }
}
