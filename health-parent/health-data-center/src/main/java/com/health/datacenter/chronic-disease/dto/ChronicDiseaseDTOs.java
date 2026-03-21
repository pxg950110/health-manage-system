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

// ========== 随访相关 DTO ==========

/**
 * 随访记录 DTO
 */
@Data
public class FollowUpRecordDTO {
    private String id;
    private String followUpId;
    private String empi;
    private String diseaseCode;

    // 基本信息
    private String followUpDate;
    private String followUpType; // routine, phone, home_visit, outpatient
    private String status; // completed, pending
    private String followUpBy;

    // 随访内容
    private String summary;
    private String chiefComplaint;
    private String medicationStatus; // regular, irregular, stopped, not_prescribed
    private List<String> lifestyleAssessment;
    private String adverseReactions;
    private String healthGuidance;

    // 指标记录
    private Map<String, FollowUpIndicatorValue> indicatorValues;

    // 下次随访
    private String nextFollowUpDate;
    private Boolean reminderEnabled;

    // 时间戳
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

/**
 * 随访指标值
 */
@Data
public class FollowUpIndicatorValue {
    private Object value;
    private String status; // normal, warning, critical, unknown
}

/**
 * 创建随访记录请求
 */
@Data
public class FollowUpCreateRequest {
    private String diseaseCode;
    private String followUpDate;
    private String followUpType;
    private String status;
    private String followUpBy;
    private String summary;
    private String chiefComplaint;
    private String medicationStatus;
    private List<String> lifestyleAssessment;
    private String adverseReactions;
    private String healthGuidance;
    private Map<String, FollowUpIndicatorValue> indicatorValues;
    private String nextFollowUpDate;
    private Boolean reminderEnabled;
}

/**
 * 更新随访记录请求
 */
@Data
public class FollowUpUpdateRequest {
    private String diseaseCode;
    private String followUpDate;
    private String followUpType;
    private String status;
    private String followUpBy;
    private String summary;
    private String chiefComplaint;
    private String medicationStatus;
    private List<String> lifestyleAssessment;
    private String adverseReactions;
    private String healthGuidance;
    private Map<String, FollowUpIndicatorValue> indicatorValues;
    private String nextFollowUpDate;
    private Boolean reminderEnabled;
}

/**
 * 待随访患者 DTO
 */
@Data
public class PendingFollowUpDTO {
    private String empi;
    private String patientName;
    private String riskLevel;
    private String nextFollowUpDate;
    private Boolean overdue;
    private Integer overdueDays;
    private String phone;
}

/**
 * 患者摘要 DTO
 */
@Data
public class PatientSummaryDTO {
    private String empi;
    private String patientName;
    private String gender;
    private String birthDate;
    private String phone;
    private String diseaseCode;
    private String diagnosisDate;
    private String riskLevel;
    private Map<String, IndicatorValueDTO> currentIndicators;
    private PatientChronicDiseaseRecord.FollowUpStatus followUpStatus;
}

/**
 * 指标历史 DTO
 */
@Data
public class IndicatorHistoryDTO {
    private String date;
    private Object value;
    private String status;
    private String unit;
    private String reportId;
}

/**
 * 患者历史 DTO
 */
@Data
public class PatientHistoryDTO {
    private List<DiagnosisHistoryItem> diagnoses;
    private List<LabHistoryItem> labReports;
    private List<PrescriptionHistoryItem> prescriptions;
    private List<ExamHistoryItem> examReports;
}

@Data
public class DiagnosisHistoryItem {
    private String diagnosisCode;
    private String diagnosisName;
    private String diagnosisDate;
    private String department;
    private String doctor;
    private String visitType;
    private String diagnosisType;
}

@Data
public class LabHistoryItem {
    private String reportId;
    private String reportNo;
    private String examType;
    private String reportDate;
    private Integer abnormalCount;
    private Integer totalCount;
    private List<LabResultItem> results;
}

@Data
public class LabResultItem {
    private String itemCode;
    private String itemName;
    private String resultValue;
    private String unit;
    private String abnormalFlag;
    private String referenceRange;
}

@Data
public class PrescriptionHistoryItem {
    private String prescriptionId;
    private String prescriptionNo;
    private String prescriptionDate;
    private String department;
    private String doctor;
    private List<PrescriptionDrugItem> items;
}

@Data
public class PrescriptionDrugItem {
    private String drugName;
    private String specification;
    private String dosage;
    private String frequency;
    private String usageMethod;
    private Integer days;
}

@Data
public class ExamHistoryItem {
    private String reportId;
    private String reportNo;
    private String examType;
    private String examPart;
    private String examDate;
    private String conclusion;
    private String reportDoctor;
    private List<String> imageUrls;
}

/**
 * 疾病统计 DTO
 */
@Data
public class DiseaseStatisticsDTO {
    private String diseaseCode;
    private String period;
    private Long totalPatients;
    private Long newPatients;
    private Map<String, Long> byRiskLevel;
    private Map<String, Long> byAgeGroup;
    private Map<String, Long> byGender;
    private Map<String, IndicatorStats> indicatorStats;
    private Long pendingFollowUp;
    private Long overdueFollowUp;
}

/**
 * 扫描结果 DTO
 */
@Data
public class ScanResultDTO {
    private int newCount;
    private int totalCount;
    private String scannedAt;
}

/**
 * 批量刷新结果 DTO
 */
@Data
public class BatchRefreshResultDTO {
    private int refreshed;
    private int failed;
    private List<String> failedEmpis;
}

/**
 * 风险计算结果 DTO
 */
@Data
public class RiskCalculationResultDTO {
    private int updated;
    private Map<String, Long> distribution;
}

/**
 * 患者摘要 DTO
 */
@Data
public class PatientSummaryDTO {
    private String empi;
    private String patientName;
    private String gender;
    private String birthDate;
    private String phone;
    private String diseaseCode;
    private String diagnosisDate;
    private String riskLevel;
    private Map<String, SimpleIndicatorValue> currentIndicators;
    private PatientChronicDiseaseRecord.FollowUpStatus followUpStatus;
}

@Data
public class SimpleIndicatorValue {
    private Object value;
    private String date;
    private String status;
    private String trend;
}

/**
 * 指标历史 DTO
 */
@Data
public class IndicatorHistoryDTO {
    private String date;
    private Object value;
    private String status;
    private String unit;
    private String reportId;
}

/**
 * 患者历史 DTO
 */
@Data
public class PatientHistoryDTO {
    private List<DiagnosisHistoryItem> diagnoses;
    private List<LabHistoryItem> labReports;
    private List<PrescriptionHistoryItem> prescriptions;
    private List<ExamHistoryItem> examReports;
}

/**
 * 待随访患者 DTO
 */
@Data
public class PendingFollowUpDTO {
    private String empi;
    private String patientName;
    private String riskLevel;
    private String nextFollowUpDate;
    private Boolean overdue;
    private Integer overdueDays;
    private String phone;
}

/**
 * 指标值 DTO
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
 * 指标趋势 DTO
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
 * 待随访患者 DTO
 */
@Data
public class PendingFollowUpDTO {
    private String empi;
    private String patientName;
    private String riskLevel;
    private String nextFollowUpDate;
    private Boolean overdue;
    private Integer overdueDays;
    private String phone;
}
