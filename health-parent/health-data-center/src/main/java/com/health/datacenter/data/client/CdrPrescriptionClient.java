package com.health.datacenter.data.client;

import com.health.common.exception.BusinessException;
import com.health.datacenter.data.config.CdrSyncConfig;
import com.health.datacenter.data.dto.CdrPrescriptionSyncDTO;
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
 * CDR处方数据同步客户端
 * 调用CDR处方接口
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CdrPrescriptionClient {

    private final CdrSyncConfig cdrSyncConfig;
    private final RestTemplate cdrRestTemplate;

    private static final String PRESCRIPTION_LIST_PATH = "/api/v1/prescriptions";
    private static final String PRESCRIPTION_DETAIL_PATH = "/api/v1/prescriptions/{id}";

    /**
     * 拉取处方列表（分页）
     *
     * @param patientId 患者ID（可选）
     * @param startDate 开始日期（增量同步用）
     * @param endDate   结束日期
     * @param pageable  分页参数
     * @return 处方分页
     */
    public Page<CdrPrescriptionSyncDTO> fetchPrescriptions(String patientId, LocalDate startDate,
                                                            LocalDate endDate, PageRequest pageable) {
        try {
            String url = cdrSyncConfig.getBaseUrl() + PRESCRIPTION_LIST_PATH;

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

            log.debug("拉取处方数据: {}", builder.toUriString());

            ResponseEntity<CdrApiResponse<CdrPrescriptionSyncDTO>> response = cdrRestTemplate.exchange(
                    builder.toUriString(),
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<CdrApiResponse<CdrPrescriptionSyncDTO>>() {}
            );

            CdrApiResponse<CdrPrescriptionSyncDTO> apiResponse = response.getBody();

            if (apiResponse == null || !apiResponse.isSuccess()) {
                log.error("拉取处方数据失败: {}", apiResponse != null ? apiResponse.getMessage() : "响应为空");
                return new PageImpl<>(new ArrayList<>(), pageable, 0);
            }

            List<CdrPrescriptionSyncDTO> content = apiResponse.getData();
            long total = apiResponse.getTotal() != null ? apiResponse.getTotal() : content.size();

            return new PageImpl<>(content, pageable, total);

        } catch (Exception e) {
            log.error("拉取处方数据异常", e);
            throw new BusinessException("拉取处方数据失败: " + e.getMessage());
        }
    }

    /**
     * 拉取单条处方详情
     *
     * @param prescriptionId 处方ID
     * @return 处方详情
     */
    public CdrPrescriptionSyncDTO fetchPrescriptionDetail(String prescriptionId) {
        try {
            String url = cdrSyncConfig.getBaseUrl() + PRESCRIPTION_DETAIL_PATH;

            log.debug("拉取处方详情: prescriptionId={}", prescriptionId);

            ResponseEntity<CdrPrescriptionSyncDTO> response = cdrRestTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    null,
                    CdrPrescriptionSyncDTO.class,
                    prescriptionId
            );

            CdrPrescriptionSyncDTO prescription = response.getBody();

            if (prescription == null) {
                throw new BusinessException("处方数据不存在: " + prescriptionId);
            }

            return prescription;

        } catch (Exception e) {
            log.error("拉取处方详情异常: prescriptionId={}", prescriptionId, e);
            throw new BusinessException("拉取处方详情失败: " + e.getMessage());
        }
    }

    /**
     * 拉取全量处方数据（自动分页）
     *
     * @param patientId 患者ID（可选）
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return 所有处方数据
     */
    public List<CdrPrescriptionSyncDTO> fetchAllPrescriptions(String patientId, LocalDate startDate, LocalDate endDate) {
        List<CdrPrescriptionSyncDTO> allPrescriptions = new ArrayList<>();
        int page = 0;
        int size = cdrSyncConfig.getBatch().getPageSize();
        int maxRecords = cdrSyncConfig.getBatch().getMaxRecordsPerSync();

        while (true) {
            PageRequest pageRequest = PageRequest.of(page, size);
            Page<CdrPrescriptionSyncDTO> pageData = fetchPrescriptions(patientId, startDate, endDate, pageRequest);

            allPrescriptions.addAll(pageData.getContent());

            if (allPrescriptions.size() >= maxRecords) {
                log.warn("已达到单次同步最大记录数限制: {}", maxRecords);
                break;
            }

            if (!pageData.hasNext() || pageData.getContent().isEmpty()) {
                break;
            }

            page++;
        }

        log.info("拉取处方数据完成, 总数: {}", allPrescriptions.size());
        return allPrescriptions;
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
