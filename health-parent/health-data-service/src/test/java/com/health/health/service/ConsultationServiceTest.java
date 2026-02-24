package com.health.health.service;

import com.health.health.common.context.UserContext;
import com.health.health.dto.ConsultationMessageDTO;
import com.health.health.dto.SendMessageRequest;
import com.health.health.entity.ConsultationConversation;
import com.health.health.entity.ConsultationMessage;
import com.health.health.feign.AIClient;
import com.health.health.repository.ConsultationConversationMapper;
import com.health.health.repository.ConsultationMessageMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Consultation Service Unit Tests
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Consultation Service Tests")
class ConsultationServiceTest {

    @Mock
    private ConsultationConversationMapper conversationMapper;

    @Mock
    private ConsultationMessageMapper messageMapper;

    @Mock
    private AIClient aiClient;

    @InjectMocks
    private ConsultationService consultationService;

    private MockedStatic<UserContext> userContextMock;

    private static final Long TEST_USER_ID = 1L;

    @BeforeEach
    void setUp() {
        userContextMock = mockStatic(UserContext.class);
        userContextMock.when(UserContext::getUserId).thenReturn(TEST_USER_ID);
    }

    @AfterEach
    void tearDown() {
        if (userContextMock != null) {
            userContextMock.close();
        }
    }

    @Test
    @DisplayName("Send message - success")
    void sendMessage_Success() {
        // Given
        SendMessageRequest request = SendMessageRequest.builder()
                .content("I have a headache")
                .messageType("text")
                .includeHealthContext(false)
                .build();

        ConsultationConversation conversation = new ConsultationConversation();
        conversation.setId(1L);
        conversation.setUserId(TEST_USER_ID);

        lenient().when(conversationMapper.selectById(any())).thenReturn(conversation);
        lenient().when(conversationMapper.insert(any())).thenAnswer(invocation -> {
            ConsultationConversation conv = invocation.getArgument(0);
            conv.setId(1L);
            return 1;
        });
        lenient().when(messageMapper.insert(any())).thenAnswer(invocation -> {
            ConsultationMessage msg = invocation.getArgument(0);
            msg.setId(1L);
            return 1;
        });
        when(aiClient.chat(any(), any())).thenReturn("Please rest and drink water.");

        // When
        ConsultationMessageDTO result = consultationService.sendMessage(request);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getContent()).isEqualTo("Please rest and drink water.");
        verify(messageMapper, times(2)).insert(any(ConsultationMessage.class));
    }
}
