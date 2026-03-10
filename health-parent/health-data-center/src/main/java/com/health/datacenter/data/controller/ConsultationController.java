package com.health.datacenter.data.controller;

import com.health.common.dto.PageResult;
import com.health.common.dto.Result;
import com.health.datacenter.data.dto.*;
import com.health.datacenter.data.service.ConsultationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * AI Health Consultation Controller
 */
@Tag(name = "AI Health Consultation", description = "AI-powered health consultation API")
@RestController
@RequestMapping("/api/consultations")
@RequiredArgsConstructor
@Validated
public class ConsultationController {

    private final ConsultationService consultationService;

    @Operation(summary = "Send message and get AI response")
    @PostMapping("/message")
    public Result<ConsultationMessageDTO> sendMessage(@Valid @RequestBody SendMessageRequest request) {
        ConsultationMessageDTO response = consultationService.sendMessage(request);
        return Result.success(response);
    }

    @Operation(summary = "Get conversation with messages")
    @GetMapping("/{conversationId}")
    public Result<ConsultationConversationDTO> getConversation(@PathVariable Long conversationId) {
        ConsultationConversationDTO conversation = consultationService.getConversation(conversationId);
        return Result.success(conversation);
    }

    @Operation(summary = "Get user conversations (paginated)")
    @GetMapping
    public Result<PageResult<ConsultationConversationDTO>> getConversations(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {
        PageResult<ConsultationConversationDTO> result = consultationService.getConversations(current, size);
        return Result.success(result);
    }

    @Operation(summary = "Close conversation")
    @PostMapping("/{conversationId}/close")
    public Result<Void> closeConversation(@PathVariable Long conversationId) {
        consultationService.closeConversation(conversationId);
        return Result.success();
    }

    @Operation(summary = "Submit feedback for message")
    @PostMapping("/messages/{messageId}/feedback")
    public Result<Void> submitFeedback(
            @PathVariable Long messageId,
            @RequestParam Integer rating,
            @RequestParam(required = false) String comment) {
        consultationService.submitFeedback(messageId, rating, comment);
        return Result.success();
    }
}

