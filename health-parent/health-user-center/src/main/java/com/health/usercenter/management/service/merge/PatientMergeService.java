package com.health.usercenter.management.service.merge;

import com.health.usercenter.management.dto.merge.*;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * 患者合并服务接口
 */
public interface PatientMergeService {

    /**
     * 检测重复患者
     * @param request 检测请求
     * @return 重复患者组列表
     */
    List<DuplicateGroupDTO> detectDuplicates(DuplicateCheckRequest request);

    /**
     * 获取指定患者的重复候选
     * @param patientId 患者ID
     * @return 重复候选组
     */
    DuplicateGroupDTO getDuplicatesForPatient(Long patientId);

    /**
     * 预览合并结果
     * @param masterId 主患者ID
     * @param mergedIds 被合并患者ID列表
     * @return 合并预览
     */
    MergePreviewDTO previewMerge(Long masterId, List<Long> mergedIds);

    /**
     * 执行合并
     * @param request 合并请求
     * @return 合并日志ID
     */
    Long executeMerge(MergeRequest request);

    /**
     * 回滚合并
     * @param request 回滚请求
     */
    void rollbackMerge(MergeRollbackRequest request);

    /**
     * 获取合并历史
     * @param pageable 分页参数
     * @return 合并历史列表
     */
    List<MergeHistoryDTO> getMergeHistory(Pageable pageable);

    /**
     * 获取指定患者的合并历史
     * @param patientId 患者ID
     * @return 合并历史列表
     */
    List<MergeHistoryDTO> getMergeHistoryForPatient(Long patientId);
}
