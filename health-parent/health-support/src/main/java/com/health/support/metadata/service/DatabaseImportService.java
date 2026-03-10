package com.health.support.metadata.service;

import com.health.support.metadata.dto.*;
import com.health.support.metadata.entity.MetadataField;
import com.health.support.metadata.entity.MetadataTable;
import com.health.support.metadata.repository.MetadataFieldRepository;
import com.health.support.metadata.repository.MetadataTableRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * 数据库表导入服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DatabaseImportService {

    private final JdbcTemplate jdbcTemplate;
    private final MetadataTableRepository tableRepository;
    private final MetadataFieldRepository fieldRepository;

    @Value("${spring.jpa.properties.hibernate.default_schema:public}")
    private String schemaName;

    /**
     * 获取数据库中的所有表
     */
    public List<DatabaseTableDTO> getDatabaseTables() {
        String sql = """
            SELECT
                t.table_name AS tableName,
                COALESCE(obj_description(('public.'||t.table_name)::regclass, 'pg_class'), '') AS tableComment,
                COUNT(c.column_name) AS columnCount
            FROM information_schema.tables t
            LEFT JOIN information_schema.columns c ON t.table_name = c.table_name AND t.table_schema = c.table_schema
            WHERE t.table_schema = 'public'
                AND t.table_type = 'BASE TABLE'
                AND t.table_name NOT IN ('flyway_schema_history', 'flyway_schema_history_condition')
            GROUP BY t.table_name, obj_description(('public.'||t.table_name)::regclass, 'pg_class')
            ORDER BY t.table_name
            """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            DatabaseTableDTO dto = new DatabaseTableDTO();
            dto.setTableName(rs.getString("tableName"));
            dto.setTableComment(rs.getString("tableComment"));
            dto.setColumnCount(rs.getInt("columnCount"));
            return dto;
        });
    }

    /**
     * 获取表的列信息
     */
    public List<DatabaseColumnDTO> getTableColumns(String tableName) {
        String sql = """
            SELECT
                c.column_name AS columnName,
                c.data_type AS dataType,
                c.udt_name AS columnType,
                c.is_nullable AS isNullable,
                c.column_default AS columnDefault,
                COALESCE(col_description(('public.'||c.table_name)::regclass::oid, c.ordinal_position), '') AS columnComment
            FROM information_schema.columns c
            WHERE c.table_schema = 'public'
                AND c.table_name = ?
            ORDER BY c.ordinal_position
            """;

        List<DatabaseColumnDTO> columns = jdbcTemplate.query(sql, (rs, rowNum) -> {
            DatabaseColumnDTO dto = new DatabaseColumnDTO();
            dto.setColumnName(rs.getString("columnName"));
            dto.setDataType(rs.getString("dataType"));
            dto.setColumnType(rs.getString("columnType"));
            dto.setIsNullable(rs.getString("isNullable"));
            dto.setColumnDefault(rs.getString("columnDefault"));
            dto.setColumnComment(rs.getString("columnComment"));
            return dto;
        }, tableName);

        // 获取主键信息
        String pkSql = """
            SELECT kcu.column_name
            FROM information_schema.table_constraints tc
            JOIN information_schema.key_column_usage kcu
                ON tc.constraint_name = kcu.constraint_name
                AND tc.table_schema = kcu.table_schema
            WHERE tc.constraint_type = 'PRIMARY KEY'
                AND tc.table_schema = 'public'
                AND tc.table_name = ?
            """;

        List<String> pkColumns = jdbcTemplate.queryForList(pkSql, String.class, tableName);

        // 获取唯一键信息
        String ukSql = """
            SELECT kcu.column_name
            FROM information_schema.table_constraints tc
            JOIN information_schema.key_column_usage kcu
                ON tc.constraint_name = kcu.constraint_name
                AND tc.table_schema = kcu.table_schema
            WHERE tc.constraint_type = 'UNIQUE'
                AND tc.table_schema = 'public'
                AND tc.table_name = ?
            """;

        List<String> ukColumns = jdbcTemplate.queryForList(ukSql, String.class, tableName);

        // 设置键类型
        for (DatabaseColumnDTO column : columns) {
            if (pkColumns.contains(column.getColumnName())) {
                column.setColumnKey("PRI");
            } else if (ukColumns.contains(column.getColumnName())) {
                column.setColumnKey("UNI");
            } else {
                column.setColumnKey("");
            }
            column.setExtra(""); // PostgreSQL 没有extra字段
        }

        return columns;
    }

    /**
     * 导入数据库表到元数据管理
     */
    @Transactional
    public MetadataTableDTO importTable(ImportTableRequest request) {
        // 检查表是否已存在
        String tableCode = request.getTableCode();
        if (tableCode == null || tableCode.isEmpty()) {
            // 自动生成表编码：转换下划线命名为驼峰
            tableCode = toCamelCase(request.getTableName());
        }

        // 检查编码是否已存在
        if (tableRepository.findByTableCode(tableCode).isPresent()) {
            throw new RuntimeException("表编码已存在: " + tableCode);
        }

        // 获取表注释
        String tableComment = getTableComment(request.getTableName());

        // 创建元数据表
        MetadataTable table = new MetadataTable();
        table.setTableName(tableComment != null && !tableComment.isEmpty() ? tableComment : toPascalCase(request.getTableName()));
        table.setTableCode(tableCode);
        table.setDbTableName(request.getTableName());
        table.setModuleCode(request.getModuleCode() != null ? request.getModuleCode() : "cdr");
        table.setStatus("draft");
        table.setVersion("1.0.0");
        table.setIsLogical(false);
        // Set JSONB fields to empty JSON objects to avoid type casting issues
        table.setExtendsConfig("{}");
        table.setDisplayConfig("{}");
        table.setPermissionConfig("{}");
        table = tableRepository.save(table);

        // 导入字段
        List<DatabaseColumnDTO> columns = getTableColumns(request.getTableName());
        int sortOrder = 1;
        for (DatabaseColumnDTO column : columns) {
            MetadataField field = new MetadataField();
            field.setTableId(table.getId());
            field.setFieldName(toPascalCase(column.getColumnName()));
            field.setFieldCode(toCamelCase(column.getColumnName()));
            field.setFieldType(mapToFieldType(column.getDataType()));
            field.setDbType(column.getDataType().toUpperCase());
            field.setDbLength(extractLength(column.getColumnType()));
            field.setIsNullable("YES".equals(column.getIsNullable()));
            field.setIsPrimaryKey("PRI".equals(column.getColumnKey()));
            field.setIsUnique("UNI".equals(column.getColumnKey()));
            field.setDefaultValue(column.getColumnDefault());
            field.setSortOrder(sortOrder++);
            field.setIsSystem(isSystemField(column.getColumnName()));
            // Set JSONB fields to empty JSON objects to avoid type casting issues
            field.setValidationRule("{}");
            field.setDisplayConfig("{}");
            fieldRepository.save(field);
        }

        log.info("导入数据库表成功: {} -> {}", request.getTableName(), tableCode);

        // 返回创建的表信息
        return convertToDTO(table, columns);
    }

    /**
     * 批量导入表
     */
    @Transactional
    public List<MetadataTableDTO> batchImportTables(List<String> tableNames) {
        List<MetadataTableDTO> results = new ArrayList<>();
        for (String tableName : tableNames) {
            try {
                ImportTableRequest request = new ImportTableRequest();
                request.setTableName(tableName);
                MetadataTableDTO dto = importTable(request);
                results.add(dto);
            } catch (Exception e) {
                log.error("导入表失败: {}", tableName, e);
            }
        }
        return results;
    }

    /**
     * 获取表注释
     */
    private String getTableComment(String tableName) {
        String sql = """
            SELECT COALESCE(obj_description(('public.'||?)::regclass, 'pg_class'), '')
            """;
        List<String> comments = jdbcTemplate.queryForList(sql, String.class, tableName);
        return comments.isEmpty() ? null : (comments.get(0).isEmpty() ? null : comments.get(0));
    }

    /**
     * 映射数据库类型到字段类型
     */
    private String mapToFieldType(String dataType) {
        if (dataType == null) return "String";
        return switch (dataType.toLowerCase()) {
            case "varchar", "char", "text", "character varying", "character" -> "String";
            case "integer", "int", "smallint", "int2", "int4", "int8" -> "Integer";
            case "bigint", "long" -> "Long";
            case "decimal", "numeric", "double", "float", "float8", "float4" -> "Decimal";
            case "timestamp", "timestamptz", "datetime" -> "DateTime";
            case "date" -> "Date";
            case "time", "timetz" -> "Time";
            case "boolean", "bool" -> "Boolean";
            case "json", "jsonb" -> "JSON";
            default -> "String";
        };
    }

    /**
     * 从列类型中提取长度
     */
    private Integer extractLength(String columnType) {
        if (columnType == null) return null;
        int left = columnType.indexOf('(');
        int right = columnType.indexOf(')');
        if (left > 0 && right > left) {
            try {
                String length = columnType.substring(left + 1, right);
                // Check if it has precision,scale
                if (length.contains(",")) {
                    length = length.substring(0, length.indexOf(","));
                }
                return Integer.parseInt(length);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    /**
     * 判断是否为系统字段
     */
    private boolean isSystemField(String columnName) {
        return List.of("id", "created_at", "updated_at", "is_deleted", "created_by", "updated_by")
                .contains(columnName.toLowerCase());
    }

    /**
     * 转换为驼峰命名
     */
    private String toCamelCase(String snakeCase) {
        if (snakeCase == null || snakeCase.isEmpty()) {
            return snakeCase;
        }
        StringBuilder result = new StringBuilder();
        boolean capitalizeNext = false;
        for (int i = 0; i < snakeCase.length(); i++) {
            char c = snakeCase.charAt(i);
            if (c == '_') {
                capitalizeNext = true;
            } else if (capitalizeNext) {
                result.append(Character.toUpperCase(c));
                capitalizeNext = false;
            } else {
                result.append(c);
            }
        }
        return result.toString();
    }

    /**
     * 转换为帕斯卡命名
     */
    private String toPascalCase(String snakeCase) {
        String camelCase = toCamelCase(snakeCase);
        if (camelCase.isEmpty()) {
            return camelCase;
        }
        return Character.toUpperCase(camelCase.charAt(0)) + camelCase.substring(1);
    }

    /**
     * 转换为DTO
     */
    private MetadataTableDTO convertToDTO(MetadataTable table, List<DatabaseColumnDTO> columns) {
        MetadataTableDTO dto = MetadataTableDTO.fromEntity(table);
        dto.setFieldCount(columns.size());
        return dto;
    }
}
