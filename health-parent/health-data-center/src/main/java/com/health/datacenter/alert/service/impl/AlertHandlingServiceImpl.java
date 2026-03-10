package com.health.datacenter.alert.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.health.datacenter.alert.dto.AlertHandlingRequest;
import com.health.datacenter.alert.entity.Alert;
import com.health.datacenter.alert.entity.AlertHandling;
import com.health.datacenter.alert.exception.AlertNotFoundException;
import com.health.datacenter.alert.repository.AlertHandlingRepository;
import com.health.datacenter.alert.repository.AlertRepository;
import com.health.datacenter.alert.service.AlertHandlingService;
import com.health.datacenter.alert.vo.AlertHandlingVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 预警处理服务实现类
 *
 * @author Health System
 */
@Service
@RequiredArgsConstructor
public class AlertHandlingServiceImpl implements AlertHandlingService {
    private static final Logger log = LoggerFactory.getLogger(AlertHandlingServiceImpl.class);

    private final AlertHandlingRepository handlingRepository;
    private final AlertRepository alertRepository;

    @Override
    @Transactional
    public AlertHandling createHandling(AlertHandlingRequest request, Long handledBy, String handlerName) {
        // 验证预警是否存在
        Alert alert = alertRepository.findById(request.getAlertId())
                .orElseThrow(() -> new AlertNotFoundException(request.getAlertId()));

        AlertHandling handling = new AlertHandling();
        handling.setAlertId(request.getAlertId());
        handling.setHandledBy(handledBy);
        handling.setHandlerName(handlerName);
        handling.setHandlingType(request.getHandlingType());
        handling.setHandlingContent(request.getHandlingContent());
        handling.setResultNotes(request.getResultNotes());
        handling.setIsPatientContacted(request.getIsPatientContacted());
        handling.setPatientResponse(request.getPatientResponse());
        handling.setNextFollowUp(request.getNextFollowUp());

        // 记录状态变更
        handling.setStatusFrom(alert.getStatus().name());
        handling.setStatusTo(determineNewStatus(request.getHandlingType()).name());

        AlertHandling saved = handlingRepository.save(handling);

        // 更新预警状态
        alert.setStatus(determineNewStatus(request.getHandlingType()));
        alert.setHandledBy(handledBy);
        if (alert.getHandledAt() == null) {
            alert.setHandledAt(LocalDateTime.now());
        }
        alertRepository.save(alert);

        log.info("创建预警处理记录成功: alertId={}, handlingType={}, handledBy={}",
                request.getAlertId(), request.getHandlingType(), handledBy);

        return saved;
    }

    @Override
    public List<AlertHandlingVO> getHandlingsByAlertId(Long alertId) {
        List<AlertHandling> handlings = handlingRepository.findByAlertIdOrderByHandlingTimeDesc(alertId);
        return handlings.stream()
                .map(this::toVO)
                .collect(Collectors.toList());
    }

    @Override
    public List<AlertHandlingVO> getHandlingsByHandledBy(Long handledBy) {
        List<AlertHandling> handlings = handlingRepository.findByHandledByOrderByHandlingTimeDesc(handledBy);
        return handlings.stream()
                .map(this::toVO)
                .collect(Collectors.toList());
    }

    @Override
    public List<AlertHandlingVO> getPendingFollowUps() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime tomorrow = now.plusDays(1);
        List<AlertHandling> handlings = handlingRepository.findPendingFollowUps(tomorrow, now);
        return handlings.stream()
                .map(this::toVO)
                .collect(Collectors.toList());
    }

    @Override
    public AlertHandlingVO toVO(AlertHandling handling) {
        AlertHandlingVO vo = new AlertHandlingVO();
        vo.setId(handling.getId());
        vo.setAlertId(handling.getAlertId());
        vo.setHandledBy(handling.getHandledBy());
        vo.setHandlerName(handling.getHandlerName());
        vo.setHandlingType(handling.getHandlingType());
        vo.setHandlingTypeName(handling.getHandlingType() != null ? handling.getHandlingType().name() : null);
        vo.setHandlingContent(handling.getHandlingContent());
        vo.setResultNotes(handling.getResultNotes());
        vo.setStatusFrom(handling.getStatusFrom());
        vo.setStatusTo(handling.getStatusTo());
        vo.setIsPatientContacted(handling.getIsPatientContacted());
        vo.setPatientResponse(handling.getPatientResponse());
        vo.setNextFollowUp(handling.getNextFollowUp());
        vo.setHandlingTime(handling.getHandlingTime());
        return vo;
    }

    /**
     * 根据处理类型确定新的预警状态
     */
    private Alert.AlertStatus determineNewStatus(AlertHandling.HandlingType handlingType) {
        switch (handlingType) {
            case RESOLVED:
                return Alert.AlertStatus.RESOLVED;
            case IGNORE:
                return Alert.AlertStatus.DISMISSED;
            case ESCALATE:
            case CONTACT:
            case ADVICE:
                return Alert.AlertStatus.PROCESSING;
            case MONITOR:
            default:
                return Alert.AlertStatus.PENDING;
        }
    }
}
