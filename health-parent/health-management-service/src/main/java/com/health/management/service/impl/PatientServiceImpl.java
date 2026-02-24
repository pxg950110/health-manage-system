package com.health.management.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.management.dto.CreatePatientRequest;
import com.health.management.dto.PatientDTO;
import com.health.management.dto.TagDTO;
import com.health.management.entity.Patient;
import com.health.management.entity.Tag;
import com.health.management.repository.PatientRepository;
import com.health.management.repository.TagRepository;
import com.health.management.service.PatientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PatientServiceImpl implements PatientService {

    private final PatientRepository patientRepository;
    private final TagRepository tagRepository;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public PatientDTO createPatient(CreatePatientRequest request) {
        Patient patient = new Patient();
        mapRequestToEntity(request, patient);
        
        if (patient.getPatientNo() == null || patient.getPatientNo().isEmpty()) {
            patient.setPatientNo(generatePatientNo());
        }
        
        if (patientRepository.existsByPatientNo(patient.getPatientNo())) {
            throw new RuntimeException("患者编号已存在: " + patient.getPatientNo());
        }
        
        patient = patientRepository.save(patient);
        return convertToDTO(patient);
    }

    @Override
    @Transactional
    public PatientDTO updatePatient(Long id, CreatePatientRequest request) {
        Patient patient = patientRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("患者不存在: " + id));
        
        mapRequestToEntity(request, patient);
        patient = patientRepository.save(patient);
        return convertToDTO(patient);
    }

    @Override
    public PatientDTO getPatientById(Long id) {
        Patient patient = patientRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("患者不存在: " + id));
        return convertToDTO(patient);
    }

    @Override
    public PatientDTO getPatientByPatientNo(String patientNo) {
        Patient patient = patientRepository.findByPatientNo(patientNo)
            .orElseThrow(() -> new RuntimeException("患者不存在: " + patientNo));
        return convertToDTO(patient);
    }

    @Override
    public Page<PatientDTO> searchPatients(String name, String patientNo, String phone, 
                                           String status, String riskLevel, Pageable pageable) {
        Page<Patient> patients = patientRepository.searchPatients(name, patientNo, phone, status, riskLevel, pageable);
        return patients.map(this::convertToDTO);
    }

    @Override
    public Page<PatientDTO> getPatientsByStatus(String status, Pageable pageable) {
        return patientRepository.findByStatus(status, pageable).map(this::convertToDTO);
    }

    @Override
    public Page<PatientDTO> getPatientsByRiskLevel(String riskLevel, Pageable pageable) {
        return patientRepository.findByRiskLevel(riskLevel, pageable).map(this::convertToDTO);
    }

    @Override
    public Page<PatientDTO> getPatientsByDepartment(Long departmentId, Pageable pageable) {
        return patientRepository.findByDepartmentId(departmentId, pageable).map(this::convertToDTO);
    }

    @Override
    @Transactional
    public void updatePatientStatus(Long id, String status) {
        Patient patient = patientRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("患者不存在: " + id));
        patient.setStatus(status);
        patientRepository.save(patient);
    }

    @Override
    @Transactional
    public void updatePatientRiskLevel(Long id, String riskLevel) {
        Patient patient = patientRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("患者不存在: " + id));
        patient.setRiskLevel(riskLevel);
        patientRepository.save(patient);
    }

    @Override
    @Transactional
    public void assignDoctor(Long patientId, Long doctorId) {
        Patient patient = patientRepository.findById(patientId)
            .orElseThrow(() -> new RuntimeException("患者不存在: " + patientId));
        patient.setPrimaryDoctorId(doctorId);
        patientRepository.save(patient);
    }

    @Override
    @Transactional
    public void assignNurse(Long patientId, Long nurseId) {
        Patient patient = patientRepository.findById(patientId)
            .orElseThrow(() -> new RuntimeException("患者不存在: " + patientId));
        patient.setPrimaryNurseId(nurseId);
        patientRepository.save(patient);
    }

    @Override
    @Transactional
    public void addTags(Long patientId, List<Long> tagIds) {
        Patient patient = patientRepository.findById(patientId)
            .orElseThrow(() -> new RuntimeException("患者不存在: " + patientId));
        
        List<Long> currentTags = parseJsonToList(patient.getTags());
        for (Long tagId : tagIds) {
            if (!currentTags.contains(tagId)) {
                currentTags.add(tagId);
            }
        }
        patient.setTags(convertListToJson(currentTags));
        patientRepository.save(patient);
    }

    @Override
    @Transactional
    public void removeTags(Long patientId, List<Long> tagIds) {
        Patient patient = patientRepository.findById(patientId)
            .orElseThrow(() -> new RuntimeException("患者不存在: " + patientId));
        
        List<Long> currentTags = parseJsonToList(patient.getTags());
        currentTags.removeAll(tagIds);
        patient.setTags(convertListToJson(currentTags));
        patientRepository.save(patient);
    }

    @Override
    @Transactional
    public void deletePatient(Long id) {
        Patient patient = patientRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("患者不存在: " + id));
        patient.setStatus("archived");
        patientRepository.save(patient);
    }

    @Override
    public Map<String, Long> getPatientStatistics() {
        Map<String, Long> stats = new HashMap<>();
        stats.put("total", patientRepository.count());
        stats.put("active", patientRepository.countByStatus("active"));
        stats.put("hospitalized", patientRepository.countByStatus("hospitalized"));
        stats.put("highRisk", patientRepository.countByRiskLevel("high"));
        stats.put("criticalRisk", patientRepository.countByRiskLevel("critical"));
        return stats;
    }

    @Override
    public String generatePatientNo() {
        String prefix = "P";
        String dateStr = LocalDateTime.now().toString().substring(0, 10).replace("-", "");
        long count = patientRepository.count() + 1;
        return String.format("%s%s%04d", prefix, dateStr, count);
    }

    private void mapRequestToEntity(CreatePatientRequest request, Patient patient) {
        patient.setName(request.getName());
        patient.setPatientNo(request.getPatientNo());
        patient.setIdCard(request.getIdCard());
        patient.setGender(request.getGender());
        patient.setBirthDate(request.getBirthDate());
        patient.setPhone(request.getPhone());
        patient.setEmergencyContact(request.getEmergencyContact());
        patient.setEmergencyPhone(request.getEmergencyPhone());
        patient.setProvince(request.getProvince());
        patient.setCity(request.getCity());
        patient.setDistrict(request.getDistrict());
        patient.setAddress(request.getAddress());
        patient.setBloodType(request.getBloodType());
        patient.setAllergies(convertListToJson(request.getAllergies()));
        patient.setMedicalHistory(convertListToJson(request.getMedicalHistory()));
        patient.setFamilyHistory(convertListToJson(request.getFamilyHistory()));
        patient.setPrimaryDoctorId(request.getPrimaryDoctorId());
        patient.setPrimaryNurseId(request.getPrimaryNurseId());
        patient.setDepartmentId(request.getDepartmentId());
        if (request.getRiskLevel() != null) {
            patient.setRiskLevel(request.getRiskLevel());
        }
        patient.setTags(convertListToJson(request.getTags() != null ? 
            request.getTags().stream().map(t -> (Object) t).collect(Collectors.toList()) : null));
    }

    private PatientDTO convertToDTO(Patient patient) {
        PatientDTO dto = new PatientDTO();
        dto.setId(patient.getId());
        dto.setPatientNo(patient.getPatientNo());
        dto.setName(patient.getName());
        dto.setIdCard(patient.getIdCard());
        dto.setGender(patient.getGender());
        dto.setBirthDate(patient.getBirthDate());
        
        if (patient.getBirthDate() != null) {
            dto.setAge(Period.between(patient.getBirthDate(), LocalDate.now()).getYears());
        }
        
        dto.setPhone(patient.getPhone());
        dto.setEmergencyContact(patient.getEmergencyContact());
        dto.setEmergencyPhone(patient.getEmergencyPhone());
        dto.setProvince(patient.getProvince());
        dto.setCity(patient.getCity());
        dto.setDistrict(patient.getDistrict());
        dto.setAddress(patient.getAddress());
        dto.setBloodType(patient.getBloodType());
        dto.setAllergies(parseJsonToList(patient.getAllergies()));
        dto.setMedicalHistory(parseJsonToList(patient.getMedicalHistory()));
        dto.setFamilyHistory(parseJsonToList(patient.getFamilyHistory()));
        dto.setPrimaryDoctorId(patient.getPrimaryDoctorId());
        dto.setPrimaryNurseId(patient.getPrimaryNurseId());
        dto.setDepartmentId(patient.getDepartmentId());
        dto.setStatus(patient.getStatus());
        dto.setRiskLevel(patient.getRiskLevel());
        dto.setCreatedAt(patient.getCreatedAt());
        dto.setUpdatedAt(patient.getUpdatedAt());
        
        List<Long> tagIds = parseJsonToLongList(patient.getTags());
        if (!tagIds.isEmpty()) {
            List<Tag> tags = tagRepository.findAllById(tagIds);
            dto.setTags(tags.stream().map(this::convertTagToDTO).collect(Collectors.toList()));
        }
        
        return dto;
    }

    private TagDTO convertTagToDTO(Tag tag) {
        TagDTO dto = new TagDTO();
        dto.setId(tag.getId());
        dto.setCode(tag.getCode());
        dto.setName(tag.getName());
        dto.setColor(tag.getColor());
        dto.setIcon(tag.getIcon());
        dto.setDescription(tag.getDescription());
        return dto;
    }

    private String convertListToJson(List<?> list) {
        if (list == null || list.isEmpty()) {
            return "[]";
        }
        try {
            return objectMapper.writeValueAsString(list);
        } catch (JsonProcessingException e) {
            return "[]";
        }
    }

    private List<String> parseJsonToList(String json) {
        if (json == null || json.isEmpty()) {
            return new ArrayList<>();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<List<String>>() {});
        } catch (JsonProcessingException e) {
            return new ArrayList<>();
        }
    }

    private List<Long> parseJsonToLongList(String json) {
        if (json == null || json.isEmpty()) {
            return new ArrayList<>();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<List<Long>>() {});
        } catch (JsonProcessingException e) {
            return new ArrayList<>();
        }
    }
}
