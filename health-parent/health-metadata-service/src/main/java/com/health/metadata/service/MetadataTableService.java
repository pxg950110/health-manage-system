package com.health.metadata.service;

import com.health.metadata.dto.*;
import com.health.metadata.entity.MetadataField;
import com.health.metadata.entity.MetadataTable;
import com.health.metadata.repository.MetadataFieldRepository;
import com.health.metadata.repository.MetadataTableRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 元数据表服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MetadataTableService {

    private final MetadataTableRepository tableRepository;
    private final MetadataFieldRepository fieldRepository;

    /**
     * 创建元数据表
     */
    @Transactional
    public MetadataTableDTO createTable(CreateMetadataTableRequest request) {
        // 检查表编码是否已存在
        if (tableRepository.existsByTableCode(request.getTableCode())) {
            throw new RuntimeException("表编码已存在: " + request.getTableCode());
        }

        MetadataTable table = new MetadataTable();
        table.setTableName(request.getTableName());
        table.setTableCode(request.getTableCode());
        table.setTableComment(request.getTableComment());
        table.setModuleCode(request.getModuleCode());
        table.setDbTableName(request.getDbTableName());
        table.setStatus(request.getStatus());
        table.setVersion(request.getVersion());
        table.setIsLogical(request.getIsLogical());
        table.setParentTableId(request.getParentTableId());
        table.setExtendsConfig(request.getExtendsConfig());
        table.setDisplayConfig(request.getDisplayConfig());
        table.setPermissionConfig(request.getPermissionConfig());

        table = tableRepository.save(table);

        // 保存字段
        if (request.getFields() != null && !request.getFields().isEmpty()) {
            for (CreateMetadataFieldRequest fieldRequest : request.getFields()) {
                fieldRequest.setTableId(table.getId());
                MetadataField field = convertToFieldEntity(fieldRequest);
                fieldRepository.save(field);
            }
        }

        return getTableById(table.getId());
    }

    /**
     * 更新元数据表
     */
    @Transactional
    public MetadataTableDTO updateTable(Long id, CreateMetadataTableRequest request) {
        MetadataTable table = tableRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("元数据表不存在: " + id));

        // 检查表编码是否与其他表冲突
        tableRepository.findByTableCode(request.getTableCode()).ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new RuntimeException("表编码已被使用: " + request.getTableCode());
            }
        });

        table.setTableName(request.getTableName());
        table.setTableComment(request.getTableComment());
        table.setModuleCode(request.getModuleCode());
        table.setDbTableName(request.getDbTableName());

        if (request.getParentTableId() != null) {
            table.setParentTableId(request.getParentTableId());
        }
        if (request.getExtendsConfig() != null) {
            table.setExtendsConfig(request.getExtendsConfig());
        }
        if (request.getDisplayConfig() != null) {
            table.setDisplayConfig(request.getDisplayConfig());
        }
        if (request.getPermissionConfig() != null) {
            table.setPermissionConfig(request.getPermissionConfig());
        }

        table = tableRepository.save(table);

        return getTableById(table.getId());
    }

    /**
     * 根据ID获取元数据表
     */
    public MetadataTableDTO getTableById(Long id) {
        MetadataTable table = tableRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("元数据表不存在: " + id));

        MetadataTableDTO dto = MetadataTableDTO.fromEntity(table);

        // 加载字段
        List<MetadataField> fields = fieldRepository.findByTableIdOrderBySortOrder(id);
        dto.setFields(fields.stream()
                .map(MetadataFieldDTO::fromEntity)
                .collect(Collectors.toList()));
        dto.setFieldCount(fields.size());

        return dto;
    }

    /**
     * 根据表编码获取元数据表
     */
    public MetadataTableDTO getTableByCode(String tableCode) {
        MetadataTable table = tableRepository.findByTableCode(tableCode)
                .orElseThrow(() -> new RuntimeException("元数据表不存在: " + tableCode));

        MetadataTableDTO dto = MetadataTableDTO.fromEntity(table);

        // 加载字段
        List<MetadataField> fields = fieldRepository.findByTableIdOrderBySortOrder(table.getId());
        dto.setFields(fields.stream()
                .map(MetadataFieldDTO::fromEntity)
                .collect(Collectors.toList()));
        dto.setFieldCount(fields.size());

        return dto;
    }

    /**
     * 获取所有元数据表
     */
    public List<MetadataTableDTO> getAllTables() {
        return tableRepository.findAll().stream()
                .map(table -> {
                    MetadataTableDTO dto = MetadataTableDTO.fromEntity(table);
                    dto.setFieldCount(fieldRepository.findByTableIdOrderBySortOrder(table.getId()).size());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    /**
     * 根据模块获取元数据表列表
     */
    public List<MetadataTableDTO> getTablesByModule(String moduleCode) {
        return tableRepository.findByModuleCode(moduleCode).stream()
                .map(table -> {
                    MetadataTableDTO dto = MetadataTableDTO.fromEntity(table);
                    dto.setFieldCount(fieldRepository.findByTableIdOrderBySortOrder(table.getId()).size());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    /**
     * 根据状态获取元数据表列表
     */
    public List<MetadataTableDTO> getTablesByStatus(String status) {
        return tableRepository.findByStatus(status).stream()
                .map(table -> {
                    MetadataTableDTO dto = MetadataTableDTO.fromEntity(table);
                    dto.setFieldCount(fieldRepository.findByTableIdOrderBySortOrder(table.getId()).size());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    /**
     * 获取已发布的表列表
     */
    public List<MetadataTableDTO> getPublishedTables() {
        return tableRepository.findPublishedTables().stream()
                .map(table -> {
                    MetadataTableDTO dto = MetadataTableDTO.fromEntity(table);
                    dto.setFieldCount(fieldRepository.findByTableIdOrderBySortOrder(table.getId()).size());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    /**
     * 搜索元数据表
     */
    public List<MetadataTableDTO> searchTables(String keyword) {
        return tableRepository.searchByKeyword(keyword).stream()
                .map(table -> {
                    MetadataTableDTO dto = MetadataTableDTO.fromEntity(table);
                    dto.setFieldCount(fieldRepository.findByTableIdOrderBySortOrder(table.getId()).size());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    /**
     * 发布元数据表
     */
    @Transactional
    public MetadataTableDTO publishTable(Long id) {
        MetadataTable table = tableRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("元数据表不存在: " + id));

        table.setStatus("published");
        table.setPublishedAt(java.time.LocalDateTime.now());
        tableRepository.save(table);

        return getTableById(id);
    }

    /**
     * 归档元数据表
     */
    @Transactional
    public MetadataTableDTO archiveTable(Long id) {
        MetadataTable table = tableRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("元数据表不存在: " + id));

        table.setStatus("archived");
        tableRepository.save(table);

        return getTableById(id);
    }

    /**
     * 删除元数据表（逻辑删除）
     */
    @Transactional
    public void deleteTable(Long id) {
        MetadataTable table = tableRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("元数据表不存在: " + id));

        table.setIsDeleted(true);
        tableRepository.save(table);
    }

    /**
     * 转换字段请求为实体
     */
    private MetadataField convertToFieldEntity(CreateMetadataFieldRequest request) {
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
        return field;
    }
}
