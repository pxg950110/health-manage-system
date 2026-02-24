package com.health.health.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.health.dto.CreateHealthRecordRequest;
import com.health.health.dto.HealthRecordDTO;
import com.health.health.entity.HealthRecord;
import com.health.health.repository.HealthRecordRepository;
import com.health.health.common.context.UserContext;
import com.health.health.common.dto.PageResult;
import com.health.health.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class HealthRecordService {

    private final HealthRecordRepository healthRecordRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public HealthRecordDTO createHealthRecord(CreateHealthRecordRequest request) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        try {
            objectMapper.readTree(request.getData());
        } catch (JsonProcessingException e) {
            throw new BusinessException("健康数据格式不正确，必须是有效的JSON格式");
        }

        HealthRecord record = new HealthRecord();
        record.setUserId(userId);
        record.setDataType(request.getDataType());
        record.setData(request.getData());
        record.setSource(request.getSource());
        record.setAiAnalyzed(0);
        record.setRecordedAt(request.getRecordedAt() != null ? request.getRecordedAt() : LocalDateTime.now());

        healthRecordRepository.save(record);

        log.info("健康记录创建成功: userId={}, recordId={}, dataType={}", userId, record.getId(), record.getDataType());

        return convertToDTO(record);
    }

    public HealthRecordDTO getHealthRecordById(Long recordId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        HealthRecord record = healthRecordRepository.findById(recordId)
                .orElseThrow(() -> new BusinessException("健康记录不存在"));

        if (!record.getUserId().equals(userId)) {
            throw new BusinessException("无权访问该健康记录");
        }

        return convertToDTO(record);
    }

    public PageResult<HealthRecordDTO> getHealthRecords(Integer current, Integer size, String dataType) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        PageRequest pageRequest = PageRequest.of(current - 1, size, Sort.by(Sort.Direction.DESC, "recordedAt"));
        
        Page<HealthRecord> resultPage;
        if (dataType != null && !dataType.isEmpty()) {
            resultPage = healthRecordRepository.findByUserIdAndDataType(userId, dataType, pageRequest);
        } else {
            resultPage = healthRecordRepository.findByUserId(userId, pageRequest);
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
    public HealthRecordDTO updateHealthRecord(Long recordId, CreateHealthRecordRequest request) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        HealthRecord record = healthRecordRepository.findById(recordId)
                .orElseThrow(() -> new BusinessException("健康记录不存在"));

        if (!record.getUserId().equals(userId)) {
            throw new BusinessException("无权修改该健康记录");
        }

        try {
            objectMapper.readTree(request.getData());
        } catch (JsonProcessingException e) {
            throw new BusinessException("健康数据格式不正确，必须是有效的JSON格式");
        }

        record.setDataType(request.getDataType());
        record.setData(request.getData());
        record.setSource(request.getSource());

        healthRecordRepository.save(record);

        log.info("健康记录更新成功: userId={}, recordId={}", userId, recordId);

        return convertToDTO(record);
    }

    @Transactional
    public void deleteHealthRecord(Long recordId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        HealthRecord record = healthRecordRepository.findById(recordId)
                .orElseThrow(() -> new BusinessException("健康记录不存在"));

        if (!record.getUserId().equals(userId)) {
            throw new BusinessException("无权删除该健康记录");
        }

        healthRecordRepository.delete(record);

        log.info("健康记录删除成功: userId={}, recordId={}", userId, recordId);
    }

    @Transactional
    public void markAsAnalyzed(Long recordId) {
        healthRecordRepository.findById(recordId).ifPresent(record -> {
            record.setAiAnalyzed(1);
            healthRecordRepository.save(record);
        });
    }

    private HealthRecordDTO convertToDTO(HealthRecord record) {
        HealthRecordDTO dto = new HealthRecordDTO();
        BeanUtils.copyProperties(record, dto);
        return dto;
    }
}
