package com.health.datacenter.data.cdc;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * CDC消息解析器
 * 解析Debezium JSON格式的CDC消息
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CdcMessageParser {

    private final ObjectMapper objectMapper;

    /**
     * CDC事件类型
     */
    public enum CdcEventType {
        CREATE, READ, UPDATE, DELETE, TRUNCATE, MESSAGE, UNKNOWN
    }

    /**
     * 解析后的CDC消息
     */
    public static class CdcMessage {
        private CdcEventType eventType;
        private String sourceTable;
        private String operationType;
        private JsonNode before;
        private JsonNode after;
        private JsonNode source;
        private Long timestamp;
        private String transactionId;

        // Getters and Setters
        public CdcEventType getEventType() {
            return eventType;
        }

        public void setEventType(CdcEventType eventType) {
            this.eventType = eventType;
        }

        public String getSourceTable() {
            return sourceTable;
        }

        public void setSourceTable(String sourceTable) {
            this.sourceTable = sourceTable;
        }

        public String getOperationType() {
            return operationType;
        }

        public void setOperationType(String operationType) {
            this.operationType = operationType;
        }

        public JsonNode getBefore() {
            return before;
        }

        public void setBefore(JsonNode before) {
            this.before = before;
        }

        public JsonNode getAfter() {
            return after;
        }

        public void setAfter(JsonNode after) {
            this.after = after;
        }

        public JsonNode getSource() {
            return source;
        }

        public void setSource(JsonNode source) {
            this.source = source;
        }

        public Long getTimestamp() {
            return timestamp;
        }

        public void setTimestamp(Long timestamp) {
            this.timestamp = timestamp;
        }

        public String getTransactionId() {
            return transactionId;
        }

        public void setTransactionId(String transactionId) {
            this.transactionId = transactionId;
        }
    }

    /**
     * 解析CDC消息
     *
     * @param message Kafka消息
     * @return 解析后的CDC消息
     */
    public CdcMessage parse(String message) {
        if (message == null || message.isEmpty()) {
            log.warn("CDC消息为空");
            return null;
        }

        try {
            JsonNode root = objectMapper.readTree(message);
            CdcMessage cdcMessage = new CdcMessage();

            // 解析schema和payload（Debezium格式）
            if (root.has("schema")) {
                return parseDebeziumFormat(root);
            } else if (root.has("payload")) {
                return parseSpringCloudFormat(root);
            } else {
                // 简化格式
                return parseSimpleFormat(root);
            }

        } catch (Exception e) {
            log.error("解析CDC消息失败: {}", message, e);
            return null;
        }
    }

    /**
     * 解析Debezium格式消息
     */
    private CdcMessage parseDebeziumFormat(JsonNode root) {
        JsonNode payload = root.get("payload");
        CdcMessage cdcMessage = new CdcMessage();

        // 操作类型
        if (payload.has("op")) {
            String op = payload.get("op").asText();
            cdcMessage.setOperationType(op);
            cdcMessage.setEventType(mapOperationType(op));
        }

        // 源信息
        if (payload.has("source")) {
            JsonNode source = payload.get("source");
            cdcMessage.setSource(source);

            if (source.has("table")) {
                cdcMessage.setSourceTable(source.get("table").asText());
            }

            if (source.has("ts_ms")) {
                cdcMessage.setTimestamp(source.get("ts_ms").asLong());
            }

            if (source.has("txId")) {
                cdcMessage.setTransactionId(source.get("txId").asText());
            }
        }

        // 变更前数据
        if (payload.has("before")) {
            JsonNode before = payload.get("before");
            if (!before.isNull()) {
                cdcMessage.setBefore(before);
            }
        }

        // 变更后数据
        if (payload.has("after")) {
            JsonNode after = payload.get("after");
            if (!after.isNull()) {
                cdcMessage.setAfter(after);
            }
        }

        return cdcMessage;
    }

    /**
     * 解析Spring Cloud Data Flow格式消息
     */
    private CdcMessage parseSpringCloudFormat(JsonNode root) {
        JsonNode payload = root.get("payload");
        return parseSimpleFormat(payload);
    }

    /**
     * 解析简化格式消息
     */
    private CdcMessage parseSimpleFormat(JsonNode root) {
        CdcMessage cdcMessage = new CdcMessage();

        // 操作类型
        if (root.has("op_type")) {
            String opType = root.get("op_type").asText();
            cdcMessage.setOperationType(opType);
            cdcMessage.setEventType(mapOperationType(opType));
        }

        // 表名
        if (root.has("table")) {
            cdcMessage.setSourceTable(root.get("table").asText());
        }

        // 时间戳
        if (root.has("timestamp")) {
            cdcMessage.setTimestamp(root.get("timestamp").asLong());
        }

        // 数据
        if (root.has("before")) {
            cdcMessage.setBefore(root.get("before"));
        }

        if (root.has("after")) {
            cdcMessage.setAfter(root.get("after"));
        }

        if (root.has("data")) {
            cdcMessage.setAfter(root.get("data"));
        }

        return cdcMessage;
    }

    /**
     * 映射操作类型到事件类型
     */
    private CdcEventType mapOperationType(String op) {
        return switch (op.toUpperCase()) {
            case "c", "create" -> CdcEventType.CREATE;
            case "r", "read" -> CdcEventType.READ;
            case "u", "update" -> CdcEventType.UPDATE;
            case "d", "delete" -> CdcEventType.DELETE;
            case "t", "truncate" -> CdcEventType.TRUNCATE;
            case "m", "message" -> CdcEventType.MESSAGE;
            default -> CdcEventType.UNKNOWN;
        };
    }

    /**
     * 判断是否为增量数据事件
     */
    public boolean isIncrementalEvent(CdcMessage message) {
        if (message == null) {
            return false;
        }
        return message.getEventType() == CdcEventType.CREATE
                || message.getEventType() == CdcEventType.UPDATE
                || message.getEventType() == CdcEventType.DELETE;
    }

    /**
     * 从after节点提取字段值
     */
    public String extractFieldValue(JsonNode data, String fieldName) {
        if (data == null || !data.has(fieldName)) {
            return null;
        }
        JsonNode field = data.get(fieldName);
        if (field.isNull()) {
            return null;
        }
        return field.asText();
    }

    /**
     * 从after节点提取整数字段值
     */
    public Integer extractIntField(JsonNode data, String fieldName) {
        if (data == null || !data.has(fieldName)) {
            return null;
        }
        JsonNode field = data.get(fieldName);
        if (field.isNull()) {
            return null;
        }
        return field.asInt();
    }
}
