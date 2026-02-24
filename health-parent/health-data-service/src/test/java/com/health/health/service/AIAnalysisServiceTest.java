package com.health.health.service;

import com.health.health.dto.AIAnalysisDTO;
import com.health.health.entity.AIAnalysis;
import com.health.health.feign.AIClient;
import com.health.health.repository.AIAnalysisMapper;
import com.health.health.common.context.UserContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * AI Analysis Service Unit Tests
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("AI Analysis Service Tests")
class AIAnalysisServiceTest {

    @Mock
    private AIAnalysisMapper aiAnalysisMapper;

    @Mock
    private AIClient aiClient;

    @InjectMocks
    private AIAnalysisService aiAnalysisService;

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
    @DisplayName("Get analyses - success")
    void getAnalyses_Success() {
        // Given
        when(aiAnalysisMapper.selectList(any())).thenReturn(new ArrayList<>());

        // When
        var result = aiAnalysisService.getAnalyses(1, 10, null);

        // Then
        assertThat(result).isNotNull();
        verify(aiAnalysisMapper, times(1)).selectList(any());
    }
}
