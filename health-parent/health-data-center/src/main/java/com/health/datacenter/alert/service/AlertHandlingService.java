package com.health.datacenter.alert.service;

import com.health.datacenter.alert.dto.AlertHandlingRequest;
import com.health.datacenter.alert.entity.AlertHandling;
import com.health.datacenter.alert.vo.AlertHandlingVO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * 预警处理服务接口
 */
public interface AlertHandlingService {

    /**
     * 创建处理记录
     */
    AlertHandling createHandling(AlertHandlingRequest request, Long handledBy, String handlerName);

    /**
     * 根据预警ID获取处理记录
     */
    List<AlertHandlingVO> getHandlingsByAlertId(Long alertId);

    /**
     * 根据处理人ID获取处理记录
     */
    List<AlertHandlingVO> getHandlingsByHandledBy(Long handledBy);

    /**
     * 获取待跟进的处理记录
     */
    List<AlertHandlingVO> getPendingFollowUps();

    /**
     * 转换为VO
     */
    AlertHandlingVO toVO(AlertHandling handling);
}
