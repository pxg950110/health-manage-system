package com.health.alert.service;

import com.health.alert.dto.AlertRuleCreateRequest;
import com.health.alert.entity.Alert;
import com.health.alert.entity.AlertRule;
import com.health.alert.exception.DuplicateRuleCodeException;
import com.health.alert.repository.AlertRuleRepository;
import com.health.alert.service.impl.AlertRuleServiceImpl;
import com.health.alert.vo.AlertRuleVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * 预警规则服务测试类
 *
 * @author Health System
 */
@ExtendWith(MockitoExtension.class)
class AlertRuleServiceTest {

    @Mock
    private AlertRuleRepository ruleRepository;

    @Mock
    private RedisTemplate<String, Object> redisTemplate;

    @Mock
    private ValueOperations<String, Object> valueOperations;

    @InjectMocks
    private AlertRuleServiceImpl ruleService;

    private AlertRule testRule;
    private AlertRuleCreateRequest createRequest;

    @BeforeEach
    void setUp() {
        // Configure redisTemplate mock
        lenient().when(redisTemplate.opsForValue()).thenReturn(valueOperations);

        testRule = new AlertRule();
        testRule.setId(1L);
        testRule.setName("血压高压预警规则");
        testRule.setRuleCode("BP_HIGH_001");
        testRule.setRuleType(Alert.AlertType.BLOOD_PRESSURE);
        testRule.setDescription("收缩压超过140mmHg触发预警");
        testRule.setConditions("{\"systolic\": {\"min\": 140}}");
        testRule.setSeverity(Alert.AlertSeverity.HIGH);
        testRule.setIsActive(true);
        testRule.setPriority(10);
        testRule.setCooldownSeconds(3600);
        testRule.setCreatedBy(1L);
        testRule.setCreatedAt(LocalDateTime.now());

        createRequest = new AlertRuleCreateRequest();
        createRequest.setName("血压高压预警规则");
        createRequest.setRuleCode("BP_HIGH_001");
        createRequest.setRuleType(Alert.AlertType.BLOOD_PRESSURE);
        createRequest.setDescription("收缩压超过140mmHg触发预警");
        createRequest.setConditions("{\"systolic\": {\"min\": 140}}");
        createRequest.setSeverity(Alert.AlertSeverity.HIGH);
        createRequest.setIsActive(true);
        createRequest.setPriority(10);
        createRequest.setCooldownSeconds(3600);
    }

    @Test
    void testCreateRule_Success() {
        // Given
        when(ruleRepository.existsByRuleCode("BP_HIGH_001")).thenReturn(false);
        when(ruleRepository.save(any(AlertRule.class))).thenReturn(testRule);

        // When
        AlertRule result = ruleService.createRule(createRequest);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getRuleCode()).isEqualTo("BP_HIGH_001");
        assertThat(result.getRuleType()).isEqualTo(Alert.AlertType.BLOOD_PRESSURE);
        assertThat(result.getSeverity()).isEqualTo(Alert.AlertSeverity.HIGH);

        verify(ruleRepository, times(1)).existsByRuleCode("BP_HIGH_001");
        verify(ruleRepository, times(1)).save(any(AlertRule.class));
    }

    @Test
    void testCreateRule_DuplicateCode_ThrowsException() {
        // Given
        when(ruleRepository.existsByRuleCode("BP_HIGH_001")).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> ruleService.createRule(createRequest))
                .isInstanceOf(DuplicateRuleCodeException.class)
                .hasMessageContaining("规则代码已存在");

        verify(ruleRepository, times(1)).existsByRuleCode("BP_HIGH_001");
        verify(ruleRepository, never()).save(any(AlertRule.class));
    }

    @Test
    void testUpdateRule_Success() {
        // Given
        when(ruleRepository.findById(1L)).thenReturn(Optional.of(testRule));
        when(ruleRepository.existsByRuleCodeAndIdNot("BP_HIGH_002", 1L)).thenReturn(false);
        when(ruleRepository.save(any(AlertRule.class))).thenReturn(testRule);

        createRequest.setRuleCode("BP_HIGH_002");

        // When
        AlertRule result = ruleService.updateRule(1L, createRequest);

        // Then
        assertThat(result).isNotNull();
        verify(ruleRepository, times(1)).findById(1L);
        verify(ruleRepository, times(1)).save(any(AlertRule.class));
    }

    @Test
    void testGetRuleById_Success() {
        // Given
        when(ruleRepository.findById(1L)).thenReturn(Optional.of(testRule));

        // When
        AlertRuleVO result = ruleService.getRuleById(1L);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getRuleCode()).isEqualTo("BP_HIGH_001");
        assertThat(result.getRuleType()).isEqualTo(Alert.AlertType.BLOOD_PRESSURE);
        assertThat(result.getRuleTypeName()).isEqualTo("BLOOD_PRESSURE");

        verify(ruleRepository, times(1)).findById(1L);
    }

    @Test
    void testGetRuleByCode_Success() {
        // Given
        when(ruleRepository.findByRuleCode("BP_HIGH_001")).thenReturn(Optional.of(testRule));

        // When
        AlertRule result = ruleService.getRuleByCode("BP_HIGH_001");

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getRuleCode()).isEqualTo("BP_HIGH_001");

        verify(ruleRepository, times(1)).findByRuleCode("BP_HIGH_001");
    }

    @Test
    void testGetActiveRules_Success() {
        // Given
        when(ruleRepository.findByIsActiveTrueOrderByPriorityDesc()).thenReturn(Arrays.asList(testRule));

        // When
        List<AlertRule> result = ruleService.getActiveRules();

        // Then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getIsActive()).isTrue();

        verify(ruleRepository, times(1)).findByIsActiveTrueOrderByPriorityDesc();
    }

    @Test
    void testGetActiveRulesByType_Success() {
        // Given
        when(ruleRepository.findByRuleTypeAndIsActiveTrue(Alert.AlertType.BLOOD_PRESSURE))
                .thenReturn(Arrays.asList(testRule));

        // When
        List<AlertRule> result = ruleService.getActiveRulesByType(Alert.AlertType.BLOOD_PRESSURE);

        // Then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getRuleType()).isEqualTo(Alert.AlertType.BLOOD_PRESSURE);

        verify(ruleRepository, times(1)).findByRuleTypeAndIsActiveTrue(Alert.AlertType.BLOOD_PRESSURE);
    }

    @Test
    void testDeleteRule_Success() {
        // Given
        when(ruleRepository.existsById(1L)).thenReturn(true);
        doNothing().when(ruleRepository).deleteById(1L);

        // When
        ruleService.deleteRule(1L);

        // Then
        verify(ruleRepository, times(1)).existsById(1L);
        verify(ruleRepository, times(1)).deleteById(1L);
    }

    @Test
    void testToggleRuleStatus_Success() {
        // Given
        when(ruleRepository.findById(1L)).thenReturn(Optional.of(testRule));
        when(ruleRepository.save(any(AlertRule.class))).thenReturn(testRule);

        // When
        ruleService.toggleRuleStatus(1L, false);

        // Then
        verify(ruleRepository, times(1)).findById(1L);
        verify(ruleRepository, times(1)).save(any(AlertRule.class));
    }

    @Test
    void testToVO_Success() {
        // When
        AlertRuleVO result = ruleService.toVO(testRule);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getRuleCode()).isEqualTo("BP_HIGH_001");
        assertThat(result.getRuleType()).isEqualTo(Alert.AlertType.BLOOD_PRESSURE);
        assertThat(result.getRuleTypeName()).isEqualTo("BLOOD_PRESSURE");
        assertThat(result.getSeverity()).isEqualTo(Alert.AlertSeverity.HIGH);
        assertThat(result.getSeverityName()).isEqualTo("HIGH");
        assertThat(result.getIsActive()).isTrue();
        assertThat(result.getPriority()).isEqualTo(10);
        assertThat(result.getCooldownSeconds()).isEqualTo(3600);
    }
}
