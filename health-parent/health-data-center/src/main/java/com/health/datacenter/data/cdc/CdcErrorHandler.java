package com.health.datacenter.data.cdc;

import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.listener.ListenerExecutionFailedException;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageHandler;
import org.springframework.messaging.MessagingException;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * CDC错误处理器
 * 处理解析失败、业务异常等情况
 */
@Slf4j
@Component
public class CdcErrorHandler {

    /**
     * 处理消费异常
     *
     * @param message   失败的消息
     * @param exception 异常
     */
    public void handleConsumerException(Message<?> message, Exception exception) {
        String topic = (String) message.getHeaders().get(KafkaHeaders.RECEIVED_TOPIC);
        Integer partition = (Integer) message.getHeaders().get(KafkaHeaders.RECEIVED_PARTITION);
        Long offset = (Long) message.getHeaders().get(KafkaHeaders.OFFSET);

        log.error("CDC消费异常: topic={}, partition={}, offset={}, payload={}",
                topic, partition, offset, message.getPayload(), exception);

        // 根据异常类型决定处理策略
        if (exception instanceof ListenerExecutionFailedException) {
            handleExecutionFailedException((ListenerExecutionFailedException) exception, message);
        } else if (exception instanceof MessagingException) {
            handleMessagingException((MessagingException) exception, message);
        } else {
            handleGenericException(exception, message);
        }
    }

    /**
     * 处理执行失败异常
     */
    private void handleExecutionFailedException(ListenerExecutionFailedException exception, Message<?> message) {
        Throwable cause = exception.getCause();

        if (cause instanceof IllegalArgumentException) {
            log.warn("消息格式错误，发送到死信队列: {}", cause.getMessage());
            // sendToDeadLetterQueue(message);
        } else if (cause instanceof NullPointerException) {
            log.error("空指针异常，检查消息处理逻辑", cause);
        } else {
            log.error("未知执行失败异常", cause);
        }
    }

    /**
     * 处理消息传递异常
     */
    private void handleMessagingException(MessagingException exception, Message<?> message) {
        log.error("消息传递异常", exception);

        if (exception.getFailedMessage() != null) {
            log.debug("失败消息: {}", exception.getFailedMessage().getPayload());
        }
    }

    /**
     * 处理通用异常
     */
    private void handleGenericException(Exception exception, Message<?> message) {
        log.error("处理CDC消息时发生异常", exception);
    }

    /**
     * 错误处理策略枚举
     */
    public enum ErrorHandlingStrategy {
        /**
         * 重试
         */
        RETRY,

        /**
         * 发送到死信队列
         */
        DEAD_LETTER_QUEUE,

        /**
         * 跳过并记录
         */
        SKIP_AND_LOG,

        /**
         * 停止消费
         */
        STOP_CONSUMPTION
    }

    /**
     * 根据异常类型决定处理策略
     *
     * @param exception 异常
     * @return 处理策略
     */
    public ErrorHandlingStrategy determineHandlingStrategy(Exception exception) {
        if (exception instanceof ListenerExecutionFailedException) {
            Throwable cause = exception.getCause();
            if (cause instanceof IllegalArgumentException) {
                return ErrorHandlingStrategy.DEAD_LETTER_QUEUE;
            }
            return ErrorHandlingStrategy.RETRY;
        }

        if (exception instanceof MessagingException) {
            return ErrorHandlingStrategy.SKIP_AND_LOG;
        }

        return ErrorHandlingStrategy.STOP_CONSUMPTION;
    }
}
