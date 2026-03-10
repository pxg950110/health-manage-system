package com.health.datacenter.data.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.datacenter.data.dto.CreateHealthRecordRequest;
import com.health.datacenter.data.dto.HealthRecordDTO;
import com.health.datacenter.data.entity.HealthRecord;
import com.health.datacenter.data.repository.HealthRecordRepository;
import com.health.common.context.UserContext;
import com.health.common.dto.PageResult;
import com.health.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class HealthRecordService {

    private final HealthRecordRepository healthRecordRepository;
    private final ObjectMapper objectMapper;

    // 缓存名称
    private static final String CACHE_NAME_HEALTH_RECORDS = "health:records";
    private static final String CACHE_NAME_HEALTH_RECORD = "health:record";

    @Transactional
    @CacheEvict(value = CACHE_NAME_HEALTH_RECORDS, allEntries = true)
    public HealthRecordDTO createHealthRecord(CreateHealthRecordRequest request) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        try {
            objectMapper.readTree(request.getContent());
        } catch (JsonProcessingException e) {
            throw new BusinessException("健康数据格式不正确，必须是有效的JSON格式");
        }

        HealthRecord record = new HealthRecord();
        // 业务逻辑：使用 userId 作为 patientId
        record.setPatientId(userId);
        record.setRecordType(request.getRecordType());
        record.setRecordDate(request.getRecordDate() != null ? request.getRecordDate() : LocalDate.now());
        record.setTitle(request.getTitle());
        record.setContent(request.getContent());
        record.setSource(request.getSource());
        record.setVerified(false);

        healthRecordRepository.save(record);

        log.info("健康记录创建成功: patientId={}, recordId={}, recordType={}", userId, record.getId(), record.getRecordType());

        return convertToDTO(record);
    }

    @Cacheable(value = CACHE_NAME_HEALTH_RECORD, key = "#recordId", unless = "#result == null")
    public HealthRecordDTO getHealthRecordById(Long recordId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        HealthRecord record = healthRecordRepository.findById(recordId)
                .orElseThrow(() -> new BusinessException("健康记录不存在"));

        if (!record.getPatientId().equals(userId)) {
            throw new BusinessException("无权访问该健康记录");
        }

        return convertToDTO(record);
    }

    @Cacheable(value = CACHE_NAME_HEALTH_RECORDS,
               key = "#userId + ':' + #current + ':' + #size + ':' + #recordType",
               unless = "#result == null || #result.data.isEmpty()")
    public PageResult<HealthRecordDTO> getHealthRecords(Integer current, Integer size, String recordType) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        PageRequest pageRequest = PageRequest.of(current - 1, size, Sort.by(Sort.Direction.DESC, "recordDate"));
        
        Page<HealthRecord> resultPage;
        if (recordType != null && !recordType.isEmpty()) {
            resultPage = healthRecordRepository.findByPatientIdAndRecordType(userId, recordType, pageRequest);
        } else {
            resultPage = healthRecordRepository.findByPatientId(userId, pageRequest);
        }

        return resultPage.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.collectingAndThen(
                        Collectors.toList(),
                        list -> PageResult.of(resultPage.getNumber() + 1, resultPage.getSize(),
                                resultPage.getTotalElements(), list)
                ));
    }

    @Transactional
    @Caching(evict = {
        @CacheEvict(value = CACHE_NAME_HEALTH_RECORD, key = "#recordId"),
        @CacheEvict(value = CACHE_NAME_HEALTH_RECORDS, allEntries = true)
    })
    public HealthRecordDTO updateHealthRecord(Long recordId, CreateHealthRecordRequest request) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        HealthRecord record = healthRecordRepository.findById(recordId)
                .orElseThrow(() -> new BusinessException("健康记录不存在"));

        if (!record.getPatientId().equals(userId)) {
            throw new BusinessException("无权修改该健康记录");
        }

        try {
            objectMapper.readTree(request.getContent());
        } catch (JsonProcessingException e) {
            throw new BusinessException("健康数据格式不正确，必须是有效的JSON格式");
        }

        record.setRecordType(request.getRecordType());
        record.setRecordDate(request.getRecordDate() != null ? request.getRecordDate() : record.getRecordDate());
        record.setTitle(request.getTitle());
        record.setContent(request.getContent());
        record.setSource(request.getSource());

        healthRecordRepository.save(record);

        log.info("健康记录更新成功: patientId={}, recordId={}", userId, recordId);

        return convertToDTO(record);
    }

    @Transactional
    @Caching(evict = {
        @CacheEvict(value = CACHE_NAME_HEALTH_RECORD, key = "#recordId"),
        @CacheEvict(value = CACHE_NAME_HEALTH_RECORDS, allEntries = true)
    })
    public void deleteHealthRecord(Long recordId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        HealthRecord record = healthRecordRepository.findById(recordId)
                .orElseThrow(() -> new BusinessException("健康记录不存在"));

        if (!record.getPatientId().equals(userId)) {
            throw new BusinessException("无权删除该健康记录");
        }

        healthRecordRepository.delete(record);

        log.info("健康记录删除成功: patientId={}, recordId={}", userId, recordId);
    }

    @Transactional
    public void markAsVerified(Long recordId, Long verifiedBy) {
        healthRecordRepository.findById(recordId).ifPresent(record -> {
            record.setVerified(true);
            record.setVerifiedBy(verifiedBy);
            record.setVerifiedAt(LocalDateTime.now());
            healthRecordRepository.save(record);
        });
    }

    private HealthRecordDTO convertToDTO(HealthRecord record) {
        HealthRecordDTO dto = new HealthRecordDTO();
        BeanUtils.copyProperties(record, dto);
        return dto;
    }
}
