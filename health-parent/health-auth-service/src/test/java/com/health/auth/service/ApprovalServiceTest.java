package com.health.auth.service;

import com.health.auth.dto.ApprovalDecision;
import com.health.auth.dto.ApprovalRequest;
import com.health.auth.entity.Approval;
import com.health.auth.repository.ApprovalRepository;
import com.health.common.context.UserContext;
import com.health.common.exception.BusinessException;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * ApprovalService 单元测试
 * 
 * 测试内容:
 * - submitApproval() - 提交审批
 * - approve() - 审批通过
 * - reject() - 审批拒绝
 * - cancelApproval() - 取消审批
 * - listPendingApprovals() - 查询待审批列表
 * - listMyApprovals() - 查询我的审批
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ApprovalService 单元测试")
class ApprovalServiceTest {

    @Mock
    private ApprovalRepository approvalRepository;

    @InjectMocks
    private ApprovalService approvalService;

    @Captor
    private ArgumentCaptor<Approval> approvalCaptor;

    @BeforeEach
    void setUp() {
        // 清理 UserContext
        UserContext.clear();
    }

    @AfterEach
    void tearDown() {
        UserContext.clear();
    }

    // ==================== submitApproval() 测试 ====================

    @Test
    @DisplayName("成功提交审批 - 用户已登录")
    void submitApproval_Success() {
        // Given
        Long userId = 1001L;
        UserContext.set(new UserContext.UserInfo(userId, "testuser"));

        ApprovalRequest request = new ApprovalRequest();
        request.setType("PATIENT_INFO_CHANGE");
        request.setTargetId(2001L);
        request.setTargetType("PATIENT");
        request.setComment("修改患者基本信息");

        when(approvalRepository.save(any(Approval.class))).thenAnswer(invocation -> {
            Approval approval = invocation.getArgument(0);
            approval.setId(1L);
            return approval;
        });

        // When
        Approval result = approvalService.submitApproval(request);

        // Then
        assertNotNull(result);
        assertEquals("PENDING", result.getStatus());
        assertEquals(userId, result.getRequesterId());
        assertEquals(request.getType(), result.getType());
        assertEquals(request.getTargetId(), result.getTargetId());
        assertEquals(request.getTargetType(), result.getTargetType());
        assertEquals(request.getComment(), result.getComment());

        verify(approvalRepository, times(1)).save(any(Approval.class));
    }

    @Test
    @DisplayName("提交审批失败 - 用户未登录")
    void submitApproval_UserNotLoggedIn() {
        // Given
        ApprovalRequest request = new ApprovalRequest();
        request.setType("PATIENT_INFO_CHANGE");
        request.setTargetId(2001L);
        request.setTargetType("PATIENT");

        // When & Then
        BusinessException exception = assertThrows(
            BusinessException.class,
            () -> approvalService.submitApproval(request)
        );

        assertEquals("用户未登录", exception.getMessage());
        verify(approvalRepository, never()).save(any(Approval.class));
    }

    @Test
    @DisplayName("提交审批 - 带备注信息")
    void submitApproval_WithComment() {
        // Given
        Long userId = 1001L;
        UserContext.set(new UserContext.UserInfo(userId, "testuser"));

        ApprovalRequest request = new ApprovalRequest();
        request.setType("SENSITIVE_DATA_MODIFY");
        request.setTargetId(3001L);
        request.setTargetType("HEALTH_RECORD");
        request.setComment("需要修改患者敏感健康数据");

        when(approvalRepository.save(any(Approval.class))).thenAnswer(invocation -> {
            Approval approval = invocation.getArgument(0);
            approval.setId(2L);
            return approval;
        });

        // When
        Approval result = approvalService.submitApproval(request);

        // Then
        assertNotNull(result);
        assertEquals("SENSITIVE_DATA_MODIFY", result.getType());
        assertEquals("需要修改患者敏感健康数据", result.getComment());

        verify(approvalRepository, times(1)).save(any(Approval.class));
    }

    // ==================== approve() 测试 ====================

    @Test
    @DisplayName("成功审批通过")
    void approve_Success() {
        // Given
        Long approverId = 2001L;
        Long requesterId = 1001L;
        Long approvalId = 1L;

        UserContext.set(new UserContext.UserInfo(approverId, "approver"));

        Approval existingApproval = new Approval();
        existingApproval.setId(approvalId);
        existingApproval.setType("PATIENT_INFO_CHANGE");
        existingApproval.setRequesterId(requesterId);
        existingApproval.setStatus("PENDING");
        existingApproval.setComment("申请修改患者信息");

        ApprovalDecision decision = new ApprovalDecision();
        decision.setComment("同意修改");

        when(approvalRepository.findById(approvalId)).thenReturn(Optional.of(existingApproval));
        when(approvalRepository.save(any(Approval.class))).thenReturn(existingApproval);

        // When
        Approval result = approvalService.approve(approvalId, decision);

        // Then
        assertNotNull(result);
        assertEquals("APPROVED", result.getStatus());
        assertEquals(approverId, result.getApproverId());
        assertEquals("同意修改", result.getComment());

        verify(approvalRepository, times(1)).findById(approvalId);
        verify(approvalRepository, times(1)).save(any(Approval.class));
    }

    @Test
    @DisplayName("审批通过失败 - 用户未登录")
    void approve_UserNotLoggedIn() {
        // Given
        Long approvalId = 1L;
        ApprovalDecision decision = new ApprovalDecision();
        decision.setComment("同意");

        // When & Then
        BusinessException exception = assertThrows(
            BusinessException.class,
            () -> approvalService.approve(approvalId, decision)
        );

        assertEquals("用户未登录", exception.getMessage());
        verify(approvalRepository, never()).findById(anyLong());
    }

    @Test
    @DisplayName("审批通过失败 - 审批记录不存在")
    void approve_ApprovalNotFound() {
        // Given
        Long approverId = 2001L;
        Long approvalId = 999L;

        UserContext.set(new UserContext.UserInfo(approverId, "approver"));

        ApprovalDecision decision = new ApprovalDecision();
        decision.setComment("同意");

        when(approvalRepository.findById(approvalId)).thenReturn(Optional.empty());

        // When & Then
        BusinessException exception = assertThrows(
            BusinessException.class,
            () -> approvalService.approve(approvalId, decision)
        );

        assertEquals("审批记录不存在", exception.getMessage());
        verify(approvalRepository, times(1)).findById(approvalId);
        verify(approvalRepository, never()).save(any(Approval.class));
    }

    @Test
    @DisplayName("审批通过失败 - 审批已处理")
    void approve_AlreadyProcessed() {
        // Given
        Long approverId = 2001L;
        Long approvalId = 1L;

        UserContext.set(new UserContext.UserInfo(approverId, "approver"));

        Approval existingApproval = new Approval();
        existingApproval.setId(approvalId);
        existingApproval.setStatus("APPROVED");

        ApprovalDecision decision = new ApprovalDecision();
        decision.setComment("同意");

        when(approvalRepository.findById(approvalId)).thenReturn(Optional.of(existingApproval));

        // When & Then
        BusinessException exception = assertThrows(
            BusinessException.class,
            () -> approvalService.approve(approvalId, decision)
        );

        assertEquals("审批已处理，无法重复操作", exception.getMessage());
        verify(approvalRepository, never()).save(any(Approval.class));
    }

    @Test
    @DisplayName("审批通过 - 不添加备注")
    void approve_WithoutComment() {
        // Given
        Long approverId = 2001L;
        Long approvalId = 1L;
        String originalComment = "原始申请备注";

        UserContext.set(new UserContext.UserInfo(approverId, "approver"));

        Approval existingApproval = new Approval();
        existingApproval.setId(approvalId);
        existingApproval.setStatus("PENDING");
        existingApproval.setComment(originalComment);

        ApprovalDecision decision = new ApprovalDecision();
        decision.setComment(null);

        when(approvalRepository.findById(approvalId)).thenReturn(Optional.of(existingApproval));
        when(approvalRepository.save(any(Approval.class))).thenReturn(existingApproval);

        // When
        Approval result = approvalService.approve(approvalId, decision);

        // Then
        assertEquals("APPROVED", result.getStatus());
        assertEquals(originalComment, result.getComment());
    }

    // ==================== reject() 测试 ====================

    @Test
    @DisplayName("成功审批拒绝")
    void reject_Success() {
        // Given
        Long approverId = 2001L;
        Long approvalId = 1L;

        UserContext.set(new UserContext.UserInfo(approverId, "approver"));

        Approval existingApproval = new Approval();
        existingApproval.setId(approvalId);
        existingApproval.setStatus("PENDING");
        existingApproval.setComment("申请修改患者信息");

        ApprovalDecision decision = new ApprovalDecision();
        decision.setComment("信息不完整，请补充");

        when(approvalRepository.findById(approvalId)).thenReturn(Optional.of(existingApproval));
        when(approvalRepository.save(any(Approval.class))).thenReturn(existingApproval);

        // When
        Approval result = approvalService.reject(approvalId, decision);

        // Then
        assertNotNull(result);
        assertEquals("REJECTED", result.getStatus());
        assertEquals(approverId, result.getApproverId());
        assertEquals("信息不完整，请补充", result.getComment());

        verify(approvalRepository, times(1)).findById(approvalId);
        verify(approvalRepository, times(1)).save(any(Approval.class));
    }

    @Test
    @DisplayName("审批拒绝失败 - 用户未登录")
    void reject_UserNotLoggedIn() {
        // Given
        Long approvalId = 1L;
        ApprovalDecision decision = new ApprovalDecision();
        decision.setComment("拒绝");

        // When & Then
        BusinessException exception = assertThrows(
            BusinessException.class,
            () -> approvalService.reject(approvalId, decision)
        );

        assertEquals("用户未登录", exception.getMessage());
        verify(approvalRepository, never()).findById(anyLong());
    }

    @Test
    @DisplayName("审批拒绝失败 - 审批记录不存在")
    void reject_ApprovalNotFound() {
        // Given
        Long approverId = 2001L;
        Long approvalId = 999L;

        UserContext.set(new UserContext.UserInfo(approverId, "approver"));

        ApprovalDecision decision = new ApprovalDecision();
        decision.setComment("拒绝");

        when(approvalRepository.findById(approvalId)).thenReturn(Optional.empty());

        // When & Then
        BusinessException exception = assertThrows(
            BusinessException.class,
            () -> approvalService.reject(approvalId, decision)
        );

        assertEquals("审批记录不存在", exception.getMessage());
    }

    @Test
    @DisplayName("审批拒绝失败 - 审批已处理")
    void reject_AlreadyProcessed() {
        // Given
        Long approverId = 2001L;
        Long approvalId = 1L;

        UserContext.set(new UserContext.UserInfo(approverId, "approver"));

        Approval existingApproval = new Approval();
        existingApproval.setId(approvalId);
        existingApproval.setStatus("REJECTED");

        ApprovalDecision decision = new ApprovalDecision();
        decision.setComment("拒绝");

        when(approvalRepository.findById(approvalId)).thenReturn(Optional.of(existingApproval));

        // When & Then
        BusinessException exception = assertThrows(
            BusinessException.class,
            () -> approvalService.reject(approvalId, decision)
        );

        assertEquals("审批已处理，无法重复操作", exception.getMessage());
    }

    // ==================== cancelApproval() 测试 ====================

    @Test
    @DisplayName("成功取消审批")
    void cancelApproval_Success() {
        // Given
        Long requesterId = 1001L;
        Long approvalId = 1L;

        UserContext.set(new UserContext.UserInfo(requesterId, "requester"));

        Approval existingApproval = new Approval();
        existingApproval.setId(approvalId);
        existingApproval.setRequesterId(requesterId);
        existingApproval.setStatus("PENDING");

        when(approvalRepository.findById(approvalId)).thenReturn(Optional.of(existingApproval));
        when(approvalRepository.save(any(Approval.class))).thenReturn(existingApproval);

        // When
        Approval result = approvalService.cancelApproval(approvalId);

        // Then
        assertNotNull(result);
        assertEquals("CANCELLED", result.getStatus());

        verify(approvalRepository, times(1)).findById(approvalId);
        verify(approvalRepository, times(1)).save(any(Approval.class));
    }

    @Test
    @DisplayName("取消审批失败 - 用户未登录")
    void cancelApproval_UserNotLoggedIn() {
        // Given
        Long approvalId = 1L;

        // When & Then
        BusinessException exception = assertThrows(
            BusinessException.class,
            () -> approvalService.cancelApproval(approvalId)
        );

        assertEquals("用户未登录", exception.getMessage());
        verify(approvalRepository, never()).findById(anyLong());
    }

    @Test
    @DisplayName("取消审批失败 - 审批记录不存在")
    void cancelApproval_ApprovalNotFound() {
        // Given
        Long requesterId = 1001L;
        Long approvalId = 999L;

        UserContext.set(new UserContext.UserInfo(requesterId, "requester"));

        when(approvalRepository.findById(approvalId)).thenReturn(Optional.empty());

        // When & Then
        BusinessException exception = assertThrows(
            BusinessException.class,
            () -> approvalService.cancelApproval(approvalId)
        );

        assertEquals("审批记录不存在", exception.getMessage());
    }

    @Test
    @DisplayName("取消审批失败 - 无权取消他人审批")
    void cancelApproval_NoPermission() {
        // Given
        Long requesterId = 1001L;
        Long otherUserId = 1002L;
        Long approvalId = 1L;

        UserContext.set(new UserContext.UserInfo(requesterId, "requester"));

        Approval existingApproval = new Approval();
        existingApproval.setId(approvalId);
        existingApproval.setRequesterId(otherUserId); // 其他用户的审批
        existingApproval.setStatus("PENDING");

        when(approvalRepository.findById(approvalId)).thenReturn(Optional.of(existingApproval));

        // When & Then
        BusinessException exception = assertThrows(
            BusinessException.class,
            () -> approvalService.cancelApproval(approvalId)
        );

        assertEquals("无权取消他人的审批", exception.getMessage());
        verify(approvalRepository, never()).save(any(Approval.class));
    }

    @Test
    @DisplayName("取消审批失败 - 只能取消待审批的记录")
    void cancelApproval_NotPending() {
        // Given
        Long requesterId = 1001L;
        Long approvalId = 1L;

        UserContext.set(new UserContext.UserInfo(requesterId, "requester"));

        Approval existingApproval = new Approval();
        existingApproval.setId(approvalId);
        existingApproval.setRequesterId(requesterId);
        existingApproval.setStatus("APPROVED"); // 已通过

        when(approvalRepository.findById(approvalId)).thenReturn(Optional.of(existingApproval));

        // When & Then
        BusinessException exception = assertThrows(
            BusinessException.class,
            () -> approvalService.cancelApproval(approvalId)
        );

        assertEquals("只能取消待审批的记录", exception.getMessage());
        verify(approvalRepository, never()).save(any(Approval.class));
    }

    // ==================== listPendingApprovals() 测试 ====================

    @Test
    @DisplayName("成功查询待审批列表")
    void listPendingApprovals_Success() {
        // Given
        List<Approval> pendingApprovals = Arrays.asList(
            createApproval(1L, "PENDING", 1001L),
            createApproval(2L, "PENDING", 1002L),
            createApproval(3L, "PENDING", 1003L)
        );

        when(approvalRepository.findByStatusOrderByCreatedAtDesc("PENDING"))
            .thenReturn(pendingApprovals);

        // When
        List<Approval> result = approvalService.listPendingApprovals();

        // Then
        assertNotNull(result);
        assertEquals(3, result.size());
        assertTrue(result.stream().allMatch(a -> "PENDING".equals(a.getStatus())));

        verify(approvalRepository, times(1)).findByStatusOrderByCreatedAtDesc("PENDING");
    }

    @Test
    @DisplayName("查询待审批列表 - 空列表")
    void listPendingApprovals_EmptyList() {
        // Given
        when(approvalRepository.findByStatusOrderByCreatedAtDesc("PENDING"))
            .thenReturn(Collections.emptyList());

        // When
        List<Approval> result = approvalService.listPendingApprovals();

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(approvalRepository, times(1)).findByStatusOrderByCreatedAtDesc("PENDING");
    }

    // ==================== listMyApprovals() 测试 ====================

    @Test
    @DisplayName("成功查询我的审批列表")
    void listMyApprovals_Success() {
        // Given
        Long userId = 1001L;
        UserContext.set(new UserContext.UserInfo(userId, "testuser"));

        List<Approval> myApprovals = Arrays.asList(
            createApproval(1L, "APPROVED", userId),
            createApproval(2L, "PENDING", userId),
            createApproval(3L, "REJECTED", userId)
        );

        when(approvalRepository.findByRequesterIdOrderByCreatedAtDesc(userId))
            .thenReturn(myApprovals);

        // When
        List<Approval> result = approvalService.listMyApprovals();

        // Then
        assertNotNull(result);
        assertEquals(3, result.size());
        assertTrue(result.stream().allMatch(a -> userId.equals(a.getRequesterId())));

        verify(approvalRepository, times(1)).findByRequesterIdOrderByCreatedAtDesc(userId);
    }

    @Test
    @DisplayName("查询我的审批失败 - 用户未登录")
    void listMyApprovals_UserNotLoggedIn() {
        // When & Then
        BusinessException exception = assertThrows(
            BusinessException.class,
            () -> approvalService.listMyApprovals()
        );

        assertEquals("用户未登录", exception.getMessage());
        verify(approvalRepository, never()).findByRequesterIdOrderByCreatedAtDesc(anyLong());
    }

    @Test
    @DisplayName("查询我的审批 - 空列表")
    void listMyApprovals_EmptyList() {
        // Given
        Long userId = 1001L;
        UserContext.set(new UserContext.UserInfo(userId, "testuser"));

        when(approvalRepository.findByRequesterIdOrderByCreatedAtDesc(userId))
            .thenReturn(Collections.emptyList());

        // When
        List<Approval> result = approvalService.listMyApprovals();

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(approvalRepository, times(1)).findByRequesterIdOrderByCreatedAtDesc(userId);
    }

    // ==================== getApprovalById() 测试 ====================

    @Test
    @DisplayName("成功查询审批详情")
    void getApprovalById_Success() {
        // Given
        Long approvalId = 1L;
        Approval approval = createApproval(approvalId, "PENDING", 1001L);

        when(approvalRepository.findById(approvalId)).thenReturn(Optional.of(approval));

        // When
        Approval result = approvalService.getApprovalById(approvalId);

        // Then
        assertNotNull(result);
        assertEquals(approvalId, result.getId());

        verify(approvalRepository, times(1)).findById(approvalId);
    }

    @Test
    @DisplayName("查询审批详情失败 - 记录不存在")
    void getApprovalById_NotFound() {
        // Given
        Long approvalId = 999L;
        when(approvalRepository.findById(approvalId)).thenReturn(Optional.empty());

        // When & Then
        BusinessException exception = assertThrows(
            BusinessException.class,
            () -> approvalService.getApprovalById(approvalId)
        );

        assertEquals("审批记录不存在", exception.getMessage());
    }

    // ==================== countPendingApprovals() 测试 ====================

    @Test
    @DisplayName("成功统计待审批数量")
    void countPendingApprovals_Success() {
        // Given
        when(approvalRepository.countByStatus("PENDING")).thenReturn(5L);

        // When
        long count = approvalService.countPendingApprovals();

        // Then
        assertEquals(5L, count);
        verify(approvalRepository, times(1)).countByStatus("PENDING");
    }

    @Test
    @DisplayName("统计待审批数量 - 无待审批")
    void countPendingApprovals_Zero() {
        // Given
        when(approvalRepository.countByStatus("PENDING")).thenReturn(0L);

        // When
        long count = approvalService.countPendingApprovals();

        // Then
        assertEquals(0L, count);
        verify(approvalRepository, times(1)).countByStatus("PENDING");
    }

    // ==================== 辅助方法 ====================

    private Approval createApproval(Long id, String status, Long requesterId) {
        Approval approval = new Approval();
        approval.setId(id);
        approval.setType("TEST_TYPE");
        approval.setTargetId(100L);
        approval.setTargetType("TEST_TARGET");
        approval.setRequesterId(requesterId);
        approval.setStatus(status);
        approval.setCreatedAt(LocalDateTime.now());
        approval.setUpdatedAt(LocalDateTime.now());
        return approval;
    }
}
