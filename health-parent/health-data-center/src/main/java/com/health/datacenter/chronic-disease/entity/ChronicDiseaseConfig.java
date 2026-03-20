package com.health.datacenter.chronicdisease.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 专病配置实体
 * 基于 CDR 数据驱动的专病配置
 */
@Data
@Entity
@Table(name = "chronic_disease_config")
public class ChronicDiseaseConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 专病唯一标识
     */
    @Column(name = "config_id", unique = true, nullable = false, length = 50)
    private String configId;

    /**
     * 专病名称
     */
    @Column(nullable = false, length = 100)
    private String name;

    /**
     * 专病代码
     */
    @Column(unique = true, nullable = false, length = 50)
    private String code;

    /**
     * 专病描述
     */
    @Column(columnDefinition = "TEXT")
    private String description;

    /**
     * 图标
     */
    @Column(length = 100)
    private String icon;

    /**
     * 主题色
     */
    @Column(length = 20)
    private String color;

    /**
     * CDR 数据绑定配置 (JSON)
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "JSON")
    private List<CdrDataBinding> cdrBindings;

    /**
     * 指标定义 (JSON)
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "JSON")
    private List<IndicatorDefinition> indicators;

    /**
     * 患者识别规则 (JSON)
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "JSON")
    private PatientIdentificationRules patientIdentification;

    /**
     * 风险分层规则 (JSON)
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "JSON")
    private RiskStratificationRules riskStratification;

    /**
     * 显示组件配置 (JSON)
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "JSON")
    private List<ComponentInstance> components;

    /**
     * 状态: draft-草稿, published-已发布, archived-已归档
     */
    @Column(nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private ConfigStatus status = ConfigStatus.DRAFT;

    /**
     * 版本号
     */
    @Column(length = 20)
    private String version = "1.0.0";

    /**
     * 创建时间
     */
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    /**
     * 创建人
     */
    @Column(length = 50)
    private String createdBy;

    /**
     * 更新人
     */
    @Column(length = 50)
    private String updatedBy;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // ==================== 嵌套类型 ====================

    /**
     * CDR 数据绑定
     */
    @Data
    public static class CdrDataBinding {
        private String source;
        private List<IcdRange> icdRanges;
        private List<String> labItemCodes;
        private List<String> drugCategories;
        private List<String> examTypes;
        private Boolean isPrimary;
    }

    /**
     * ICD 范围
     */
    @Data
    public static class IcdRange {
        private String prefix;
        private List<String> codes;
        private String description;
    }

    /**
     * 指标定义
     */
    @Data
    public static class IndicatorDefinition {
        private String id;
        private String name;
        private String code;
        private String description;
        private String dataSource;
        private String labItemCode;
        private String unit;
        private ReferenceRange referenceRange;
        private List<IndicatorThreshold> thresholds;
        private IndicatorDisplay display;
    }

    /**
     * 参考范围
     */
    @Data
    public static class ReferenceRange {
        private Double min;
        private Double max;
        private String type;
    }

    /**
     * 指标阈值
     */
    @Data
    public static class IndicatorThreshold {
        private String level;
        private String operator;
        private Double value;
        private String message;
    }

    /**
     * 指标显示配置
     */
    @Data
    public static class IndicatorDisplay {
        private Integer decimalPlaces;
        private Boolean showTrend;
        private String chartType;
        private String unitPosition;
    }

    /**
     * 患者识别规则
     */
    @Data
    public static class PatientIdentificationRules {
        private List<String> primaryIcdRanges;
        private List<LabCriteria> labCriteria;
        private Integer minCriteriaCount;
        private List<String> exclusionIcdCodes;
        private List<String> visitTypeRestriction;
    }

    /**
     * 检验标准
     */
    @Data
    public static class LabCriteria {
        private String itemCode;
        private String operator;
        private Double value;
        private String description;
    }

    /**
     * 风险分层规则
     */
    @Data
    public static class RiskStratificationRules {
        private List<String> low;
        private List<String> medium;
        private List<String> high;
    }

    /**
     * 组件实例
     */
    @Data
    public static class ComponentInstance {
        private String id;
        private String componentId;
        private String name;
        private Map<String, Object> props;
        private Integer order;
        private Boolean visible;
    }

    /**
     * 配置状态枚举
     */
    public enum ConfigStatus {
        DRAFT,       // 草稿
        PUBLISHED,   // 已发布
        ARCHIVED     // 已归档
    }
}
