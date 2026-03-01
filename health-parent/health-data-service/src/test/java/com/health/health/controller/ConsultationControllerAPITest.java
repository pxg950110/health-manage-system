package com.health.health.controller;

import com.health.health.config.TestConfig;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.common.dto.PageResult;
import com.health.health.dto.*;
import com.health.health.service.ConsultationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * AI健康咨询控制器API测试
 */
@WebMvcTest(controllers = ConsultationController.class,
    excludeAutoConfiguration = {
        org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration.class,
        org.springframework.boot.autoconfigure.data.jpa.JpaRepositoriesAutoConfiguration.class,
        org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration.class
    })
@ContextConfiguration(classes = TestConfig.class)
@ActiveProfiles("test")
@TestPropertySource(properties = {
    "spring.cloud.nacos.config.import-check.enabled=false",
    "spring.cloud.nacos.discovery.enabled=false",
    "spring.cloud.nacos.config.enabled=false",
    "spring.cloud.openfeign.enabled=false"
})
@DisplayName("AI健康咨询控制器测试")
class ConsultationControllerAPITest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ConsultationService consultationService;

    private ConsultationMessageDTO mockMessage;
    private ConsultationConversationDTO mockConversation;

    @BeforeEach
    void setUp() {
        mockMessage = new ConsultationMessageDTO();
        mockMessage.setId(1L);
        mockMessage.setConversationId(100L);
        mockMessage.setSender("assistant");
        mockMessage.setContent("您好，请问有什么可以帮助您的？");
        mockMessage.setCreatedAt(LocalDateTime.now());

        mockConversation = new ConsultationConversationDTO();
        mockConversation.setId(100L);
        mockConversation.setTitle("健康咨询");
        mockConversation.setMessages(Collections.singletonList(mockMessage));
    }

    @Test
    @DisplayName("POST /api/consultations/message - 发送消息并获取AI回复成功")
    void testSendMessage_Success() throws Exception {
        // Given
        SendMessageRequest request = new SendMessageRequest();
        request.setContent("我最近感觉头痛，应该怎么办？");

        when(consultationService.sendMessage(any(SendMessageRequest.class))).thenReturn(mockMessage);

        // When & Then
        mockMvc.perform(post("/api/consultations/message")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.role").value("assistant"));

        verify(consultationService).sendMessage(any(SendMessageRequest.class));
    }

    @Test
    @DisplayName("GET /api/consultations/{conversationId} - 获取会话详情成功")
    void testGetConversation_Success() throws Exception {
        // Given
        when(consultationService.getConversation(100L)).thenReturn(mockConversation);

        // When & Then
        mockMvc.perform(get("/api/consultations/100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(100L))
                .andExpect(jsonPath("$.data.title").value("健康咨询"));

        verify(consultationService).getConversation(100L);
    }

    @Test
    @DisplayName("GET /api/consultations - 获取用户会话列表成功")
    void testGetConversations_Success() throws Exception {
        // Given
        PageResult<ConsultationConversationDTO> pageResult = new PageResult<>();
        pageResult.setRecords(Collections.singletonList(mockConversation));
        pageResult.setTotal(1L);
        pageResult.setPage(1);
        pageResult.setSize(10);

        when(consultationService.getConversations(1, 10)).thenReturn(pageResult);

        // When & Then
        mockMvc.perform(get("/api/consultations")
                        .param("current", "1")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.total").value(1L));

        verify(consultationService).getConversations(1, 10);
    }

    @Test
    @DisplayName("POST /api/consultations/{conversationId}/close - 关闭会话成功")
    void testCloseConversation_Success() throws Exception {
        // When & Then
        mockMvc.perform(post("/api/consultations/100/close"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(consultationService).closeConversation(100L);
    }

    @Test
    @DisplayName("POST /api/consultations/messages/{messageId}/feedback - 提交消息反馈成功")
    void testSubmitFeedback_Success() throws Exception {
        // When & Then
        mockMvc.perform(post("/api/consultations/messages/1/feedback")
                        .param("rating", "5")
                        .param("comment", "非常有帮助"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(consultationService).submitFeedback(1L, 5, "非常有帮助");
    }
}
