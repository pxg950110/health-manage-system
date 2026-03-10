package com.health.datacenter.data.cdc;

import com.health.datacenter.data.cdc.CdcMessageParser.CdcMessage;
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
 * 处方CDC消费者
 * 消费处方变更事件
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "spring.kafka.enabled", havingValue = "true")
public class PrescriptionCdcConsumer {

    private final CdcMessageParser cdcMessageParser;

    /**
     * 消费CDR处方变更Topic
     */
    @KafkaListener(
            topics = "${kafka.topic.cdr.prescription:cdr.prescription}",
            groupId = "${spring.kafka.consumer.group-id:health-cdr-consumer}-prescription",
            containerFactory = "cdcKafkaListenerContainerFactory"
    )
    public void consumePrescriptionChange(
            @Payload List<String> messages,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            Acknowledgment ack) {

        for (String message : messages) {
            try {
                processPrescriptionChange(message);
            } catch (Exception e) {
                log.error("处理处方变更消息失败: topic={}, partition={}, message={}",
                        topic, partition, message, e);
            }
        }

        if (ack != null) {
            ack.acknowledge();
        }
    }

    /**
     * 处理处方变更消息
     */
    private void processPrescriptionChange(String message) {
        CdcMessage cdcMessage = cdcMessageParser.parse(message);
        if (cdcMessage == null) {
            log.warn("解析CDC消息失败: {}", message);
            return;
        }

        log.debug("收到处方变更事件: type={}, table={}",
                cdcMessage.getEventType(), cdcMessage.getSourceTable());

        switch (cdcMessage.getEventType()) {
            case CREATE, UPDATE -> handlePrescriptionUpsert(cdcMessage);
            case DELETE -> handlePrescriptionDelete(cdcMessage);
            default -> log.debug("忽略非变更事件: {}", cdcMessage.getEventType());
        }
    }

    /**
     * 处理处方新增/更新
     */
    private void handlePrescriptionUpsert(CdcMessage cdcMessage) {
        try {
            if (cdcMessage.getAfter() != null) {
                log.info("处理处方新增/更新: table={}", cdcMessage.getSourceTable());

                // 同步处方数据到本地
                // TODO: 实现处方同步逻辑
            }
        } catch (Exception e) {
            log.error("处理处方新增/更新失败", e);
        }
    }

    /**
     * 处理处方删除
     */
    private void handlePrescriptionDelete(CdcMessage cdcMessage) {
        try {
            if (cdcMessage.getBefore() != null) {
                String prescriptionId = cdcMessageParser.extractFieldValue(cdcMessage.getBefore(), "prescription_id");
                if (prescriptionId != null) {
                    log.info("处理处方删除: prescriptionId={}", prescriptionId);
                    // TODO: 实现处方删除逻辑
                }
            }
        } catch (Exception e) {
            log.error("处理处方删除失败", e);
        }
    }
}
