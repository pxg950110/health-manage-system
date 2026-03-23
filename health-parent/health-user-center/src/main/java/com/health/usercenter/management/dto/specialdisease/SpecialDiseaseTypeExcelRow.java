package com.health.usercenter.management.dto.specialdisease;

import com.alibaba.excel.annotation.ExcelProperty;
import com.health.usercenter.management.entity.SpecialDiseaseType;
import lombok.Data;

/**
 * 专病类型Excel行
 */
@Data
public class SpecialDiseaseTypeExcelRow {

    @ExcelProperty("专病编码")
    private String diseaseCode;

    @ExcelProperty("专病名称")
    private String diseaseName;

    @ExcelProperty("ICD-10编码")
    private String icd10Codes;

    @ExcelProperty("疾病分类")
    private String category;

    @ExcelProperty("描述")
    private String description;

    @ExcelProperty("纳入标准")
    private String inclusionCriteria;

    @ExcelProperty("排除标准")
    private String exclusionCriteria;

    @ExcelProperty("排序")
    private Integer sortOrder;

    @ExcelProperty("状态")
    private String status;

    /**
     * 转换为实体
     */
    public SpecialDiseaseType toEntity() {
        SpecialDiseaseType entity = new SpecialDiseaseType();
        entity.setDiseaseCode(this.diseaseCode);
        entity.setDiseaseName(this.diseaseName);
        entity.setIcd10Codes(this.icd10Codes);
        entity.setCategory(this.category);
        entity.setDescription(this.description);
        entity.setInclusionCriteria(this.inclusionCriteria);
        entity.setExclusionCriteria(this.exclusionCriteria);
        entity.setSortOrder(this.sortOrder != null ? this.sortOrder : 0);
        entity.setStatus(this.status != null && !this.status.isEmpty() ? this.status : "active");
        return entity;
    }
}
