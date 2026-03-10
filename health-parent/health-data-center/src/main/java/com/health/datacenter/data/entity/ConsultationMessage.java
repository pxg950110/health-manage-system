package com.health.datacenter.data.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "health_consultation_messages")
public class ConsultationMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long conversationId;

    private String sender;

    private String content;

    private String messageType;

    private String contextData;

    private String aiModel;

    private Integer tokensUsed;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    private Boolean hasFeedback;

    private Integer feedbackRating;

    private String feedbackComment;
}
