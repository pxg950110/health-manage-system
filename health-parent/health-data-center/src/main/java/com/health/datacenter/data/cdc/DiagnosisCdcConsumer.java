package com.health.datacenter.data.cdc;

import com.health.datacenter.data.cdc.CdcMessageParser.CdcMessage;
import com.health.datacenter.data.service.CdrDiagnosisSyncService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 诊断CDC消费者
 * 消费诊断变更事件，触发业务逻辑
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "spring.kafka.enabled", havingValue = "true")
public class DiagnosisCdcConsumer {

    private final CdcMessageParser cdcMessageParser;
    private final CdrDiagnosisSyncService cdrDiagnosisSyncService;

    /**
     * 消费CDR诊断变更Topic
     */
    @KafkaListener(
            topics = "${kafka.topic.cdr.diagnosis:cdr.diagnosis}",
            groupId = "${spring.kafka.consumer.group-id:health-cdr-consumer}-diagnosis",
            containerFactory = "cdcKafkaListenerContainerFactory"
    )
    public void consumeDiagnosisChange(
            @Payload List<String> messages,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            Acknowledgment ack) {

        for (String message : messages) {
            try {
                processDiagnosisChange(message);
            } catch (Exception e) {
                log.error("处理诊断变更消息失败: topic={}, partition={}, message={}",
                        topic, partition, message, e);
                // 继续处理下一条消息
            }
        }

        // 手动确认偏移量
        if (ack != null) {
            ack.acknowledge();
        }
    }

    /**
     * 处理诊断变更消息
     */
    private void processDiagnosisChange(String message) {
        CdcMessage cdcMessage = cdcMessageParser.parse(message);
        if (cdcMessage == null) {
            log.warn("解析CDC消息失败: {}", message);
            return;
        }

        log.debug("收到诊断变更事件: type={}, table={}",
                cdcMessage.getEventType(), cdcMessage.getSourceTable());

        // 根据事件类型处理
        switch (cdcMessage.getEventType()) {
            case CREATE, UPDATE -> handleDiagnosisUpsert(cdcMessage);
            case DELETE -> handleDiagnosisDelete(cdcMessage);
            default -> log.debug("忽略非变更事件: {}", cdcMessage.getEventType());
        }
    }

    /**
     * 处理诊断新增/更新
     */
    private void handleDiagnosisUpsert(CdcMessage cdcMessage) {
        try {
            // 从CDC消息中提取诊断数据并同步到本地
            // 这里需要根据实际的CDC消息格式进行转换
            if (cdcMessage.getAfter() != null) {
                // 转换并调用同步服务
                log.info("处理诊断新增/更新: table={}", cdcMessage.getSourceTable());
                // cdrDiagnosisSyncService.syncDiagnosisFromCdr(cdcMessage.getAfter());
            }
        } catch (Exception e) {
            log.error("处理诊断新增/更新失败", e);
        }
    }

    /**
     * 处理诊断删除
     */
    private void handleDiagnosisDelete(CdcMessage cdcMessage) {
        try {
            if (cdcMessage.getBefore() != null) {
                String diagnosisId = cdcMessageParser.extractFieldValue(cdcMessage.getBefore(), "diagnosis_id");
                if (diagnosisId != null) {
                    log.info("处理诊断删除: diagnosisId={}", diagnosisId);
                    // cdrDiagnosisSyncService.deleteDiagnosis(diagnosisId);
                }
            }
        } catch (Exception e) {
            log.error("处理诊断删除失败", e);
        }
    }
}
