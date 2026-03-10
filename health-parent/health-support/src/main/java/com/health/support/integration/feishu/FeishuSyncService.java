package com.health.support.integration.feishu;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.Map;

/**
 * 飞书数据同步服务
 * 
 * 负责健康管理系统与飞书多维表格之间的数据同步
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FeishuSyncService {

    private final FeishuApiClient feishuApiClient;
    private final ObjectMapper objectMapper;

    // 飞书多维表格配置（从配置文件读取）
    private static final String APP_TOKEN = "CMIzb8QuQaDY0Hs2rnEcUZhFnSb";
    
    // 表格 ID（需要在飞书多维表格中创建）
    private static final String PATIENTS_TABLE_ID = "tblPatients";
    private static final String HEALTH_RECORDS_TABLE_ID = "tblHealthRecords";
    private static final String FOLLOW_UPS_TABLE_ID = "tblFollowUps";

    /**
     * 同步患者信息到飞书
     * 
     * @param patientId 患者ID
     * @param patientData 患者数据
     * @return 飞书记录ID
     */
    public String syncPatientToFeishu(Long patientId, Map<String, Object> patientData) {
        try {
            // 映射字段
            Map<String, Object> fields = mapPatientFields(patientData);
            
            // 调用飞书 API
            JsonNode record = feishuApiClient.createBitableRecord(
                APP_TOKEN, 
                PATIENTS_TABLE_ID, 
                fields
            );
            
            String recordId = record.get("record_id").asText();
            log.info("患者信息同步到飞书成功: patientId={}, recordId={}", patientId, recordId);
            
            return recordId;
        } catch (Exception e) {
            log.error("同步患者信息到飞书失败: patientId={}", patientId, e);
            throw new RuntimeException("同步患者信息失败", e);
        }
    }

    /**
     * 同步健康记录到飞书
     * 
     * @param recordId 健康记录ID
     * @param recordData 健康记录数据
     * @return 飞书记录ID
     */
    public String syncHealthRecordToFeishu(Long recordId, Map<String, Object> recordData) {
        try {
            // 映射字段
            Map<String, Object> fields = mapHealthRecordFields(recordData);
            
            // 调用飞书 API
            JsonNode record = feishuApiClient.createBitableRecord(
                APP_TOKEN, 
                HEALTH_RECORDS_TABLE_ID, 
                fields
            );
            
            String feishuRecordId = record.get("record_id").asText();
            log.info("健康记录同步到飞书成功: recordId={}, feishuRecordId={}", recordId, feishuRecordId);
            
            return feishuRecordId;
        } catch (Exception e) {
            log.error("同步健康记录到飞书失败: recordId={}", recordId, e);
            throw new RuntimeException("同步健康记录失败", e);
        }
    }

    /**
     * 从飞书同步数据到本地
     * 
     * @param tableName 表名
     * @return 同步的记录数
     */
    public int syncFromFeishu(String tableName) {
        try {
            String tableId = getTableId(tableName);
            
            JsonNode records = feishuApiClient.getBitableRecords(APP_TOKEN, tableId);
            
            int count = 0;
            if (records != null && records.isArray()) {
                for (JsonNode record : records) {
                    // TODO: 解析记录并保存到本地数据库
                    count++;
                }
            }
            
            log.info("从飞书同步数据成功: table={}, count={}", tableName, count);
            return count;
        } catch (Exception e) {
            log.error("从飞书同步数据失败: table={}", tableName, e);
            return 0;
        }
    }

    /**
     * 映射患者字段
     */
    private Map<String, Object> mapPatientFields(Map<String, Object> patientData) {
        Map<String, Object> fields = new HashMap<>();
        
        // 基本信息
        fields.put("患者ID", patientData.get("id"));
        fields.put("姓名", patientData.get("name"));
        fields.put("性别", patientData.get("gender"));
        fields.put("电话", patientData.get("phone"));
        
        // 日期字段
        if (patientData.get("birthDate") != null) {
            fields.put("出生日期", convertToTimestamp(patientData.get("birthDate").toString()));
        }
        
        // 时间戳
        fields.put("创建时间", System.currentTimeMillis());
        fields.put("更新时间", System.currentTimeMillis());
        
        return fields;
    }

    /**
     * 映射健康记录字段
     */
    private Map<String, Object> mapHealthRecordFields(Map<String, Object> recordData) {
        Map<String, Object> fields = new HashMap<>();
        
        fields.put("记录ID", recordData.get("id"));
        fields.put("患者ID", recordData.get("patientId"));
        fields.put("记录类型", recordData.get("recordType"));
        fields.put("数据内容", recordData.get("content"));
        fields.put("来源", recordData.get("source"));
        
        // 日期字段
        if (recordData.get("recordDate") != null) {
            fields.put("记录日期", convertToTimestamp(recordData.get("recordDate").toString()));
        }
        
        fields.put("创建时间", System.currentTimeMillis());
        
        return fields;
    }

    /**
     * 获取表格 ID
     */
    private String getTableId(String tableName) {
        switch (tableName.toLowerCase()) {
            case "patients":
                return PATIENTS_TABLE_ID;
            case "health_records":
                return HEALTH_RECORDS_TABLE_ID;
            case "follow_ups":
                return FOLLOW_UPS_TABLE_ID;
            default:
                throw new IllegalArgumentException("未知的表名: " + tableName);
        }
    }

    /**
     * 转换时间戳
     */
    private long convertToTimestamp(String dateStr) {
        try {
            // 假设格式为 yyyy-MM-dd
            LocalDateTime dateTime = LocalDateTime.parse(dateStr + "T00:00:00");
            return dateTime.toEpochSecond(ZoneOffset.UTC) * 1000;
        } catch (Exception e) {
            return System.currentTimeMillis();
        }
    }
}
