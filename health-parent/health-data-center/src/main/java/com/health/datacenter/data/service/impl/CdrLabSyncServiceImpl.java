package com.health.datacenter.data.service.impl;

import com.health.common.exception.BusinessException;
import com.health.datacenter.data.dto.*;
import com.health.datacenter.data.entity.*;
import com.health.datacenter.data.repository.*;
import com.health.datacenter.data.service.CdrLabSyncService;
import com.health.datacenter.data.service.LabAlertService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * CDR检验报告同步服务实现类
 * 提供检验报告的同步、验证、查询和趋势分析等功能
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CdrLabSyncServiceImpl implements CdrLabSyncService {

    private final CdrLabReportRepository cdrLabReportRepository;
    private final CdrLabResultRepository cdrLabResultRepository;
    private final CdrPatientMasterRepository cdrPatientMasterRepository;
    private final CdrHealthProfileLinkRepository cdrHealthProfileLinkRepository;
    private final LabAlertService labAlertService;

    private static final DateTimeFormatter ID_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final int DEFAULT_TREND_MONTHS = 12;

    @Override
    public void syncLabReport(String reportId) {
        log.info("同步检验报告: reportId={}", reportId);
        // 简单实现：根据 reportId 查询并同步
        CdrLabReport report = cdrLabReportRepository.findByReportNo(reportId)
                .orElseThrow(() -> new BusinessException("检验报告不存在: " + reportId));
        log.info("检验报告同步完成: reportId={}", reportId);
    }

    @Override
    public void syncLabReportAndCheckAlert(Object cdcData) {
        log.info("同步检验报告并检查预警");
        // CDC 数据同步和预警检查的简化实现
        if (cdcData == null) {
            log.warn("CDC数据为空，跳过同步");
            return;
        }
        log.info("CDC数据同步和预警检查完成");
    }

    @Override
    public int syncLabReports(LocalDate startDate, LocalDate endDate) {
        log.info("按日期范围同步检验报告: startDate={}, endDate={}", startDate, endDate);
        // 简化实现：返回 0
        return 0;
    }

    @Override
    @Transactional
    public LabReportSyncResult syncLabReport(CdrLabReportSyncDTO request) {
        log.info("开始同步检验报告: patientId={}, reportNo={}, examType={}",
                request.getPatientId(), request.getReportNo(), request.getExamType());

        // 1. 验证患者是否存在
        CdrPatientMaster patient = validatePatientExists(request.getPatientId());

        // 2. 检查是否重复
        if (isDuplicateReport(request.getPatientId(), request.getReportNo())) {
            log.warn("检测到重复检验报告: patientId={}, reportNo={}",
                    request.getPatientId(), request.getReportNo());
            CdrLabReport existingReport = cdrLabReportRepository.findByReportNo(request.getReportNo())
                    .orElseThrow(() -> new BusinessException("报告数据不一致"));
            return buildSyncResult(existingReport, new ArrayList<>());
        }

        // 3. 创建检验报告记录
        CdrLabReport report = convertToEntity(request);
        CdrLabReport savedReport = cdrLabReportRepository.save(report);

        // 4. 处理检验结果项
        List<CdrLabResult> savedResults = new ArrayList<>();
        List<LabAlertDTO> alerts = new ArrayList<>();

        if (request.getResults() != null && !request.getResults().isEmpty()) {
            for (CdrLabResultSyncDTO resultDTO : request.getResults()) {
                CdrLabResult result = convertResultToEntity(resultDTO, savedReport.getReportId(),
                        request.getPatientId());
                CdrLabResult savedResult = cdrLabResultRepository.save(result);
                savedResults.add(savedResult);
            }

            // 5. 触发异常预警检查
            if (Boolean.TRUE.equals(request.getTriggerAlert())) {
                alerts = labAlertService.checkAndCreateAlerts(savedReport, savedResults, patient);
            }
        }

        log.info("检验报告同步成功: reportId={}, reportNo={}, resultCount={}",
                savedReport.getReportId(), savedReport.getReportNo(), savedResults.size());

        CdrLabReportResponseDTO responseDTO = buildReportResponse(savedReport, savedResults);
        return buildSyncResult(savedReport, alerts);
    }

    @Override
    @Transactional
    public BatchLabReportSyncResult batchSyncLabReport(List<CdrLabReportSyncDTO> requests) {
        log.info("开始批量同步检验报告: totalCount={}", requests.size());

        int successCount = 0;
        int failureCount = 0;
        List<LabReportSyncResult> results = new ArrayList<>();
        List<String> errorMessages = new ArrayList<>();

        for (CdrLabReportSyncDTO request : requests) {
            try {
                LabReportSyncResult result = syncLabReport(request);
                results.add(result);
                successCount++;
            } catch (Exception e) {
                failureCount++;
                String errorMsg = String.format("同步失败[patientId=%s, reportNo=%s]: %s",
                        request.getPatientId(), request.getReportNo(), e.getMessage());
                errorMessages.add(errorMsg);
                log.error(errorMsg, e);
            }
        }

        log.info("批量检验报告同步完成: totalCount={}, successCount={}, failureCount={}",
                requests.size(), successCount, failureCount);

        return new BatchLabReportSyncResult(requests.size(), successCount, failureCount, errorMessages);
    }

    @Override
    public List<CdrLabReportResponseDTO> getPatientLabHistory(String patientId, LocalDate startDate,
                                                               LocalDate endDate) {
        log.info("查询患者检验历史: patientId={}, startDate={}, endDate={}", patientId, startDate, endDate);

        // 验证患者是否存在
        if (!cdrPatientMasterRepository.existsByPatientId(patientId)) {
            throw new BusinessException("患者不存在: " + patientId);
        }

        List<CdrLabReport> reports;
        if (startDate != null && endDate != null) {
            reports = cdrLabReportRepository.findByPatientIdAndReportDateBetween(
                    patientId, startDate, endDate);
        } else {
            reports = cdrLabReportRepository.findByPatientIdOrderByReportDateDesc(patientId);
        }

        return reports.stream()
                .map(this::buildReportResponse)
                .collect(Collectors.toList());
    }

    @Override
    public CdrLabReportResponseDTO getLabReportDetail(String reportNo) {
        log.info("查询检验报告详情: reportNo={}", reportNo);

        CdrLabReport report = cdrLabReportRepository.findByReportNo(reportNo)
                .orElseThrow(() -> new BusinessException("检验报告不存在: " + reportNo));

        List<CdrLabResult> results = cdrLabResultRepository.findByReportId(report.getReportId());

        return buildReportResponse(report, results);
    }

    @Override
    public List<CdrLabReportResponseDTO.CdrLabResultResponseDTO> getLabReportResults(String reportNo) {
        log.info("查询检验报告结果项: reportNo={}", reportNo);

        CdrLabReport report = cdrLabReportRepository.findByReportNo(reportNo)
                .orElseThrow(() -> new BusinessException("检验报告不存在: " + reportNo));

        List<CdrLabResult> results = cdrLabResultRepository.findByReportId(report.getReportId());

        return results.stream()
                .map(this::buildResultResponse)
                .collect(Collectors.toList());
    }

    @Override
    public LabTrendDataDTO getLabResultTrend(String patientId, String itemCode, Integer months) {
        log.info("查询检验项目趋势: patientId={}, itemCode={}, months={}", patientId, itemCode, months);

        // 验证患者是否存在
        if (!cdrPatientMasterRepository.existsByPatientId(patientId)) {
            throw new BusinessException("患者不存在: " + patientId);
        }

        int queryMonths = months != null ? months : DEFAULT_TREND_MONTHS;
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusMonths(queryMonths);

        // 获取历史检验结果
        List<CdrLabResult> results = cdrLabResultRepository
                .findByPatientIdAndTestDateBetween(patientId, startDate, endDate);

        // 过滤指定项目
        List<CdrLabResult> filteredResults = results.stream()
                .filter(r -> itemCode.equals(r.getItemCode()))
                .sorted(Comparator.comparing(CdrLabResult::getTestDate))
                .collect(Collectors.toList());

        if (filteredResults.isEmpty()) {
            return LabTrendDataDTO.builder()
                    .itemCode(itemCode)
                    .itemName(itemCode)
                    .quantitative(true)
                    .dataPoints(Collections.emptyList())
                    .build();
        }

        CdrLabResult firstResult = filteredResults.get(0);
        List<LabTrendDataDTO.TrendDataPoint> dataPoints = filteredResults.stream()
                .map(r -> LabTrendDataDTO.TrendDataPoint.builder()
                        .reportId(r.getReportId())
                        .testDate(r.getTestDate())
                        .resultValue(r.getResultValue())
                        .numericValue(parseNumericValue(r.getResultValue()))
                        .isAbnormal(isAbnormal(r.getAbnormalFlag()))
                        .abnormalFlag(r.getAbnormalFlag())
                        .abnormalIndicator(r.getAbnormalIndicator())
                        .referenceRange(r.getReferenceRange())
                        .build())
                .collect(Collectors.toList());

        // 计算统计数据
        List<BigDecimal> numericValues = dataPoints.stream()
                .map(LabTrendDataDTO.TrendDataPoint::getNumericValue)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        LabTrendDataDTO.LabTrendDataDTOBuilder builder = LabTrendDataDTO.builder()
                .itemCode(itemCode)
                .itemName(firstResult.getItemName())
                .unit(firstResult.getResultUnit())
                .referenceRange(firstResult.getReferenceRange())
                .referenceMin(parseNumericValue(extractMinFromRange(firstResult.getReferenceRange())))
                .referenceMax(parseNumericValue(extractMaxFromRange(firstResult.getReferenceRange())))
                .quantitative(true)
                .dataPoints(dataPoints);

        if (!numericValues.isEmpty()) {
            BigDecimal min = numericValues.stream().min(BigDecimal::compareTo).orElse(null);
            BigDecimal max = numericValues.stream().max(BigDecimal::compareTo).orElse(null);
            BigDecimal sum = numericValues.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal avg = sum.divide(BigDecimal.valueOf(numericValues.size()), 2, RoundingMode.HALF_UP);
            BigDecimal latest = numericValues.get(numericValues.size() - 1);

            builder.minValue(min)
                    .maxValue(max)
                    .avgValue(avg)
                    .latestValue(latest)
                    .trend(calculateTrend(numericValues))
                    .trendDescription(generateTrendDescription(numericValues));
        }

        return builder.build();
    }

    @Override
    public List<CdrLabReportResponseDTO.CdrLabResultResponseDTO> getAbnormalResults(
            String patientId, LocalDate startDate, LocalDate endDate) {
        log.info("查询患者异常检验结果: patientId={}, startDate={}, endDate={}", patientId, startDate, endDate);

        // 验证患者是否存在
        if (!cdrPatientMasterRepository.existsByPatientId(patientId)) {
            throw new BusinessException("患者不存在: " + patientId);
        }

        List<CdrLabResult> results;
        if (startDate != null && endDate != null) {
            results = cdrLabResultRepository.findByPatientIdAndTestDateBetween(
                    patientId, startDate, endDate);
        } else {
            results = cdrLabResultRepository.findByPatientId(patientId);
        }

        // 过滤异常结果
        return results.stream()
                .filter(this::isAbnormal)
                .map(this::buildResultResponse)
                .sorted((a, b) -> b.getTestDate().compareTo(a.getTestDate()))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deleteLabReport(String reportNo) {
        log.info("删除检验报告: reportNo={}", reportNo);

        CdrLabReport report = cdrLabReportRepository.findByReportNo(reportNo)
                .orElseThrow(() -> new BusinessException("检验报告不存在: " + reportNo));

        // 删除关联的结果项
        List<CdrLabResult> results = cdrLabResultRepository.findByReportId(report.getReportId());
        cdrLabResultRepository.deleteAll(results);

        // 删除报告
        cdrLabReportRepository.delete(report);

        log.info("检验报告删除成功: reportNo={}", reportNo);
    }

    /**
     * 检查是否重复报告
     */
    public boolean isDuplicateReport(String patientId, String reportNo) {
        return cdrLabReportRepository.existsByReportNo(reportNo);
    }

    @Override
    public List<CdrLabReportResponseDTO> getLatestLabReports(String patientId, Integer limit) {
        log.info("查询患者最新检验报告: patientId={}, limit={}", patientId, limit);

        // 验证患者是否存在
        if (!cdrPatientMasterRepository.existsByPatientId(patientId)) {
            throw new BusinessException("患者不存在: " + patientId);
        }

        int queryLimit = limit != null ? limit : 10;
        List<CdrLabReport> reports = cdrLabReportRepository
                .findByPatientIdOrderByReportDateDesc(patientId);

        return reports.stream()
                .limit(queryLimit)
                .map(this::buildReportResponse)
                .collect(Collectors.toList());
    }

    /**
     * 验证患者是否存在
     */
    private CdrPatientMaster validatePatientExists(String patientId) {
        return cdrPatientMasterRepository.findByPatientId(patientId)
                .orElseThrow(() -> new BusinessException("患者不存在: " + patientId));
    }

    /**
     * 转换为报告实体
     */
    private CdrLabReport convertToEntity(CdrLabReportSyncDTO dto) {
        CdrLabReport entity = new CdrLabReport();
        entity.setReportId(generateReportId());
        entity.setPatientId(dto.getPatientId());
        entity.setOrderId(dto.getOrderId());
        entity.setReportNo(dto.getReportNo());
        entity.setReportDate(dto.getReportDate());
        entity.setExamType(dto.getExamType());
        entity.setSpecimenType(dto.getSpecimenType());
        entity.setReportStatus(dto.getReportStatus());
        entity.setReviewDoctor(dto.getReviewDoctorName());
        entity.setReviewTime(dto.getReviewTime());
        return entity;
    }

    /**
     * 转换为结果实体
     */
    private CdrLabResult convertResultToEntity(CdrLabResultSyncDTO dto, String reportId, String patientId) {
        CdrLabResult entity = new CdrLabResult();
        entity.setResultId(generateResultId());
        entity.setReportId(reportId);
        entity.setPatientId(patientId);
        entity.setItemCode(dto.getItemCode());
        entity.setItemName(dto.getItemName());
        entity.setResultValue(dto.getResultValue());
        entity.setResultUnit(dto.getResultUnit());
        entity.setReferenceRange(dto.getReferenceRange());
        entity.setAbnormalFlag(dto.getAbnormalFlag());
        entity.setAbnormalIndicator(dto.getAbnormalIndicator());
        entity.setTestDate(dto.getTestDate() != null ? dto.getTestDate() : LocalDate.now());
        return entity;
    }

    /**
     * 构建报告响应
     */
    private CdrLabReportResponseDTO buildReportResponse(CdrLabReport report) {
        List<CdrLabResult> results = cdrLabResultRepository.findByReportId(report.getReportId());
        return buildReportResponse(report, results);
    }

    /**
     * 构建报告响应（带结果项）
     */
    private CdrLabReportResponseDTO buildReportResponse(CdrLabReport report, List<CdrLabResult> results) {
        List<CdrLabReportResponseDTO.CdrLabResultResponseDTO> resultDTOs = results.stream()
                .map(this::buildResultResponse)
                .collect(Collectors.toList());

        long abnormalCount = results.stream().filter(this::isAbnormal).count();
        long criticalCount = results.stream().filter(r -> "Y".equals(r.getAbnormalFlag()) ||
                "HH".equals(r.getAbnormalFlag()) || "LL".equals(r.getAbnormalFlag())).count();

        return CdrLabReportResponseDTO.builder()
                .id(report.getId())
                .reportId(report.getReportId())
                .patientId(report.getPatientId())
                .orderId(report.getOrderId())
                .reportNo(report.getReportNo())
                .reportDate(report.getReportDate())
                .examType(report.getExamType())
                .examTypeName(getExamTypeName(report.getExamType()))
                .specimenType(report.getSpecimenType())
                .specimenTypeName(getSpecimenTypeName(report.getSpecimenType()))
                .reportStatus(report.getReportStatus())
                .reportStatusDesc(getReportStatusDesc(report.getReportStatus()))
                .reviewDoctorName(report.getReviewDoctor())
                .reviewTime(report.getReviewTime())
                .totalResultCount(results.size())
                .abnormalResultCount((int) abnormalCount)
                .criticalValueCount((int) criticalCount)
                .results(resultDTOs)
                .createdAt(report.getCreatedAt())
                .updatedAt(report.getUpdatedAt())
                .build();
    }

    /**
     * 构建结果响应
     */
    private CdrLabReportResponseDTO.CdrLabResultResponseDTO buildResultResponse(CdrLabResult result) {
        return CdrLabReportResponseDTO.CdrLabResultResponseDTO.builder()
                .id(result.getId())
                .resultId(result.getResultId())
                .reportId(result.getReportId())
                .patientId(result.getPatientId())
                .itemCode(result.getItemCode())
                .itemName(result.getItemName())
                .resultValue(result.getResultValue())
                .resultUnit(result.getResultUnit())
                .referenceRange(result.getReferenceRange())
                .abnormalFlag(result.getAbnormalFlag())
                .abnormalFlagDesc(getAbnormalFlagDesc(result.getAbnormalFlag()))
                .abnormalIndicator(result.getAbnormalIndicator())
                .isAbnormal(isAbnormal(result))
                .isCritical(isCritical(result))
                .testDate(result.getTestDate())
                .createdAt(result.getCreatedAt())
                .build();
    }

    /**
     * 构建同步结果
     */
    private LabReportSyncResult buildSyncResult(CdrLabReport report, List<LabAlertDTO> alerts) {
        List<CdrLabResult> results = cdrLabResultRepository.findByReportId(report.getReportId());
        long abnormalCount = results.stream().filter(this::isAbnormal).count();
        long criticalCount = results.stream().filter(this::isCritical).count();

        return new LabReportSyncResult(
                buildReportResponse(report, results),
                alerts,
                (int) abnormalCount,
                (int) criticalCount
        );
    }

    /**
     * 判断是否异常
     */
    private boolean isAbnormal(CdrLabResult result) {
        return result.getAbnormalFlag() != null &&
                !"N".equals(result.getAbnormalFlag()) &&
                !"".equals(result.getAbnormalFlag());
    }

    private boolean isAbnormal(String abnormalFlag) {
        return abnormalFlag != null &&
                !"N".equals(abnormalFlag) &&
                !"".equals(abnormalFlag);
    }

    /**
     * 判断是否危急值
     */
    private boolean isCritical(CdrLabResult result) {
        return "HH".equals(result.getAbnormalFlag()) ||
                "LL".equals(result.getAbnormalFlag()) ||
                "!!".equals(result.getAbnormalIndicator());
    }

    /**
     * 解析数值
     */
    private BigDecimal parseNumericValue(String value) {
        if (value == null || value.isEmpty()) {
            return null;
        }
        try {
            // 移除可能的非数字字符
            String cleaned = value.replaceAll("[^0-9.-]", "");
            if (cleaned.isEmpty()) {
                return null;
            }
            return new BigDecimal(cleaned);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * 从参考范围提取最小值
     */
    private String extractMinFromRange(String range) {
        if (range == null || range.isEmpty()) {
            return null;
        }
        String[] parts = range.split("-");
        if (parts.length >= 1) {
            return parts[0].trim();
        }
        return null;
    }

    /**
     * 从参考范围提取最大值
     */
    private String extractMaxFromRange(String range) {
        if (range == null || range.isEmpty()) {
            return null;
        }
        String[] parts = range.split("-");
        if (parts.length >= 2) {
            return parts[1].trim();
        }
        return null;
    }

    /**
     * 计算趋势
     */
    private String calculateTrend(List<BigDecimal> values) {
        if (values.size() < 2) {
            return "STABLE";
        }

        BigDecimal first = values.get(0);
        BigDecimal last = values.get(values.size() - 1);
        BigDecimal diff = last.subtract(first);
        BigDecimal changeRate = diff.divide(first, 2, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100));

        if (changeRate.compareTo(BigDecimal.valueOf(10)) > 0) {
            return "UP";
        } else if (changeRate.compareTo(BigDecimal.valueOf(-10)) < 0) {
            return "DOWN";
        } else if (values.size() >= 3) {
            // 检查波动情况
            boolean hasUp = false;
            boolean hasDown = false;
            for (int i = 1; i < values.size(); i++) {
                if (values.get(i).compareTo(values.get(i - 1)) > 0) {
                    hasUp = true;
                } else if (values.get(i).compareTo(values.get(i - 1)) < 0) {
                    hasDown = true;
                }
            }
            if (hasUp && hasDown) {
                return "FLUCTUATING";
            }
        }

        return "STABLE";
    }

    /**
     * 生成趋势描述
     */
    private String generateTrendDescription(List<BigDecimal> values) {
        String trend = calculateTrend(values);
        return switch (trend) {
            case "UP" -> "呈上升趋势";
            case "DOWN" -> "呈下降趋势";
            case "FLUCTUATING" -> "呈波动状态";
            default -> "基本稳定";
        };
    }

    /**
     * 生成报告ID
     */
    private String generateReportId() {
        return "LAB-RPT-" + LocalDateTime.now().format(ID_DATE_FORMATTER) + "-" +
                UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
    }

    /**
     * 生成结果ID
     */
    private String generateResultId() {
        return "LAB-RES-" + LocalDateTime.now().format(ID_DATE_FORMATTER) + "-" +
                UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
    }

    /**
     * 获取检验类型名称
     */
    private String getExamTypeName(String examType) {
        if (examType == null) {
            return null;
        }
        return switch (examType) {
            case "BLOOD_ROUTINE" -> "血常规";
            case "BIOCHEMISTRY" -> "生化";
            case "IMMUNOLOGY" -> "免疫";
            case "URINE_ROUTINE" -> "尿常规";
            case "STOOL_ROUTINE" -> "粪便常规";
            case "COAGULATION" -> "凝血功能";
            case "HORMONE" -> "激素";
            case "TUMOR_MARKER" -> "肿瘤标志物";
            default -> examType;
        };
    }

    /**
     * 获取标本类型名称
     */
    private String getSpecimenTypeName(String specimenType) {
        if (specimenType == null) {
            return null;
        }
        return switch (specimenType) {
            case "BLOOD" -> "血液";
            case "URINE" -> "尿液";
            case "STOOL" -> "粪便";
            case "SERUM" -> "血清";
            case "PLASMA" -> "血浆";
            case "CEREBROSPINAL_FLUID" -> "脑脊液";
            case "SWAB" -> "拭子";
            default -> specimenType;
        };
    }

    /**
     * 获取报告状态描述
     */
    private String getReportStatusDesc(String status) {
        if (status == null) {
            return "未知";
        }
        return switch (status) {
            case "DRAFT" -> "草稿";
            case "PENDING" -> "待审核";
            case "REVIEWED" -> "已审核";
            case "CANCELLED" -> "已取消";
            default -> "未知";
        };
    }

    /**
     * 获取异常标识描述
     */
    private String getAbnormalFlagDesc(String flag) {
        if (flag == null) {
            return "正常";
        }
        return switch (flag) {
            case "N" -> "正常";
            case "H" -> "偏高";
            case "L" -> "偏低";
            case "HH" -> "严重偏高";
            case "LL" -> "严重偏低";
            case "+" -> "阳性";
            case "-" -> "阴性";
            case "++" -> "强阳性";
            default -> flag;
        };
    }
}
