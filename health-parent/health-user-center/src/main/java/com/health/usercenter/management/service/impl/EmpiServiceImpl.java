package com.health.usercenter.management.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.usercenter.management.dto.*;
import com.health.usercenter.management.entity.*;
import com.health.usercenter.management.repository.*;
import com.health.usercenter.management.service.EmpiService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmpiServiceImpl implements EmpiService {

    private final EmpiMasterRepository empiMasterRepository;
    private final EmpiCrossReferenceRepository crossReferenceRepository;
    private final EmpiMergeLogRepository mergeLogRepository;
    private final EmpiMatchRulesRepository matchRulesRepository;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public EmpiMasterDTO createEmpi(CreateEmpiRequest request) {
        String idCardHash = request.getIdCard() != null ? hashValue(request.getIdCard()) : null;
        String phoneHash = request.getPhone() != null ? hashValue(request.getPhone()) : null;

        if (idCardHash != null && empiMasterRepository.existsByIdCardHash(idCardHash)) {
            throw new RuntimeException("患者已存在（身份证号重复）");
        }

        EmpiMaster master = new EmpiMaster();
        master.setName(request.getName());
        master.setGender(request.getGender());
        master.setBirthDate(request.getBirthDate());
        master.setIdCard(encryptIdCard(request.getIdCard()));
        master.setIdCardHash(idCardHash);
        master.setPhone(request.getPhone());
        master.setPhoneHash(phoneHash);
        master.setMatchStatus("confirmed");
        master.setMatchConfidence(BigDecimal.valueOf(100));
        master.setSourceCount(1);
        
        master = empiMasterRepository.save(master);

        if (request.getSourceSystem() != null && request.getSourcePatientId() != null) {
            EmpiCrossReference crossRef = new EmpiCrossReference();
            crossRef.setEmpiId(master.getId());
            crossRef.setSourceSystem(request.getSourceSystem());
            crossRef.setSourceOrg(request.getSourceOrg());
            crossRef.setSourcePatientId(request.getSourcePatientId());
            crossRef.setSourcePatientNo(request.getSourcePatientNo());
            crossRef.setSourceData(request.getSourceData());
            crossRef.setMatchType("manual");
            crossRef.setMatchConfidence(BigDecimal.valueOf(100));
            crossReferenceRepository.save(crossRef);
        }

        return convertToDTO(master);
    }

    @Override
    public Optional<EmpiMasterDTO> findByEmpiId(String empiId) {
        return empiMasterRepository.findByEmpiId(empiId).map(this::convertToDTO);
    }

    @Override
    public Optional<EmpiMasterDTO> findByIdCard(String idCard) {
        if (idCard == null) return Optional.empty();
        String hash = hashValue(idCard);
        return empiMasterRepository.findActiveByIdCardHash(hash).map(this::convertToDTO);
    }

    @Override
    public Optional<EmpiMasterDTO> findByPhone(String phone) {
        if (phone == null) return Optional.empty();
        String hash = hashValue(phone);
        return empiMasterRepository.findActiveByPhoneHash(hash).map(this::convertToDTO);
    }

    @Override
    @Transactional
    public EmpiMasterDTO matchOrCreate(MatchEmpiRequest request) {
        String idCardHash = request.getIdCard() != null ? hashValue(request.getIdCard()) : null;
        String phoneHash = request.getPhone() != null ? hashValue(request.getPhone()) : null;

        if (idCardHash != null) {
            Optional<EmpiMaster> existing = empiMasterRepository.findActiveByIdCardHash(idCardHash);
            if (existing.isPresent()) {
                return convertToDTO(existing.get());
            }
        }

        if (phoneHash != null) {
            Optional<EmpiMaster> existing = empiMasterRepository.findActiveByPhoneHash(phoneHash);
            if (existing.isPresent()) {
                return convertToDTO(existing.get());
            }
        }

        if (request.getName() != null && request.getGender() != null && request.getBirthDate() != null) {
            List<EmpiMaster> matches = empiMasterRepository.findByNameAndGenderAndBirthDate(
                request.getName(), request.getGender(), request.getBirthDate());
            if (!matches.isEmpty()) {
                return convertToDTO(matches.get(0));
            }
        }

        CreateEmpiRequest createRequest = new CreateEmpiRequest();
        createRequest.setName(request.getName());
        createRequest.setGender(request.getGender());
        createRequest.setBirthDate(request.getBirthDate());
        createRequest.setIdCard(request.getIdCard());
        createRequest.setPhone(request.getPhone());
        createRequest.setSourceSystem(request.getSourceSystem());
        createRequest.setSourcePatientId(request.getSourcePatientId());
        
        return createEmpi(createRequest);
    }

    @Override
    public List<EmpiMasterDTO> findPotentialMatches(MatchEmpiRequest request) {
        List<EmpiMaster> potentialMatches = new ArrayList<>();

        if (request.getName() != null && request.getGender() != null && request.getBirthDate() != null) {
            potentialMatches = empiMasterRepository.findByNameAndGenderAndBirthDate(
                request.getName(), request.getGender(), request.getBirthDate());
        }

        return potentialMatches.stream()
            .filter(m -> m.getIsActive())
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void mergeEmpiRecords(MergeEmpiRequest request) {
        EmpiMaster masterRecord = empiMasterRepository.findById(request.getMasterEmpiId())
            .orElseThrow(() -> new RuntimeException("主记录不存在"));
        EmpiMaster mergedRecord = empiMasterRepository.findById(request.getMergedEmpiId())
            .orElseThrow(() -> new RuntimeException("被合并记录不存在"));

        if (masterRecord.getId().equals(mergedRecord.getId())) {
            throw new RuntimeException("不能合并同一条记录");
        }

        List<EmpiCrossReference> crossRefs = crossReferenceRepository.findByEmpiId(mergedRecord.getId());
        for (EmpiCrossReference ref : crossRefs) {
            ref.setEmpiId(masterRecord.getId());
            crossReferenceRepository.save(ref);
        }

        mergedRecord.setMergeStatus("merged");
        mergedRecord.setMasterId(masterRecord.getId());
        mergedRecord.setIsActive(false);
        empiMasterRepository.save(mergedRecord);

        masterRecord.setSourceCount(masterRecord.getSourceCount() + crossRefs.size());
        empiMasterRepository.save(masterRecord);

        EmpiMergeLog mergeLog = new EmpiMergeLog();
        mergeLog.setMasterEmpiId(masterRecord.getId());
        mergeLog.setMergedEmpiId(mergedRecord.getId());
        mergeLog.setMergeType("manual");
        mergeLog.setMergeReason(request.getMergeReason());
        mergeLogRepository.save(mergeLog);
    }

    @Override
    @Transactional
    public void rollbackMerge(Long mergeLogId) {
        EmpiMergeLog mergeLog = mergeLogRepository.findById(mergeLogId)
            .orElseThrow(() -> new RuntimeException("合并记录不存在"));

        if (mergeLog.getRollbackTime() != null) {
            throw new RuntimeException("该合并已回滚");
        }

        EmpiMaster mergedRecord = empiMasterRepository.findById(mergeLog.getMergedEmpiId())
            .orElseThrow(() -> new RuntimeException("被合并记录不存在"));

        mergedRecord.setMergeStatus("master");
        mergedRecord.setMasterId(null);
        mergedRecord.setIsActive(true);
        empiMasterRepository.save(mergedRecord);

        mergeLog.setRollbackTime(java.time.LocalDateTime.now());
        mergeLogRepository.save(mergeLog);
    }

    @Override
    public List<EmpiMasterDTO> searchEmpi(String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return empiMasterRepository.findAll(pageable).stream()
            .filter(m -> Boolean.TRUE.equals(m.getIsActive()))
            .filter(m -> keyword == null || (m.getName() != null && m.getName().contains(keyword)))
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    @Override
    public EmpiMasterDTO getEmpiDetail(Long empiId) {
        EmpiMaster master = empiMasterRepository.findById(empiId)
            .orElseThrow(() -> new RuntimeException("EMPI记录不存在"));
        
        EmpiMasterDTO dto = convertToDTO(master);
        
        List<EmpiCrossReference> sources = crossReferenceRepository.findByEmpiIdAndIsActiveTrue(empiId);
        List<EmpiCrossReferenceDTO> sourceDTOs = sources.stream().map(ref -> {
            EmpiCrossReferenceDTO refDTO = new EmpiCrossReferenceDTO();
            refDTO.setId(ref.getId());
            refDTO.setSourceSystem(ref.getSourceSystem());
            refDTO.setSourceOrg(ref.getSourceOrg());
            refDTO.setSourcePatientId(ref.getSourcePatientId());
            refDTO.setSourcePatientNo(ref.getSourcePatientNo());
            refDTO.setMatchType(ref.getMatchType());
            refDTO.setMatchConfidence(ref.getMatchConfidence());
            refDTO.setMatchTime(ref.getMatchTime());
            return refDTO;
        }).collect(Collectors.toList());
        
        dto.setSources(sourceDTOs);
        return dto;
    }

    private String hashValue(String value) {
        if (value == null) return null;
        return DigestUtils.md5DigestAsHex(value.getBytes(StandardCharsets.UTF_8));
    }

    private String encryptIdCard(String idCard) {
        if (idCard == null || idCard.length() < 18) return idCard;
        return idCard.substring(0, 6) + "********" + idCard.substring(14);
    }

    private EmpiMasterDTO convertToDTO(EmpiMaster master) {
        EmpiMasterDTO dto = new EmpiMasterDTO();
        dto.setId(master.getId());
        dto.setEmpiId(master.getEmpiId());
        dto.setName(master.getName());
        dto.setGender(master.getGender());
        dto.setBirthDate(master.getBirthDate());
        dto.setPhone(master.getPhone());
        dto.setMatchStatus(master.getMatchStatus());
        dto.setMatchConfidence(master.getMatchConfidence());
        dto.setMergeStatus(master.getMergeStatus());
        dto.setSourceCount(master.getSourceCount());
        dto.setIsActive(master.getIsActive());
        dto.setCreatedAt(master.getCreatedAt());
        dto.setUpdatedAt(master.getUpdatedAt());
        return dto;
    }
}

