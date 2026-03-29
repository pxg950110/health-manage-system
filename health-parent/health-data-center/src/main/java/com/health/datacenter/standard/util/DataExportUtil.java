package com.health.datacenter.standard.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.health.datacenter.standard.entity.DataReleaseLog;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 数据导出工具类
 */
@Slf4j
@Component
public class DataExportUtil {

    private final ObjectMapper objectMapper;

    public DataExportUtil() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    /**
     * 导出为CSV格式
     */
    public <T> String exportToCsv(List<T> data, String tableName) throws IOException {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String fileName = String.format("%s_%s.csv", tableName, timestamp);
        String filePath = createExportDirectory().resolve(fileName).toString();

        try (FileWriter out = new FileWriter(filePath);
             CSVPrinter printer = new CSVPrinter(out, CSVFormat.DEFAULT)) {

            if (!data.isEmpty()) {
                // 写入表头
                Field[] fields = data.get(0).getClass().getDeclaredFields();
                String[] headers = new String[fields.length];
                for (int i = 0; i < fields.length; i++) {
                    headers[i] = toSnakeCase(fields[i].getName());
                }
                printer.printRecord(headers);

                // 写入数据
                for (T item : data) {
                    String[] values = new String[fields.length];
                    for (int i = 0; i < fields.length; i++) {
                        try {
                            fields[i].setAccessible(true);
                            Object value = fields[i].get(item);
                            values[i] = value != null ? value.toString() : "";
                        } catch (IllegalAccessException e) {
                            log.error("访问字段失败: {}", fields[i].getName(), e);
                            values[i] = "";
                        }
                    }
                    printer.printRecord(values);
                }
            }

            log.info("CSV导出成功: {}, 记录数: {}", filePath, data.size());
            return filePath;
        }
    }

    /**
     * 导出为JSON格式
     */
    public <T> String exportToJson(List<T> data, String tableName) throws IOException {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String fileName = String.format("%s_%s.json", tableName, timestamp);
        String filePath = createExportDirectory().resolve(fileName).toString();

        objectMapper.writerWithDefaultPrettyPrinter().writeValue(new File(filePath), data);

        log.info("JSON导出成功: {}, 记录数: {}", filePath, data.size());
        return filePath;
    }

    /**
     * 导出为SQL格式
     */
    public <T> String exportToSql(List<T> data, String tableName) throws IOException {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String fileName = String.format("%s_%s.sql", tableName, timestamp);
        String filePath = createExportDirectory().resolve(fileName).toString();

        try (FileWriter out = new FileWriter(filePath)) {
            if (!data.isEmpty()) {
                Field[] fields = data.get(0).getClass().getDeclaredFields();

                // 获取表名
                String actualTableName = toSnakeCase(tableName);

                for (T item : data) {
                    StringBuilder sql = new StringBuilder("INSERT INTO ");
                    sql.append(actualTableName).append(" (");

                    // 构建字段列表
                    StringBuilder columns = new StringBuilder();
                    StringBuilder values = new StringBuilder();

                    for (int i = 0; i < fields.length; i++) {
                        if (i > 0) {
                            columns.append(", ");
                            values.append(", ");
                        }

                        String columnName = toSnakeCase(fields[i].getName());
                        columns.append(columnName);

                        try {
                            fields[i].setAccessible(true);
                            Object value = fields[i].get(item);

                            if (value == null) {
                                values.append("NULL");
                            } else if (value instanceof String) {
                                values.append("'").append(escapeSql(value.toString())).append("'");
                            } else if (value instanceof Number) {
                                values.append(value);
                            } else if (value instanceof java.time.LocalDateTime) {
                                values.append("'").append(value).append("'");
                            } else if (value instanceof java.time.LocalDate) {
                                values.append("'").append(value).append("'");
                            } else {
                                values.append("'").append(escapeSql(value.toString())).append("'");
                            }
                        } catch (IllegalAccessException e) {
                            log.error("访问字段失败: {}", fields[i].getName(), e);
                            values.append("NULL");
                        }
                    }

                    sql.append(columns).append(") VALUES (").append(values).append(");\n");
                    out.write(sql.toString());
                }
            }

            log.info("SQL导出成功: {}, 记录数: {}", filePath, data.size());
            return filePath;
        }
    }

    /**
     * 计算文件SHA256校验和
     */
    public String calculateChecksum(String filePath) throws IOException, NoSuchAlgorithmException {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] fileBytes = Files.readAllBytes(Paths.get(filePath));
        byte[] hashBytes = digest.digest(fileBytes);

        StringBuilder sb = new StringBuilder();
        for (byte b : hashBytes) {
            sb.append(String.format("%02x", b));
        }

        return sb.toString();
    }

    /**
     * 获取文件大小
     */
    public long getFileSize(String filePath) {
        try {
            return Files.size(Paths.get(filePath));
        } catch (IOException e) {
            log.error("获取文件大小失败: {}", filePath, e);
            return 0;
        }
    }

    /**
     * 创建导出目录
     */
    private Path createExportDirectory() throws IOException {
        String exportDir = System.getProperty("user.dir") + "/exports";
        Path path = Paths.get(exportDir);
        if (!Files.exists(path)) {
            Files.createDirectories(path);
        }
        return path;
    }

    /**
     * 转换为蛇形命名
     */
    private String toSnakeCase(String camelCase) {
        return camelCase.replaceAll("([a-z])([A-Z])", "$1_$2").toLowerCase();
    }

    /**
     * 转义SQL字符串
     */
    private String escapeSql(String str) {
        if (str == null) {
            return "";
        }
        return str.replace("'", "''");
    }

    /**
     * 根据导出格式执行导出
     */
    public <T> String exportData(List<T> data, String tableName, DataReleaseLog.FileFormat format) throws IOException {
        switch (format) {
            case CSV:
                return exportToCsv(data, tableName);
            case JSON:
                return exportToJson(data, tableName);
            case SQL:
                return exportToSql(data, tableName);
            default:
                throw new IllegalArgumentException("不支持的导出格式: " + format);
        }
    }
}
