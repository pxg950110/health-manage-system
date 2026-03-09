package com.health.auth.controller;

import com.health.auth.dto.ApprovalDecision;
import com.health.auth.dto.ApprovalRequest;
import com.health.auth.entity.Approval;
import com.health.auth.service.ApprovalService;
import com.health.common.dto.Result;
import com.health.common.security.RequireAdmin;
import com.health.common.security.RequireUser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 审批控制器
 * 
 * 提供审批相关的 API 接口
 */
@Slf4j
@RestController
@RequestMapping("/api/approval")
@RequiredArgsConstructor
public class ApprovalController {

    private final ApprovalService approvalService;

    /**
     * 提交审批
     * 
     * @param request 审批请求
     * @return 审批记录
     */
    @PostMapping
    @RequireUser
    public Result<Approval> submitApproval(@RequestBody ApprovalRequest request) {
        Approval approval = approvalService.submitApproval(request);
        return Result.success(approval);
    }

    /**
     * 审批通过
     * 
     * @param id 审批ID
     * @param decision 审批决定
     * @return 更新后的审批记录
     */
    @PostMapping("/{id}/approve")
    @RequireAdmin
    public Result<Approval> approve(@PathVariable Long id, @RequestBody ApprovalDecision decision) {
        Approval approval = approvalService.approve(id, decision);
        return Result.success(approval);
    }

    /**
     * 审批拒绝
     * 
     * @param id 审批ID
     * @param decision 审批决定
     * @return 更新后的审批记录
     */
    @PostMapping("/{id}/reject")
    @RequireAdmin
    public Result<Approval> reject(@PathVariable Long id, @RequestBody ApprovalDecision decision) {
        Approval approval = approvalService.reject(id, decision);
        return Result.success(approval);
    }

    /**
     * 查询待审批列表
     * 
     * @return 待审批列表
     */
    @GetMapping("/pending")
    @RequireAdmin
    public Result<List<Approval>> listPending() {
        List<Approval> approvals = approvalService.listPendingApprovals();
        return Result.success(approvals);
    }

    /**
     * 查询我提交的审批
     * 
     * @return 审批列表
     */
    @GetMapping("/my")
    @RequireUser
    public Result<List<Approval>> listMyApprovals() {
        List<Approval> approvals = approvalService.listMyApprovals();
        return Result.success(approvals);
    }

    /**
     * 查询审批详情
     * 
     * @param id 审批ID
     * @return 审批详情
     */
    @GetMapping("/{id}")
    @RequireUser
    public Result<Approval> getApproval(@PathVariable Long id) {
        Approval approval = approvalService.getApprovalById(id);
        return Result.success(approval);
    }

    /**
     * 取消审批
     * 
     * @param id 审批ID
     * @return 更新后的审批记录
     */
    @PostMapping("/{id}/cancel")
    @RequireUser
    public Result<Approval> cancelApproval(@PathVariable Long id) {
        Approval approval = approvalService.cancelApproval(id);
        return Result.success(approval);
    }

    /**
     * 统计待审批数量
     * 
     * @return 待审批数量
     */
    @GetMapping("/count")
    @RequireAdmin
    public Result<Long> countPending() {
        long count = approvalService.countPendingApprovals();
        return Result.success(count);
    }
}
