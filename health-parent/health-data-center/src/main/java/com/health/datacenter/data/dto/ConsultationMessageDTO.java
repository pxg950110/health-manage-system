package com.health.datacenter.data.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Consultation Message DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConsultationMessageDTO {

    /**
     * Message ID
     */
    private Long id;

    /**
     * Conversation ID
     */
    private Long conversationId;

    /**
     * Sender
     */
    private String sender;

    /**
     * Content
     */
    private String content;

    /**
     * Message type
     */
    private String messageType;

    /**
     * Created at
     */
    private LocalDateTime createdAt;

    /**
     * Feedback rating
     */
    private Integer feedbackRating;
}
