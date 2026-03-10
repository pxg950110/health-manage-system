package com.health.datacenter.data.service.impl;

import com.health.datacenter.data.dto.HealthProfileAggregateDTO;
import com.health.datacenter.data.dto.PatientTimelineDTO;
import com.health.datacenter.data.entity.*;
import com.health.datacenter.data.repository.*;
import com.health.datacenter.data.service.HealthProfileAggregateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 健康档案聚合服务实现类
 * 提供CDR数据整合、健康管理数据整合、患者全景画像、时间轴数据聚合功能
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class HealthProfileAggregateServiceImpl implements HealthProfileAggregateService {

    // CDR数据Repository
    private final CdrPatientMasterRepository cdrPatientMasterRepository;
    private final CdrOutpatientVisitRepository cdrOutpatientVisitRepository;
    private final CdrInpatientVisitRepository cdrInpatientVisitRepository;
    private final CdrDiagnosisRepository cdrDiagnosisRepository;
    private final CdrLabReportRepository cdrLabReportRepository;
    private final CdrExamReportRepository cdrExamReportRepository;
    private final CdrHealthProfileLinkRepository cdrHealthProfileLinkRepository;

    // 健康管理Repository
    private final PatientProfileRepository patientProfileRepository;
    private final PatientDiseaseRepository patientDiseaseRepository;
    private final HealthRecordRepository healthRecordRepository;

    @Override
    public HealthProfileAggregateDTO getHealthProfileAggregate(String empi) {
        log.info("获取健康档案聚合数据, empi: {}", empi);

        // 根据EMPI查找患者
        Optional<CdrPatientMaster> patientOpt = cdrPatientMasterRepository.findByEmpi(empi);
        if (patientOpt.isEmpty()) {
            throw new RuntimeException("患者不存在: " + empi);
        }

        CdrPatientMaster patient = patientOpt.get();
        return getHealthProfileAggregateByPatientId(patient.getPatientId());
    }

    @Override
    public HealthProfileAggregateDTO getHealthProfileAggregateByPatientId(String patientId) {
        log.info("根据患者ID获取健康档案聚合数据, patientId: {}", patientId);

        CdrPatientMaster patient = cdrPatientMasterRepository.findByPatientId(patientId)
            .orElseThrow(() -> new RuntimeException("患者不存在: " + patientId));

        HealthProfileAggregateDTO aggregate = new HealthProfileAggregateDTO();
        aggregate.setEmpiCode(patient.getEmpi());

        // 设置患者基本信息
        HealthProfileAggregateDTO.PatientBasicInfo basicInfo = new HealthProfileAggregateDTO.PatientBasicInfo();
        basicInfo.setPatientId(patient.getPatientId());
        basicInfo.setName(patient.getPatientName());
        basicInfo.setGender(patient.getGender());
        basicInfo.setBirthDate(patient.getBirthDate());
        basicInfo.setIdCard(maskIdCard(patient.getIdCard()));
        basicInfo.setPhone(maskPhone(patient.getPhone()));
        aggregate.setBasicInfo(basicInfo);

        // 查找关联的健康档案
        List<CdrHealthProfileLink> links = cdrHealthProfileLinkRepository
            .findByPatientIdAndVerified(patientId, true);
        if (!links.isEmpty()) {
            Long healthProfileId = links.get(0).getHealthProfileId();
            aggregate.setHealthProfileId(healthProfileId);

            // 获取健康档案详细信息
            patientProfileRepository.findById(healthProfileId).ifPresent(profile -> {
                aggregate.setUserId(profile.getUserId());
                basicInfo.setBloodType(profile.getBloodType());
                basicInfo.setAllergies(profile.getAllergies());
                basicInfo.setChronicDiseases(profile.getChronicDiseases());
            });
        }

        // 整合CDR数据
        aggregate.setOutpatientVisits(getOutpatientVisitSummary(patientId));
        aggregate.setInpatientVisits(getInpatientVisitSummary(patientId));
        aggregate.setDiagnosisSummary(getDiagnosisSummary(patientId));
        aggregate.setLabExamSummary(getLabExamSummary(patientId));

        // 整合健康管理数据
        if (aggregate.getHealthProfileId() != null) {
            aggregate.setChronicDiseaseProfile(getChronicDiseaseProfile(aggregate.getHealthProfileId()));
            aggregate.setFollowUpRecords(getFollowUpSummary(aggregate.getHealthProfileId()));
        }

        aggregate.setLastUpdateTime(LocalDateTime.now());

        return aggregate;
    }

    @Override
    public HealthProfileAggregateDTO getHealthProfileAggregateByProfileId(Long healthProfileId) {
        log.info("根据健康档案ID获取聚合数据, healthProfileId: {}", healthProfileId);

        // 查找关联的CDR患者
        List<CdrHealthProfileLink> links = cdrHealthProfileLinkRepository
            .findByHealthProfileIdAndVerified(healthProfileId, true);

        if (links.isEmpty()) {
            throw new RuntimeException("健康档案未关联任何CDR患者: " + healthProfileId);
        }

        return getHealthProfileAggregateByPatientId(links.get(0).getPatientId());
    }

    @Override
    public PatientTimelineDTO getPatientTimeline(PatientTimelineDTO.TimelineRequest request) {
        log.info("获取患者时间轴数据, empi: {}, startDate: {}, endDate: {}",
            request.getEmpiCode(), request.getStartDate(), request.getEndDate());

        // 确定患者ID - 使用数组避免重新赋值导致的问题
        final String[] patientIdHolder = new String[1];
        patientIdHolder[0] = request.getPatientId();
        if (patientIdHolder[0] == null && request.getEmpiCode() != null) {
            Optional<CdrPatientMaster> patientOpt = cdrPatientMasterRepository.findByEmpi(request.getEmpiCode());
            if (patientOpt.isPresent()) {
                patientIdHolder[0] = patientOpt.get().getPatientId();
            }
        }

        if (patientIdHolder[0] == null) {
            throw new RuntimeException("必须指定empiCode或patientId");
        }

        final String patientId = patientIdHolder[0];

        PatientTimelineDTO timeline = new PatientTimelineDTO();
        timeline.setEmpiCode(request.getEmpiCode());
        timeline.setPatientId(patientId);
        timeline.setStartDate(request.getStartDate());
        timeline.setEndDate(request.getEndDate());

        CdrPatientMaster patient = cdrPatientMasterRepository.findByPatientId(patientId)
            .orElseThrow(() -> new RuntimeException("患者不存在: " + patientId));
        timeline.setPatientName(patient.getPatientName());

        // 聚合时间轴事件
        List<PatientTimelineDTO.TimelineEvent> events = new ArrayList<>();

        // 门诊事件
        events.addAll(getOutpatientTimelineEvents(patientId, request));

        // 住院事件
        events.addAll(getInpatientTimelineEvents(patientId, request));

        // 诊断事件
        events.addAll(getDiagnosisTimelineEvents(patientId, request));

        // 检验检查事件
        events.addAll(getLabExamTimelineEvents(patientId, request));

        // 按时间排序
        events.sort((a, b) -> {
            if (request.getSortDirection() != null && request.getSortDirection().equalsIgnoreCase("ASC")) {
                return a.getEventTime().compareTo(b.getEventTime());
            }
            return b.getEventTime().compareTo(a.getEventTime());
        });

        // 分页
        int start = request.getPage() * request.getSize();
        int end = Math.min(start + request.getSize(), events.size());
        if (start < events.size()) {
            timeline.setEvents(events.subList(start, end));
        } else {
            timeline.setEvents(List.of());
        }

        // 生成统计信息
        timeline.setStatistics(generateTimelineStatistics(events));

        return timeline;
    }

    @Override
    public PatientTimelineDTO getPatientTimelineByEmpi(String empi, LocalDate startDate, LocalDate endDate) {
        PatientTimelineDTO.TimelineRequest request = new PatientTimelineDTO.TimelineRequest();
        request.setEmpiCode(empi);
        request.setStartDate(startDate);
        request.setEndDate(endDate);
        request.setPage(0);
        request.setSize(100);
        request.setSortDirection("DESC");

        return getPatientTimeline(request);
    }

    @Override
    public List<HealthProfileAggregateDTO.VisitSummary> getOutpatientVisitSummary(String patientId) {
        log.info("获取门诊记录摘要, patientId: {}", patientId);

        List<CdrOutpatientVisit> visits = cdrOutpatientVisitRepository
            .findByPatientIdOrderByVisitDateDesc(patientId);

        return visits.stream()
            .limit(10)
            .map(this::convertToVisitSummary)
            .collect(Collectors.toList());
    }

    @Override
    public List<HealthProfileAggregateDTO.VisitSummary> getInpatientVisitSummary(String patientId) {
        log.info("获取住院记录摘要, patientId: {}", patientId);

        List<CdrInpatientVisit> visits = cdrInpatientVisitRepository
            .findByPatientIdOrderByAdmissionDateDesc(patientId);

        return visits.stream()
            .limit(10)
            .map(this::convertToVisitSummary)
            .collect(Collectors.toList());
    }

    @Override
    public HealthProfileAggregateDTO.DiagnosisSummary getDiagnosisSummary(String patientId) {
        log.info("获取诊断汇总, patientId: {}", patientId);

        List<CdrDiagnosis> diagnoses = cdrDiagnosisRepository
            .findByPatientIdOrderByDiagnosisDateDesc(patientId);

        HealthProfileAggregateDTO.DiagnosisSummary summary = new HealthProfileAggregateDTO.DiagnosisSummary();
        summary.setTotalDiagnoses((long) diagnoses.size());

        // 最近诊断
        List<HealthProfileAggregateDTO.DiagnosisItem> recentDiagnoses = diagnoses.stream()
            .limit(10)
            .map(this::convertToDiagnosisItem)
            .collect(Collectors.toList());
        summary.setRecentDiagnoses(recentDiagnoses);

        // 慢性病诊断
        List<HealthProfileAggregateDTO.DiagnosisItem> chronicDiagnoses = diagnoses.stream()
            .filter(d -> "CHRONIC".equals(d.getDiagnosisType()))
            .limit(10)
            .map(this::convertToDiagnosisItem)
            .collect(Collectors.toList());
        summary.setChronicDiagnoses(chronicDiagnoses);

        // 主要诊断
        List<HealthProfileAggregateDTO.DiagnosisItem> mainDiagnoses = diagnoses.stream()
            .filter(d -> "MAIN".equals(d.getDiagnosisType()))
            .limit(5)
            .map(this::convertToDiagnosisItem)
            .collect(Collectors.toList());
        summary.setMainDiagnoses(mainDiagnoses);

        return summary;
    }

    @Override
    public HealthProfileAggregateDTO.LabExamSummary getLabExamSummary(String patientId) {
        log.info("获取检验检查汇总, patientId: {}", patientId);

        List<CdrLabReport> labReports = cdrLabReportRepository.findByPatientId(patientId);
        List<CdrExamReport> examReports = cdrExamReportRepository.findByPatientId(patientId);

        HealthProfileAggregateDTO.LabExamSummary summary = new HealthProfileAggregateDTO.LabExamSummary();
        summary.setTotalLabReports((long) labReports.size());
        summary.setTotalExamReports((long) examReports.size());

        // 最近检验报告
        List<HealthProfileAggregateDTO.LabExamItem> recentLabReports = labReports.stream()
            .sorted((a, b) -> b.getReportDate().compareTo(a.getReportDate()))
            .limit(10)
            .map(this::convertToLabExamItem)
            .collect(Collectors.toList());
        summary.setRecentLabReports(recentLabReports);

        // 最近检查报告
        List<HealthProfileAggregateDTO.LabExamItem> recentExamReports = examReports.stream()
            .sorted((a, b) -> b.getReportDate().compareTo(a.getReportDate()))
            .limit(10)
            .map(this::convertToLabExamItem)
            .collect(Collectors.toList());
        summary.setRecentExamReports(recentExamReports);

        return summary;
    }

    @Override
    public HealthProfileAggregateDTO.ChronicDiseaseProfile getChronicDiseaseProfile(Long healthProfileId) {
        log.info("获取慢病档案, healthProfileId: {}", healthProfileId);

        Optional<PatientProfile> profileOpt = patientProfileRepository.findById(healthProfileId);
        if (profileOpt.isEmpty()) {
            return new HealthProfileAggregateDTO.ChronicDiseaseProfile();
        }

        PatientProfile profile = profileOpt.get();
        List<PatientDisease> diseases = patientDiseaseRepository.findByUserId(profile.getUserId()).stream()
            .filter(d -> d.getIsActive() != null && d.getIsActive())
            .collect(Collectors.toList());

        HealthProfileAggregateDTO.ChronicDiseaseProfile chronicProfile = new HealthProfileAggregateDTO.ChronicDiseaseProfile();

        List<HealthProfileAggregateDTO.ChronicDiseaseItem> diseaseItems = diseases.stream()
            .map(this::convertToChronicDiseaseItem)
            .collect(Collectors.toList());
        chronicProfile.setDiseases(diseaseItems);
        chronicProfile.setTotalFollowUps((long) diseases.size());

        // 获取最近随访日期
        diseases.stream()
            .map(PatientDisease::getUpdatedAt)
            .filter(Objects::nonNull)
            .max(LocalDateTime::compareTo)
            .ifPresent(max -> chronicProfile.setLastFollowUpDate(max));

        return chronicProfile;
    }

    @Override
    public List<HealthProfileAggregateDTO.FollowUpSummary> getFollowUpSummary(Long healthProfileId) {
        log.info("获取随访记录摘要, healthProfileId: {}", healthProfileId);

        Optional<PatientProfile> profileOpt = patientProfileRepository.findById(healthProfileId);
        if (profileOpt.isEmpty()) {
            return List.of();
        }

        // 这里可以扩展为从随访表查询
        // 当前从疾病记录中提取信息
        return List.of();
    }

    @Override
    public PatientPortrait generatePatientPortrait(String empi) {
        log.info("生成患者全景画像, empi: {}", empi);

        HealthProfileAggregateDTO aggregate = getHealthProfileAggregate(empi);

        PatientPortrait portrait = new PatientPortrait();
        portrait.setEmpi(empi);
        portrait.setBasicInfo(aggregate.getBasicInfo());
        portrait.setStatistics(getPatientStatistics(aggregate.getBasicInfo().getPatientId()));

        // 生成健康状态
        PatientHealthStatus healthStatus = new PatientHealthStatus();
        healthStatus.setOverallStatus(calculateOverallStatus(aggregate));
        healthStatus.setChronicDiseases(parseDiseases(aggregate.getBasicInfo().getChronicDiseases()));
        healthStatus.setAllergies(parseAllergies(aggregate.getBasicInfo().getAllergies()));
        healthStatus.setHealthScore(calculateHealthScore(aggregate));
        portrait.setHealthStatus(healthStatus);

        // 生成最近事件
        List<MedicalEventSummary> recentEvents = new ArrayList<>();

        // 添加门诊事件
        if (aggregate.getOutpatientVisits() != null) {
            aggregate.getOutpatientVisits().stream().limit(3).forEach(v -> {
                MedicalEventSummary event = new MedicalEventSummary();
                event.setEventType("OUTPATIENT");
                event.setEventTypeName("门诊");
                event.setEventDate(v.getVisitDate());
                event.setDepartment(v.getDeptName());
                event.setDescription(v.getDiagnosis());
                recentEvents.add(event);
            });
        }

        // 添加住院事件
        if (aggregate.getInpatientVisits() != null) {
            aggregate.getInpatientVisits().stream().limit(2).forEach(v -> {
                MedicalEventSummary event = new MedicalEventSummary();
                event.setEventType("INPATIENT");
                event.setEventTypeName("住院");
                event.setEventDate(v.getVisitDate());
                event.setDepartment(v.getDeptName());
                event.setDescription(v.getDiagnosis());
                recentEvents.add(event);
            });
        }

        // 按日期排序
        recentEvents.sort((a, b) -> b.getEventDate().compareTo(a.getEventDate()));
        portrait.setRecentEvents(recentEvents.stream().limit(10).collect(Collectors.toList()));

        return portrait;
    }

    @Override
    public List<HealthProfileAggregateDTO.VisitSummary> getRecentVisits(String patientId, Integer limit) {
        log.info("获取最近就诊记录, patientId: {}, limit: {}", patientId, limit);

        List<CdrOutpatientVisit> outpatients = cdrOutpatientVisitRepository
            .findByPatientIdOrderByVisitDateDesc(patientId);

        List<CdrInpatientVisit> inpatients = cdrInpatientVisitRepository
            .findByPatientIdOrderByAdmissionDateDesc(patientId);

        List<HealthProfileAggregateDTO.VisitSummary> visits = new ArrayList<>();

        outpatients.stream()
            .limit(limit != null ? limit : 5)
            .forEach(v -> visits.add(convertToVisitSummary(v)));

        inpatients.stream()
            .limit(limit != null ? limit : 5)
            .forEach(v -> visits.add(convertToVisitSummary(v)));

        // 按日期排序
        visits.sort((a, b) -> b.getVisitDate().compareTo(a.getVisitDate()));

        return visits.stream().limit(limit != null ? limit : 10).collect(Collectors.toList());
    }

    @Override
    public List<HealthProfileAggregateDTO.DiagnosisItem> getRecentDiagnoses(String patientId, Integer limit) {
        log.info("获取最近诊断记录, patientId: {}, limit: {}", patientId, limit);

        List<CdrDiagnosis> diagnoses = cdrDiagnosisRepository
            .findByPatientIdOrderByDiagnosisDateDesc(patientId);

        return diagnoses.stream()
            .limit(limit != null ? limit : 10)
            .map(this::convertToDiagnosisItem)
            .collect(Collectors.toList());
    }

    @Override
    public List<HealthProfileAggregateDTO.LabExamItem> getRecentLabExams(String patientId, Integer limit) {
        log.info("获取最近检验检查报告, patientId: {}, limit: {}", patientId, limit);

        List<CdrLabReport> labReports = cdrLabReportRepository.findByPatientId(patientId);
        List<CdrExamReport> examReports = cdrExamReportRepository.findByPatientId(patientId);

        List<HealthProfileAggregateDTO.LabExamItem> items = new ArrayList<>();

        labReports.stream()
            .sorted((a, b) -> b.getReportDate().compareTo(a.getReportDate()))
            .limit(limit != null ? limit : 5)
            .forEach(r -> items.add(convertToLabExamItem(r)));

        examReports.stream()
            .sorted((a, b) -> b.getReportDate().compareTo(a.getReportDate()))
            .limit(limit != null ? limit : 5)
            .forEach(r -> items.add(convertToLabExamItem(r)));

        // 按日期排序
        items.sort((a, b) -> b.getReportDate().compareTo(a.getReportDate()));

        return items.stream().limit(limit != null ? limit : 10).collect(Collectors.toList());
    }

    @Override
    public PatientStatistics getPatientStatistics(String patientId) {
        log.info("统计患者医疗服务数据, patientId: {}", patientId);

        PatientStatistics stats = new PatientStatistics();

        stats.setTotalOutpatientVisits(cdrOutpatientVisitRepository.countByPatientId(patientId));
        stats.setTotalInpatientVisits(cdrInpatientVisitRepository.countByPatientId(patientId));
        stats.setTotalDiagnoses(cdrDiagnosisRepository.countByPatientId(patientId));
        stats.setTotalLabReports(cdrLabReportRepository.countByPatientId(patientId));
        stats.setTotalExamReports(cdrExamReportRepository.countByPatientId(patientId));

        // 获取首次和最后就诊日期
        List<CdrOutpatientVisit> outpatients = cdrOutpatientVisitRepository.findByPatientId(patientId);
        if (!outpatients.isEmpty()) {
            outpatients.stream()
                .min(Comparator.comparing(CdrOutpatientVisit::getVisitDate))
                .ifPresent(v -> stats.setFirstVisitDate(v.getVisitDate()));
            outpatients.stream()
                .max(Comparator.comparing(CdrOutpatientVisit::getVisitDate))
                .ifPresent(v -> stats.setLastVisitDate(v.getVisitDate()));
        }

        return stats;
    }

    // ==================== 私有辅助方法 ====================

    private List<PatientTimelineDTO.TimelineEvent> getOutpatientTimelineEvents(
            String patientId, PatientTimelineDTO.TimelineRequest request) {
        List<CdrOutpatientVisit> visits = cdrOutpatientVisitRepository.findByPatientId(patientId);

        return visits.stream()
            .filter(v -> isInDateRange(v.getVisitDate(), request.getStartDate(), request.getEndDate()))
            .map(v -> {
                PatientTimelineDTO.TimelineEvent event = new PatientTimelineDTO.TimelineEvent();
                event.setEventId(v.getVisitId());
                event.setEventType("OUTPATIENT");
                event.setEventTypeName("门诊");
                event.setEventTime(v.getVisitDate().atStartOfDay());
                event.setEventDate(v.getVisitDate());
                event.setTitle("门诊就诊");
                event.setDescription(v.getDeptName() + " - " + v.getDoctorName());
                event.setDepartment(v.getDeptName());
                event.setDoctorName(v.getDoctorName());
                event.setStatus(v.getStatus());
                event.setRelatedIds(List.of(v.getVisitId()));
                return event;
            })
            .collect(Collectors.toList());
    }

    private List<PatientTimelineDTO.TimelineEvent> getInpatientTimelineEvents(
            String patientId, PatientTimelineDTO.TimelineRequest request) {
        List<CdrInpatientVisit> visits = cdrInpatientVisitRepository.findByPatientId(patientId);

        return visits.stream()
            .filter(v -> isInDateRange(v.getAdmissionDate(), request.getStartDate(), request.getEndDate()))
            .map(v -> {
                PatientTimelineDTO.TimelineEvent event = new PatientTimelineDTO.TimelineEvent();
                event.setEventId(v.getAdmissionId());
                event.setEventType("INPATIENT");
                event.setEventTypeName("住院");
                event.setEventTime(v.getAdmissionDate().atStartOfDay());
                event.setEventDate(v.getAdmissionDate());
                event.setTitle("住院就诊");
                event.setDescription(v.getDeptName() + " - " + v.getWardNo() + v.getBedNo());
                event.setDepartment(v.getDeptName());
                event.setStatus(v.getAdmissionStatus());
                event.setRelatedIds(List.of(v.getAdmissionId()));
                return event;
            })
            .collect(Collectors.toList());
    }

    private List<PatientTimelineDTO.TimelineEvent> getDiagnosisTimelineEvents(
            String patientId, PatientTimelineDTO.TimelineRequest request) {
        List<CdrDiagnosis> diagnoses = cdrDiagnosisRepository.findByPatientId(patientId);

        return diagnoses.stream()
            .filter(d -> isInDateRange(d.getDiagnosisDate(), request.getStartDate(), request.getEndDate()))
            .map(d -> {
                PatientTimelineDTO.TimelineEvent event = new PatientTimelineDTO.TimelineEvent();
                event.setEventId(d.getDiagnosisId());
                event.setEventType("DIAGNOSIS");
                event.setEventTypeName("诊断");
                event.setEventTime(d.getDiagnosisDate().atStartOfDay());
                event.setEventDate(d.getDiagnosisDate());
                event.setTitle(d.getDiagnosisName());
                event.setDescription(d.getDiagnosisType() + " - " + d.getDiagnosisCode());
                event.setDoctorName(d.getDoctorName());
                event.setStatus(d.getDiagnosisType());
                event.setRelatedIds(List.of(d.getDiagnosisId()));
                return event;
            })
            .collect(Collectors.toList());
    }

    private List<PatientTimelineDTO.TimelineEvent> getLabExamTimelineEvents(
            String patientId, PatientTimelineDTO.TimelineRequest request) {
        List<PatientTimelineDTO.TimelineEvent> events = new ArrayList<>();

        // 检验报告
        List<CdrLabReport> labReports = cdrLabReportRepository.findByPatientId(patientId);
        labReports.stream()
            .filter(r -> isInDateRange(r.getReportDate(), request.getStartDate(), request.getEndDate()))
            .forEach(r -> {
                PatientTimelineDTO.TimelineEvent event = new PatientTimelineDTO.TimelineEvent();
                event.setEventId(r.getReportId());
                event.setEventType("LAB");
                event.setEventTypeName("检验");
                event.setEventTime(r.getReportDate().atStartOfDay());
                event.setEventDate(r.getReportDate());
                event.setTitle("检验报告: " + r.getExamType());
                event.setDescription(r.getSpecimenType());
                event.setStatus(r.getReportStatus());
                event.setRelatedIds(List.of(r.getReportId(), r.getOrderId()));
                events.add(event);
            });

        // 检查报告
        List<CdrExamReport> examReports = cdrExamReportRepository.findByPatientId(patientId);
        examReports.stream()
            .filter(r -> isInDateRange(r.getReportDate(), request.getStartDate(), request.getEndDate()))
            .forEach(r -> {
                PatientTimelineDTO.TimelineEvent event = new PatientTimelineDTO.TimelineEvent();
                event.setEventId(r.getReportId());
                event.setEventType("EXAM");
                event.setEventTypeName("检查");
                event.setEventTime(r.getReportDate().atStartOfDay());
                event.setEventDate(r.getReportDate());
                event.setTitle("检查报告: " + r.getExamType());
                event.setDescription(r.getExamPart());
                event.setStatus(r.getReportStatus());
                event.setRelatedIds(List.of(r.getReportId(), r.getOrderId()));
                events.add(event);
            });

        return events;
    }

    private PatientTimelineDTO.TimelineStatistics generateTimelineStatistics(
            List<PatientTimelineDTO.TimelineEvent> events) {
        PatientTimelineDTO.TimelineStatistics stats = new PatientTimelineDTO.TimelineStatistics();
        stats.setTotalEvents((long) events.size());

        Map<String, Long> typeCounts = events.stream()
            .collect(Collectors.groupingBy(PatientTimelineDTO.TimelineEvent::getEventType, Collectors.counting()));

        stats.setOutpatientCount(typeCounts.getOrDefault("OUTPATIENT", 0L));
        stats.setInpatientCount(typeCounts.getOrDefault("INPATIENT", 0L));
        stats.setDiagnosisCount(typeCounts.getOrDefault("DIAGNOSIS", 0L));
        stats.setLabReportCount(typeCounts.getOrDefault("LAB", 0L));
        stats.setExamReportCount(typeCounts.getOrDefault("EXAM", 0L));
        stats.setSurgeryCount(typeCounts.getOrDefault("SURGERY", 0L));
        stats.setFollowUpCount(typeCounts.getOrDefault("FOLLOWUP", 0L));

        return stats;
    }

    private boolean isInDateRange(LocalDate date, LocalDate start, LocalDate end) {
        if (date == null) {
            return false;
        }
        if (start != null && date.isBefore(start)) {
            return false;
        }
        if (end != null && date.isAfter(end)) {
            return false;
        }
        return true;
    }

    private HealthProfileAggregateDTO.VisitSummary convertToVisitSummary(CdrOutpatientVisit visit) {
        HealthProfileAggregateDTO.VisitSummary summary = new HealthProfileAggregateDTO.VisitSummary();
        summary.setVisitId(visit.getVisitId());
        summary.setVisitType("OUTPATIENT");
        summary.setVisitDate(visit.getVisitDate());
        summary.setDeptName(visit.getDeptName());
        summary.setDoctorName(visit.getDoctorName());
        summary.setStatus(visit.getStatus());
        return summary;
    }

    private HealthProfileAggregateDTO.VisitSummary convertToVisitSummary(CdrInpatientVisit visit) {
        HealthProfileAggregateDTO.VisitSummary summary = new HealthProfileAggregateDTO.VisitSummary();
        summary.setVisitId(visit.getAdmissionId());
        summary.setVisitType("INPATIENT");
        summary.setVisitDate(visit.getAdmissionDate());
        summary.setDeptName(visit.getDeptName());
        summary.setStatus(visit.getAdmissionStatus());
        return summary;
    }

    private HealthProfileAggregateDTO.DiagnosisItem convertToDiagnosisItem(CdrDiagnosis diagnosis) {
        HealthProfileAggregateDTO.DiagnosisItem item = new HealthProfileAggregateDTO.DiagnosisItem();
        item.setDiagnosisCode(diagnosis.getDiagnosisCode());
        item.setDiagnosisName(diagnosis.getDiagnosisName());
        item.setDiagnosisDate(diagnosis.getDiagnosisDate());
        item.setDiagnosisType(diagnosis.getDiagnosisType());
        return item;
    }

    private HealthProfileAggregateDTO.LabExamItem convertToLabExamItem(CdrLabReport report) {
        HealthProfileAggregateDTO.LabExamItem item = new HealthProfileAggregateDTO.LabExamItem();
        item.setReportId(report.getReportId());
        item.setReportType("LAB");
        item.setReportDate(report.getReportDate());
        item.setExamName(report.getExamType());
        item.setStatus(report.getReportStatus());
        return item;
    }

    private HealthProfileAggregateDTO.LabExamItem convertToLabExamItem(CdrExamReport report) {
        HealthProfileAggregateDTO.LabExamItem item = new HealthProfileAggregateDTO.LabExamItem();
        item.setReportId(report.getReportId());
        item.setReportType("EXAM");
        item.setReportDate(report.getReportDate());
        item.setExamName(report.getExamType());
        item.setStatus(report.getReportStatus());
        return item;
    }

    private HealthProfileAggregateDTO.ChronicDiseaseItem convertToChronicDiseaseItem(PatientDisease disease) {
        HealthProfileAggregateDTO.ChronicDiseaseItem item = new HealthProfileAggregateDTO.ChronicDiseaseItem();
        item.setDiseaseId(disease.getDiseaseId());
        item.setDiagnosisDate(disease.getDiagnosisDate());
        item.setSeverity(disease.getSeverity());
        item.setStage(disease.getStage());
        item.setStatus(disease.getDiagnosisStatus());
        return item;
    }

    private String calculateOverallStatus(HealthProfileAggregateDTO aggregate) {
        // 简单的健康状态评估逻辑
        if (aggregate.getBasicInfo().getChronicDiseases() != null &&
            !aggregate.getBasicInfo().getChronicDiseases().isEmpty()) {
            return "CHRONIC_CONDITION";
        }
        if (aggregate.getInpatientVisits() != null && !aggregate.getInpatientVisits().isEmpty()) {
            return "RECENT_HOSPITALIZATION";
        }
        if (aggregate.getOutpatientVisits() != null && aggregate.getOutpatientVisits().size() > 5) {
            return "FREQ_VISITOR";
        }
        return "STABLE";
    }

    private Double calculateHealthScore(HealthProfileAggregateDTO aggregate) {
        double score = 100.0;

        // 根据慢病数量扣分
        if (aggregate.getBasicInfo().getChronicDiseases() != null) {
            String[] diseases = aggregate.getBasicInfo().getChronicDiseases().split(",");
            score -= diseases.length * 5;
        }

        // 根据住院次数扣分
        if (aggregate.getInpatientVisits() != null) {
            score -= aggregate.getInpatientVisits().size() * 3;
        }

        return Math.max(score, 0.0);
    }

    private List<String> parseDiseases(String chronicDiseases) {
        if (chronicDiseases == null || chronicDiseases.isEmpty()) {
            return List.of();
        }
        return List.of(chronicDiseases.split(","));
    }

    private List<String> parseAllergies(String allergies) {
        if (allergies == null || allergies.isEmpty()) {
            return List.of();
        }
        return List.of(allergies.split(","));
    }

    private String maskIdCard(String idCard) {
        if (idCard == null || idCard.length() < 14) {
            return idCard;
        }
        return idCard.substring(0, 6) + "********" + idCard.substring(14);
    }

    private String maskPhone(String phone) {
        if (phone == null || phone.length() < 7) {
            return phone;
        }
        return phone.substring(0, 3) + "****" + phone.substring(7);
    }
}
