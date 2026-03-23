package com.health.usercenter.management.service;

import com.health.usercenter.management.dto.specialdisease.EvaluationRequest;
import com.health.usercenter.management.dto.specialdisease.EvaluationResultDTO;

/**
 * 诊断评估服务接口
 */
public interface DiagnosticEvaluationService {

    /**
     * 评估患者是否符合诊断标准
     * @param request 评估请求
     * @return 评估结果
     */
    EvaluationResultDTO evaluate(EvaluationRequest request);

    /**
     * 批量评估患者是否符合诊断标准
     * @param patientIds 患者ID列表
     * @param diseaseTypeId 专病类型ID
     * @return 评估结果列表
     */
    java.util.List<EvaluationResultDTO> batchEvaluate(java.util.List<Long> patientIds, Long diseaseTypeId);
}
