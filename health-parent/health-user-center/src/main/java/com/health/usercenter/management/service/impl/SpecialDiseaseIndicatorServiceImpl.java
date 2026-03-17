package com.health.usercenter.management.service.impl;

import com.health.usercenter.management.dto.CreateIndicatorRequest;
import com.health.usercenter.management.dto.IndicatorDTO;
import com.health.usercenter.management.entity.SpecialDiseaseIndicator;
import com.health.usercenter.management.entity.SpecialDiseaseRecord;
import com.health.usercenter.management.repository.SpecialDiseaseIndicatorRepository;
import com.health.usercenter.management.repository.SpecialDiseaseRecordRepository;
import com.health.usercenter.management.service.SpecialDiseaseIndicatorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 专病指标监测服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SpecialDiseaseIndicatorServiceImpl implements SpecialDiseaseIndicatorService {

    private final SpecialDiseaseIndicatorRepository indicatorRepository;
    private final SpecialDiseaseRecordRepository recordRepository;

    @Override
    @Transactional
    public SpecialDiseaseIndicator create(Long recordId, CreateIndicatorRequest request) {
        // 获取专病档案
        SpecialDiseaseRecord record = recordRepository.findById(recordId)
            .orElseThrow(() -> new RuntimeException("专病档案不存在: " + recordId));

        SpecialDiseaseIndicator indicator = new SpecialDiseaseIndicator();
        indicator.setRecordId(recordId);
        indicator.setPatientId(record.getPatientId());
        indicator.setDiseaseTypeId(record.getDiseaseTypeId());
        indicator.setIndicatorCode(request.getIndicatorCode());
        indicator.setIndicatorName(request.getIndicatorName());
        indicator.setIndicatorValue(request.getIndicatorValue());
        indicator.setUnit(request.getUnit());
        indicator.setMeasureDate(request.getMeasureDate() != null ? request.getMeasureDate() : LocalDateTime.now());
        indicator.setMeasureMethod(request.getMeasureMethod());
        indicator.setIsAbnormal(request.getIsAbnormal() != null ? request.getIsAbnormal() : false);
        indicator.setReferenceRange(request.getReferenceRange());
        indicator.setNotes(request.getNotes());

        indicator = indicatorRepository.save(indicator);
        log.info("创建指标记录成功: id={}, recordId={}, indicatorCode={}", indicator.getId(), recordId, request.getIndicatorCode());
        return indicator;
    }

    @Override
    @Transactional
    public List<SpecialDiseaseIndicator> batchCreate(Long recordId, List<CreateIndicatorRequest> requests) {
        List<SpecialDiseaseIndicator> indicators = new ArrayList<>();
        for (CreateIndicatorRequest request : requests) {
            indicators.add(create(recordId, request));
        }
        return indicators;
    }

    @Override
    public SpecialDiseaseIndicator getById(Long id) {
        return indicatorRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("指标记录不存在: " + id));
    }

    @Override
    public List<SpecialDiseaseIndicator> getByRecordId(Long recordId) {
        return indicatorRepository.findByRecordIdOrderByMeasureDateDesc(recordId);
    }

    @Override
    public Page<SpecialDiseaseIndicator> getByRecordId(Long recordId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "measureDate"));
        return indicatorRepository.findByRecordIdOrderByMeasureDateDesc(recordId, pageable);
    }

    @Override
    public List<SpecialDiseaseIndicator> getAbnormalIndicators(Long recordId) {
        return indicatorRepository.findByRecordIdAndIsAbnormalTrueOrderByMeasureDateDesc(recordId);
    }

    @Override
    public List<SpecialDiseaseIndicator> getLatestIndicators(Long recordId) {
        return indicatorRepository.findLatestIndicatorsByRecordId(recordId);
    }

    @Override
    public List<Map<String, Object>> getIndicatorTrend(Long recordId, String indicatorCode, LocalDateTime start, LocalDateTime end) {
        List<SpecialDiseaseIndicator> indicators = indicatorRepository
            .findByRecordIdAndIndicatorCodeAndMeasureDateBetween(recordId, indicatorCode, start, end);

        return indicators.stream().map(indicator -> {
            Map<String, Object> item = new HashMap<>();
            item.put("id", indicator.getId());
            item.put("indicatorCode", indicator.getIndicatorCode());
            item.put("indicatorName", indicator.getIndicatorName());
            item.put("indicatorValue", indicator.getIndicatorValue());
            item.put("unit", indicator.getUnit());
            item.put("measureDate", indicator.getMeasureDate());
            item.put("isAbnormal", indicator.getIsAbnormal());
            return item;
        }).collect(Collectors.toList());
    }

    @Override
    public Map<String, List<IndicatorDTO>> getIndicatorTrend(Long recordId, List<String> indicatorCodes, LocalDateTime start, LocalDateTime end) {
        Map<String, List<IndicatorDTO>> result = new HashMap<>();

        for (String code : indicatorCodes) {
            List<SpecialDiseaseIndicator> indicators = indicatorRepository
                .findByRecordIdAndIndicatorCodeAndMeasureDateBetween(recordId, code, start, end);

            List<IndicatorDTO> dtoList = indicators.stream().map(this::convertToDTO).collect(Collectors.toList());
            result.put(code, dtoList);
        }

        return result;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        SpecialDiseaseIndicator indicator = getById(id);
        indicatorRepository.delete(indicator);
        log.info("删除指标记录成功: id={}", id);
    }

    @Override
    public List<String> getIndicatorCodes(Long recordId) {
        return indicatorRepository.findDistinctIndicatorCodesByRecordId(recordId);
    }

    /**
     * 转换为DTO
     */
    private IndicatorDTO convertToDTO(SpecialDiseaseIndicator indicator) {
        IndicatorDTO dto = new IndicatorDTO();
        dto.setId(indicator.getId());
        dto.setRecordId(indicator.getRecordId());
        dto.setPatientId(indicator.getPatientId());
        dto.setDiseaseTypeId(indicator.getDiseaseTypeId());
        dto.setIndicatorCode(indicator.getIndicatorCode());
        dto.setIndicatorName(indicator.getIndicatorName());
        dto.setIndicatorValue(indicator.getIndicatorValue());
        dto.setUnit(indicator.getUnit());
        dto.setMeasureDate(indicator.getMeasureDate());
        dto.setMeasureMethod(indicator.getMeasureMethod());
        dto.setIsAbnormal(indicator.getIsAbnormal());
        dto.setReferenceRange(indicator.getReferenceRange());
        dto.setNotes(indicator.getNotes());
        dto.setCreatedAt(indicator.getCreatedAt());
        return dto;
    }
}
