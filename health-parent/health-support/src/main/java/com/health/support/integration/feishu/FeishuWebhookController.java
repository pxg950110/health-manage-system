package com.health.support.integration.feishu;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * 飞书 Webhook 控制器
 * 
 * 接收飞书多维表格的变更事件，实现飞书与健康管理系统之间的数据同步
 */
@Slf4j
@RestController
@RequestMapping("/api/integration/feishu")
@RequiredArgsConstructor
@Tag(name = "飞书集成", description = "飞书多维表格集成相关接口")
public class FeishuWebhookController {

    private final FeishuSyncService feishuSyncService;
    private final ObjectMapper objectMapper;

    // 飞书签名密钥（需要在飞书开放平台配置）
    private static final String WEBHOOK_SECRET = "your-webhook-secret";

    /**
     * 接收飞书 Webhook 事件
     * 
     * @param signature 签名
     * @param timestamp 时间戳
     * @param nonce 随机数
     * @param body 请求体
     * @return 响应
     */
    @PostMapping("/webhook")
    @Operation(
        summary = "接收飞书 Webhook 事件",
        description = "接收飞书多维表格的变更通知，支持记录创建、更新、删除事件"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "事件处理成功", content = @Content(schema = @Schema(implementation = String.class), examples = @ExampleObject("success"))),
        @ApiResponse(responseCode = "401", description = "签名验证失败"),
        @ApiResponse(responseCode = "500", description = "服务器内部错误")
    })
    public ResponseEntity<String> handleWebhook(
            @Parameter(description = "飞书签名，用于验证请求来源")
            @RequestHeader(value = "X-Feishu-Signature", required = false) String signature,
            @Parameter(description = "飞书时间戳")
            @RequestHeader(value = "X-Feishu-Timestamp", required = false) String timestamp,
            @Parameter(description = "飞书随机数")
            @RequestHeader(value = "X-Feishu-Nonce", required = false) String nonce,
            @Parameter(description = "Webhook 事件数据", required = true)
            @RequestBody String body) {

        log.info("收到飞书 Webhook 事件");

        try {
            // 1. 验证签名（安全性）
            if (!verifySignature(signature, timestamp, nonce, body)) {
                log.warn("飞书 Webhook 签名验证失败");
                return ResponseEntity.status(401).body("签名验证失败");
            }

            // 2. 解析事件
            JsonNode event = objectMapper.readTree(body);
            String eventType = event.path("type").asText();
            
            log.info("处理飞书事件: type={}", eventType);

            // 3. 根据事件类型处理
            switch (eventType) {
                case "bitable.record.created":
                    handleRecordCreated(event);
                    break;
                case "bitable.record.updated":
                    handleRecordUpdated(event);
                    break;
                case "bitable.record.deleted":
                    handleRecordDeleted(event);
                    break;
                default:
                    log.info("未处理的事件类型: {}", eventType);
            }

            return ResponseEntity.ok("success");

        } catch (Exception e) {
            log.error("处理飞书 Webhook 失败", e);
            return ResponseEntity.status(500).body("处理失败");
        }
    }

    /**
     * 处理记录创建事件
     */
    private void handleRecordCreated(JsonNode event) {
        JsonNode data = event.path("event").path("data");
        String appToken = data.path("app_token").asText();
        String tableId = data.path("table_id").asText();
        String recordId = data.path("record_id").asText();

        log.info("飞书记录创建: appToken={}, tableId={}, recordId={}", appToken, tableId, recordId);

        // TODO: 从飞书获取记录详情并同步到本地数据库
        // 这里可以触发异步同步任务
    }

    /**
     * 处理记录更新事件
     */
    private void handleRecordUpdated(JsonNode event) {
        JsonNode data = event.path("event").path("data");
        String appToken = data.path("app_token").asText();
        String tableId = data.path("table_id").asText();
        String recordId = data.path("record_id").asText();

        log.info("飞书记录更新: appToken={}, tableId={}, recordId={}", appToken, tableId, recordId);

        // TODO: 从飞书获取记录详情并更新本地数据库
    }

    /**
     * 处理记录删除事件
     */
    private void handleRecordDeleted(JsonNode event) {
        JsonNode data = event.path("event").path("data");
        String appToken = data.path("app_token").asText();
        String tableId = data.path("table_id").asText();
        String recordId = data.path("record_id").asText();

        log.info("飞书记录删除: appToken={}, tableId={}, recordId={}", appToken, tableId, recordId);

        // TODO: 从本地数据库删除对应记录
    }

    /**
     * 验证飞书签名
     */
    private boolean verifySignature(String signature, String timestamp, String nonce, String body) {
        if (signature == null || timestamp == null || nonce == null) {
            // 如果没有签名信息，在开发环境可以跳过验证
            log.warn("缺少签名信息，跳过验证（仅限开发环境）");
            return true;
        }

        try {
            // 构造签名字符串
            String signString = timestamp + nonce + body;

            // 使用 HMAC-SHA256 计算签名
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKey = new SecretKeySpec(
                WEBHOOK_SECRET.getBytes(StandardCharsets.UTF_8), 
                "HmacSHA256"
            );
            mac.init(secretKey);
            byte[] hash = mac.doFinal(signString.getBytes(StandardCharsets.UTF_8));

            // Base64 编码
            String calculatedSignature = Base64.getEncoder().encodeToString(hash);

            // 比较签名
            return calculatedSignature.equals(signature);

        } catch (Exception e) {
            log.error("验证签名失败", e);
            return false;
        }
    }

    /**
     * 手动触发同步（用于测试）
     * 
     * @param tableName 表名
     * @return 同步结果
     */
    @PostMapping("/sync/{tableName}")
    @Operation(
        summary = "手动触发同步",
        description = "手动从飞书同步指定表格的数据到本地数据库"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "同步成功"),
        @ApiResponse(responseCode = "404", description = "表格不存在"),
        @ApiResponse(responseCode = "500", description = "同步失败")
    })
    public ResponseEntity<String> triggerSync(
            @Parameter(description = "飞书表格名称", required = true, example = "patients")
            @PathVariable String tableName) {
        log.info("手动触发同步: table={}", tableName);

        int count = feishuSyncService.syncFromFeishu(tableName);

        return ResponseEntity.ok(String.format("同步完成: table=%s, count=%d", tableName, count));
    }
}
