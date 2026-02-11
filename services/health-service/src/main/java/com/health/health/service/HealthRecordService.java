package com.health.health.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.health.dto.CreateHealthRecordRequest;
import com.health.health.dto.HealthRecordDTO;
import com.health.health.entity.HealthRecord;
import com.health.health.repository.HealthRecordMapper;
import com.health.common.context.UserContext;
import com.health.common.dto.PageResult;
import com.health.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

/**
 * 健康记录服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class HealthRecordService {

    private final HealthRecordMapper healthRecordMapper;
    private final ObjectMapper objectMapper;

    /**
     * 创建健康记录
     */
    @Transactional
    public HealthRecordDTO createHealthRecord(CreateHealthRecordRequest request) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        // 验证JSON格式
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

        healthRecordMapper.insert(record);

        log.info("健康记录创建成功: userId={}, recordId={}, dataType={}", userId, record.getId(), record.getDataType());

        return convertToDTO(record);
    }

    /**
     * 获取健康记录详情
     */
    public HealthRecordDTO getHealthRecordById(Long recordId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        HealthRecord record = healthRecordMapper.selectById(recordId);
        if (record == null) {
            throw new BusinessException("健康记录不存在");
        }

        // 验证权限
        if (!record.getUserId().equals(userId)) {
            throw new BusinessException("无权访问该健康记录");
        }

        return convertToDTO(record);
    }

    /**
     * 获取用户的健康记录列表（分页）
     */
    public PageResult<HealthRecordDTO> getHealthRecords(Integer current, Integer size, String dataType) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        Page<HealthRecord> page = new Page<>(current, size);
        LambdaQueryWrapper<HealthRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(HealthRecord::getUserId, userId);
        if (dataType != null && !dataType.isEmpty()) {
            queryWrapper.eq(HealthRecord::getDataType, dataType);
        }
        queryWrapper.orderByDesc(HealthRecord::getRecordedAt);

        Page<HealthRecord> resultPage = healthRecordMapper.selectPage(page, queryWrapper);

        return resultPage.getRecords().stream()
                .map(this::convertToDTO)
                .collect(Collectors.collectingAndThen(
                        Collectors.toList(),
                        list -> PageResult.of(resultPage.getCurrent(), resultPage.getSize(),
                                resultPage.getTotal(), list)
                ));
    }

    /**
     * 更新健康记录
     */
    @Transactional
    public HealthRecordDTO updateHealthRecord(Long recordId, CreateHealthRecordRequest request) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        HealthRecord record = healthRecordMapper.selectById(recordId);
        if (record == null) {
            throw new BusinessException("健康记录不存在");
        }

        // 验证权限
        if (!record.getUserId().equals(userId)) {
            throw new BusinessException("无权修改该健康记录");
        }

        // 验证JSON格式
        try {
            objectMapper.readTree(request.getData());
        } catch (JsonProcessingException e) {
            throw new BusinessException("健康数据格式不正确，必须是有效的JSON格式");
        }

        record.setDataType(request.getDataType());
        record.setData(request.getData());
        record.setSource(request.getSource());

        healthRecordMapper.updateById(record);

        log.info("健康记录更新成功: userId={}, recordId={}", userId, recordId);

        return convertToDTO(record);
    }

    /**
     * 删除健康记录
     */
    @Transactional
    public void deleteHealthRecord(Long recordId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        HealthRecord record = healthRecordMapper.selectById(recordId);
        if (record == null) {
            throw new BusinessException("健康记录不存在");
        }

        // 验证权限
        if (!record.getUserId().equals(userId)) {
            throw new BusinessException("无权删除该健康记录");
        }

        healthRecordMapper.deleteById(recordId);

        log.info("健康记录删除成功: userId={}, recordId={}", userId, recordId);
    }

    /**
     * 标记健康记录为已分析
     */
    @Transactional
    public void markAsAnalyzed(Long recordId) {
        HealthRecord record = healthRecordMapper.selectById(recordId);
        if (record != null) {
            record.setAiAnalyzed(1);
            healthRecordMapper.updateById(record);
        }
    }

    /**
     * 转换为DTO
     */
    private HealthRecordDTO convertToDTO(HealthRecord record) {
        HealthRecordDTO dto = new HealthRecordDTO();
        BeanUtils.copyProperties(record, dto);
        return dto;
    }
}
