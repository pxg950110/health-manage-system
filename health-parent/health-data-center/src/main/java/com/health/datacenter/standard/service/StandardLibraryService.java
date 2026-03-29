package com.health.datacenter.standard.service;

import com.health.datacenter.standard.dto.*;
import com.health.datacenter.standard.entity.*;
import com.health.datacenter.standard.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 医疗标准库服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StandardLibraryService {

    private final DiagnosisRepository diagnosisRepository;
    private final OperationRepository operationRepository;
    private final DrugRepository drugRepository;
    private final GuidelineRepository guidelineRepository;
    private final StandardLibraryVersionRepository versionRepository;
    private final DataReleaseLogRepository releaseLogRepository;
    private final DataAccessStatisticsRepository accessStatisticsRepository;

    // ==================== 数据查询服务 ====================

    /**
     * 查询ICD-10诊断数据
     */
    public Page<DictDiagnosisIcd10> queryDiagnosis(DiagnosisQuery query) {
        log.info("查询ICD-10诊断数据: {}", query);
        recordAccess("dict_diagnosis_icd10", DataAccessStatistics.AccessType.QUERY);

        Pageable pageable = PageRequest.of(query.getPage() - 1, query.getSize());

        if (query.getCode() != null && !query.getCode().isEmpty()) {
            return diagnosisRepository.findAll(pageable);
        }
        if (query.getName() != null && !query.getName().isEmpty()) {
            List<DictDiagnosisIcd10> results = diagnosisRepository.findByIcdNameContaining(query.getName());
            return new org.springframework.data.domain.PageImpl<>(results, pageable, results.size());
        }
        if (query.getNameEn() != null && !query.getNameEn().isEmpty()) {
            List<DictDiagnosisIcd10> results = diagnosisRepository.findByIcdNameEnContaining(query.getNameEn());
            return new org.springframework.data.domain.PageImpl<>(results, pageable, results.size());
        }
        if (query.getCategory() != null && !query.getCategory().isEmpty()) {
            List<DictDiagnosisIcd10> results = diagnosisRepository.findByCategory(query.getCategory());
            return new org.springframework.data.domain.PageImpl<>(results, pageable, results.size());
        }

        return diagnosisRepository.findAll(pageable);
    }

    /**
     * 查询ICD-9手术操作数据
     */
    public Page<DictOperationIcd9> queryOperations(OperationQuery query) {
        log.info("查询ICD-9手术操作数据: {}", query);
        recordAccess("dict_operation_icd9", DataAccessStatistics.AccessType.QUERY);

        Pageable pageable = PageRequest.of(query.getPage() - 1, query.getSize());

        if (query.getCode() != null && !query.getCode().isEmpty()) {
            return operationRepository.findAll(pageable);
        }
        if (query.getName() != null && !query.getName().isEmpty()) {
            List<DictOperationIcd9> results = operationRepository.findByOpNameContaining(query.getName());
            return new org.springframework.data.domain.PageImpl<>(results, pageable, results.size());
        }
        if (query.getNameEn() != null && !query.getNameEn().isEmpty()) {
            List<DictOperationIcd9> results = operationRepository.findByOpNameEnContaining(query.getNameEn());
            return new org.springframework.data.domain.PageImpl<>(results, pageable, results.size());
        }
        if (query.getCategory() != null && !query.getCategory().isEmpty()) {
            List<DictOperationIcd9> results = operationRepository.findByCategory(query.getCategory());
            return new org.springframework.data.domain.PageImpl<>(results, pageable, results.size());
        }

        return operationRepository.findAll(pageable);
    }

    /**
     * 查询药品数据
     */
    public Page<DictDrug> queryDrugs(DrugQuery query) {
        log.info("查询药品数据: {}", query);
        recordAccess("dict_drug", DataAccessStatistics.AccessType.QUERY);

        Pageable pageable = PageRequest.of(query.getPage() - 1, query.getSize());

        if (query.getCode() != null && !query.getCode().isEmpty()) {
            return drugRepository.findAll(pageable);
        }
        if (query.getName() != null && !query.getName().isEmpty()) {
            List<DictDrug> results = drugRepository.findByNameContaining(query.getName());
            return new org.springframework.data.domain.PageImpl<>(results, pageable, results.size());
        }
        if (query.getAtcCode() != null && !query.getAtcCode().isEmpty()) {
            List<DictDrug> results = drugRepository.findByAtcCodeContaining(query.getAtcCode());
            return new org.springframework.data.domain.PageImpl<>(results, pageable, results.size());
        }

        return drugRepository.findAll(pageable);
    }

    /**
     * 查询临床指南数据
     */
    public Page<ClinicalGuideline> queryGuidelines(GuidelineQuery query) {
        log.info("查询临床指南数据: {}", query);
        recordAccess("clinical_guidelines", DataAccessStatistics.AccessType.QUERY);

        Pageable pageable = PageRequest.of(query.getPage() - 1, query.getSize());

        if (query.getTitle() != null && !query.getTitle().isEmpty()) {
            List<ClinicalGuideline> results = guidelineRepository.findByTitleContaining(query.getTitle());
            return new org.springframework.data.domain.PageImpl<>(results, pageable, results.size());
        }
        if (query.getDiseaseType() != null && !query.getDiseaseType().isEmpty()) {
            List<ClinicalGuideline> results = guidelineRepository.findByDiseaseType(query.getDiseaseType());
            return new org.springframework.data.domain.PageImpl<>(results, pageable, results.size());
        }
        if (query.getSource() != null && !query.getSource().isEmpty()) {
            List<ClinicalGuideline> results = guidelineRepository.findBySource(query.getSource());
            return new org.springframework.data.domain.PageImpl<>(results, pageable, results.size());
        }

        return guidelineRepository.findAll(pageable);
    }

    // ==================== 数据导出服务 ====================

    /**
     * 导出数据
     */
    @Transactional
    public ExportResult exportData(String tableName, String format) {
        log.info("导出数据: tableName={}, format={}", tableName, format);
        recordAccess(tableName, DataAccessStatistics.AccessType.DOWNLOAD);

        DataReleaseLog.FileFormat fileFormat = DataReleaseLog.FileFormat.valueOf(format.toUpperCase());

        switch (tableName) {
            case "diagnosis":
                return exportDiagnosis(fileFormat);
            case "operations":
                return exportOperations(fileFormat);
            case "drugs":
                return exportDrugs(fileFormat);
            case "guidelines":
                return exportGuidelines(fileFormat);
            default:
                throw new IllegalArgumentException("不支持的表名: " + tableName);
        }
    }

    private ExportResult exportDiagnosis(DataReleaseLog.FileFormat format) {
        List<DictDiagnosisIcd10> data = diagnosisRepository.findAll();
        String fileName = "diagnosis_" + LocalDateTime.now().toString().replace(":", "-") + "." + format.name().toLowerCase();

        // TODO: 实现实际的文件生成逻辑
        return ExportResult.builder()
                .fileName(fileName)
                .recordCount(data.size())
                .format(format.name())
                .exportTime(LocalDateTime.now())
                .downloadUrl("/api/v1/standards/download/" + fileName)
                .build();
    }

    private ExportResult exportOperations(DataReleaseLog.FileFormat format) {
        List<DictOperationIcd9> data = operationRepository.findAll();
        String fileName = "operations_" + LocalDateTime.now().toString().replace(":", "-") + "." + format.name().toLowerCase();

        return ExportResult.builder()
                .fileName(fileName)
                .recordCount(data.size())
                .format(format.name())
                .exportTime(LocalDateTime.now())
                .downloadUrl("/api/v1/standards/download/" + fileName)
                .build();
    }

    private ExportResult exportDrugs(DataReleaseLog.FileFormat format) {
        List<DictDrug> data = drugRepository.findAll();
        String fileName = "drugs_" + LocalDateTime.now().toString().replace(":", "-") + "." + format.name().toLowerCase();

        return ExportResult.builder()
                .fileName(fileName)
                .recordCount(data.size())
                .format(format.name())
                .exportTime(LocalDateTime.now())
                .downloadUrl("/api/v1/standards/download/" + fileName)
                .build();
    }

    private ExportResult exportGuidelines(DataReleaseLog.FileFormat format) {
        try {
            List<ClinicalGuideline> data = guidelineRepository.findAll();
            String filePath = dataExportUtil.exportData(data, "guidelines", format);
            long fileSize = dataExportUtil.getFileSize(filePath);
            String checksum = dataExportUtil.calculateChecksum(filePath);
            String fileName = new File(filePath).getName();

            return ExportResult.builder()
                    .fileName(fileName)
                    .filePath(filePath)
                    .fileSize(fileSize)
                    .format(format.name())
                    .recordCount(data.size())
                    .checksum(checksum)
                    .exportTime(LocalDateTime.now())
                    .downloadUrl("/api/v1/standards/download/" + fileName)
                    .build();
        } catch (Exception e) {
            log.error("导出临床指南数据失败", e);
            throw new RuntimeException("导出失败: " + e.getMessage(), e);
        }
    }

    // ==================== 版本管理服务 ====================

    /**
     * 创建新版本
     */
    @Transactional
    public VersionResponse createVersion(VersionRequest request, String createdBy) {
        log.info("创建新版本: {}", request);

        if (versionRepository.existsByVersionCode(request.getVersionCode())) {
            throw new IllegalArgumentException("版本编码已存在: " + request.getVersionCode());
        }

        StandardLibraryVersion version = new StandardLibraryVersion();
        version.setVersionCode(request.getVersionCode());
        version.setVersionName(request.getVersionName());
        version.setReleaseDate(request.getReleaseDate());
        version.setDescription(request.getDescription());
        version.setStatus(request.getStatus());
        version.setCreatedBy(createdBy);
        version.setDataCount(calculateTotalDataCount());

        version = versionRepository.save(version);

        return convertToVersionResponse(version);
    }

    /**
     * 发布版本
     */
    @Transactional
    public void publishVersion(Long versionId, String publishedBy) {
        log.info("发布版本: versionId={}", versionId);

        StandardLibraryVersion version = versionRepository.findById(versionId)
                .orElseThrow(() -> new IllegalArgumentException("版本不存在: " + versionId));

        version.setStatus(StandardLibraryVersion.VersionStatus.PUBLISHED);
        versionRepository.save(version);

        // 创建发布记录
        createReleaseLogs(versionId, publishedBy);
    }

    /**
     * 获取版本列表
     */
    public List<VersionResponse> getVersionList() {
        List<StandardLibraryVersion> versions = versionRepository.findAllByStatusOrderByReleaseDateDesc(
                StandardLibraryVersion.VersionStatus.PUBLISHED
        );
        return versions.stream()
                .map(this::convertToVersionResponse)
                .collect(Collectors.toList());
    }

    /**
     * 获取版本详情
     */
    public VersionResponse getVersionDetail(Long versionId) {
        StandardLibraryVersion version = versionRepository.findById(versionId)
                .orElseThrow(() -> new IllegalArgumentException("版本不存在: " + versionId));

        return convertToVersionResponse(version);
    }

    // ==================== 统计服务 ====================

    /**
     * 获取数据统计信息
     */
    public StatisticsResponse getStatistics() {
        log.info("获取数据统计信息");

        Long diagnosisCount = diagnosisRepository.countAll();
        Long operationCount = operationRepository.countAll();
        Long drugCount = drugRepository.countAll();
        Long guidelineCount = guidelineRepository.countAll();
        Long totalCount = diagnosisCount + operationCount + drugCount + guidelineCount;

        // 获取最新版本
        String currentVersion = versionRepository.findLatestPublishedVersion()
                .map(StandardLibraryVersion::getVersionCode)
                .orElse("无");

        // 计算总访问次数
        LocalDate startDate = LocalDate.now().minusDays(30);
        long totalAccessCount = accessStatisticsRepository.countTotalAccessByTableAndDateRange(
                "dict_diagnosis_icd10", startDate, LocalDate.now()
        );

        return StatisticsResponse.builder()
                .diagnosisCount(diagnosisCount)
                .operationCount(operationCount)
                .drugCount(drugCount)
                .guidelineCount(guidelineCount)
                .totalCount(totalCount)
                .totalAccessCount(totalAccessCount)
                .currentVersion(currentVersion)
                .lastUpdateTime(LocalDateTime.now())
                .tables(StatisticsResponse.TableStatistics.builder()
                        .diagnosis(StatisticsResponse.TableAccessStatistics.builder()
                                .tableName("dict_diagnosis_icd10")
                                .totalCount(diagnosisCount)
                                .build())
                        .operation(StatisticsResponse.TableAccessStatistics.builder()
                                .tableName("dict_operation_icd9")
                                .totalCount(operationCount)
                                .build())
                        .drug(StatisticsResponse.TableAccessStatistics.builder()
                                .tableName("dict_drug")
                                .totalCount(drugCount)
                                .build())
                        .guideline(StatisticsResponse.TableAccessStatistics.builder()
                                .tableName("clinical_guidelines")
                                .totalCount(guidelineCount)
                                .build())
                        .build())
                .build();
    }

    /**
     * 记录访问统计
     */
    private void recordAccess(String tableName, DataAccessStatistics.AccessType accessType) {
        LocalDate today = LocalDate.now();

        DataAccessStatistics statistics = accessStatisticsRepository
                .findByTableAndTypeAndDate(tableName, accessType, today)
                .orElse(new DataAccessStatistics());

        statistics.setTableName(tableName);
        statistics.setAccessType(accessType);
        statistics.setAccessDate(today);
        statistics.incrementAccess();

        accessStatisticsRepository.save(statistics);
    }

    /**
     * 计算总数据量
     */
    private Integer calculateTotalDataCount() {
        return (int) (diagnosisRepository.countAll()
                + operationRepository.countAll()
                + drugRepository.countAll()
                + guidelineRepository.countAll());
    }

    /**
     * 创建发布记录
     */
    private void createReleaseLogs(Long versionId, String releasedBy) {
        String[] tables = {"dict_diagnosis_icd10", "dict_operation_icd9", "dict_drug", "clinical_guidelines"};

        for (String tableName : tables) {
            DataReleaseLog log = new DataReleaseLog();
            log.setVersionId(versionId);
            log.setReleaseType(DataReleaseLog.ReleaseType.FULL);
            log.setTableName(tableName);
            log.setReleasedBy(releasedBy);
            log.setReleasedAt(LocalDateTime.now());

            switch (tableName) {
                case "dict_diagnosis_icd10":
                    log.setRecordCount(diagnosisRepository.countAll().intValue());
                    break;
                case "dict_operation_icd9":
                    log.setRecordCount(operationRepository.countAll().intValue());
                    break;
                case "dict_drug":
                    log.setRecordCount(drugRepository.countAll().intValue());
                    break;
                case "clinical_guidelines":
                    log.setRecordCount(guidelineRepository.countAll().intValue());
                    break;
            }

            releaseLogRepository.save(log);
        }
    }

    /**
     * 转换为版本响应
     */
    private VersionResponse convertToVersionResponse(StandardLibraryVersion version) {
        List<DataReleaseLog> logs = releaseLogRepository.findByVersionId(version.getId());

        List<VersionResponse.DataReleaseLogResponse> logResponses = logs.stream()
                .map(log -> VersionResponse.DataReleaseLogResponse.builder()
                        .id(log.getId())
                        .tableName(log.getTableName())
                        .releaseType(log.getReleaseType().name())
                        .recordCount(log.getRecordCount())
                        .filePath(log.getFilePath())
                        .fileSize(log.getFileSize())
                        .fileFormat(log.getFileFormat() != null ? log.getFileFormat().name() : null)
                        .checksum(log.getChecksum())
                        .releasedAt(log.getReleasedAt())
                        .releasedBy(log.getReleasedBy())
                        .build())
                .collect(Collectors.toList());

        return VersionResponse.builder()
                .id(version.getId())
                .versionCode(version.getVersionCode())
                .versionName(version.getVersionName())
                .releaseDate(version.getReleaseDate())
                .description(version.getDescription())
                .dataCount(version.getDataCount())
                .status(version.getStatus())
                .createdAt(version.getCreatedAt())
                .createdBy(version.getCreatedBy())
                .updatedAt(version.getUpdatedAt())
                .releaseLogs(logResponses)
                .build();
    }
}
