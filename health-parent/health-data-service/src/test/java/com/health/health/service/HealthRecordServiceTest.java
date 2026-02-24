package com.health.health.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.health.dto.CreateHealthRecordRequest;
import com.health.health.dto.HealthRecordDTO;
import com.health.health.entity.HealthRecord;
import com.health.health.repository.HealthRecordMapper;
import com.health.health.common.context.UserContext;
import com.health.health.common.exception.BusinessException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * 健康记录服务单元测试
 * 测试健康数据的创建、查询、更新、删除等功能
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("健康记录服务测试")
class HealthRecordServiceTest {

    @Mock
    private HealthRecordMapper healthRecordMapper;

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private HealthRecordService healthRecordService;

    private HealthRecord testRecord;
    private CreateHealthRecordRequest testRequest;

    @BeforeEach
    void setUp() {
        testRecord = new HealthRecord();
        testRecord.setId(1L);
        testRecord.setUserId(1L);
        testRecord.setDataType("blood_pressure");
        testRecord.setData("{\"systolic\":120,\"diastolic\":80}");
        testRecord.setSource("manual");
        testRecord.setAiAnalyzed(0);
        testRecord.setRecordedAt(LocalDateTime.now());
        testRecord.setCreatedAt(LocalDateTime.now());

        testRequest = new CreateHealthRecordRequest();
        testRequest.setDataType("blood_pressure");
        testRequest.setData("{\"systolic\":120,\"diastolic\":80}");
        testRequest.setSource("manual");
        testRequest.setRecordedAt(LocalDateTime.now());

        UserContext.setUserId(1L);
    }

    @AfterEach
    void tearDown() {
        UserContext.clear();
    }

    @Test
    @DisplayName("创建健康记录 - 成功")
    void createHealthRecord_Success() throws Exception {
        // Given
        JsonNode jsonNode = new ObjectMapper().createObjectNode();
        lenient().when(objectMapper.readTree(anyString())).thenReturn(jsonNode);
        when(healthRecordMapper.insert(any(HealthRecord.class))).thenAnswer(invocation -> {
            HealthRecord record = invocation.getArgument(0);
            record.setId(1L);
            return 1;
        });

        // When
        HealthRecordDTO result = healthRecordService.createHealthRecord(testRequest);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getDataType()).isEqualTo("blood_pressure");
        verify(healthRecordMapper, times(1)).insert(any(HealthRecord.class));
    }

    @Test
    @DisplayName("创建健康记录 - 用户未登录")
    void createHealthRecord_NotLoggedIn() {
        // Given
        UserContext.clear();

        // When & Then
        assertThatThrownBy(() -> healthRecordService.createHealthRecord(testRequest))
                .isInstanceOf(BusinessException.class)
                .hasMessage("用户未登录");
        verify(healthRecordMapper, never()).insert(any(HealthRecord.class));
    }

    @Test
    @DisplayName("创建健康记录 - 无效JSON格式")
    void createHealthRecord_InvalidJson() throws Exception {
        // Given
        testRequest.setData("invalid json");
        when(objectMapper.readTree(anyString())).thenThrow(new JsonProcessingException("Invalid JSON") {});

        // When & Then
        assertThatThrownBy(() -> healthRecordService.createHealthRecord(testRequest))
                .isInstanceOf(BusinessException.class)
                .hasMessage("健康数据格式不正确，必须是有效的JSON格式");
        verify(healthRecordMapper, never()).insert(any(HealthRecord.class));
    }

    @Test
    @DisplayName("获取健康记录详情 - 成功")
    void getHealthRecordById_Success() {
        // Given
        Long recordId = 1L;
        when(healthRecordMapper.selectById(recordId)).thenReturn(testRecord);

        // When
        HealthRecordDTO result = healthRecordService.getHealthRecordById(recordId);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getDataType()).isEqualTo("blood_pressure");
        verify(healthRecordMapper, times(1)).selectById(recordId);
    }

    @Test
    @DisplayName("获取健康记录详情 - 用户未登录")
    void getHealthRecordById_NotLoggedIn() {
        // Given
        UserContext.clear();

        // When & Then
        assertThatThrownBy(() -> healthRecordService.getHealthRecordById(1L))
                .isInstanceOf(BusinessException.class)
                .hasMessage("用户未登录");
        verify(healthRecordMapper, never()).selectById(any());
    }

    @Test
    @DisplayName("获取健康记录详情 - 记录不存在")
    void getHealthRecordById_NotFound() {
        // Given
        Long recordId = 999L;
        when(healthRecordMapper.selectById(recordId)).thenReturn(null);

        // When & Then
        assertThatThrownBy(() -> healthRecordService.getHealthRecordById(recordId))
                .isInstanceOf(BusinessException.class)
                .hasMessage("健康记录不存在");
        verify(healthRecordMapper, times(1)).selectById(recordId);
    }

    @Test
    @DisplayName("获取健康记录详情 - 无权访问")
    void getHealthRecordById_NoPermission() {
        // Given
        Long recordId = 1L;
        testRecord.setUserId(2L); // Different user
        when(healthRecordMapper.selectById(recordId)).thenReturn(testRecord);

        // When & Then
        assertThatThrownBy(() -> healthRecordService.getHealthRecordById(recordId))
                .isInstanceOf(BusinessException.class)
                .hasMessage("无权访问该健康记录");
        verify(healthRecordMapper, times(1)).selectById(recordId);
    }

    @Test
    @DisplayName("获取健康记录列表 - 成功")
    void getHealthRecords_Success() {
        // Given
        Page<HealthRecord> page = new Page<>(1, 10);
        page.setRecords(Arrays.asList(testRecord));
        page.setTotal(1);

        when(healthRecordMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class)))
                .thenReturn(page);

        // When
        var result = healthRecordService.getHealthRecords(1, 10, null);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getRecords()).hasSize(1);
        assertThat(result.getTotal()).isEqualTo(1);
        verify(healthRecordMapper, times(1)).selectPage(any(Page.class), any(LambdaQueryWrapper.class));
    }

    @Test
    @DisplayName("获取健康记录列表 - 用户未登录")
    void getHealthRecords_NotLoggedIn() {
        // Given
        UserContext.clear();

        // When & Then
        assertThatThrownBy(() -> healthRecordService.getHealthRecords(1, 10, null))
                .isInstanceOf(BusinessException.class)
                .hasMessage("用户未登录");
        verify(healthRecordMapper, never()).selectPage(any(Page.class), any(LambdaQueryWrapper.class));
    }

    @Test
    @DisplayName("获取健康记录列表 - 空列表")
    void getHealthRecords_Empty() {
        // Given
        Page<HealthRecord> page = new Page<>(1, 10);
        page.setRecords(Collections.emptyList());
        page.setTotal(0);

        when(healthRecordMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class)))
                .thenReturn(page);

        // When
        var result = healthRecordService.getHealthRecords(1, 10, null);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getRecords()).isEmpty();
        assertThat(result.getTotal()).isEqualTo(0);
        verify(healthRecordMapper, times(1)).selectPage(any(Page.class), any(LambdaQueryWrapper.class));
    }

    @Test
    @DisplayName("更新健康记录 - 成功")
    void updateHealthRecord_Success() throws Exception {
        // Given
        Long recordId = 1L;
        CreateHealthRecordRequest request = new CreateHealthRecordRequest();
        request.setDataType("heart_rate");
        request.setData("{\"bpm\":72}");
        request.setSource("device");

        JsonNode jsonNode = new ObjectMapper().createObjectNode();
        lenient().when(objectMapper.readTree(anyString())).thenReturn(jsonNode);
        when(healthRecordMapper.selectById(recordId)).thenReturn(testRecord);
        when(healthRecordMapper.updateById(any(HealthRecord.class))).thenReturn(1);

        // When
        HealthRecordDTO result = healthRecordService.updateHealthRecord(recordId, request);

        // Then
        assertThat(result).isNotNull();
        assertThat(testRecord.getDataType()).isEqualTo("heart_rate");
        verify(healthRecordMapper, times(1)).updateById(any(HealthRecord.class));
    }

    @Test
    @DisplayName("更新健康记录 - 用户未登录")
    void updateHealthRecord_NotLoggedIn() {
        // Given
        UserContext.clear();

        // When & Then
        assertThatThrownBy(() -> healthRecordService.updateHealthRecord(1L, testRequest))
                .isInstanceOf(BusinessException.class)
                .hasMessage("用户未登录");
        verify(healthRecordMapper, never()).updateById(any(HealthRecord.class));
    }

    @Test
    @DisplayName("更新健康记录 - 记录不存在")
    void updateHealthRecord_NotFound() {
        // Given
        Long recordId = 999L;
        when(healthRecordMapper.selectById(recordId)).thenReturn(null);

        // When & Then
        assertThatThrownBy(() -> healthRecordService.updateHealthRecord(recordId, testRequest))
                .isInstanceOf(BusinessException.class)
                .hasMessage("健康记录不存在");
        verify(healthRecordMapper, never()).updateById(any(HealthRecord.class));
    }

    @Test
    @DisplayName("更新健康记录 - 无权修改")
    void updateHealthRecord_NoPermission() {
        // Given
        Long recordId = 1L;
        testRecord.setUserId(2L); // Different user
        when(healthRecordMapper.selectById(recordId)).thenReturn(testRecord);

        // When & Then
        assertThatThrownBy(() -> healthRecordService.updateHealthRecord(recordId, testRequest))
                .isInstanceOf(BusinessException.class)
                .hasMessage("无权修改该健康记录");
        verify(healthRecordMapper, never()).updateById(any(HealthRecord.class));
    }

    @Test
    @DisplayName("更新健康记录 - 无效JSON格式")
    void updateHealthRecord_InvalidJson() throws Exception {
        // Given
        Long recordId = 1L;
        testRequest.setData("invalid json");
        when(healthRecordMapper.selectById(recordId)).thenReturn(testRecord);
        when(objectMapper.readTree(anyString())).thenThrow(new JsonProcessingException("Invalid JSON") {});

        // When & Then
        assertThatThrownBy(() -> healthRecordService.updateHealthRecord(recordId, testRequest))
                .isInstanceOf(BusinessException.class)
                .hasMessage("健康数据格式不正确，必须是有效的JSON格式");
        verify(healthRecordMapper, never()).updateById(any(HealthRecord.class));
    }

    @Test
    @DisplayName("删除健康记录 - 成功")
    void deleteHealthRecord_Success() {
        // Given
        Long recordId = 1L;
        when(healthRecordMapper.selectById(recordId)).thenReturn(testRecord);
        when(healthRecordMapper.deleteById(1L)).thenReturn(1);

        // When
        healthRecordService.deleteHealthRecord(recordId);

        // Then
        verify(healthRecordMapper, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("删除健康记录 - 用户未登录")
    void deleteHealthRecord_NotLoggedIn() {
        // Given
        UserContext.clear();

        // When & Then
        assertThatThrownBy(() -> healthRecordService.deleteHealthRecord(1L))
                .isInstanceOf(BusinessException.class)
                .hasMessage("用户未登录");
        verify(healthRecordMapper, never()).deleteById(any(Long.class));
    }

    @Test
    @DisplayName("删除健康记录 - 记录不存在")
    void deleteHealthRecord_NotFound() {
        // Given
        Long recordId = 999L;
        when(healthRecordMapper.selectById(recordId)).thenReturn(null);

        // When & Then
        assertThatThrownBy(() -> healthRecordService.deleteHealthRecord(recordId))
                .isInstanceOf(BusinessException.class)
                .hasMessage("健康记录不存在");
        verify(healthRecordMapper, never()).deleteById(any(Long.class));
    }

    @Test
    @DisplayName("删除健康记录 - 无权删除")
    void deleteHealthRecord_NoPermission() {
        // Given
        Long recordId = 1L;
        testRecord.setUserId(2L); // Different user
        when(healthRecordMapper.selectById(recordId)).thenReturn(testRecord);

        // When & Then
        assertThatThrownBy(() -> healthRecordService.deleteHealthRecord(recordId))
                .isInstanceOf(BusinessException.class)
                .hasMessage("无权删除该健康记录");
        verify(healthRecordMapper, never()).deleteById(any(Long.class));
    }

    @Test
    @DisplayName("标记为已分析 - 成功")
    void markAsAnalyzed_Success() {
        // Given
        Long recordId = 1L;
        when(healthRecordMapper.selectById(recordId)).thenReturn(testRecord);
        when(healthRecordMapper.updateById(any(HealthRecord.class))).thenReturn(1);

        // When
        healthRecordService.markAsAnalyzed(recordId);

        // Then
        assertThat(testRecord.getAiAnalyzed()).isEqualTo(1);
        verify(healthRecordMapper, times(1)).updateById(any(HealthRecord.class));
    }

    @Test
    @DisplayName("标记为已分析 - 记录不存在")
    void markAsAnalyzed_NotFound() {
        // Given
        Long recordId = 999L;
        when(healthRecordMapper.selectById(recordId)).thenReturn(null);

        // When - Should not throw exception
        healthRecordService.markAsAnalyzed(recordId);

        // Then
        verify(healthRecordMapper, times(1)).selectById(recordId);
        verify(healthRecordMapper, never()).updateById(any(HealthRecord.class));
    }
}
