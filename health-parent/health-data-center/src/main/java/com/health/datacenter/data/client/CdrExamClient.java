package com.health.datacenter.data.client;

import com.health.common.exception.BusinessException;
import com.health.datacenter.data.config.CdrSyncConfig;
import com.health.datacenter.data.dto.CdrExamReportSyncDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * CDR检查报告同步客户端
 * 调用CDR检查报告接口
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CdrExamClient {

    private final CdrSyncConfig cdrSyncConfig;
    private final RestTemplate cdrRestTemplate;

    private static final String EXAM_REPORT_LIST_PATH = "/api/v1/exam-reports";
    private static final String EXAM_REPORT_DETAIL_PATH = "/api/v1/exam-reports/{id}";

    /**
     * 拉取检查报告列表（分页）
     *
     * @param patientId 患者ID（可选）
     * @param startDate 开始日期（增量同步用）
     * @param endDate   结束日期
     * @param pageable  分页参数
     * @return 检查报告分页
     */
    public Page<CdrExamReportSyncDTO> fetchExamReports(String patientId, LocalDate startDate,
                                                        LocalDate endDate, PageRequest pageable) {
        try {
            String url = cdrSyncConfig.getBaseUrl() + EXAM_REPORT_LIST_PATH;

            UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(url)
                    .queryParam("page", pageable.getPageNumber())
                    .queryParam("size", pageable.getPageSize());

            if (patientId != null && !patientId.isEmpty()) {
                builder.queryParam("patientId", patientId);
            }

            if (startDate != null) {
                builder.queryParam("startDate", startDate);
            }

            if (endDate != null) {
                builder.queryParam("endDate", endDate);
            }

            log.debug("拉取检查报告: {}", builder.toUriString());

            ResponseEntity<CdrApiResponse<CdrExamReportSyncDTO>> response = cdrRestTemplate.exchange(
                    builder.toUriString(),
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<CdrApiResponse<CdrExamReportSyncDTO>>() {}
            );

            CdrApiResponse<CdrExamReportSyncDTO> apiResponse = response.getBody();

            if (apiResponse == null || !apiResponse.isSuccess()) {
                log.error("拉取检查报告失败: {}", apiResponse != null ? apiResponse.getMessage() : "响应为空");
                return new PageImpl<>(new ArrayList<>(), pageable, 0);
            }

            List<CdrExamReportSyncDTO> content = apiResponse.getData();
            long total = apiResponse.getTotal() != null ? apiResponse.getTotal() : content.size();

            return new PageImpl<>(content, pageable, total);

        } catch (Exception e) {
            log.error("拉取检查报告异常", e);
            throw new BusinessException("拉取检查报告失败: " + e.getMessage());
        }
    }

    /**
     * 拉取单条检查报告详情
     *
     * @param reportId 报告ID
     * @return 检查报告详情
     */
    public CdrExamReportSyncDTO fetchExamReportDetail(String reportId) {
        try {
            String url = cdrSyncConfig.getBaseUrl() + EXAM_REPORT_DETAIL_PATH;

            log.debug("拉取检查报告详情: reportId={}", reportId);

            ResponseEntity<CdrExamReportSyncDTO> response = cdrRestTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    null,
                    CdrExamReportSyncDTO.class,
                    reportId
            );

            CdrExamReportSyncDTO report = response.getBody();

            if (report == null) {
                throw new BusinessException("检查报告不存在: " + reportId);
            }

            return report;

        } catch (Exception e) {
            log.error("拉取检查报告详情异常: reportId={}", reportId, e);
            throw new BusinessException("拉取检查报告详情失败: " + e.getMessage());
        }
    }

    /**
     * 拉取全量检查报告（自动分页）
     *
     * @param patientId 患者ID（可选）
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return 所有检查报告
     */
    public List<CdrExamReportSyncDTO> fetchAllExamReports(String patientId, LocalDate startDate, LocalDate endDate) {
        List<CdrExamReportSyncDTO> allReports = new ArrayList<>();
        int page = 0;
        int size = cdrSyncConfig.getBatch().getPageSize();
        int maxRecords = cdrSyncConfig.getBatch().getMaxRecordsPerSync();

        while (true) {
            PageRequest pageRequest = PageRequest.of(page, size);
            Page<CdrExamReportSyncDTO> pageData = fetchExamReports(patientId, startDate, endDate, pageRequest);

            allReports.addAll(pageData.getContent());

            if (allReports.size() >= maxRecords) {
                log.warn("已达到单次同步最大记录数限制: {}", maxRecords);
                break;
            }

            if (!pageData.hasNext() || pageData.getContent().isEmpty()) {
                break;
            }

            page++;
        }

        log.info("拉取检查报告完成, 总数: {}", allReports.size());
        return allReports;
    }

    /**
     * CDR API响应包装类
     */
    private static class CdrApiResponse<T> {
        private boolean success;
        private String message;
        private List<T> data;
        private Long total;

        public boolean isSuccess() {
            return success;
        }

        public String getMessage() {
            return message;
        }

        public List<T> getData() {
            return data;
        }

        public Long getTotal() {
            return total;
        }
    }
}
