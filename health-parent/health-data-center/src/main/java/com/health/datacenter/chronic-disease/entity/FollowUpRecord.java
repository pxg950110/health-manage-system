package com.health.datacenter.chronicdisease.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 随访记录实体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "follow_up_records", indexes = {
    @Index(name = "idx_follow_up_empi", columnList = "empi"),
    @Index(name = "idx_follow_up_disease", columnList = "disease_code"),
    @Index(name = "idx_follow_up_date", columnList = "follow_up_date"),
    @Index(name = "idx_follow_up_next_date", columnList = "next_follow_up_date")
})
public class FollowUpRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "follow_up_id", unique = true, nullable = false, length = 32)
    private String followUpId;

    @Column(nullable = false, length = 32)
    private String empi;

    @Column(name = "disease_code", nullable = false, length = 32)
    private String diseaseCode;

    // 基本信息
    @Column(name = "follow_up_date", nullable = false, length = 16)
    private String followUpDate;

    @Column(name = "follow_up_type", nullable = false, length = 20)
    private String followUpType; // routine, phone, home_visit, outpatient

    @Column(nullable = false, length = 20)
    private String status = "completed"; // completed, pending

    @Column(name = "follow_up_by", nullable = false, length = 50)
    private String followUpBy;

    // 随访内容
    @Column(columnDefinition = "TEXT")
    private String summary;

    @Column(name = "chief_complaint", columnDefinition = "TEXT")
    private String chiefComplaint;

    @Column(name = "medication_status", length = 20)
    private String medicationStatus; // regular, irregular, stopped, not_prescribed

    @Column(name = "lifestyle_assessment", columnDefinition = "JSON")
    @Convert(converter = StringListConverter.class)
    private List<String> lifestyleAssessment;

    @Column(name = "adverse_reactions", columnDefinition = "TEXT")
    private String adverseReactions;

    @Column(name = "health_guidance", columnDefinition = "TEXT")
    private String healthGuidance;

    // 指标记录
    @Column(name = "indicator_values", columnDefinition = "JSON")
    @Convert(converter = IndicatorValuesConverter.class)
    private Map<String, FollowUpIndicatorValue> indicatorValues;

    // 下次随访
    @Column(name = "next_follow_up_date", length = 16)
    private String nextFollowUpDate;

    @Column(name = "reminder_enabled", nullable = false)
    private Boolean reminderEnabled = true;

    // 审计字段
    @Column(name = "created_by", length = 50)
    private String createdBy;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_by", length = 50)
    private String updatedBy;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    /**
     * 随访指标值
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FollowUpIndicatorValue {
        private Object value;
        private String status; // normal, warning, critical, unknown
    }

    /**
     * JSON转换器 - 字符串列表
     */
    @Converter
    public static class StringListConverter implements AttributeConverter<List<String>, String> {
        private final com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();

        @Override
        public String convertToDatabaseColumn(List<String> attribute) {
            if (attribute == null || attribute.isEmpty()) return "[]";
            try {
                return mapper.writeValueAsString(attribute);
            } catch (Exception e) {
                return "[]";
            }
        }

        @Override
        public List<String> convertToEntityAttribute(String dbData) {
            if (dbData == null || dbData.isEmpty()) return new java.util.ArrayList<>();
            try {
                return mapper.readValue(dbData,
                    mapper.getTypeFactory().constructCollectionType(List.class, String.class));
            } catch (Exception e) {
                return new java.util.ArrayList<>();
            }
        }
    }

    /**
     * JSON转换器 - 指标值Map
     */
    @Converter
    public static class IndicatorValuesConverter implements AttributeConverter<Map<String, FollowUpIndicatorValue>, String> {
        private final com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();

        @Override
        public String convertToDatabaseColumn(Map<String, FollowUpIndicatorValue> attribute) {
            if (attribute == null || attribute.isEmpty()) return "{}";
            try {
                return mapper.writeValueAsString(attribute);
            } catch (Exception e) {
                return "{}";
            }
        }

        @Override
        public Map<String, FollowUpIndicatorValue> convertToEntityAttribute(String dbData) {
            if (dbData == null || dbData.isEmpty()) return new java.util.HashMap<>();
            try {
                return mapper.readValue(dbData,
                    mapper.getTypeFactory().constructMapType(HashMap.class, String.class, FollowUpIndicatorValue.class));
            } catch (Exception e) {
                return new java.util.HashMap<>();
            }
        }
    }
}
