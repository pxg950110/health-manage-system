package com.health.datacenter.data.cdc;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * CDC监控指标
 * 暴露消费者lag、处理速度等指标
 */
@Slf4j
@Component
@ConditionalOnBean(MeterRegistry.class)
public class CdcMetrics {

    private final MeterRegistry meterRegistry;

    public CdcMetrics(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
    }

    // 消息处理计数器
    private final ConcurrentMap<String, Counter> messageCounters = new ConcurrentHashMap<>();

    // 消息处理失败计数器
    private final ConcurrentMap<String, Counter> errorCounters = new ConcurrentHashMap<>();

    // 消息处理计时器
    private final ConcurrentMap<String, Timer> processingTimers = new ConcurrentHashMap<>();

    // 当前处理中的消息数
    private final ConcurrentMap<String, AtomicLong> processingCounts = new ConcurrentHashMap<>();

    // 消费延迟（毫秒）
    private final ConcurrentMap<String, AtomicLong> consumerLags = new ConcurrentHashMap<>();

    /**
     * 记录消息处理成功
     *
     * @param topic     Topic名称
     * @param partition 分区
     */
    public void recordMessageProcessed(String topic, int partition) {
        String key = buildKey(topic, partition);
        Counter counter = messageCounters.computeIfAbsent(key,
                k -> Counter.builder("cdc.message.processed")
                        .tag("topic", topic)
                        .tag("partition", String.valueOf(partition))
                        .register(meterRegistry));
        counter.increment();
    }

    /**
     * 记录消息处理失败
     *
     * @param topic     Topic名称
     * @param partition 分区
     */
    public void recordMessageError(String topic, int partition) {
        String key = buildKey(topic, partition);
        Counter counter = errorCounters.computeIfAbsent(key,
                k -> Counter.builder("cdc.message.error")
                        .tag("topic", topic)
                        .tag("partition", String.valueOf(partition))
                        .register(meterRegistry));
        counter.increment();
    }

    /**
     * 记录消息处理时间
     *
     * @param topic     Topic名称
     * @param partition 分区
     * @param millis    处理耗时（毫秒）
     */
    public void recordProcessingTime(String topic, int partition, long millis) {
        String key = buildKey(topic, partition);
        Timer timer = processingTimers.computeIfAbsent(key,
                k -> Timer.builder("cdc.message.processing.time")
                        .tag("topic", topic)
                        .tag("partition", String.valueOf(partition))
                        .register(meterRegistry));
        timer.record(java.time.Duration.ofMillis(millis));
    }

    /**
     * 增加处理中的消息数
     *
     * @param topic     Topic名称
     * @param partition 分区
     */
    public void incrementProcessingCount(String topic, int partition) {
        String key = buildKey(topic, partition);
        AtomicLong count = processingCounts.computeIfAbsent(key,
                k -> new AtomicLong(0));
        count.incrementAndGet();
    }

    /**
     * 减少处理中的消息数
     *
     * @param topic     Topic名称
     * @param partition 分区
     */
    public void decrementProcessingCount(String topic, int partition) {
        String key = buildKey(topic, partition);
        AtomicLong count = processingCounts.get(key);
        if (count != null) {
            count.decrementAndGet();
        }
    }

    /**
     * 获取处理中的消息数
     *
     * @param topic     Topic名称
     * @param partition 分区
     * @return 处理中的消息数
     */
    public long getProcessingCount(String topic, int partition) {
        String key = buildKey(topic, partition);
        AtomicLong count = processingCounts.get(key);
        return count != null ? count.get() : 0;
    }

    /**
     * 更新消费者延迟
     *
     * @param topic     Topic名称
     * @param partition 分区
     * @param lag       延迟（消息数）
     */
    public void updateConsumerLag(String topic, int partition, long lag) {
        String key = buildKey(topic, partition);
        AtomicLong lagValue = consumerLags.computeIfAbsent(key,
                k -> {
                    AtomicLong value = new AtomicLong(0);
                    Gauge.builder("cdc.consumer.lag", value, AtomicLong::get)
                            .tag("topic", topic)
                            .tag("partition", String.valueOf(partition))
                            .register(meterRegistry);
                    return value;
                });
        lagValue.set(lag);
    }

    /**
     * 记录同步事件
     *
     * @param dataType 数据类型
     * @param syncType 同步类型
     * @param status   状态
     * @param count    数量
     */
    public void recordSyncEvent(String dataType, String syncType, String status, int count) {
        Counter.builder("cdc.sync.event")
                .tag("data_type", dataType)
                .tag("sync_type", syncType)
                .tag("status", status)
                .register(meterRegistry)
                .increment(count);
    }

    /**
     * 获取处理成功率
     *
     * @param topic     Topic名称
     * @param partition 分区
     * @return 成功率（百分比）
     */
    public double getSuccessRate(String topic, int partition) {
        String key = buildKey(topic, partition);
        Counter successCounter = messageCounters.get(key);
        Counter errorCounter = errorCounters.get(key);

        double success = successCounter != null ? successCounter.count() : 0;
        double error = errorCounter != null ? errorCounter.count() : 0;
        double total = success + error;

        return total > 0 ? (success / total) * 100 : 100;
    }

    /**
     * 构建指标键
     */
    private String buildKey(String topic, int partition) {
        return topic + "-" + partition;
    }
}
