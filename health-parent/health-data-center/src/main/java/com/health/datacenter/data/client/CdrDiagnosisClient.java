package com.health.datacenter.data.client;

import com.health.common.exception.BusinessException;
import com.health.datacenter.data.config.CdrSyncConfig;
import com.health.datacenter.data.dto.CdrDiagnosisSyncDTO;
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
 * CDR诊断数据同步客户端
 * 调用CDR诊断接口，处理分页和增量同步
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CdrDiagnosisClient {

    private final CdrSyncConfig cdrSyncConfig;
    private final RestTemplate cdrRestTemplate;

    private static final String DIAGNOSIS_LIST_PATH = "/api/v1/diagnoses";
    private static final String DIAGNOSIS_DETAIL_PATH = "/api/v1/diagnoses/{id}";

    /**
     * 拉取诊断数据列表（分页）
     *
     * @param patientId 患者ID（可选）
     * @param startDate 开始日期（增量同步用）
     * @param endDate   结束日期
     * @param pageable  分页参数
     * @return 诊断数据分页
     */
    public Page<CdrDiagnosisSyncDTO> fetchDiagnoses(String patientId, LocalDate startDate,
                                                     LocalDate endDate, PageRequest pageable) {
        try {
            String url = cdrSyncConfig.getBaseUrl() + DIAGNOSIS_LIST_PATH;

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

            log.debug("拉取诊断数据: {}", builder.toUriString());

            ResponseEntity<CdrApiResponse<CdrDiagnosisSyncDTO>> response = cdrRestTemplate.exchange(
                    builder.toUriString(),
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<CdrApiResponse<CdrDiagnosisSyncDTO>>() {}
            );

            CdrApiResponse<CdrDiagnosisSyncDTO> apiResponse = response.getBody();

            if (apiResponse == null || !apiResponse.isSuccess()) {
                log.error("拉取诊断数据失败: {}", apiResponse != null ? apiResponse.getMessage() : "响应为空");
                return new PageImpl<>(new ArrayList<>(), pageable, 0);
            }

            List<CdrDiagnosisSyncDTO> content = apiResponse.getData();
            long total = apiResponse.getTotal() != null ? apiResponse.getTotal() : content.size();

            return new PageImpl<>(content, pageable, total);

        } catch (Exception e) {
            log.error("拉取诊断数据异常", e);
            throw new BusinessException("拉取诊断数据失败: " + e.getMessage());
        }
    }

    /**
     * 拉取单条诊断详情
     *
     * @param diagnosisId 诊断ID
     * @return 诊断详情
     */
    public CdrDiagnosisSyncDTO fetchDiagnosisDetail(String diagnosisId) {
        try {
            String url = cdrSyncConfig.getBaseUrl() + DIAGNOSIS_DETAIL_PATH;

            log.debug("拉取诊断详情: diagnosisId={}", diagnosisId);

            ResponseEntity<CdrDiagnosisSyncDTO> response = cdrRestTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    null,
                    CdrDiagnosisSyncDTO.class,
                    diagnosisId
            );

            CdrDiagnosisSyncDTO diagnosis = response.getBody();

            if (diagnosis == null) {
                throw new BusinessException("诊断数据不存在: " + diagnosisId);
            }

            return diagnosis;

        } catch (Exception e) {
            log.error("拉取诊断详情异常: diagnosisId={}", diagnosisId, e);
            throw new BusinessException("拉取诊断详情失败: " + e.getMessage());
        }
    }

    /**
     * 拉取全量诊断数据（自动分页）
     *
     * @param patientId 患者ID（可选）
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return 所有诊断数据
     */
    public List<CdrDiagnosisSyncDTO> fetchAllDiagnoses(String patientId, LocalDate startDate, LocalDate endDate) {
        List<CdrDiagnosisSyncDTO> allDiagnoses = new ArrayList<>();
        int page = 0;
        int size = cdrSyncConfig.getBatch().getPageSize();
        int maxRecords = cdrSyncConfig.getBatch().getMaxRecordsPerSync();

        while (true) {
            PageRequest pageRequest = PageRequest.of(page, size);
            Page<CdrDiagnosisSyncDTO> pageData = fetchDiagnoses(patientId, startDate, endDate, pageRequest);

            allDiagnoses.addAll(pageData.getContent());

            // 检查是否已达到最大记录数
            if (allDiagnoses.size() >= maxRecords) {
                log.warn("已达到单次同步最大记录数限制: {}", maxRecords);
                break;
            }

            // 检查是否还有更多数据
            if (!pageData.hasNext() || pageData.getContent().isEmpty()) {
                break;
            }

            page++;
        }

        log.info("拉取诊断数据完成, 总数: {}", allDiagnoses.size());
        return allDiagnoses;
    }

    /**
     * CDR API响应包装类
     */
    private static class CdrApiResponse<T> {
        private boolean success;
        private String message;
        private String code;
        private List<T> data;
        private Long total;

        public boolean isSuccess() {
            return success;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        public List<T> getData() {
            return data;
        }

        public void setData(List<T> data) {
            this.data = data;
        }

        public Long getTotal() {
            return total;
        }

        public void setTotal(Long total) {
            this.total = total;
        }
    }
}
