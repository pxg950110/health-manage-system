package com.health.datacenter.alert.consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.datacenter.alert.dto.HealthDataMessage;
import com.health.datacenter.alert.processor.AlertProcessor;
import com.health.datacenter.alert.entity.Alert;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 健康数据Kafka消费者
 */
@Component
@RequiredArgsConstructor
public class HealthDataConsumer {
    private static final Logger log = LoggerFactory.getLogger(HealthDataConsumer.class);

    private final ObjectMapper objectMapper;
    private final AlertProcessor alertProcessor;

    @KafkaListener(
            topics = "${kafka.topic.health-data:health-data}",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consumeHealthData(List<ConsumerRecord<String, String>> records) {
        for (ConsumerRecord<String, String> record : records) {
            try {
                String message = record.value();
                log.debug("收到健康数据消息: partition={}, offset={}, message={}",
                        record.partition(), record.offset(), message);

                // 解析消息
                HealthDataMessage healthData = objectMapper.readValue(message, HealthDataMessage.class);

                // 处理预警
                alertProcessor.processHealthData(healthData);

            } catch (Exception e) {
                log.error("处理健康数据消息失败: offset={}", record.offset(), e);
            }
        }
    }
}
