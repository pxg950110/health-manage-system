package com.health.auth.service;

import com.health.auth.dto.ApprovalRequest;
import com.health.auth.dto.ApprovalDecision;
import com.health.auth.entity.Approval;
import com.health.auth.repository.ApprovalRepository;
import com.health.common.context.UserContext;
import com.health.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 审批服务
 * 
 * 处理各类审批流程
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ApprovalService {

    private final ApprovalRepository approvalRepository;

    /**
     * 提交审批
     * 
     * @param request 审批请求
     * @return 审批记录
     */
    @Transactional
    public Approval submitApproval(ApprovalRequest request) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        Approval approval = new Approval();
        approval.setType(request.getType());
        approval.setTargetId(request.getTargetId());
        approval.setTargetType(request.getTargetType());
        approval.setRequesterId(userId);
        approval.setStatus("PENDING");
        approval.setComment(request.getComment());
        approval.setCreatedAt(LocalDateTime.now());
        approval.setUpdatedAt(LocalDateTime.now());

        approvalRepository.save(approval);

        log.info("审批提交成功: approvalId={}, type={}, requesterId={}", 
            approval.getId(), approval.getType(), userId);

        return approval;
    }

    /**
     * 审批通过
     * 
     * @param approvalId 审批ID
     * @param decision 审批决定
     * @return 更新后的审批记录
     */
    @Transactional
    public Approval approve(Long approvalId, ApprovalDecision decision) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        Approval approval = approvalRepository.findById(approvalId)
            .orElseThrow(() -> new BusinessException("审批记录不存在"));

        if (!"PENDING".equals(approval.getStatus())) {
            throw new BusinessException("审批已处理，无法重复操作");
        }

        approval.setStatus("APPROVED");
        approval.setApproverId(userId);
        approval.setComment(decision.getComment() != null ? decision.getComment() : approval.getComment());
        approval.setUpdatedAt(LocalDateTime.now());

        approvalRepository.save(approval);

        log.info("审批通过: approvalId={}, approverId={}", approvalId, userId);

        // TODO: 触发审批通过后的业务逻辑
        // 例如：执行被审批的操作、发送通知等

        return approval;
    }

    /**
     * 审批拒绝
     * 
     * @param approvalId 审批ID
     * @param decision 审批决定
     * @return 更新后的审批记录
     */
    @Transactional
    public Approval reject(Long approvalId, ApprovalDecision decision) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        Approval approval = approvalRepository.findById(approvalId)
            .orElseThrow(() -> new BusinessException("审批记录不存在"));

        if (!"PENDING".equals(approval.getStatus())) {
            throw new BusinessException("审批已处理，无法重复操作");
        }

        approval.setStatus("REJECTED");
        approval.setApproverId(userId);
        approval.setComment(decision.getComment() != null ? decision.getComment() : approval.getComment());
        approval.setUpdatedAt(LocalDateTime.now());

        approvalRepository.save(approval);

        log.info("审批拒绝: approvalId={}, approverId={}, reason={}", 
            approvalId, userId, decision.getComment());

        // TODO: 触发审批拒绝后的业务逻辑
        // 例如：通知申请人、记录日志等

        return approval;
    }

    /**
     * 查询待审批列表
     * 
     * @return 待审批列表
     */
    public List<Approval> listPendingApprovals() {
        return approvalRepository.findByStatusOrderByCreatedAtDesc("PENDING");
    }

    /**
     * 查询我提交的审批
     * 
     * @return 审批列表
     */
    public List<Approval> listMyApprovals() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }
        return approvalRepository.findByRequesterIdOrderByCreatedAtDesc(userId);
    }

    /**
     * 查询审批详情
     * 
     * @param approvalId 审批ID
     * @return 审批详情
     */
    public Approval getApprovalById(Long approvalId) {
        return approvalRepository.findById(approvalId)
            .orElseThrow(() -> new BusinessException("审批记录不存在"));
    }

    /**
     * 取消审批（仅申请人可操作）
     * 
     * @param approvalId 审批ID
     * @return 更新后的审批记录
     */
    @Transactional
    public Approval cancelApproval(Long approvalId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        Approval approval = approvalRepository.findById(approvalId)
            .orElseThrow(() -> new BusinessException("审批记录不存在"));

        if (!approval.getRequesterId().equals(userId)) {
            throw new BusinessException("无权取消他人的审批");
        }

        if (!"PENDING".equals(approval.getStatus())) {
            throw new BusinessException("只能取消待审批的记录");
        }

        approval.setStatus("CANCELLED");
        approval.setUpdatedAt(LocalDateTime.now());

        approvalRepository.save(approval);

        log.info("审批取消: approvalId={}, requesterId={}", approvalId, userId);

        return approval;
    }

    /**
     * 统计待审批数量
     * 
     * @return 待审批数量
     */
    public long countPendingApprovals() {
        return approvalRepository.countByStatus("PENDING");
    }
}
