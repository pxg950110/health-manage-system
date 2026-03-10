package com.health.support.metadata.service;

import com.health.support.metadata.dto.CreateMetadataFieldRequest;
import com.health.support.metadata.dto.MetadataFieldDTO;
import com.health.support.metadata.entity.MetadataField;
import com.health.support.metadata.repository.MetadataFieldRepository;
import com.health.support.metadata.repository.MetadataTableRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 元数据字段服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MetadataFieldService {

    private final MetadataFieldRepository fieldRepository;
    private final MetadataTableRepository tableRepository;

    /**
     * 创建元数据字段
     */
    @Transactional
    public MetadataFieldDTO createField(CreateMetadataFieldRequest request) {
        // 验证表是否存在
        if (!tableRepository.existsById(request.getTableId())) {
            throw new RuntimeException("元数据表不存在: " + request.getTableId());
        }

        // 检查字段编码是否已存在
        List<MetadataField> existingFields = fieldRepository.findByTableIdAndFieldCode(
                request.getTableId(), request.getFieldCode());
        if (!existingFields.isEmpty()) {
            throw new RuntimeException("字段编码已存在: " + request.getFieldCode());
        }

        MetadataField field = new MetadataField();
        field.setTableId(request.getTableId());
        field.setFieldName(request.getFieldName());
        field.setFieldCode(request.getFieldCode());
        field.setFieldType(request.getFieldType());
        field.setDbType(request.getDbType());
        field.setDbLength(request.getDbLength());
        field.setDecimalScale(request.getDecimalScale());
        field.setIsNullable(request.getIsNullable());
        field.setIsPrimaryKey(request.getIsPrimaryKey());
        field.setIsUnique(request.getIsUnique());
        field.setDefaultValue(request.getDefaultValue());
        field.setValidationRule(request.getValidationRule());
        field.setDisplayConfig(request.getDisplayConfig());
        field.setInputType(request.getInputType());
        field.setDictType(request.getDictType());
        field.setSortOrder(request.getSortOrder());
        field.setIsSystem(request.getIsSystem());

        field = fieldRepository.save(field);
        return MetadataFieldDTO.fromEntity(field);
    }

    /**
     * 更新元数据字段
     */
    @Transactional
    public MetadataFieldDTO updateField(Long id, CreateMetadataFieldRequest request) {
        MetadataField field = fieldRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("元数据字段不存在: " + id));

        field.setFieldName(request.getFieldName());
        field.setFieldType(request.getFieldType());
        field.setDbType(request.getDbType());
        field.setDbLength(request.getDbLength());
        field.setDecimalScale(request.getDecimalScale());
        field.setIsNullable(request.getIsNullable());
        field.setIsPrimaryKey(request.getIsPrimaryKey());
        field.setIsUnique(request.getIsUnique());
        field.setDefaultValue(request.getDefaultValue());
        field.setValidationRule(request.getValidationRule());
        field.setDisplayConfig(request.getDisplayConfig());
        field.setInputType(request.getInputType());
        field.setDictType(request.getDictType());
        field.setSortOrder(request.getSortOrder());

        field = fieldRepository.save(field);
        return MetadataFieldDTO.fromEntity(field);
    }

    /**
     * 根据ID获取元数据字段
     */
    public MetadataFieldDTO getFieldById(Long id) {
        MetadataField field = fieldRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("元数据字段不存在: " + id));
        return MetadataFieldDTO.fromEntity(field);
    }

    /**
     * 根据表ID获取字段列表
     */
    public List<MetadataFieldDTO> getFieldsByTableId(Long tableId) {
        return fieldRepository.findByTableIdOrderBySortOrder(tableId).stream()
                .map(MetadataFieldDTO::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * 获取表的主键字段
     */
    public List<MetadataFieldDTO> getPrimaryKeyFields(Long tableId) {
        return fieldRepository.findPrimaryKeysByTableId(tableId).stream()
                .map(MetadataFieldDTO::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * 根据字段类型获取字段列表
     */
    public List<MetadataFieldDTO> getFieldsByType(String fieldType) {
        return fieldRepository.findByFieldType(fieldType).stream()
                .map(MetadataFieldDTO::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * 根据输入类型获取字段列表
     */
    public List<MetadataFieldDTO> getFieldsByInputType(String inputType) {
        return fieldRepository.findByInputType(inputType).stream()
                .map(MetadataFieldDTO::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * 根据字典类型获取字段列表
     */
    public List<MetadataFieldDTO> getFieldsByDictType(String dictType) {
        return fieldRepository.findByDictType(dictType).stream()
                .map(MetadataFieldDTO::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * 删除元数据字段
     */
    @Transactional
    public void deleteField(Long id) {
        if (!fieldRepository.existsById(id)) {
            throw new RuntimeException("元数据字段不存在: " + id);
        }
        fieldRepository.deleteById(id);
    }
}
