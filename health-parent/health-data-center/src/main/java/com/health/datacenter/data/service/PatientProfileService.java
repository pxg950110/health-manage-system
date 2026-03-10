package com.health.datacenter.data.service;

import com.health.common.context.UserContext;
import com.health.common.exception.BusinessException;
import com.health.datacenter.data.dto.CreatePatientProfileRequest;
import com.health.datacenter.data.dto.PatientProfileDTO;
import com.health.datacenter.data.dto.UpdatePatientProfileRequest;
import com.health.datacenter.data.entity.PatientProfile;
import com.health.datacenter.data.repository.PatientProfileRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class PatientProfileService {

    private final PatientProfileRepository patientProfileRepository;
    private final ObjectMapper objectMapper;

    public PatientProfileDTO getProfileByUserId(Long userId) {
        Optional<PatientProfile> profileOpt = patientProfileRepository.findByUserId(userId);
        
        if (profileOpt.isEmpty()) {
            PatientProfileDTO dto = new PatientProfileDTO();
            dto.setUserId(userId);
            return dto;
        }

        return convertToDTO(profileOpt.get());
    }

    @Transactional
    public PatientProfileDTO createProfile(CreatePatientProfileRequest request) {
        if (patientProfileRepository.findByUserId(request.getUserId()).isPresent()) {
            throw new BusinessException("患者档案已存在");
        }

        PatientProfile profile = new PatientProfile();
        profile.setUserId(request.getUserId());
        profile.setBloodType(request.getBloodType());
        profile.setAllergies(request.getAllergies());
        profile.setChronicDiseases(request.getChronicDiseases());
        profile.setCurrentMedications(request.getCurrentMedications());
        profile.setPastSurgeries(request.getPastSurgeries());
        profile.setFamilyMedicalHistory(request.getFamilyMedicalHistory());
        profile.setEmergencyContact(request.getEmergencyContact());
        profile.setPrimaryPhysician(request.getPrimaryPhysician());
        profile.setInsuranceInfo(request.getInsuranceInfo());
        profile.setLifestyleFactors(request.getLifestyleFactors());
        profile.setCreatedAt(LocalDateTime.now());

        patientProfileRepository.save(profile);

        return convertToDTO(profile);
    }

    @Transactional
    public PatientProfileDTO updateProfile(UpdatePatientProfileRequest request) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        PatientProfile profile = patientProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new BusinessException("患者档案不存在"));

        if (request.getBloodType() != null) {
            profile.setBloodType(request.getBloodType());
        }
        if (request.getAllergies() != null) {
            profile.setAllergies(request.getAllergies());
        }
        if (request.getChronicDiseases() != null) {
            profile.setChronicDiseases(request.getChronicDiseases());
        }
        if (request.getCurrentMedications() != null) {
            profile.setCurrentMedications(request.getCurrentMedications());
        }
        if (request.getPastSurgeries() != null) {
            profile.setPastSurgeries(request.getPastSurgeries());
        }
        if (request.getFamilyMedicalHistory() != null) {
            profile.setFamilyMedicalHistory(request.getFamilyMedicalHistory());
        }
        if (request.getEmergencyContact() != null) {
            profile.setEmergencyContact(request.getEmergencyContact());
        }
        if (request.getPrimaryPhysician() != null) {
            profile.setPrimaryPhysician(request.getPrimaryPhysician());
        }
        if (request.getInsuranceInfo() != null) {
            profile.setInsuranceInfo(request.getInsuranceInfo());
        }
        if (request.getLifestyleFactors() != null) {
            profile.setLifestyleFactors(request.getLifestyleFactors());
        }
        
        profile.setUpdatedAt(LocalDateTime.now());

        patientProfileRepository.save(profile);

        return convertToDTO(profile);
    }

    @Transactional
    public void deleteProfile() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        PatientProfile profile = patientProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new BusinessException("患者档案不存在"));

        patientProfileRepository.delete(profile);

        log.info("患者档案已删除，userId: {}", userId);
    }

    private PatientProfileDTO convertToDTO(PatientProfile profile) {
        PatientProfileDTO dto = new PatientProfileDTO();
        dto.setId(profile.getId());
        dto.setUserId(profile.getUserId());
        dto.setUsername(null);
        dto.setBloodType(profile.getBloodType());
        dto.setAllergies(profile.getAllergies());
        dto.setChronicDiseases(profile.getChronicDiseases());
        dto.setCurrentMedications(profile.getCurrentMedications());
        dto.setPastSurgeries(profile.getPastSurgeries());
        dto.setFamilyMedicalHistory(profile.getFamilyMedicalHistory());
        dto.setEmergencyContact(profile.getEmergencyContact());
        dto.setPrimaryPhysician(profile.getPrimaryPhysician());
        dto.setInsuranceInfo(profile.getInsuranceInfo());
        dto.setLifestyleFactors(profile.getLifestyleFactors());
        dto.setCreatedAt(profile.getCreatedAt());
        dto.setUpdatedAt(profile.getUpdatedAt());
        return dto;
    }
}
