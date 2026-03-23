package com.health.usercenter.management.service.specialdisease.impl;

import com.alibaba.excel.EasyExcel;
import com.health.usercenter.management.dto.specialdisease.SpecialDiseaseImportProgressDTO;
import com.health.usercenter.management.dto.specialdisease.SpecialDiseaseTypeExcelRow;
import com.health.usercenter.management.dto.specialdisease.SpecialDiseaseTypeImportRequest;
import com.health.usercenter.management.entity.SpecialDiseaseType;
import com.health.usercenter.management.repository.SpecialDiseaseTypeRepository;
import com.health.usercenter.management.service.specialdisease.SpecialDiseaseImportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 专病类型批量导入服务实现
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class SpecialDiseaseImportServiceImpl implements SpecialDiseaseImportService {

    private final SpecialDiseaseTypeRepository specialDiseaseTypeRepository;

    // 存储导入进度的缓存（生产环境应使用Redis）
    private final Map<String, SpecialDiseaseImportProgressDTO> progressMap = new ConcurrentHashMap<>();

    @Override
    public String importTypesAsync(MultipartFile file, SpecialDiseaseTypeImportRequest request) {
        String taskId = generateTaskId();

        // 初始化进度
        SpecialDiseaseImportProgressDTO progress = SpecialDiseaseImportProgressDTO.builder()
                .taskId(taskId)
                .status("pending")
                .total(0)
                .processed(0)
                .success(0)
                .failed(0)
                .percentage(0)
                .startTime(LocalDateTime.now())
                .errors(new ArrayList<>())
                .build();
        progressMap.put(taskId, progress);

        // 异步处理导入
        processImportAsync(taskId, file, request);

        return taskId;
    }

    @Async
    protected void processImportAsync(String taskId, MultipartFile file, SpecialDiseaseTypeImportRequest request) {
        SpecialDiseaseImportProgressDTO progress = progressMap.get(taskId);
        try {
            progress.setStatus("processing");

            // 解析文件
            List<SpecialDiseaseTypeExcelRow> rows = parseExcelFile(file);
            progress.setTotal(rows.size());

            // 处理每一行
            for (int i = 0; i < rows.size(); i++) {
                SpecialDiseaseTypeExcelRow row = rows.get(i);
                try {
                    processRow(row, request, i + 1);
                    progress.setSuccess(progress.getSuccess() + 1);
                } catch (Exception e) {
                    progress.setFailed(progress.getFailed() + 1);
                    if (!request.getSkipErrors()) {
                        progress.getErrors().add(new SpecialDiseaseImportProgressDTO.ImportError(
                                i + 1, "数据处理错误", e.getMessage()));
                    }
                    log.error("导入第{}行数据失败: {}", i + 1, e.getMessage());
                }
                progress.setProcessed(i + 1);
                progress.calculatePercentage();
            }

            progress.setStatus("completed");
            progress.setEndTime(LocalDateTime.now());

        } catch (Exception e) {
            progress.setStatus("failed");
            progress.setEndTime(LocalDateTime.now());
            progress.getErrors().add(new SpecialDiseaseImportProgressDTO.ImportError(0, "文件处理错误", e.getMessage()));
            log.error("导入文件处理失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 解析Excel文件
     */
    @SuppressWarnings("unchecked")
    private List<SpecialDiseaseTypeExcelRow> parseExcelFile(MultipartFile file) throws IOException {
        List<Object> objects = EasyExcel.read(file.getInputStream())
                .head(SpecialDiseaseTypeExcelRow.class)
                .sheet()
                .doReadSync();
        List<SpecialDiseaseTypeExcelRow> rows = new ArrayList<>();
        for (Object obj : objects) {
            if (obj instanceof SpecialDiseaseTypeExcelRow) {
                rows.add((SpecialDiseaseTypeExcelRow) obj);
            }
        }
        return rows;
    }

    /**
     * 处理单行数据
     */
    private void processRow(SpecialDiseaseTypeExcelRow row, SpecialDiseaseTypeImportRequest request, int rowNum) {
        // 验证必填字段
        if (row.getDiseaseCode() == null || row.getDiseaseCode().trim().isEmpty()) {
            throw new IllegalArgumentException("专病编码不能为空");
        }
        if (row.getDiseaseName() == null || row.getDiseaseName().trim().isEmpty()) {
            throw new IllegalArgumentException("专病名称不能为空");
        }

        // 检查是否存在重复记录
        SpecialDiseaseType existingType = findExistingType(row, request.getMatchField());

        if (existingType != null) {
            if (request.getUpdateExisting()) {
                // 更新现有记录
                updateExistingType(existingType, row);
            } else {
                throw new IllegalArgumentException("专病类型已存在: " + getMatchFieldValue(existingType, request.getMatchField()));
            }
        } else {
            // 创建新记录
            createNewType(row);
        }
    }

    /**
     * 查找已存在的专病类型
     */
    private SpecialDiseaseType findExistingType(SpecialDiseaseTypeExcelRow row, String matchField) {
        if (matchField == null) {
            return null;
        }

        switch (matchField) {
            case "diseaseCode":
                if (row.getDiseaseCode() != null && !row.getDiseaseCode().isEmpty()) {
                    return specialDiseaseTypeRepository.findByDiseaseCode(row.getDiseaseCode()).orElse(null);
                }
                break;
            case "diseaseName":
                if (row.getDiseaseName() != null && !row.getDiseaseName().isEmpty()) {
                    List<SpecialDiseaseType> types = specialDiseaseTypeRepository
                            .findByDiseaseNameContainingAndStatusOrderBySortOrderAsc(row.getDiseaseName(), "active");
                    if (!types.isEmpty()) {
                        return types.get(0);
                    }
                }
                break;
        }
        return null;
    }

    private String getMatchFieldValue(SpecialDiseaseType type, String matchField) {
        switch (matchField) {
            case "diseaseCode": return type.getDiseaseCode();
            case "diseaseName": return type.getDiseaseName();
            default: return "";
        }
    }

    /**
     * 更新已存在的专病类型
     */
    private void updateExistingType(SpecialDiseaseType type, SpecialDiseaseTypeExcelRow row) {
        if (row.getDiseaseName() != null) type.setDiseaseName(row.getDiseaseName());
        if (row.getIcd10Codes() != null) type.setIcd10Codes(row.getIcd10Codes());
        if (row.getCategory() != null) type.setCategory(row.getCategory());
        if (row.getDescription() != null) type.setDescription(row.getDescription());
        if (row.getInclusionCriteria() != null) type.setInclusionCriteria(row.getInclusionCriteria());
        if (row.getExclusionCriteria() != null) type.setExclusionCriteria(row.getExclusionCriteria());
        if (row.getSortOrder() != null) type.setSortOrder(row.getSortOrder());
        if (row.getStatus() != null) type.setStatus(row.getStatus());
        specialDiseaseTypeRepository.save(type);
    }

    /**
     * 创建新专病类型
     */
    private void createNewType(SpecialDiseaseTypeExcelRow row) {
        SpecialDiseaseType type = row.toEntity();
        specialDiseaseTypeRepository.save(type);
    }

    @Override
    public SpecialDiseaseImportProgressDTO getImportProgress(String taskId) {
        return progressMap.get(taskId);
    }

    @Override
    public byte[] generateImportTemplate() {
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            // 创建示例数据
            List<SpecialDiseaseTypeExcelRow> templateData = new ArrayList<>();
            SpecialDiseaseTypeExcelRow example = new SpecialDiseaseTypeExcelRow();
            example.setDiseaseCode("HTN");
            example.setDiseaseName("高血压");
            example.setIcd10Codes("I10,I11,I12,I13");
            example.setCategory("慢性病");
            example.setDescription("原发性高血压");
            example.setInclusionCriteria("收缩压≥140mmHg和/或舒张压≥90mmHg");
            example.setExclusionCriteria("继发性高血压");
            example.setSortOrder(1);
            example.setStatus("active");
            templateData.add(example);

            EasyExcel.write(outputStream, SpecialDiseaseTypeExcelRow.class)
                    .sheet("专病类型")
                    .doWrite(templateData);

            return outputStream.toByteArray();
        } catch (IOException e) {
            log.error("生成导入模板失败", e);
            throw new RuntimeException("生成导入模板失败", e);
        }
    }

    @Override
    public SpecialDiseaseImportProgressDTO validateOnly(MultipartFile file, SpecialDiseaseTypeImportRequest request) {
        SpecialDiseaseImportProgressDTO progress = SpecialDiseaseImportProgressDTO.builder()
                .taskId(generateTaskId())
                .status("validating")
                .total(0)
                .processed(0)
                .success(0)
                .failed(0)
                .percentage(0)
                .startTime(LocalDateTime.now())
                .errors(new ArrayList<>())
                .build();

        try {
            List<SpecialDiseaseTypeExcelRow> rows = parseExcelFile(file);
            progress.setTotal(rows.size());

            for (int i = 0; i < rows.size(); i++) {
                SpecialDiseaseTypeExcelRow row = rows.get(i);
                List<String> errors = validateRow(row, request);
                if (errors.isEmpty()) {
                    progress.setSuccess(progress.getSuccess() + 1);
                } else {
                    progress.setFailed(progress.getFailed() + 1);
                    for (String error : errors) {
                        progress.getErrors().add(new SpecialDiseaseImportProgressDTO.ImportError(i + 1, "验证失败", error));
                    }
                }
                progress.setProcessed(i + 1);
            }

            progress.setStatus("completed");
            progress.setPercentage(100);
            progress.setEndTime(LocalDateTime.now());

        } catch (Exception e) {
            progress.setStatus("failed");
            progress.setEndTime(LocalDateTime.now());
            progress.getErrors().add(new SpecialDiseaseImportProgressDTO.ImportError(0, "文件验证错误", e.getMessage()));
        }

        return progress;
    }

    /**
     * 验证单行数据
     */
    private List<String> validateRow(SpecialDiseaseTypeExcelRow row, SpecialDiseaseTypeImportRequest request) {
        List<String> errors = new ArrayList<>();

        if (row.getDiseaseCode() == null || row.getDiseaseCode().trim().isEmpty()) {
            errors.add("专病编码不能为空");
        }

        if (row.getDiseaseName() == null || row.getDiseaseName().trim().isEmpty()) {
            errors.add("专病名称不能为空");
        }

        // 检查重复
        SpecialDiseaseType existing = findExistingType(row, request.getMatchField());
        if (existing != null && !request.getUpdateExisting()) {
            errors.add("专病类型已存在: " + getMatchFieldValue(existing, request.getMatchField()));
        }

        return errors;
    }

    private String generateTaskId() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
