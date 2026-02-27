package com.health.config.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 动态SQL生成服务
 */
@Slf4j
@Service
public class DynamicSqlService {

    /**
     * 生成查询SQL
     */
    public String generateQuerySql(Long modelId, Map<String, Object> params) {
        // TODO: 从数据库获取模型配置
        // 这里使用模拟数据
        String tableName = "t_health_record";
        List<String> fields = Arrays.asList("id", "patient_id", "blood_pressure", "blood_sugar", "measure_time");
        
        StringBuilder sql = new StringBuilder("SELECT ");
        
        // 字段列表
        sql.append(String.join(", ", fields));
        
        // FROM子句
        sql.append(" FROM ").append(tableName);
        
        // WHERE条件
        if (params != null && !params.isEmpty()) {
            sql.append(" WHERE ");
            List<String> conditions = new ArrayList<>();
            
            for (Map.Entry<String, Object> entry : params.entrySet()) {
                String field = entry.getKey();
                Object value = entry.getValue();
                
                if (value instanceof String) {
                    conditions.add(field + " = '" + escapeSql(value.toString()) + "'");
                } else if (value instanceof List) {
                    // IN查询
                    List<?> values = (List<?>) value;
                    String inValues = values.stream()
                        .map(v -> "'" + escapeSql(v.toString()) + "'")
                        .reduce((a, b) -> a + ", " + b)
                        .orElse("");
                    conditions.add(field + " IN (" + inValues + ")");
                } else if (value instanceof Map) {
                    // 范围查询
                    Map<?, ?> range = (Map<?, ?>) value;
                    if (range.containsKey("gte")) {
                        conditions.add(field + " >= " + range.get("gte"));
                    }
                    if (range.containsKey("lte")) {
                        conditions.add(field + " <= " + range.get("lte"));
                    }
                    if (range.containsKey("gt")) {
                        conditions.add(field + " > " + range.get("gt"));
                    }
                    if (range.containsKey("lt")) {
                        conditions.add(field + " < " + range.get("lt"));
                    }
                } else {
                    conditions.add(field + " = " + value);
                }
            }
            
            sql.append(String.join(" AND ", conditions));
        }
        
        return sql.toString();
    }

    /**
     * 生成分页查询SQL
     */
    public String generatePageQuerySql(Long modelId, Map<String, Object> params, 
                                        int page, int size, String orderBy) {
        String baseSql = generateQuerySql(modelId, params);
        
        StringBuilder sql = new StringBuilder(baseSql);
        
        // 排序
        if (orderBy != null && !orderBy.isEmpty()) {
            sql.append(" ORDER BY ").append(orderBy);
        }
        
        // 分页
        int offset = page * size;
        sql.append(" LIMIT ").append(size).append(" OFFSET ").append(offset);
        
        return sql.toString();
    }

    /**
     * 生成插入SQL
     */
    public String generateInsertSql(Long modelId, Map<String, Object> data) {
        // TODO: 从数据库获取模型配置
        String tableName = "t_health_record";
        
        StringBuilder sql = new StringBuilder("INSERT INTO ");
        sql.append(tableName).append(" (");
        
        List<String> fields = new ArrayList<>(data.keySet());
        sql.append(String.join(", ", fields));
        
        sql.append(") VALUES (");
        
        List<String> values = new ArrayList<>();
        for (String field : fields) {
            Object value = data.get(field);
            if (value == null) {
                values.add("NULL");
            } else if (value instanceof String) {
                values.add("'" + escapeSql(value.toString()) + "'");
            } else {
                values.add(value.toString());
            }
        }
        
        sql.append(String.join(", ", values));
        sql.append(")");
        
        return sql.toString();
    }

    /**
     * 生成更新SQL
     */
    public String generateUpdateSql(Long modelId, Long recordId, Map<String, Object> data) {
        // TODO: 从数据库获取模型配置
        String tableName = "t_health_record";
        
        StringBuilder sql = new StringBuilder("UPDATE ");
        sql.append(tableName).append(" SET ");
        
        List<String> sets = new ArrayList<>();
        for (Map.Entry<String, Object> entry : data.entrySet()) {
            String field = entry.getKey();
            Object value = entry.getValue();
            
            if (value == null) {
                sets.add(field + " = NULL");
            } else if (value instanceof String) {
                sets.add(field + " = '" + escapeSql(value.toString()) + "'");
            } else {
                sets.add(field + " = " + value);
            }
        }
        
        sql.append(String.join(", ", sets));
        sql.append(" WHERE id = ").append(recordId);
        
        return sql.toString();
    }

    /**
     * 生成删除SQL
     */
    public String generateDeleteSql(Long modelId, Long recordId) {
        // TODO: 从数据库获取模型配置
        String tableName = "t_health_record";
        
        return "DELETE FROM " + tableName + " WHERE id = " + recordId;
    }

    /**
     * SQL注入防护 - 转义特殊字符
     */
    private String escapeSql(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("'", "''")
                   .replace("\\", "\\\\")
                   .replace("\0", "\\0")
                   .replace("\n", "\\n")
                   .replace("\r", "\\r")
                   .replace("\"", "\\\"")
                   .replace("\x1a", "\\Z");
    }

    /**
     * 验证SQL安全性
     */
    public boolean validateSqlSafety(String sql) {
        // 检查危险关键字
        String[] dangerousKeywords = {
            "DROP", "TRUNCATE", "DELETE FROM", "GRANT", "REVOKE",
            "EXEC", "EXECUTE", "XP_", "SP_", "UNION", "INTO OUTFILE"
        };
        
        String upperSql = sql.toUpperCase();
        for (String keyword : dangerousKeywords) {
            if (upperSql.contains(keyword)) {
                log.warn("检测到危险SQL关键字: {}", keyword);
                return false;
            }
        }
        
        return true;
    }

    /**
     * 生成统计SQL
     */
    public String generateCountSql(Long modelId, Map<String, Object> params) {
        String tableName = "t_health_record";
        
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM ");
        sql.append(tableName);
        
        if (params != null && !params.isEmpty()) {
            String whereSql = generateWhereClause(params);
            sql.append(" WHERE ").append(whereSql);
        }
        
        return sql.toString();
    }

    /**
     * 生成WHERE子句
     */
    private String generateWhereClause(Map<String, Object> params) {
        List<String> conditions = new ArrayList<>();
        
        for (Map.Entry<String, Object> entry : params.entrySet()) {
            String field = entry.getKey();
            Object value = entry.getValue();
            
            if (value instanceof String) {
                conditions.add(field + " = '" + escapeSql(value.toString()) + "'");
            } else {
                conditions.add(field + " = " + value);
            }
        }
        
        return String.join(" AND ", conditions);
    }
}
