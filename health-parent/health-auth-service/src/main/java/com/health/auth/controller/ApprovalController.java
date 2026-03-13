package com.health.auth.controller;

import com.health.auth.dto.ApprovalDecision;
import com.health.auth.dto.ApprovalRequest;
import com.health.auth.entity.Approval;
import com.health.auth.service.ApprovalService;
import com.health.common.dto.Result;
import com.health.common.security.RequireAdmin;
import com.health.common.security.RequireUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 审批控制器
 * 
 * 提供审批相关的 API 接口，包括提交审批、审批处理、查询等
 */
@Slf4j
@RestController
@RequestMapping("/api/approval")
@RequiredArgsConstructor
@Tag(name = "审批管理", description = "审批流程相关接口")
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
    @Operation(summary = "提交审批", description = "提交新的审批申请，需要管理员审核")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "提交成功"),
        @ApiResponse(responseCode = "401", description = "未登录或无权限"),
        @ApiResponse(responseCode = "400", description = "请求参数错误")
    })
    public Result<Approval> submitApproval(
            @Parameter(description = "审批请求信息", required = true)
            @Valid @RequestBody ApprovalRequest request) {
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
    @Operation(summary = "审批通过", description = "管理员审批通过申请")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "审批成功"),
        @ApiResponse(responseCode = "401", description = "未登录或无管理员权限"),
        @ApiResponse(responseCode = "404", description = "审批记录不存在"),
        @ApiResponse(responseCode = "400", description = "审批状态不允许该操作")
    })
    public Result<Approval> approve(
            @Parameter(description = "审批ID", required = true, example = "1")
            @PathVariable Long id,
            @Parameter(description = "审批决定（审批意见）", required = true)
            @RequestBody ApprovalDecision decision) {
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
    @Operation(summary = "审批拒绝", description = "管理员拒绝审批申请")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "拒绝成功"),
        @ApiResponse(responseCode = "401", description = "未登录或无管理员权限"),
        @ApiResponse(responseCode = "404", description = "审批记录不存在"),
        @ApiResponse(responseCode = "400", description = "审批状态不允许该操作")
    })
    public Result<Approval> reject(
            @Parameter(description = "审批ID", required = true, example = "1")
            @PathVariable Long id,
            @Parameter(description = "审批决定（拒绝原因）", required = true)
            @RequestBody ApprovalDecision decision) {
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
    @Operation(summary = "查询待审批列表", description = "查询所有待审批的申请，仅管理员可访问")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "查询成功"),
        @ApiResponse(responseCode = "401", description = "未登录或无管理员权限")
    })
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
    @Operation(summary = "查询我的审批", description = "查询当前用户提交的所有审批记录")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "查询成功"),
        @ApiResponse(responseCode = "401", description = "未登录")
    })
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
    @Operation(summary = "查询审批详情", description = "根据ID查询审批记录的详细信息")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "查询成功"),
        @ApiResponse(responseCode = "401", description = "未登录"),
        @ApiResponse(responseCode = "404", description = "审批记录不存在")
    })
    public Result<Approval> getApproval(
            @Parameter(description = "审批ID", required = true, example = "1")
            @PathVariable Long id) {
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
    @Operation(summary = "取消审批", description = "取消自己提交的待审批申请")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "取消成功"),
        @ApiResponse(responseCode = "401", description = "未登录"),
        @ApiResponse(responseCode = "404", description = "审批记录不存在"),
        @ApiResponse(responseCode = "403", description = "无权取消该审批"),
        @ApiResponse(responseCode = "400", description = "审批状态不允许取消")
    })
    public Result<Approval> cancelApproval(
            @Parameter(description = "审批ID", required = true, example = "1")
            @PathVariable Long id) {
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
    @Operation(summary = "统计待审批数量", description = "统计当前待审批的申请数量")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "查询成功"),
        @ApiResponse(responseCode = "401", description = "未登录或无管理员权限")
    })
    public Result<Long> countPending() {
        long count = approvalService.countPendingApprovals();
        return Result.success(count);
    }
}
