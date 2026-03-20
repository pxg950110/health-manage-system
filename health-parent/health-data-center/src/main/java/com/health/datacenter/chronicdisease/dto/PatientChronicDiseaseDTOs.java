package com.health.datacenter.chronicdisease.dto;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 患者专病相关 DTO
 */

// ========== 患者查询 ==========

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PatientQueryRequest {
    private String diseaseCode;
    private String keyword;
    private String riskLevel;
    private Integer page = 1;
    private Integer pageSize = 20;
    private String sortBy;
    private String sortOrder;
}

// ========== 患者专病记录 ==========

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PatientChronicDiseaseDTO {
    private String id;
    private String recordId;
    private String empi;
    private String diseaseCode;
    private String diseaseName;

    // 患者基本信息
    private String patientName;
    private String gender;
    private String birthDate;
    private String phone;
    private Integer age;

    // 专病相关
    private String diagnosisDate;
    private DiagnosisInfo latestDiagnosis;

    // 当前指标
    private Map<String, IndicatorValueDTO> currentIndicators;

    // 风险等级
    private String riskLevel;
    private Integer riskScore;
    private List<String> riskFactors;

    // 随访状态
    private FollowUpStatusDTO followUpStatus;

    // 时间戳
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime lastSyncedAt;
}

// ========== 诊断信息 ==========

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DiagnosisInfo {
    private String diagnosisCode;
    private String diagnosisName;
    private String diagnosisDate;
    private String department;
    private String doctor;
    private String visitType;
}

// ========== 指标值 ==========

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IndicatorValueDTO {
    private String code;
    private String name;
    private Object value;
    private String unit;
    private String date;
    private String status; // normal, warning, critical, unknown
    private String trend; // up, down, stable
    private ReferenceRangeDTO referenceRange;
}

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class ReferenceRangeDTO {
    private Double min;
    private Double max;
    private String type;
}

// ========== 随访状态 ==========

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FollowUpStatusDTO {
    private String lastFollowUpDate;
    private String nextFollowUpDate;
    private Integer followUpCount;
    private Double complianceRate;
    private String status; // up_to_date, due_soon, overdue
}

// ========== 患者摘要 ==========

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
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
    private FollowUpStatusDTO followUpStatus;
}

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class SimpleIndicatorValue {
    private Object value;
    private String date;
    private String status;
    private String trend;
}

// ========== 指标历史 ==========

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IndicatorHistoryDTO {
    private String date;
    private Object value;
    private String status;
    private String unit;
    private String reportId;
}

// ========== 指标趋势 ==========

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IndicatorTrendDTO {
    private String code;
    private String name;
    private String unit;
    private String trend; // up, down, stable
    private Double changeRate;
    private ReferenceRangeDTO referenceRange;
    private List<TrendDataPoint> data;
}

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class TrendDataPoint {
    private String date;
    private Double value;
    private String status;
}

// ========== 患者历史 ==========

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PatientHistoryDTO {
    private List<DiagnosisHistoryItem> diagnoses;
    private List<LabHistoryItem> labReports;
    private List<PrescriptionHistoryItem> prescriptions;
    private List<ExamHistoryItem> examReports;
}

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class DiagnosisHistoryItem {
    private String diagnosisCode;
    private String diagnosisName;
    private String diagnosisDate;
    private String department;
    private String doctor;
    private String visitType;
    private String diagnosisType;
}

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class LabHistoryItem {
    private String reportId;
    private String reportNo;
    private String examType;
    private String reportDate;
    private Integer abnormalCount;
    private Integer totalCount;
    private List<LabResultItem> results;
}

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class LabResultItem {
    private String itemCode;
    private String itemName;
    private String resultValue;
    private String unit;
    private String abnormalFlag;
    private String referenceRange;
}

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class PrescriptionHistoryItem {
    private String prescriptionId;
    private String prescriptionNo;
    private String prescriptionDate;
    private String department;
    private String doctor;
    private List<PrescriptionDrugItem> items;
}

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class PrescriptionDrugItem {
    private String drugName;
    private String specification;
    private String dosage;
    private String frequency;
    private String usageMethod;
    private Integer days;
}

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class ExamHistoryItem {
    private String reportId;
    private String reportNo;
    private String examType;
    private String examPart;
    private String examDate;
    private String conclusion;
    private String reportDoctor;
}

// ========== 疾病统计 ==========

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DiseaseStatisticsDTO {
    private String diseaseCode;
    private String period;

    // 人群统计
    private Long totalPatients;
    private Long newPatients;
    private Map<String, Long> byRiskLevel;
    private Map<String, Long> byAgeGroup;
    private Map<String, Long> byGender;

    // 指标统计
    private Map<String, IndicatorStatistics> indicatorStats;

    // 随访统计
    private Long pendingFollowUp;
    private Long overdueFollowUp;
}

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class IndicatorStatistics {
    private Double averageValue;
    private Double medianValue;
    private Double abnormalRate;
    private String trend;
}

// ========== 待随访患者 ==========

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PendingFollowUpDTO {
    private String empi;
    private String patientName;
    private String riskLevel;
    private String nextFollowUpDate;
    private Boolean overdue;
    private Integer overdueDays;
    private String phone;
}
