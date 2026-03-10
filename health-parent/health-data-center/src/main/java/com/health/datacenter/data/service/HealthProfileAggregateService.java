package com.health.datacenter.data.service;

import com.health.datacenter.data.dto.HealthProfileAggregateDTO;
import com.health.datacenter.data.dto.PatientTimelineDTO;

import java.time.LocalDate;
import java.util.List;

/**
 * 健康档案聚合服务接口
 * 提供CDR数据整合、健康管理数据整合、患者全景画像、时间轴数据聚合功能
 */
public interface HealthProfileAggregateService {

    /**
     * 根据EMPI获取患者健康档案聚合数据
     *
     * @param empi EMPI编号
     * @return 健康档案聚合数据
     */
    HealthProfileAggregateDTO getHealthProfileAggregate(String empi);

    /**
     * 根据患者ID获取健康档案聚合数据
     *
     * @param patientId CDR患者ID
     * @return 健康档案聚合数据
     */
    HealthProfileAggregateDTO getHealthProfileAggregateByPatientId(String patientId);

    /**
     * 根据健康档案ID获取聚合数据
     *
     * @param healthProfileId 健康档案ID
     * @return 健康档案聚合数据
     */
    HealthProfileAggregateDTO getHealthProfileAggregateByProfileId(Long healthProfileId);

    /**
     * 获取患者时间轴数据
     *
     * @param request 时间轴查询请求
     * @return 患者时间轴数据
     */
    PatientTimelineDTO getPatientTimeline(PatientTimelineDTO.TimelineRequest request);

    /**
     * 根据EMPI获取患者时间轴数据
     *
     * @param empi      EMPI编号
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return 患者时间轴数据
     */
    PatientTimelineDTO getPatientTimelineByEmpi(String empi, LocalDate startDate, LocalDate endDate);

    /**
     * 整合CDR门诊数据
     *
     * @param patientId CDR患者ID
     * @return 门诊记录摘要列表
     */
    List<HealthProfileAggregateDTO.VisitSummary> getOutpatientVisitSummary(String patientId);

    /**
     * 整合CDR住院数据
     *
     * @param patientId CDR患者ID
     * @return 住院记录摘要列表
     */
    List<HealthProfileAggregateDTO.VisitSummary> getInpatientVisitSummary(String patientId);

    /**
     * 整合CDR诊断数据
     *
     * @param patientId CDR患者ID
     * @return 诊断汇总数据
     */
    HealthProfileAggregateDTO.DiagnosisSummary getDiagnosisSummary(String patientId);

    /**
     * 整合CDR检验检查数据
     *
     * @param patientId CDR患者ID
     * @return 检验检查汇总数据
     */
    HealthProfileAggregateDTO.LabExamSummary getLabExamSummary(String patientId);

    /**
     * 整合健康管理慢病档案数据
     *
     * @param healthProfileId 健康档案ID
     * @return 慢病档案数据
     */
    HealthProfileAggregateDTO.ChronicDiseaseProfile getChronicDiseaseProfile(Long healthProfileId);

    /**
     * 整合随访记录数据
     *
     * @param healthProfileId 健康档案ID
     * @return 随访记录摘要列表
     */
    List<HealthProfileAggregateDTO.FollowUpSummary> getFollowUpSummary(Long healthProfileId);

    /**
     * 生成患者全景画像
     *
     * @param empi EMPI编号
     * @return 患者全景画像DTO
     */
    PatientPortrait generatePatientPortrait(String empi);

    /**
     * 获取患者最近就诊记录
     *
     * @param patientId CDR患者ID
     * @param limit     限制数量
     * @return 就诊记录列表
     */
    List<HealthProfileAggregateDTO.VisitSummary> getRecentVisits(String patientId, Integer limit);

    /**
     * 获取患者最近诊断记录
     *
     * @param patientId CDR患者ID
     * @param limit     限制数量
     * @return 诊断记录列表
     */
    List<HealthProfileAggregateDTO.DiagnosisItem> getRecentDiagnoses(String patientId, Integer limit);

    /**
     * 获取患者最近检验检查报告
     *
     * @param patientId CDR患者ID
     * @param limit     限制数量
     * @return 检验检查报告列表
     */
    List<HealthProfileAggregateDTO.LabExamItem> getRecentLabExams(String patientId, Integer limit);

    /**
     * 统计患者医疗服务数据
     *
     * @param patientId CDR患者ID
     * @return 统计数据
     */
    PatientStatistics getPatientStatistics(String patientId);

    /**
     * 患者全景画像DTO
     */
    class PatientPortrait {
        private String empi;
        private HealthProfileAggregateDTO.PatientBasicInfo basicInfo;
        private PatientHealthStatus healthStatus;
        private List<MedicalEventSummary> recentEvents;
        private PatientStatistics statistics;

        // Getters and Setters
        public String getEmpi() { return empi; }
        public void setEmpi(String empi) { this.empi = empi; }
        public HealthProfileAggregateDTO.PatientBasicInfo getBasicInfo() { return basicInfo; }
        public void setBasicInfo(HealthProfileAggregateDTO.PatientBasicInfo basicInfo) { this.basicInfo = basicInfo; }
        public PatientHealthStatus getHealthStatus() { return healthStatus; }
        public void setHealthStatus(PatientHealthStatus healthStatus) { this.healthStatus = healthStatus; }
        public List<MedicalEventSummary> getRecentEvents() { return recentEvents; }
        public void setRecentEvents(List<MedicalEventSummary> recentEvents) { this.recentEvents = recentEvents; }
        public PatientStatistics getStatistics() { return statistics; }
        public void setStatistics(PatientStatistics statistics) { this.statistics = statistics; }
    }

    /**
     * 患者健康状态
     */
    class PatientHealthStatus {
        private String overallStatus;
        private List<String> riskFactors;
        private List<String> chronicDiseases;
        private List<String> allergies;
        private Double healthScore;

        // Getters and Setters
        public String getOverallStatus() { return overallStatus; }
        public void setOverallStatus(String overallStatus) { this.overallStatus = overallStatus; }
        public List<String> getRiskFactors() { return riskFactors; }
        public void setRiskFactors(List<String> riskFactors) { this.riskFactors = riskFactors; }
        public List<String> getChronicDiseases() { return chronicDiseases; }
        public void setChronicDiseases(List<String> chronicDiseases) { this.chronicDiseases = chronicDiseases; }
        public List<String> getAllergies() { return allergies; }
        public void setAllergies(List<String> allergies) { this.allergies = allergies; }
        public Double getHealthScore() { return healthScore; }
        public void setHealthScore(Double healthScore) { this.healthScore = healthScore; }
    }

    /**
     * 医疗事件摘要
     */
    class MedicalEventSummary {
        private String eventType;
        private String eventTypeName;
        private LocalDate eventDate;
        private String description;
        private String department;

        // Getters and Setters
        public String getEventType() { return eventType; }
        public void setEventType(String eventType) { this.eventType = eventType; }
        public String getEventTypeName() { return eventTypeName; }
        public void setEventTypeName(String eventTypeName) { this.eventTypeName = eventTypeName; }
        public LocalDate getEventDate() { return eventDate; }
        public void setEventDate(LocalDate eventDate) { this.eventDate = eventDate; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getDepartment() { return department; }
        public void setDepartment(String department) { this.department = department; }
    }

    /**
     * 患者统计数据
     */
    class PatientStatistics {
        private Long totalOutpatientVisits;
        private Long totalInpatientVisits;
        private Long totalDiagnoses;
        private Long totalLabReports;
        private Long totalExamReports;
        private Long totalSurgeries;
        private LocalDate firstVisitDate;
        private LocalDate lastVisitDate;

        // Getters and Setters
        public Long getTotalOutpatientVisits() { return totalOutpatientVisits; }
        public void setTotalOutpatientVisits(Long totalOutpatientVisits) { this.totalOutpatientVisits = totalOutpatientVisits; }
        public Long getTotalInpatientVisits() { return totalInpatientVisits; }
        public void setTotalInpatientVisits(Long totalInpatientVisits) { this.totalInpatientVisits = totalInpatientVisits; }
        public Long getTotalDiagnoses() { return totalDiagnoses; }
        public void setTotalDiagnoses(Long totalDiagnoses) { this.totalDiagnoses = totalDiagnoses; }
        public Long getTotalLabReports() { return totalLabReports; }
        public void setTotalLabReports(Long totalLabReports) { this.totalLabReports = totalLabReports; }
        public Long getTotalExamReports() { return totalExamReports; }
        public void setTotalExamReports(Long totalExamReports) { this.totalExamReports = totalExamReports; }
        public Long getTotalSurgeries() { return totalSurgeries; }
        public void setTotalSurgeries(Long totalSurgeries) { this.totalSurgeries = totalSurgeries; }
        public LocalDate getFirstVisitDate() { return firstVisitDate; }
        public void setFirstVisitDate(LocalDate firstVisitDate) { this.firstVisitDate = firstVisitDate; }
        public LocalDate getLastVisitDate() { return lastVisitDate; }
        public void setLastVisitDate(LocalDate lastVisitDate) { this.lastVisitDate = lastVisitDate; }
    }
}
