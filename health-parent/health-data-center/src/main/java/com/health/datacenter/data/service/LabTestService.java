package com.health.datacenter.data.service;

import com.health.common.exception.BusinessException;
import com.health.datacenter.data.dto.LabTestDTO;
import com.health.datacenter.data.entity.LabTest;
import com.health.datacenter.data.repository.LabTestRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class LabTestService {

    private final LabTestRepository labTestRepository;

    public List<LabTestDTO> getAllLabTests() {
        List<LabTest> labTests = labTestRepository.findAll();
        return labTests.stream()
                .map(this::convertToDTO)
                .toList();
    }

    public List<LabTestDTO> getLabTestsByCategory(String category) {
        List<LabTest> labTests = labTestRepository.findByCategory(category);
        return labTests.stream()
                .map(this::convertToDTO)
                .toList();
    }

    public List<LabTestDTO> searchLabTests(String keyword) {
        List<LabTest> labTests = labTestRepository.findByNameContaining(keyword);
        return labTests.stream()
                .map(this::convertToDTO)
                .toList();
    }

    public LabTestDTO getLabTestById(Long id) {
        LabTest labTest = labTestRepository.findById(id)
                .orElseThrow(() -> new BusinessException("检查项目不存在"));
        return convertToDTO(labTest);
    }

    private LabTestDTO convertToDTO(LabTest labTest) {
        LabTestDTO dto = new LabTestDTO();
        BeanUtils.copyProperties(labTest, dto);
        return dto;
    }
}
