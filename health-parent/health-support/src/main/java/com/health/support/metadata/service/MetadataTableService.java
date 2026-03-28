package com.health.support.metadata.service;

import com.health.support.metadata.dto.*;
import com.health.support.metadata.entity.MetadataField;
import com.health.support.metadata.entity.MetadataField;
import com.health.support.metadata.entity.MetadataTable;
import com.health.support.metadata.repository.MetadataFieldRepository;
import com.health.support.metadata.repository.MetadataTableRepository;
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
     * 克隆元数据表
     */
    @Transactional
    public MetadataTableDTO cloneTable(Long id, String newVersion) {
        MetadataTable original = tableRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("元数据表不存在: " + id));

        // 创建新表
        MetadataTable cloned = new MetadataTable();
        cloned.setTableName(original.getTableName() + " (副本)");
        cloned.setTableCode(original.getTableCode() + "_clone_" + System.currentTimeMillis());
        cloned.setTableComment(original.getTableComment());
        cloned.setModuleCode(original.getModuleCode());
        cloned.setDbTableName(original.getDbTableName());
        cloned.setStatus("draft");
        cloned.setVersion(newVersion != null ? newVersion : "1.0.0");
        cloned.setIsLogical(original.getIsLogical());
        cloned.setExtendsConfig(original.getExtendsConfig());
        cloned.setDisplayConfig(original.getDisplayConfig());
        cloned.setPermissionConfig(original.getPermissionConfig());
        cloned = tableRepository.save(cloned);

        // 复制字段
        List<MetadataField> originalFields = fieldRepository.findByTableIdOrderBySortOrder(id);
        for (MetadataField originalField : originalFields) {
            MetadataField clonedField = new MetadataField();
            clonedField.setTableId(cloned.getId());
            clonedField.setFieldName(originalField.getFieldName());
            clonedField.setFieldCode(originalField.getFieldCode());
            clonedField.setFieldType(originalField.getFieldType());
            clonedField.setDbType(originalField.getDbType());
            clonedField.setDbLength(originalField.getDbLength());
            clonedField.setDecimalScale(originalField.getDecimalScale());
            clonedField.setIsNullable(originalField.getIsNullable());
            clonedField.setIsPrimaryKey(originalField.getIsPrimaryKey());
            clonedField.setIsUnique(originalField.getIsUnique());
            clonedField.setDefaultValue(originalField.getDefaultValue());
            clonedField.setValidationRule(originalField.getValidationRule());
            clonedField.setDisplayConfig(originalField.getDisplayConfig());
            clonedField.setInputType(originalField.getInputType());
            clonedField.setDictType(originalField.getDictType());
            clonedField.setSortOrder(originalField.getSortOrder());
            clonedField.setIsSystem(originalField.getIsSystem());
            fieldRepository.save(clonedField);
        }

        return getTableById(cloned.getId());
    }

    /**
     * 获取表的版本历史
     */
    public List<MetadataTableDTO> getTableVersions(Long id) {
        // 目前简化实现：返回当前表的版本信息
        // 后续可扩展为支持多版本历史的完整实现
        MetadataTable current = tableRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("元数据表不存在: " + id));

        List<MetadataTableDTO> versions = new java.util.ArrayList<>();
        versions.add(getTableById(id));
        return versions;
    }

    /**
     * 同步表结构到数据库（生成DDL语句）
     */
    public SyncResult syncToDatabase(Long id) {
        MetadataTable table = tableRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("元数据表不存在: " + id));

        List<MetadataField> fields = fieldRepository.findByTableIdOrderBySortOrder(id);

        // 生成 CREATE TABLE 语句
        StringBuilder ddl = new StringBuilder();
        ddl.append("-- DDL for table: ").append(table.getTableName()).append("\n");
        ddl.append("CREATE TABLE IF NOT EXISTS ").append(table.getDbTableName()).append(" (\n");

        List<String> columnDefs = new java.util.ArrayList<>();
        List<String> primaryKeys = new java.util.ArrayList<>();

        for (MetadataField field : fields) {
            StringBuilder columnDef = new StringBuilder();
            columnDef.append("    ").append(field.getFieldCode()).append(" ");

            // 映射字段类型到数据库类型
            String dbType = field.getDbType();
            if (dbType == null || dbType.isEmpty()) {
                dbType = mapFieldTypeToDbType(field.getFieldType());
            }

            columnDef.append(dbType);

            // 添加长度
            if (field.getDbLength() != null && field.getDbLength() > 0) {
                if ("VARCHAR".equalsIgnoreCase(dbType) || "CHAR".equalsIgnoreCase(dbType)) {
                    columnDef.append("(").append(field.getDbLength()).append(")");
                } else if ("DECIMAL".equalsIgnoreCase(dbType) && field.getDecimalScale() != null) {
                    columnDef.append("(").append(field.getDbLength()).append(", ").append(field.getDecimalScale()).append(")");
                }
            }

            // 添加约束
            if (field.getIsPrimaryKey() != null && field.getIsPrimaryKey()) {
                primaryKeys.add(field.getFieldCode());
            } else if (field.getIsNullable() != null && !field.getIsNullable()) {
                columnDef.append(" NOT NULL");
            } else if (field.getIsUnique() != null && field.getIsUnique()) {
                columnDef.append(" UNIQUE");
            }

            // 添加默认值
            if (field.getDefaultValue() != null && !field.getDefaultValue().isEmpty()) {
                columnDef.append(" DEFAULT '").append(field.getDefaultValue()).append("'");
            }

            // 添加注释
            if (field.getFieldName() != null && !field.getFieldName().isEmpty()) {
                columnDef.append(" -- ").append(field.getFieldName());
            }

            columnDefs.add(columnDef.toString());
        }

        ddl.append(String.join(",\n", columnDefs));

        // 添加主键约束
        if (!primaryKeys.isEmpty()) {
            ddl.append(",\n    PRIMARY KEY (").append(String.join(", ", primaryKeys)).append(")");
        }

        ddl.append("\n);");

        // 添加表注释
        if (table.getTableComment() != null && !table.getTableComment().isEmpty()) {
            ddl.append("\n\nCOMMENT ON TABLE ").append(table.getDbTableName())
                .append(" IS '").append(table.getTableComment()).append("';");
        }

        return new SyncResult(ddl.toString(), "DDL生成成功");
    }

    /**
     * 映射字段类型到数据库类型
     */
    private String mapFieldTypeToDbType(String fieldType) {
        return switch (fieldType) {
            case "String" -> "VARCHAR(255)";
            case "Integer" -> "INT";
            case "Long" -> "BIGINT";
            case "Decimal" -> "DECIMAL(10,2)";
            case "DateTime" -> "TIMESTAMP";
            case "Date" -> "DATE";
            case "Time" -> "TIME";
            case "Boolean" -> "BOOLEAN";
            case "Text" -> "TEXT";
            case "JSON" -> "JSONB";
            default -> "VARCHAR(255)";
        };
    }

    /**
     * 获取表统计信息
     */
    public TableStatisticsDTO getStatistics() {
        List<MetadataTable> allTables = tableRepository.findAll();

        long total = allTables.stream()
                .filter(t -> !Boolean.TRUE.equals(t.getIsDeleted()))
                .count();

        long draft = allTables.stream()
                .filter(t -> !Boolean.TRUE.equals(t.getIsDeleted()) && "draft".equals(t.getStatus()))
                .count();

        long published = allTables.stream()
                .filter(t -> !Boolean.TRUE.equals(t.getIsDeleted()) && "published".equals(t.getStatus()))
                .count();

        long archived = allTables.stream()
                .filter(t -> !Boolean.TRUE.equals(t.getIsDeleted()) && "archived".equals(t.getStatus()))
                .count();

        // 按模块分组统计
        java.util.Map<String, Long> byModule = allTables.stream()
                .filter(t -> !Boolean.TRUE.equals(t.getIsDeleted()))
                .collect(java.util.stream.Collectors.groupingBy(
                        t -> t.getModuleCode() != null ? t.getModuleCode() : "unknown",
                        java.util.stream.Collectors.counting()
                ));

        return new TableStatisticsDTO(total, draft, published, archived, byModule);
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
