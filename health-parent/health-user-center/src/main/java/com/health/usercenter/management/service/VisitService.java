package com.health.usercenter.management.service;

import com.health.usercenter.management.dto.CreateVisitRequest;
import com.health.usercenter.management.dto.VisitDTO;

import java.util.List;

public interface VisitService {

    /**
     * 获取患者的所有就诊记录
     * @param patientId 患者ID
     * @return 就诊记录列表
     */
    List<VisitDTO> getVisitsByPatientId(Long patientId);

    /**
     * 获取患者的当前就诊记录（最新的）
     * @param patientId 患者ID
     * @return 当前就诊记录
     */
    VisitDTO getCurrentVisit(Long patientId);

    /**
     * 创建就诊记录
     * @param request 创建就诊请求
     * @return 创建的就诊记录
     */
    VisitDTO createVisit(CreateVisitRequest request);

    /**
     * 更新就诊记录
     * @param id 就诊记录ID
     * @param request 更新请求
     * @return 更新后的就诊记录
     */
    VisitDTO updateVisit(Long id, CreateVisitRequest request);

    /**
     * 删除就诊记录
     * @param id 就诊记录ID
     */
    void deleteVisit(Long id);

    /**
     * 更新就诊状态
     * @param id 就诊记录ID
     * @param status 新状态
     * @return 更新后的就诊记录
     */
    VisitDTO updateVisitStatus(Long id, String status);

    /**
     * 根据ID获取就诊记录
     * @param id 就诊记录ID
     * @return 就诊记录
     */
    VisitDTO getVisitById(Long id);

    /**
     * 根据就诊号获取就诊记录
     * @param visitNo 就诊号
     * @return 就诊记录
     */
    VisitDTO getVisitByVisitNo(String visitNo);

    /**
     * 生成就诊号
     * @return 就诊号（V + 8位数字）
     */
    String generateVisitNo();
}
