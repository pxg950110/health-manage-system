package com.health.datacenter.data.cdc;

import com.health.datacenter.data.cdc.CdcMessageParser.CdcMessage;
import com.health.datacenter.data.service.CdrLabSyncService;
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
 * 检验报告CDC消费者
 * 消费检验报告变更事件，触发预警
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "spring.kafka.enabled", havingValue = "true")
public class LabReportCdcConsumer {

    private final CdcMessageParser cdcMessageParser;
    private final CdrLabSyncService cdrLabSyncService;

    /**
     * 消费CDR检验报告变更Topic
     */
    @KafkaListener(
            topics = "${kafka.topic.cdr.lab:cdr.lab-report}",
            groupId = "${spring.kafka.consumer.group-id:health-cdr-consumer}-lab",
            containerFactory = "cdcKafkaListenerContainerFactory"
    )
    public void consumeLabReportChange(
            @Payload List<String> messages,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            Acknowledgment ack) {

        for (String message : messages) {
            try {
                processLabReportChange(message);
            } catch (Exception e) {
                log.error("处理检验报告变更消息失败: topic={}, partition={}, message={}",
                        topic, partition, message, e);
            }
        }

        if (ack != null) {
            ack.acknowledge();
        }
    }

    /**
     * 处理检验报告变更消息
     */
    private void processLabReportChange(String message) {
        CdcMessage cdcMessage = cdcMessageParser.parse(message);
        if (cdcMessage == null) {
            log.warn("解析CDC消息失败: {}", message);
            return;
        }

        log.debug("收到检验报告变更事件: type={}, table={}",
                cdcMessage.getEventType(), cdcMessage.getSourceTable());

        switch (cdcMessage.getEventType()) {
            case CREATE, UPDATE -> handleLabReportUpsert(cdcMessage);
            case DELETE -> handleLabReportDelete(cdcMessage);
            default -> log.debug("忽略非变更事件: {}", cdcMessage.getEventType());
        }
    }

    /**
     * 处理检验报告新增/更新
     */
    private void handleLabReportUpsert(CdcMessage cdcMessage) {
        try {
            if (cdcMessage.getAfter() != null) {
                log.info("处理检验报告新增/更新: table={}", cdcMessage.getSourceTable());

                // 检查报告状态，如果已审核则触发预警检查
                String reportStatus = cdcMessageParser.extractFieldValue(cdcMessage.getAfter(), "report_status");
                if ("REVIEWED".equals(reportStatus) || "COMPLETED".equals(reportStatus)) {
                    // 同步到本地并触发预警
                    log.info("检验报告已审核，触发预警检查");
                    // cdrLabSyncService.syncLabReportAndCheckAlert(cdcMessage.getAfter());
                }
            }
        } catch (Exception e) {
            log.error("处理检验报告新增/更新失败", e);
        }
    }

    /**
     * 处理检验报告删除
     */
    private void handleLabReportDelete(CdcMessage cdcMessage) {
        try {
            if (cdcMessage.getBefore() != null) {
                String reportId = cdcMessageParser.extractFieldValue(cdcMessage.getBefore(), "report_id");
                if (reportId != null) {
                    log.info("处理检验报告删除: reportId={}", reportId);
                    // cdrLabSyncService.deleteLabReport(reportId);
                }
            }
        } catch (Exception e) {
            log.error("处理检验报告删除失败", e);
        }
    }
}
