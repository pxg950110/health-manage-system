package com.health.datacenter.data.cdc;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 死信队列处理器
 * 处理消费失败的消息
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DeadLetterQueueHandler {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Value("${kafka.topic.dlt:cdr.dlt}")
    private String deadLetterTopic;

    /**
     * 发送消息到死信队列
     *
     * @param originalTopic 原始Topic
     * @param message       失败的消息
     * @param exception     异常信息
     */
    public void sendToDeadLetterQueue(String originalTopic, String message, Exception exception) {
        try {
            Map<String, Object> dltMessage = new HashMap<>();
            dltMessage.put("originalTopic", originalTopic);
            dltMessage.put("originalMessage", message);
            dltMessage.put("errorMessage", exception.getMessage());
            dltMessage.put("exceptionClass", exception.getClass().getSimpleName());
            dltMessage.put("timestamp", LocalDateTime.now().toString());

            String dltPayload = objectMapper.writeValueAsString(dltMessage);

            kafkaTemplate.send(deadLetterTopic, originalTopic, dltPayload)
                    .whenComplete((result, ex) -> {
                        if (ex != null) {
                            log.error("发送死信消息失败: topic={}", deadLetterTopic, ex);
                        } else {
                            log.info("发送死信消息成功: topic={}, offset={}",
                                    result.getRecordMetadata().topic(),
                                    result.getRecordMetadata().offset());
                        }
                    });

        } catch (Exception e) {
            log.error("构造死信消息失败", e);
        }
    }

    /**
     * 发送解析失败的消息到死信队列
     *
     * @param originalTopic 原始Topic
     * @param message       失败的消息
     * @param parseError    解析错误
     */
    public void sendParseErrorToDlt(String originalTopic, String message, String parseError) {
        try {
            Map<String, Object> dltMessage = new HashMap<>();
            dltMessage.put("originalTopic", originalTopic);
            dltMessage.put("originalMessage", message);
            dltMessage.put("errorMessage", "Parse error: " + parseError);
            dltMessage.put("exceptionClass", "ParseException");
            dltMessage.put("timestamp", LocalDateTime.now().toString());
            dltMessage.put("errorType", "PARSE_ERROR");

            String dltPayload = objectMapper.writeValueAsString(dltMessage);

            kafkaTemplate.send(deadLetterTopic, originalTopic, dltPayload);

            log.warn("发送解析失败消息到死信队列: topic={}", deadLetterTopic);

        } catch (Exception e) {
            log.error("构造死信消息失败", e);
        }
    }

    /**
     * 发送业务异常的消息到死信队列
     *
     * @param originalTopic 原始Topic
     * @param message       失败的消息
     * @param businessError 业务错误
     */
    public void sendBusinessErrorToDlt(String originalTopic, String message, String businessError) {
        try {
            Map<String, Object> dltMessage = new HashMap<>();
            dltMessage.put("originalTopic", originalTopic);
            dltMessage.put("originalMessage", message);
            dltMessage.put("errorMessage", "Business error: " + businessError);
            dltMessage.put("exceptionClass", "BusinessException");
            dltMessage.put("timestamp", LocalDateTime.now().toString());
            dltMessage.put("errorType", "BUSINESS_ERROR");

            String dltPayload = objectMapper.writeValueAsString(dltMessage);

            kafkaTemplate.send(deadLetterTopic, originalTopic, dltPayload);

            log.warn("发送业务异常消息到死信队列: topic={}", deadLetterTopic);

        } catch (Exception e) {
            log.error("构造死信消息失败", e);
        }
    }
}
