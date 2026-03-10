package com.health.usercenter.management.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "对话会话")
public class ChatSession {

    @Schema(description = "会话ID")
    private String sessionId;

    @Schema(description = "会话状态", example = "active", allowableValues = {"active", "confirmed", "executed", "cancelled"})
    private String status;

    @Schema(description = "对话历史")
    private List<ChatMessage> messages;

    @Schema(description = "提取的搜索条件")
    private ChatMessage.ExtractedConditions conditions;

    @Schema(description = "搜索结果（执行后）")
    private Map<String, Object> searchResults;

    @Schema(description = "创建时间")
    private Long createdAt;

    @Schema(description = "更新时间")
    private Long updatedAt;
}

