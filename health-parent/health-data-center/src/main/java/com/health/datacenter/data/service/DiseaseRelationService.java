package com.health.datacenter.data.service;

import com.health.common.exception.BusinessException;
import com.health.datacenter.data.dto.MedicationDTO;
import com.health.datacenter.data.dto.LabTestDTO;
import com.health.datacenter.data.dto.DiseaseDetailDTO;
import com.health.datacenter.data.dto.DiseaseComplicationDTO;
import com.health.datacenter.data.entity.DiseaseType;
import com.health.datacenter.data.entity.DiseaseMedication;
import com.health.datacenter.data.entity.DiseaseLabTest;
import com.health.datacenter.data.entity.DiseaseComplication;
import com.health.datacenter.data.repository.DiseaseTypeRepository;
import com.health.datacenter.data.repository.DiseaseMedicationRepository;
import com.health.datacenter.data.repository.DiseaseLabTestRepository;
import com.health.datacenter.data.repository.DiseaseComplicationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DiseaseRelationService {

    private final DiseaseTypeRepository diseaseTypeRepository;
    private final DiseaseMedicationRepository diseaseMedicationRepository;
    private final DiseaseLabTestRepository diseaseLabTestRepository;
    private final DiseaseComplicationRepository diseaseComplicationRepository;
    private final MedicationService medicationService;
    private final LabTestService labTestService;

    public DiseaseDetailDTO getDiseaseWithAllDetails(Long diseaseId) {
        DiseaseType disease = diseaseTypeRepository.findById(diseaseId)
                .orElseThrow(() -> new BusinessException("疾病不存在"));

        DiseaseDetailDTO dto = new DiseaseDetailDTO();
        BeanUtils.copyProperties(disease, dto);

        List<DiseaseMedication> diseaseMedications = diseaseMedicationRepository.findByDiseaseId(diseaseId);
        List<DiseaseLabTest> diseaseLabTests = diseaseLabTestRepository.findByDiseaseId(diseaseId);
        List<DiseaseComplication> complications = diseaseComplicationRepository.findByDiseaseId(diseaseId);

        if (!diseaseMedications.isEmpty()) {
            dto.setMedications(diseaseMedications.stream()
                    .map(dm -> medicationService.getMedicationById(dm.getMedicationId()))
                    .collect(Collectors.toList()));
        }

        if (!diseaseLabTests.isEmpty()) {
            dto.setLabTests(diseaseLabTests.stream()
                    .map(dlt -> labTestService.getLabTestById(dlt.getLabTestId()))
                    .collect(Collectors.toList()));
        }

        if (!complications.isEmpty()) {
            dto.setComplications(complications.stream()
                    .map(this::convertComplicationToDTO)
                    .collect(Collectors.toList()));
        }

        return dto;
    }

    public List<MedicationDTO> getDiseaseMedications(Long diseaseId) {
        List<DiseaseMedication> diseaseMedications = diseaseMedicationRepository.findByDiseaseId(diseaseId);
        return diseaseMedications.stream()
                .map(dm -> medicationService.getMedicationById(dm.getMedicationId()))
                .collect(Collectors.toList());
    }

    public List<LabTestDTO> getDiseaseLabTests(Long diseaseId) {
        List<DiseaseLabTest> diseaseLabTests = diseaseLabTestRepository.findByDiseaseId(diseaseId);
        return diseaseLabTests.stream()
                .map(dlt -> labTestService.getLabTestById(dlt.getLabTestId()))
                .collect(Collectors.toList());
    }

    public List<DiseaseComplicationDTO> getDiseaseComplications(Long diseaseId) {
        List<DiseaseComplication> complications = diseaseComplicationRepository.findByDiseaseId(diseaseId);
        return complications.stream()
                .map(this::convertComplicationToDTO)
                .collect(Collectors.toList());
    }

    private DiseaseComplicationDTO convertComplicationToDTO(DiseaseComplication complication) {
        DiseaseComplicationDTO dto = new DiseaseComplicationDTO();
        BeanUtils.copyProperties(complication, dto);
        dto.setDiseaseName("");
        return dto;
    }
}
