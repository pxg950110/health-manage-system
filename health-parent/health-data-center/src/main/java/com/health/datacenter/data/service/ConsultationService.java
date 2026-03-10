package com.health.datacenter.data.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.common.context.UserContext;
import com.health.common.dto.PageResult;
import com.health.common.exception.BusinessException;
import com.health.datacenter.data.dto.*;
import com.health.datacenter.data.entity.ConsultationConversation;
import com.health.datacenter.data.entity.ConsultationMessage;
import com.health.datacenter.data.entity.HealthRecord;
import com.health.datacenter.data.feign.AIClient;
import com.health.datacenter.data.repository.ConsultationConversationRepository;
import com.health.datacenter.data.repository.ConsultationMessageRepository;
import com.health.datacenter.data.repository.HealthRecordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ConsultationService {

    private final ConsultationConversationRepository conversationRepository;
    private final ConsultationMessageRepository messageRepository;
    private final HealthRecordRepository healthRecordRepository;
    private final AIClient aiClient;
    private final ObjectMapper objectMapper;

    @Transactional
    public ConsultationMessageDTO sendMessage(SendMessageRequest request) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("User not logged in");
        }

        ConsultationConversation conversation;
        if (request.getConversationId() != null) {
            conversation = conversationRepository.findById(request.getConversationId())
                    .orElseThrow(() -> new BusinessException("Conversation not found"));
            if (!conversation.getUserId().equals(userId)) {
                throw new BusinessException("Conversation not found");
            }
        } else {
            conversation = createConversation(userId, request.getSessionId(), request.getContent());
        }

        ConsultationMessage userMessage = new ConsultationMessage();
        userMessage.setConversationId(conversation.getId());
        userMessage.setSender("user");
        userMessage.setContent(request.getContent());
        userMessage.setMessageType(request.getMessageType() != null ? request.getMessageType() : "text");
        userMessage.setCreatedAt(LocalDateTime.now());
        messageRepository.save(userMessage);

        String context = buildConsultationContext(userId, request);

        // 构建请求参数
        Map<String, String> chatRequest = new HashMap<>();
        chatRequest.put("context", context);
        chatRequest.put("message", request.getContent());

        String aiResponse = aiClient.chat(chatRequest);

        ConsultationMessage aiMessage = new ConsultationMessage();
        aiMessage.setConversationId(conversation.getId());
        aiMessage.setSender("ai");
        aiMessage.setContent(aiResponse);
        aiMessage.setMessageType("text");
        aiMessage.setAiModel("gpt-4");
        aiMessage.setCreatedAt(LocalDateTime.now());
        messageRepository.save(aiMessage);

        conversation.setUpdatedAt(LocalDateTime.now());
        conversationRepository.save(conversation);

        log.info("Message sent in consultation: conversationId={}, userId={}", conversation.getId(), userId);

        return convertToDTO(aiMessage);
    }

    public ConsultationConversationDTO getConversation(Long conversationId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("User not logged in");
        }

        ConsultationConversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new BusinessException("Conversation not found"));
        if (!conversation.getUserId().equals(userId)) {
            throw new BusinessException("Conversation not found");
        }

        return convertToDTO(conversation);
    }

    public PageResult<ConsultationConversationDTO> getConversations(Integer current, Integer size) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("User not logged in");
        }

        PageRequest pageRequest = PageRequest.of(current - 1, size, Sort.by(Sort.Direction.DESC, "updatedAt"));
        Page<ConsultationConversation> resultPage = conversationRepository.findByUserId(userId, pageRequest);

        return resultPage.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.collectingAndThen(
                        Collectors.toList(),
                        list -> PageResult.of(resultPage.getNumber() + 1, resultPage.getSize(),
                                resultPage.getTotalElements(), list)
                ));
    }

    @Transactional
    public void closeConversation(Long conversationId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("User not logged in");
        }

        ConsultationConversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new BusinessException("Conversation not found"));
        if (!conversation.getUserId().equals(userId)) {
            throw new BusinessException("Conversation not found");
        }

        conversation.setStatus("closed");
        conversation.setClosedAt(LocalDateTime.now());
        conversationRepository.save(conversation);

        log.info("Conversation closed: conversationId={}, userId={}", conversationId, userId);
    }

    @Transactional
    public void submitFeedback(Long messageId, Integer rating, String comment) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("User not logged in");
        }

        ConsultationMessage message = messageRepository.findById(messageId)
                .orElseThrow(() -> new BusinessException("Message not found"));

        ConsultationConversation conversation = conversationRepository.findById(message.getConversationId())
                .orElseThrow(() -> new BusinessException("Conversation not found"));
        if (!conversation.getUserId().equals(userId)) {
            throw new BusinessException("Access denied");
        }

        message.setHasFeedback(true);
        message.setFeedbackRating(rating);
        message.setFeedbackComment(comment);
        messageRepository.save(message);

        log.info("Feedback submitted: messageId={}, rating={}", messageId, rating);
    }

    private ConsultationConversation createConversation(Long userId, String sessionId, String firstMessage) {
        ConsultationConversation conversation = new ConsultationConversation();
        conversation.setUserId(userId);
        conversation.setSessionId(sessionId != null ? sessionId : UUID.randomUUID().toString());
        conversation.setTitle(generateTitle(firstMessage));
        conversation.setStatus("active");
        conversation.setMainTopic(extractTopic(firstMessage));
        conversation.setCreatedAt(LocalDateTime.now());
        conversation.setUpdatedAt(LocalDateTime.now());

        conversationRepository.save(conversation);
        log.info("New conversation created: conversationId={}, userId={}", conversation.getId(), userId);

        return conversation;
    }

    
    private String buildConsultationContext(Long userId, SendMessageRequest request) {
        StringBuilder context = new StringBuilder();
        context.append("You are a helpful health AI assistant. ");

        if (request.getIncludeHealthContext() != null && request.getIncludeHealthContext()) {
            context.append("User health context:\n");

            if (request.getHealthDataTypes() != null) {
                for (String dataType : request.getHealthDataTypes()) {
                    context.append(fetchHealthContext(userId, dataType));
                }
            }
        }

        return context.toString();
    }

    private String fetchHealthContext(Long userId, String recordType) {
        try {
            PageRequest pageRequest = PageRequest.of(0, 5, Sort.by(Sort.Direction.DESC, "recordDate"));
            Page<HealthRecord> recordsPage = healthRecordRepository.findByPatientIdAndRecordType(userId, recordType, pageRequest);

            if (recordsPage.isEmpty()) {
                return recordType + ": No recent data\n";
            }

            StringBuilder sb = new StringBuilder();
            sb.append(recordType).append(":\n");
            for (HealthRecord record : recordsPage.getContent()) {
                sb.append("  - ").append(record.getRecordDate())
                        .append(": ").append(record.getContent()).append("\n");
            }

            return sb.toString();
        } catch (Exception e) {
            log.warn("Failed to fetch health context for type: {}", recordType, e);
            return recordType + ": Error loading data\n";
        }
    }

    private String generateTitle(String message) {
        if (message == null || message.length() < 20) {
            return "New Consultation";
        }
        return message.substring(0, Math.min(50, message.length())) + "...";
    }

    private String extractTopic(String message) {
        if (message == null) {
            return "General";
        }

        String lowerMessage = message.toLowerCase();
        if (lowerMessage.contains("pain") || lowerMessage.contains("hurt")) {
            return "Pain";
        } else if (lowerMessage.contains("fever") || lowerMessage.contains("temperature")) {
            return "Fever";
        } else if (lowerMessage.contains("headache")) {
            return "Headache";
        } else if (lowerMessage.contains("stomach")) {
            return "Digestive";
        } else if (lowerMessage.contains("sleep")) {
            return "Sleep";
        } else if (lowerMessage.contains("exercise") || lowerMessage.contains("workout")) {
            return "Exercise";
        }

        return "General";
    }

    private ConsultationConversationDTO convertToDTO(ConsultationConversation entity) {
        ConsultationConversationDTO dto = new ConsultationConversationDTO();
        BeanUtils.copyProperties(entity, dto);

        List<ConsultationMessage> messages = messageRepository.findByConversationId(entity.getId());
        dto.setMessageCount(messages.size());

        List<ConsultationMessage> lastMessages = messageRepository.findByConversationIdOrderByCreatedAtDesc(entity.getId(), PageRequest.of(0, 1));
        if (!lastMessages.isEmpty()) {
            String preview = lastMessages.get(0).getContent();
            dto.setLastMessagePreview(preview != null && preview.length() > 50
                    ? preview.substring(0, 50) + "..." : preview);
        }

        return dto;
    }

    private ConsultationMessageDTO convertToDTO(ConsultationMessage entity) {
        ConsultationMessageDTO dto = new ConsultationMessageDTO();
        BeanUtils.copyProperties(entity, dto);
        return dto;
    }
}
