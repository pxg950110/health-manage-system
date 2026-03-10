package com.health.datacenter.data.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Consultation Conversation DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConsultationConversationDTO {

    /**
     * Conversation ID
     */
    private Long id;

    /**
     * Session ID
     */
    private String sessionId;

    /**
     * Title
     */
    private String title;

    /**
     * Status
     */
    private String status;

    /**
     * Main topic
     */
    private String mainTopic;

    /**
     * Message count
     */
    private Integer messageCount;

    /**
     * Last message preview
     */
    private String lastMessagePreview;

    /**
     * Created at
     */
    private LocalDateTime createdAt;

    /**
     * Updated at
     */
    private LocalDateTime updatedAt;

    /**
     * Messages
     */
    private List<ConsultationMessageDTO> messages;
}
