#!/bin/bash
# ============================================================================
# Kafka 主题初始化脚本
# Kafka Topics Initialization Script
# ============================================================================

set -e

KAFKA_BROKER=${KAFKA_BROKER:-"kafka:29092"}

echo "=========================================="
echo "Kafka Topics Initialization"
echo "=========================================="
echo "Broker: $KAFKA_BROKER"
echo ""

# 等待 Kafka 就绪
echo "Waiting for Kafka to be ready..."
timeout=60
while ! kafka-broker-api-versions --bootstrap-server $KAFKA_BROKER &>/dev/null; do
    timeout=$((timeout - 1))
    if [ $timeout -le 0 ]; then
        echo "Error: Kafka broker not ready after 60 seconds"
        exit 1
    fi
    echo -n "."
    sleep 1
done
echo ""
echo "Kafka is ready!"
echo ""

# 定义主题配置
declare -A TOPICS=(
    ["health-data"]="6:1"         # 健康数据 - 6分区，1副本
    ["alert-events"]="3:1"        # 预警事件 - 3分区，1副本
    ["cdr-sync-events"]="3:1"     # CDR同步事件 - 3分区，1副本
    ["medication-reminders"]="1:1" # 用药提醒 - 1分区，1副本
    ["follow-up-tasks"]="1:1"     # 随访任务 - 1分区，1副本
)

# 创建主题
echo "Creating topics..."
for topic in "${!TOPICS[@]}"; do
    IFS=':' read -r partitions replication <<< "${TOPICS[$topic]}"
    echo "Creating topic: $topic (partitions=$partitions, replication=$replication)"

    kafka-topics --create \
        --if-not-exists \
        --bootstrap-server $KAFKA_BROKER \
        --topic $topic \
        --partitions $partitions \
        --replication-factor $replication \
        --config retention.ms=604800000 \
        --config max.message.bytes=10485760 \
        --config compression.type=snappy

    if [ $? -eq 0 ]; then
        echo "  [OK] Topic '$topic' created successfully"
    else
        echo "  [ERROR] Failed to create topic '$topic'"
    fi
done

echo ""
echo "=========================================="
echo "List of all topics:"
echo "=========================================="
kafka-topics --list --bootstrap-server $KAFKA_BROKER

echo ""
echo "=========================================="
echo "Topic Details:"
echo "=========================================="
for topic in "${!TOPICS[@]}"; do
    echo ""
    echo "Topic: $topic"
    kafka-topics --describe --bootstrap-server $KAFKA_BROKER --topic $topic
done

echo ""
echo "=========================================="
echo "Initialization completed!"
echo "=========================================="
