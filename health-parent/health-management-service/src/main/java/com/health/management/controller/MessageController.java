package com.health.management.controller;

import com.health.common.dto.Result;
import com.health.common.service.MessagePushService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 消息推送Controller
 */
@Slf4j
@RestController
@RequestMapping("/api/message")
@Tag(name = "消息推送", description = "消息推送接口")
public class MessageController {

    @Autowired
    private MessagePushService messagePushService;

    @PostMapping("/send")
    @Operation(summary = "发送消息")
    public Result<Void> sendMessage(
            @RequestParam String userId,
            @RequestParam String title,
            @RequestParam String content) {
        
        messagePushService.sendSystemNotification(userId, title, content);
        return Result.success();
    }

    @PostMapping("/batch-send")
    @Operation(summary = "批量发送消息")
    public Result<Void> batchSendMessage(
            @RequestBody String[] userIds,
            @RequestParam String title,
            @RequestParam String content) {
        
        messagePushService.batchSend(userIds, title, content);
        return Result.success();
    }

    @PostMapping("/followup-reminder")
    @Operation(summary = "发送随访提醒")
    public Result<Void> sendFollowUpReminder(
            @RequestParam String userId,
            @RequestParam String message) {
        
        messagePushService.sendFollowUpReminder(userId, message);
        return Result.success();
    }

    @PostMapping("/health-reminder")
    @Operation(summary = "发送健康提醒")
    public Result<Void> sendHealthReminder(
            @RequestParam String userId,
            @RequestParam String type,
            @RequestParam String message) {
        
        messagePushService.sendHealthReminder(userId, type, message);
        return Result.success();
    }

    @GetMapping("/history")
    @Operation(summary = "获取消息历史")
    public Result<?> getMessageHistory(
            @RequestParam String userId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        
        // TODO: 实现消息历史查询
        return Result.success(null);
    }

    @PutMapping("/read/{id}")
    @Operation(summary = "标记消息已读")
    public Result<Void> markAsRead(@PathVariable Long id) {
        // TODO: 实现已读标记
        return Result.success();
    }

    @GetMapping("/unread-count")
    @Operation(summary = "获取未读消息数量")
    public Result<Integer> getUnreadCount(@RequestParam String userId) {
        // TODO: 实现未读数量查询
        return Result.success(0);
    }
}
