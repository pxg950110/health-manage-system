package com.health.datacenter.alert.service;

import com.health.datacenter.alert.dto.AlertCreateRequest;
import com.health.datacenter.alert.dto.AlertQueryRequest;
import com.health.datacenter.alert.dto.AlertUpdateRequest;
import com.health.datacenter.alert.entity.Alert;
import com.health.datacenter.alert.vo.AlertStatisticsVO;
import com.health.datacenter.alert.vo.AlertVO;
import com.health.datacenter.alert.vo.PageResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 预警服务接口
 */
public interface AlertService {

    /**
     * 创建预警
     */
    Alert createAlert(AlertCreateRequest request);

    /**
     * 更新预警
     */
    Alert updateAlert(AlertUpdateRequest request);

    /**
     * 根据ID获取预警
     */
    AlertVO getAlertById(Long id);

    /**
     * 分页查询预警
     */
    PageResult<AlertVO> queryAlerts(AlertQueryRequest request);

    /**
     * 根据患者ID查询预警
     */
    List<AlertVO> getAlertsByPatientId(Long patientId);

    /**
     * 更新预警状态
     */
    void updateAlertStatus(Long id, Alert.AlertStatus status, Long handledBy);

    /**
     * 批量更新预警状态
     */
    void batchUpdateStatus(List<Long> ids, Alert.AlertStatus status, Long handledBy);

    /**
     * 检查是否可以创建预警（冷却时间检查）
     */
    boolean canCreateAlert(Long patientId, Alert.AlertType alertType, int cooldownSeconds);

    /**
     * 获取预警统计
     */
    AlertStatisticsVO getAlertStatistics(LocalDateTime start, LocalDateTime end);

    /**
     * 获取待处理预警列表
     */
    List<AlertVO> getPendingAlerts();

    /**
     * 获取紧急预警列表
     */
    List<AlertVO> getCriticalAlerts();

    /**
     * 根据健康数据触发预警
     */
    void triggerAlertFromHealthData(Long patientId, Alert.AlertType alertType,
                                    Object healthData, Long ruleId);

    /**
     * 处理预警
     */
    void handleAlert(Long alertId, String handlingType, String handlingContent,
                    Long handledBy, String handlerName);

    /**
     * 转换为VO
     */
    AlertVO toVO(Alert alert);
}
