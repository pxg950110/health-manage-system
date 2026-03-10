package com.health.datacenter.data.service;

import com.health.datacenter.data.dto.DiseaseTypeDTO;
import com.health.datacenter.data.entity.DiseaseType;
import com.health.datacenter.data.repository.DiseaseTypeRepository;
import com.health.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DiseaseTypeService {

    private final DiseaseTypeRepository diseaseTypeRepository;

    public List<DiseaseTypeDTO> getAllDiseaseTypes() {
        List<DiseaseType> diseaseTypes = diseaseTypeRepository.findAll(Sort.by(Sort.Direction.ASC, "name"));

        return diseaseTypes.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<DiseaseTypeDTO> getDiseaseTypesByCategory(String category) {
        List<DiseaseType> diseaseTypes = diseaseTypeRepository.findByCategory(category);

        return diseaseTypes.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public DiseaseTypeDTO getDiseaseTypeById(Long id) {
        DiseaseType diseaseType = diseaseTypeRepository.findById(id)
                .orElseThrow(() -> new BusinessException("疾病类型不存在"));
        return convertToDTO(diseaseType);
    }

    public DiseaseTypeDTO getDiseaseTypeByName(String name) {
        List<DiseaseType> diseaseTypes = diseaseTypeRepository.findByNameContaining(name);
        if (diseaseTypes.isEmpty()) {
            throw new BusinessException("疾病类型不存在");
        }
        return convertToDTO(diseaseTypes.get(0));
    }

    private DiseaseTypeDTO convertToDTO(DiseaseType diseaseType) {
        DiseaseTypeDTO dto = new DiseaseTypeDTO();
        BeanUtils.copyProperties(diseaseType, dto);
        return dto;
    }
}
