package com.health.support.gamification.controller;

import com.health.support.gamification.entity.*;
import com.health.support.gamification.service.GamificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * 激励系统Controller
 */
@Tag(name = "Gamification", description = "健康激励系统API")
@RestController
@RequestMapping("/api/gamification")
@RequiredArgsConstructor
public class GamificationController {

    private final GamificationService gamificationService;

    // ========== 积分相关 ==========

    @Operation(summary = "获取用户积分信息", description = "获取指定患者的积分、等级等信息")
    @GetMapping("/points/{patientId}")
    public ResponseEntity<UserPoints> getUserPoints(
            @Parameter(description = "患者ID") @PathVariable Long patientId) {
        return ResponseEntity.ok(gamificationService.getUserPoints(patientId));
    }

    @Operation(summary = "获取积分交易记录", description = "获取用户的积分交易历史")
    @GetMapping("/points/{patientId}/transactions")
    public ResponseEntity<List<PointsTransaction>> getPointsTransactions(
            @Parameter(description = "患者ID") @PathVariable Long patientId) {
        return ResponseEntity.ok(gamificationService.getPointsTransactions(patientId));
    }

    // ========== 签到相关 ==========

    @Operation(summary = "用户签到", description = "用户每日签到获取积分")
    @PostMapping("/check-in/{patientId}")
    public ResponseEntity<GamificationService.CheckInResult> checkIn(
            @Parameter(description = "患者ID") @PathVariable Long patientId) {
        return ResponseEntity.ok(gamificationService.checkIn(patientId));
    }

    @Operation(summary = "获取签到状态", description = "获取用户今日签到状态和连续签到天数")
    @GetMapping("/check-in/{patientId}/status")
    public ResponseEntity<GamificationService.CheckInStatus> getCheckInStatus(
            @Parameter(description = "患者ID") @PathVariable Long patientId) {
        return ResponseEntity.ok(gamificationService.getCheckInStatus(patientId));
    }

    // ========== 徽章相关 ==========

    @Operation(summary = "获取所有徽章", description = "获取系统中可获得的全部徽章列表")
    @GetMapping("/badges")
    public ResponseEntity<List<Badge>> getAllBadges() {
        return ResponseEntity.ok(gamificationService.getAllBadges());
    }

    @Operation(summary = "获取用户徽章", description = "获取用户已获得的所有徽章")
    @GetMapping("/badges/{patientId}")
    public ResponseEntity<List<UserBadge>> getUserBadges(
            @Parameter(description = "患者ID") @PathVariable Long patientId) {
        return ResponseEntity.ok(gamificationService.getUserBadges(patientId));
    }

    @Operation(summary = "颁发徽章", description = "为用户颁发指定徽章")
    @PostMapping("/badges/{patientId}/award/{badgeId}")
    public ResponseEntity<Boolean> awardBadge(
            @Parameter(description = "患者ID") @PathVariable Long patientId,
            @Parameter(description = "徽章ID") @PathVariable Long badgeId) {
        return ResponseEntity.ok(gamificationService.awardBadge(patientId, badgeId));
    }

    // ========== 任务相关 ==========

    @Operation(summary = "获取每日任务", description = "获取今日可完成的任务列表")
    @GetMapping("/tasks/daily")
    public ResponseEntity<List<DailyTask>> getDailyTasks() {
        return ResponseEntity.ok(gamificationService.getDailyTasks());
    }

    @Operation(summary = "获取用户任务进度", description = "获取用户在指定日期的任务完成情况")
    @GetMapping("/tasks/{patientId}")
    public ResponseEntity<List<UserTask>> getUserTasks(
            @Parameter(description = "患者ID") @PathVariable Long patientId,
            @Parameter(description = "日期") @RequestParam(defaultValue = "#{T(java.time.LocalDate).now()}") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(gamificationService.getUserTasks(patientId, date));
    }

    @Operation(summary = "更新任务进度", description = "更新用户任务的完成进度")
    @PutMapping("/tasks/{patientId}/{taskId}/progress")
    public ResponseEntity<UserTask> updateTaskProgress(
            @Parameter(description = "患者ID") @PathVariable Long patientId,
            @Parameter(description = "任务ID") @PathVariable Long taskId,
            @RequestBody ProgressUpdateRequest request) {
        return ResponseEntity.ok(gamificationService.updateTaskProgress(patientId, taskId, request.getCurrentValue()));
    }

    @Operation(summary = "领取任务奖励", description = "领取已完成任务的奖励")
    @PostMapping("/tasks/{patientId}/{userTaskId}/claim")
    public ResponseEntity<Boolean> claimTaskReward(
            @Parameter(description = "患者ID") @PathVariable Long patientId,
            @Parameter(description = "用户任务ID") @PathVariable Long userTaskId) {
        return ResponseEntity.ok(gamificationService.claimTaskReward(patientId, userTaskId));
    }

    // ========== 排行榜相关 ==========

    @Operation(summary = "获取排行榜", description = "获取指定类型和周期的排行榜")
    @GetMapping("/leaderboard")
    public ResponseEntity<List<GamificationService.LeaderboardEntry>> getLeaderboard(
            @Parameter(description = "排行榜类型") @RequestParam(defaultValue = "POINTS") Leaderboard.BoardType type,
            @Parameter(description = "统计周期") @RequestParam(defaultValue = "ALL_TIME") Leaderboard.PeriodType period,
            @Parameter(description = "返回数量") @RequestParam(defaultValue = "100") Integer limit) {
        return ResponseEntity.ok(gamificationService.getLeaderboard(type, period, limit));
    }

    @Operation(summary = "获取用户排名", description = "获取用户在指定排行榜中的排名")
    @GetMapping("/leaderboard/{patientId}/rank")
    public ResponseEntity<Integer> getUserRank(
            @Parameter(description = "患者ID") @PathVariable Long patientId,
            @Parameter(description = "排行榜类型") @RequestParam(defaultValue = "POINTS") Leaderboard.BoardType type,
            @Parameter(description = "统计周期") @RequestParam(defaultValue = "ALL_TIME") Leaderboard.PeriodType period) {
        return ResponseEntity.ok(gamificationService.getUserRank(patientId, type, period));
    }

    // ========== 奖励兑换相关 ==========

    @Operation(summary = "获取可兑换奖励", description = "获取当前可兑换的奖励列表")
    @GetMapping("/rewards")
    public ResponseEntity<List<Reward>> getAvailableRewards() {
        return ResponseEntity.ok(gamificationService.getAvailableRewards());
    }

    @Operation(summary = "兑换奖励", description = "使用积分兑换奖励")
    @PostMapping("/rewards/{patientId}/redeem/{rewardId}")
    public ResponseEntity<RewardRedemption> redeemReward(
            @Parameter(description = "患者ID") @PathVariable Long patientId,
            @Parameter(description = "奖励ID") @PathVariable Long rewardId,
            @RequestBody RewardRedemptionRequest request) {
        return ResponseEntity.ok(gamificationService.redeemReward(patientId, rewardId, request.getQuantity()));
    }

    @Operation(summary = "获取兑换记录", description = "获取用户的奖励兑换历史")
    @GetMapping("/rewards/{patientId}/history")
    public ResponseEntity<List<RewardRedemption>> getUserRedemptions(
            @Parameter(description = "患者ID") @PathVariable Long patientId) {
        return ResponseEntity.ok(gamificationService.getUserRedemptions(patientId));
    }

    // ========== 请求DTO ==========

    public static class ProgressUpdateRequest {
        private Integer currentValue;

        public Integer getCurrentValue() { return currentValue; }
        public void setCurrentValue(Integer currentValue) { this.currentValue = currentValue; }
    }

    public static class RewardRedemptionRequest {
        private Integer quantity = 1;

        public Integer getQuantity() { return quantity; }
        public void setQuantity(Integer quantity) { this.quantity = quantity; }
    }
}
