package com.health.usercenter.management.service.specialdisease;

import com.health.usercenter.management.dto.specialdisease.SpecialDiseaseImportProgressDTO;
import com.health.usercenter.management.dto.specialdisease.SpecialDiseaseTypeImportRequest;
import org.springframework.web.multipart.MultipartFile;

/**
 * 专病类型批量导入服务接口
 */
public interface SpecialDiseaseImportService {

    /**
     * 异步导入专病类型数据
     * @param file 上传文件
     * @param request 导入请求
     * @return 任务ID
     */
    String importTypesAsync(MultipartFile file, SpecialDiseaseTypeImportRequest request);

    /**
     * 获取导入进度
     * @param taskId 任务ID
     * @return 导入进度
     */
    SpecialDiseaseImportProgressDTO getImportProgress(String taskId);

    /**
     * 生成导入模板
     * @return 模板文件字节数组
     */
    byte[] generateImportTemplate();

    /**
     * 仅验证数据不导入
     * @param file 上传文件
     * @param request 导入请求
     * @return 验证结果
     */
    SpecialDiseaseImportProgressDTO validateOnly(MultipartFile file, SpecialDiseaseTypeImportRequest request);
}
