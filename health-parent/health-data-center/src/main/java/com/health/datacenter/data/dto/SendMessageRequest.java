package com.health.datacenter.data.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Send Message Request DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SendMessageRequest {

    /**
     * Conversation ID (null for new conversation)
     */
    private Long conversationId;

    /**
     * Session ID (for grouping messages)
     */
    private String sessionId;

    /**
     * Message content
     */
    private String content;

    /**
     * Message type (text, image, file)
     */
    private String messageType;

    /**
     * Include health context
     */
    private Boolean includeHealthContext;

    /**
     * Health data types to include (vital_signs, lab_results, etc.)
     */
    private String[] healthDataTypes;
}
