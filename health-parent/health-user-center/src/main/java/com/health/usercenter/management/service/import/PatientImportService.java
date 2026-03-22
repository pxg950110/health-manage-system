package com.health.usercenter.management.service.import;

import com.health.usercenter.management.dto.import.PatientImportProgressDTO;
import com.health.usercenter.management.dto.import.PatientImportRequest;
import com.health.usercenter.management.dto.import.PatientExcelRow;
import com.health.usercenter.management.dto.import.PatientImportError;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 患者批量导入服务接口
 */
public interface PatientImportService {
    /**
     * 异步导入患者数据
     * @param file 上传文件
     * @param request 导入请求
     * @return 任务ID
     */
    String importAsync(MultipartFile file, PatientImportRequest request);

    /**
     * 获取导入进度
     * @param taskId 任务ID
     * @return 导入进度
     */
    PatientImportProgressDTO getImportProgress(String taskId);
    /**
     * 获取导入模板
     * @return 模板文件URL
     */
    String getImportTemplateUrl();
    /**
     * 仅验证数据不导入
     * @param file 上传文件
     * @param request 导入请求
     * @return 验证结果
     */
    PatientImportProgressDTO validateOnly(MultipartFile file, PatientImportRequest request);
    /**
     * 获取导入历史
     * @param page 分页参数
     * @return 导入历史列表
     */
    List<PatientImportProgressDTO> getImportHistory(org.springframework.data.domain.Pageable page);
}
