package com.health.datacenter.chronicdisease.dto;

import com.health.datacenter.chronicdisease.entity.ChronicDiseaseConfig;
import com.health.datacenter.chronicdisease.entity.PatientChronicDiseaseRecord;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 专病配置 DTO
 */
@Data
public class ChronicDiseaseConfigDTO {
    private String id;
    private String name;
    private String code;
    private String description;
    private String icon;
    private String color;
    private List<ChronicDiseaseConfig.CdrDataBinding> cdrBindings;
    private List<ChronicDiseaseConfig.IndicatorDefinition> indicators;
    private ChronicDiseaseConfig.PatientIdentificationRules patientIdentification;
    private ChronicDiseaseConfig.RiskStratificationRules riskStratification;
    private List<ChronicDiseaseConfig.ComponentInstance> components;
    private String status;
    private String version;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String createdBy;
    private String updatedBy;

    // 统计信息（可选）
    private Long patientCount;
    private Map<String, Long> riskDistribution;
}

/**
 * 创建专病配置请求
 */
@Data
public class CreateChronicDiseaseConfigRequest {
    private String name;
    private String code;
    private String description;
    private String icon;
    private String color;
    private List<ChronicDiseaseConfig.CdrDataBinding> cdrBindings;
    private List<ChronicDiseaseConfig.IndicatorDefinition> indicators;
    private ChronicDiseaseConfig.PatientIdentificationRules patientIdentification;
    private ChronicDiseaseConfig.RiskStratificationRules riskStratification;
    private List<ChronicDiseaseConfig.ComponentInstance> components;
}

/**
 * 更新专病配置请求
 */
@Data
public class UpdateChronicDiseaseConfigRequest {
    private String name;
    private String description;
    private String icon;
    private String color;
    private List<ChronicDiseaseConfig.CdrDataBinding> cdrBindings;
    private List<ChronicDiseaseConfig.IndicatorDefinition> indicators;
    private ChronicDiseaseConfig.PatientIdentificationRules patientIdentification;
    private ChronicDiseaseConfig.RiskStratificationRules riskStratification;
    private List<ChronicDiseaseConfig.ComponentInstance> components;
}

/**
 * 患者专病记录 DTO
 */
@Data
public class PatientChronicDiseaseDTO {
    private String id;
    private String empi;
    private String patientName;
    private String gender;
    private String birthDate;
    private String phone;

    private String diseaseId;
    private String diseaseCode;
    private String diseaseName;
    private String diagnosisDate;

    private Map<String, PatientChronicDiseaseRecord.CurrentIndicator> currentIndicators;
    private String riskLevel;
    private Integer riskScore;
    private Map<String, Object> riskFactors;

    private PatientChronicDiseaseRecord.FollowUpStatus followUpStatus;

    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

/**
 * 患者列表查询参数
 */
@Data
public class PatientQueryRequest {
    private String diseaseId;
    private Integer page = 1;
    private Integer pageSize = 20;
    private String keyword;
    private String riskLevel;
    private String indicatorCode;
    private String indicatorStatus;
    private Boolean hasFollowUpDue;
    private String diagnosisDateStart;
    private String diagnosisDateEnd;
    private String ageGroup;
    private String gender;
}

/**
 * 指标值
 */
@Data
public class IndicatorValueDTO {
    private String code;
    private String name;
    private Object value;
    private String date;
    private String status;
    private String trend;
    private String unit;
    private Double referenceMin;
    private Double referenceMax;
}

/**
 * 指标趋势
 */
@Data
public class IndicatorTrendDTO {
    private String code;
    private String name;
    private String unit;
    private List<TrendPoint> data;
    private String trend;
    private Double changeRate;
    private Double referenceMin;
    private Double referenceMax;
}

@Data
public class TrendPoint {
    private String date;
    private Double value;
    private String status;
}

/**
 * 科研汇总
 */
@Data
public class ResearchSummaryDTO {
    private String diseaseId;
    private DateRange period;
    private PopulationStats population;
    private Map<String, IndicatorStats> indicatorStats;
    private TrendData trends;
}

@Data
public class DateRange {
    private String start;
    private String end;
}

@Data
public class PopulationStats {
    private Long total;
    private Long newPatients;
    private Map<String, Long> byRiskLevel;
    private Map<String, Long> byAgeGroup;
    private Map<String, Long> byGender;
}

@Data
public class IndicatorStats {
    private Double mean;
    private Double median;
    private Double stdDev;
    private Double min;
    private Double max;
    private Double abnormalRate;
}

@Data
public class TrendData {
    private List<Map<String, Object>> patientCount;
    private Map<String, List<Map<String, Object>>> indicatorAverages;
}

/**
 * 仪表盘数据
 */
@Data
public class DashboardDataDTO {
    private ChronicDiseaseConfigDTO config;
    private StatisticsSummary statistics;
    private Map<String, IndicatorSummary> indicatorSummary;
    private List<Map<String, Object>> recentTrends;
}

@Data
public class StatisticsSummary {
    private Long totalPatients;
    private Long newPatientsThisMonth;
    private Long highRiskCount;
    private Long pendingFollowUp;
}

@Data
public class IndicatorSummary {
    private Double average;
    private Double abnormalRate;
    private String trend;
}

/**
 * 专病列表项
 */
@Data
public class DiseaseListItemDTO {
    private String id;
    private String name;
    private String code;
    private String icon;
    private String color;
    private String description;
    private String status;
    private Long patientCount;
    private Map<String, Long> riskDistribution;
    private List<String> keyIndicators;
}
