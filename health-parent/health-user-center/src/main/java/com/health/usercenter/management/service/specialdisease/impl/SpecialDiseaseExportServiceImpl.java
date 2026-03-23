package com.health.usercenter.management.service.specialdisease.impl;

import com.alibaba.excel.EasyExcel;
import com.health.usercenter.management.dto.specialdisease.SpecialDiseaseTypeExcelRow;
import com.health.usercenter.management.entity.SpecialDiseaseType;
import com.health.usercenter.management.repository.SpecialDiseaseTypeRepository;
import com.health.usercenter.management.service.specialdisease.SpecialDiseaseExportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.Predicate;
import org.springframework.stereotype.Service;

import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 专病数据导出服务实现
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class SpecialDiseaseExportServiceImpl implements SpecialDiseaseExportService {

    private final SpecialDiseaseTypeRepository specialDiseaseTypeRepository;

    @Override
    public void exportTypesToExcel(OutputStream outputStream, String category, String status) {
        // 构建查询条件
        Specification<SpecialDiseaseType> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (category != null && !category.trim().isEmpty()) {
                predicates.add(cb.equal(root.get("category"), category));
            }
            if (status != null && !status.isEmpty()) {
                predicates.add(cb.equal(root.get("status"), status));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        // 查询数据
        List<SpecialDiseaseType> types = specialDiseaseTypeRepository.findAll(spec);

        // 转换为Excel行
        List<SpecialDiseaseTypeExcelRow> rows = types.stream()
                .map(this::convertToExcelRow)
                .collect(Collectors.toList());

        // 写入Excel
        EasyExcel.write(outputStream, SpecialDiseaseTypeExcelRow.class)
                .sheet("专病类型")
                .doWrite(rows);

        log.info("导出专病类型成功, 共{}条记录", rows.size());
    }

    @Override
    public void exportRecordsToExcel(OutputStream outputStream, Long diseaseTypeId, String status) {
        // TODO: 实现专病档案导出
        // 需要根据 SpecialDiseaseRecord 实体实现
        log.info("导出专病档案, diseaseTypeId={}, status={}", diseaseTypeId, status);
    }

    /**
     * 将实体转换为Excel行
     */
    private SpecialDiseaseTypeExcelRow convertToExcelRow(SpecialDiseaseType type) {
        SpecialDiseaseTypeExcelRow row = new SpecialDiseaseTypeExcelRow();
        row.setDiseaseCode(type.getDiseaseCode());
        row.setDiseaseName(type.getDiseaseName());
        row.setIcd10Codes(type.getIcd10Codes());
        row.setCategory(type.getCategory());
        row.setDescription(type.getDescription());
        row.setInclusionCriteria(type.getInclusionCriteria());
        row.setExclusionCriteria(type.getExclusionCriteria());
        row.setSortOrder(type.getSortOrder());
        row.setStatus(type.getStatus());
        return row;
    }
}
