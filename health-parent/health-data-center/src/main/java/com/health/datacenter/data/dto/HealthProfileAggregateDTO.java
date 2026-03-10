package com.health.datacenter.data.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 健康档案聚合DTO
 * 用于返回患者的完整健康档案聚合信息
 */
@Data
public class HealthProfileAggregateDTO {

    /**
     * EMPI ID
     */
    private Long empiId;

    /**
     * EMPI编号
     */
    private String empiCode;

    /**
     * 患者基本信息
     */
    private PatientBasicInfo basicInfo;

    /**
     * 健康档案ID
     */
    private Long healthProfileId;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 门诊就诊记录摘要
     */
    private List<VisitSummary> outpatientVisits;

    /**
     * 住院记录摘要
     */
    private List<VisitSummary> inpatientVisits;

    /**
     * 诊断记录汇总
     */
    private DiagnosisSummary diagnosisSummary;

    /**
     * 检验检查汇总
     */
    private LabExamSummary labExamSummary;

    /**
     * 慢病档案信息
     */
    private ChronicDiseaseProfile chronicDiseaseProfile;

    /**
     * 随访记录摘要
     */
    private List<FollowUpSummary> followUpRecords;

    /**
     * 最近更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime lastUpdateTime;

    /**
     * 患者基本信息内部类
     */
    @Data
    public static class PatientBasicInfo {
        private String patientId;
        private String name;
        private String gender;
        private LocalDate birthDate;
        private String idCard;
        private String phone;
        private String address;
        private String bloodType;
        private String allergies;
        private String chronicDiseases;
    }

    /**
     * 就诊记录摘要内部类
     */
    @Data
    public static class VisitSummary {
        private String visitId;
        private String visitType;
        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate visitDate;
        private String deptName;
        private String doctorName;
        private String diagnosis;
        private String status;
    }

    /**
     * 诊断汇总内部类
     */
    @Data
    public static class DiagnosisSummary {
        private Long totalDiagnoses;
        private List<DiagnosisItem> recentDiagnoses;
        private List<DiagnosisItem> chronicDiagnoses;
        private List<DiagnosisItem> mainDiagnoses;
    }

    /**
     * 诊断项内部类
     */
    @Data
    public static class DiagnosisItem {
        private String diagnosisCode;
        private String diagnosisName;
        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate diagnosisDate;
        private String diagnosisType;
    }

    /**
     * 检验检查汇总内部类
     */
    @Data
    public static class LabExamSummary {
        private Long totalLabReports;
        private Long totalExamReports;
        private List<LabExamItem> recentLabReports;
        private List<LabExamItem> recentExamReports;
    }

    /**
     * 检验检查项内部类
     */
    @Data
    public static class LabExamItem {
        private String reportId;
        private String reportType;
        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate reportDate;
        private String examName;
        private String status;
    }

    /**
     * 慢病档案内部类
     */
    @Data
    public static class ChronicDiseaseProfile {
        private List<ChronicDiseaseItem> diseases;
        private Long totalFollowUps;
        private LocalDateTime lastFollowUpDate;
    }

    /**
     * 慢病项内部类
     */
    @Data
    public static class ChronicDiseaseItem {
        private Long diseaseId;
        private String diseaseName;
        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate diagnosisDate;
        private String severity;
        private String stage;
        private String status;
    }

    /**
     * 随访记录摘要内部类
     */
    @Data
    public static class FollowUpSummary {
        private Long followUpId;
        private String diseaseName;
        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate followUpDate;
        private String followUpType;
        private String summary;
    }
}
