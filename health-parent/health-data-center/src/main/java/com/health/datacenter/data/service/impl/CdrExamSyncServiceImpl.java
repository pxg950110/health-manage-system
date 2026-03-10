package com.health.datacenter.data.service.impl;

import com.health.common.exception.BusinessException;
import com.health.datacenter.data.dto.*;
import com.health.datacenter.data.entity.CdrExamOrder;
import com.health.datacenter.data.entity.CdrExamReport;
import com.health.datacenter.data.entity.CdrPatientMaster;
import com.health.datacenter.data.repository.CdrExamOrderRepository;
import com.health.datacenter.data.repository.CdrExamReportRepository;
import com.health.datacenter.data.repository.CdrPatientMasterRepository;
import com.health.datacenter.data.service.CdrExamSyncService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * CDR检查报告同步服务实现类
 * 提供检查报告和检查申请的同步、验证、查询和数据处理等功能
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CdrExamSyncServiceImpl implements CdrExamSyncService {

    private final CdrExamReportRepository cdrExamReportRepository;
    private final CdrExamOrderRepository cdrExamOrderRepository;
    private final CdrPatientMasterRepository cdrPatientMasterRepository;

    private static final DateTimeFormatter ID_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

    /**
     * 异常关键词列表（用于判断报告是否异常）
     */
    private static final Set<String> ABNORMAL_KEYWORDS = new HashSet<>(Arrays.asList(
            "异常", "病变", "肿块", "结节", "占位", "阴影", "积液", "增宽", "狭窄",
            "扩张", "钙化", "增生", "肥大", "萎缩", "梗阻", "缺损", "炎症",
            "渗出", "纤维化", "硬化", "软化", "变形", "移位", "紊乱", "不对称",
            "肿大", "增大", "减小", "变薄", "增厚", "断裂", "撕裂", "脱位",
            "骨折", "骨刺", "骨质疏松", "腔隙", "囊性", "实性", "混合性",
            "可疑", "待排", "不除外", "提示", "建议", "进一步", "随访"
    ));

    @Override
    @Transactional
    public ExamReportSyncResult syncExamReport(CdrExamReportSyncDTO request) {
        log.info("开始同步检查报告: patientId={}, reportNo={}, examType={}",
                request.getPatientId(), request.getReportNo(), request.getExamType());

        // 1. 验证患者是否存在
        CdrPatientMaster patient = validatePatientExists(request.getPatientId());

        // 2. 检查是否重复
        if (isDuplicateReport(request.getPatientId(), request.getReportNo())) {
            log.warn("检测到重复检查报告: patientId={}, reportNo={}",
                    request.getPatientId(), request.getReportNo());
            CdrExamReport existingReport = cdrExamReportRepository.findByReportNo(request.getReportNo())
                    .orElseThrow(() -> new BusinessException("报告数据不一致"));
            CdrExamReportResponseDTO responseDTO = buildReportResponse(existingReport);
            List<String> keywords = extractAbnormalKeywords(existingReport);
            return new ExamReportSyncResult(responseDTO, !keywords.isEmpty(), keywords);
        }

        // 3. 创建检查报告记录
        CdrExamReport report = convertReportToEntity(request);
        CdrExamReport savedReport = cdrExamReportRepository.save(report);

        // 4. 如果关联了申请单，更新申请单状态
        if (StringUtils.hasText(request.getOrderId())) {
            cdrExamOrderRepository.findByOrderId(request.getOrderId()).ifPresent(order -> {
                order.setStatus("COMPLETED");
                cdrExamOrderRepository.save(order);
                log.debug("更新检查申请单状态: orderId={}, status=COMPLETED", order.getOrderId());
            });
        }

        log.info("检查报告同步成功: reportId={}, reportNo={}",
                savedReport.getReportId(), savedReport.getReportNo());

        CdrExamReportResponseDTO responseDTO = buildReportResponse(savedReport);
        List<String> keywords = extractAbnormalKeywords(savedReport);
        return new ExamReportSyncResult(responseDTO, !keywords.isEmpty(), keywords);
    }

    @Override
    @Transactional
    public BatchExamReportSyncResult batchSyncExamReport(List<CdrExamReportSyncDTO> requests) {
        log.info("开始批量同步检查报告: totalCount={}", requests.size());

        int successCount = 0;
        int failureCount = 0;
        List<ExamReportSyncResult> results = new ArrayList<>();
        List<String> errorMessages = new ArrayList<>();

        for (CdrExamReportSyncDTO request : requests) {
            try {
                ExamReportSyncResult result = syncExamReport(request);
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

        log.info("批量检查报告同步完成: totalCount={}, successCount={}, failureCount={}",
                requests.size(), successCount, failureCount);

        return new BatchExamReportSyncResult(requests.size(), successCount, failureCount, results, errorMessages);
    }

    @Override
    @Transactional
    public ExamOrderSyncResult syncExamOrder(CdrExamOrderSyncDTO request) {
        log.info("开始同步检查申请: patientId={}, orderNo={}", request.getPatientId(), request.getOrderNo());

        // 1. 验证患者是否存在
        validatePatientExists(request.getPatientId());

        // 2. 检查是否重复
        boolean isNew = !cdrExamOrderRepository.existsByOrderNo(request.getOrderNo());

        CdrExamOrder order;
        if (isNew) {
            // 创建新申请单
            order = convertOrderToEntity(request);
            order = cdrExamOrderRepository.save(order);
            log.info("检查申请创建成功: orderId={}, orderNo={}", order.getOrderId(), order.getOrderNo());
        } else {
            // 更新现有申请单
            order = cdrExamOrderRepository.findByOrderNo(request.getOrderNo())
                    .orElseThrow(() -> new BusinessException("申请单数据不一致"));
            updateOrderFromDto(order, request);
            order = cdrExamOrderRepository.save(order);
            log.info("检查申请更新成功: orderId={}, orderNo={}", order.getOrderId(), order.getOrderNo());
        }

        return new ExamOrderSyncResult(order.getOrderId(), order.getOrderNo(), isNew);
    }

    @Override
    @Transactional
    public BatchExamOrderSyncResult batchSyncExamOrder(List<CdrExamOrderSyncDTO> requests) {
        log.info("开始批量同步检查申请: totalCount={}", requests.size());

        int successCount = 0;
        int failureCount = 0;
        List<String> errorMessages = new ArrayList<>();

        for (CdrExamOrderSyncDTO request : requests) {
            try {
                syncExamOrder(request);
                successCount++;
            } catch (Exception e) {
                failureCount++;
                String errorMsg = String.format("同步失败[patientId=%s, orderNo=%s]: %s",
                        request.getPatientId(), request.getOrderNo(), e.getMessage());
                errorMessages.add(errorMsg);
                log.error(errorMsg, e);
            }
        }

        log.info("批量检查申请同步完成: totalCount={}, successCount={}, failureCount={}",
                requests.size(), successCount, failureCount);

        return new BatchExamOrderSyncResult(requests.size(), successCount, failureCount, errorMessages);
    }

    @Override
    public List<CdrExamReportResponseDTO> getPatientExamHistory(String patientId, LocalDate startDate,
                                                                 LocalDate endDate) {
        log.info("查询患者检查历史: patientId={}, startDate={}, endDate={}", patientId, startDate, endDate);

        // 验证患者是否存在
        if (!cdrPatientMasterRepository.existsByPatientId(patientId)) {
            throw new BusinessException("患者不存在: " + patientId);
        }

        List<CdrExamReport> reports;
        if (startDate != null && endDate != null) {
            reports = cdrExamReportRepository.findByPatientIdAndReportDateBetween(
                    patientId, startDate, endDate);
        } else {
            reports = cdrExamReportRepository.findByPatientIdOrderByReportDateDesc(patientId);
        }

        return reports.stream()
                .map(this::buildReportResponse)
                .collect(Collectors.toList());
    }

    @Override
    public CdrExamReportResponseDTO getExamReportDetail(String reportNo) {
        log.info("查询检查报告详情: reportNo={}", reportNo);

        CdrExamReport report = cdrExamReportRepository.findByReportNo(reportNo)
                .orElseThrow(() -> new BusinessException("检查报告不存在: " + reportNo));

        return buildReportResponse(report);
    }

    @Override
    public List<CdrExamReportResponseDTO> getLatestExamReports(String patientId, Integer limit) {
        log.info("查询患者最新检查报告: patientId={}, limit={}", patientId, limit);

        // 验证患者是否存在
        if (!cdrPatientMasterRepository.existsByPatientId(patientId)) {
            throw new BusinessException("患者不存在: " + patientId);
        }

        int queryLimit = limit != null ? limit : 10;
        List<CdrExamReport> reports = cdrExamReportRepository
                .findByPatientIdOrderByReportDateDesc(patientId);

        return reports.stream()
                .limit(queryLimit)
                .map(this::buildReportResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<CdrExamReportResponseDTO> getExamReportsByType(String patientId, String examType) {
        log.info("查询患者指定类型检查报告: patientId={}, examType={}", patientId, examType);

        // 验证患者是否存在
        if (!cdrPatientMasterRepository.existsByPatientId(patientId)) {
            throw new BusinessException("患者不存在: " + patientId);
        }

        List<CdrExamReport> allReports = cdrExamReportRepository.findByPatientId(patientId);

        return allReports.stream()
                .filter(r -> examType.equals(r.getExamType()))
                .map(this::buildReportResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<CdrExamReportResponseDTO> getExamReportsByPart(String patientId, String examPart) {
        log.info("查询患者指定部位检查报告: patientId={}, examPart={}", patientId, examPart);

        // 验证患者是否存在
        if (!cdrPatientMasterRepository.existsByPatientId(patientId)) {
            throw new BusinessException("患者不存在: " + patientId);
        }

        List<CdrExamReport> allReports = cdrExamReportRepository.findByExamPart(examPart);

        return allReports.stream()
                .filter(r -> patientId.equals(r.getPatientId()))
                .map(this::buildReportResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deleteExamReport(String reportNo) {
        log.info("删除检查报告: reportNo={}", reportNo);

        CdrExamReport report = cdrExamReportRepository.findByReportNo(reportNo)
                .orElseThrow(() -> new BusinessException("检查报告不存在: " + reportNo));

        // 删除报告
        cdrExamReportRepository.delete(report);

        log.info("检查报告删除成功: reportNo={}", reportNo);
    }

    @Override
    public boolean isDuplicateReport(String patientId, String reportNo) {
        return cdrExamReportRepository.existsByReportNo(reportNo);
    }

    @Override
    public List<String> parseExamPart(String examPart) {
        if (!StringUtils.hasText(examPart)) {
            return Collections.emptyList();
        }

        // 常见分隔符：逗号、分号、顿号、空格、+、&等
        String[] parts = examPart.split("[,，;；、\\s+&+]");
        List<String> result = new ArrayList<>();
        for (String part : parts) {
            String trimmed = part.trim();
            if (StringUtils.hasText(trimmed)) {
                result.add(trimmed);
            }
        }
        return result;
    }

    @Override
    public String cleanReportContent(String rawContent) {
        if (!StringUtils.hasText(rawContent)) {
            return "";
        }

        // 清洗内容
        String cleaned = rawContent
                // 移除多余的空白字符
                .replaceAll("\\s+", " ")
                // 移除特殊控制字符
                .replaceAll("[\\x00-\\x08\\x0B\\x0C\\x0E-\\x1F\\x7F]", "")
                // 统一中英文标点
                .replaceAll("。", "。")
                .trim();

        return cleaned;
    }

    /**
     * 验证患者是否存在
     */
    private CdrPatientMaster validatePatientExists(String patientId) {
        return cdrPatientMasterRepository.findByPatientId(patientId)
                .orElseThrow(() -> new BusinessException("患者不存在: " + patientId));
    }

    /**
     * 转换为检查报告实体
     */
    private CdrExamReport convertReportToEntity(CdrExamReportSyncDTO dto) {
        CdrExamReport entity = new CdrExamReport();
        entity.setReportId(generateReportId());
        entity.setPatientId(dto.getPatientId());
        entity.setOrderId(dto.getOrderId());
        entity.setReportNo(dto.getReportNo());
        entity.setReportDate(dto.getReportDate());
        entity.setExamType(dto.getExamType());
        entity.setExamPart(dto.getExamPart());
        entity.setClinicalInfo(cleanReportContent(dto.getClinicalInfo()));
        entity.setReportText(cleanReportContent(dto.getReportText()));
        entity.setImpression(cleanReportContent(dto.getImpression()));
        entity.setReportStatus(dto.getReportStatus());
        entity.setReviewDoctor(dto.getReviewDoctorName());
        entity.setReviewTime(dto.getReviewTime());
        return entity;
    }

    /**
     * 转换为检查申请实体
     */
    private CdrExamOrder convertOrderToEntity(CdrExamOrderSyncDTO dto) {
        CdrExamOrder entity = new CdrExamOrder();
        entity.setOrderId(generateOrderId());
        entity.setPatientId(dto.getPatientId());
        entity.setVisitId(dto.getVisitId());
        entity.setOrderNo(dto.getOrderNo());
        entity.setOrderDate(dto.getOrderDate());
        entity.setDeptCode(dto.getDeptCode());
        entity.setDoctorCode(dto.getDoctorCode());
        entity.setExamItems(dto.getExamItems());
        entity.setExamPart(dto.getExamPart());
        entity.setStatus(dto.getStatus());
        return entity;
    }

    /**
     * 更新申请单
     */
    private void updateOrderFromDto(CdrExamOrder order, CdrExamOrderSyncDTO dto) {
        if (StringUtils.hasText(dto.getVisitId())) {
            order.setVisitId(dto.getVisitId());
        }
        if (dto.getOrderDate() != null) {
            order.setOrderDate(dto.getOrderDate());
        }
        if (StringUtils.hasText(dto.getDeptCode())) {
            order.setDeptCode(dto.getDeptCode());
        }
        if (StringUtils.hasText(dto.getDoctorCode())) {
            order.setDoctorCode(dto.getDoctorCode());
        }
        if (StringUtils.hasText(dto.getExamItems())) {
            order.setExamItems(dto.getExamItems());
        }
        if (StringUtils.hasText(dto.getExamPart())) {
            order.setExamPart(dto.getExamPart());
        }
        if (StringUtils.hasText(dto.getStatus())) {
            order.setStatus(dto.getStatus());
        }
    }

    /**
     * 构建报告响应
     */
    private CdrExamReportResponseDTO buildReportResponse(CdrExamReport report) {
        List<String> examParts = parseExamPart(report.getExamPart());
        List<String> abnormalKeywords = extractAbnormalKeywords(report);

        return CdrExamReportResponseDTO.builder()
                .id(report.getId())
                .reportId(report.getReportId())
                .patientId(report.getPatientId())
                .orderId(report.getOrderId())
                .reportNo(report.getReportNo())
                .reportDate(report.getReportDate())
                .examType(report.getExamType())
                .examTypeName(getExamTypeName(report.getExamType()))
                .examPart(report.getExamPart())
                .examParts(examParts)
                .clinicalInfo(report.getClinicalInfo())
                .reportText(report.getReportText())
                .impression(report.getImpression())
                .reportStatus(report.getReportStatus())
                .reportStatusDesc(getReportStatusDesc(report.getReportStatus()))
                .reviewDoctorName(report.getReviewDoctor())
                .reviewTime(report.getReviewTime())
                .imageCount(0)
                .images(Collections.emptyList())
                .isAbnormal(!abnormalKeywords.isEmpty())
                .abnormalKeywords(abnormalKeywords)
                .createdAt(report.getCreatedAt())
                .updatedAt(report.getUpdatedAt())
                .build();
    }

    /**
     * 提取异常关键词
     */
    private List<String> extractAbnormalKeywords(CdrExamReport report) {
        List<String> keywords = new ArrayList<>();
        String text = (report.getReportText() != null ? report.getReportText() : "") +
                      (report.getImpression() != null ? report.getImpression() : "");

        for (String keyword : ABNORMAL_KEYWORDS) {
            if (text.contains(keyword)) {
                keywords.add(keyword);
            }
        }
        return keywords;
    }

    /**
     * 生成报告ID
     */
    private String generateReportId() {
        return "EXM-RPT-" + LocalDateTime.now().format(ID_DATE_FORMATTER) + "-" +
                UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
    }

    /**
     * 生成申请ID
     */
    private String generateOrderId() {
        return "EXM-ORD-" + LocalDateTime.now().format(ID_DATE_FORMATTER) + "-" +
                UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
    }

    /**
     * 获取检查类型名称
     */
    private String getExamTypeName(String examType) {
        if (examType == null) {
            return null;
        }
        return switch (examType.toUpperCase()) {
            case "CT" -> "CT检查";
            case "MRI", "MR" -> "磁共振检查";
            case "XRAY", "XR", "DR", "CR" -> "X光检查";
            case "US", "ULTRASOUND" -> "超声检查";
            case "ECG" -> "心电图";
            case "EEG" -> "脑电图";
            case "ENDOSCOPY" -> "内镜检查";
            case "COLONOSCOPY" -> "结肠镜检查";
            case "GASTROSCOPY" -> "胃镜检查";
            case "BRONCHOSCOPY" -> "支气管镜检查";
            case "MAMMOGRAPHY" -> "乳腺钼靶检查";
            case "BONE_DENSITY" -> "骨密度检查";
            case "PATHOLOGY" -> "病理检查";
            default -> examType;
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
}
