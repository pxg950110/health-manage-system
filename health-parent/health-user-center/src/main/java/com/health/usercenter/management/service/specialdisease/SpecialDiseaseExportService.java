package com.health.usercenter.management.service.specialdisease;

import java.io.OutputStream;

/**
 * 专病数据导出服务接口
 */
public interface SpecialDiseaseExportService {

    /**
     * 导出专病类型到Excel
     * @param outputStream 输出流
     * @param category 分类筛选(可选)
     * @param status 状态筛选(可选)
     */
    void exportTypesToExcel(OutputStream outputStream, String category, String status);

    /**
     * 导出专病档案到Excel
     * @param outputStream 输出流
     * @param diseaseTypeId 专病类型ID(可选)
     * @param status 状态筛选(可选)
     */
    void exportRecordsToExcel(OutputStream outputStream, Long diseaseTypeId, String status);
}
