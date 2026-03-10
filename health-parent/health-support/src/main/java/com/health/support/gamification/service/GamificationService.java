package com.health.support.gamification.service;

import com.health.support.gamification.entity.*;

import java.time.LocalDate;
import java.util.List;

/**
 * 激励系统服务接口
 */
public interface GamificationService {

    // ========== 积分相关 ==========

    /**
     * 获取用户积分信息
     */
    UserPoints getUserPoints(Long patientId);

    /**
     * 增加积分
     */
    void addPoints(Long patientId, Integer points, PointsTransaction.TransactionType type, String description);

    /**
     * 扣减积分
     */
    boolean deductPoints(Long patientId, Integer points, String description);

    /**
     * 获取积分交易记录
     */
    List<PointsTransaction> getPointsTransactions(Long patientId);

    // ========== 签到相关 ==========

    /**
     * 用户签到
     */
    CheckInResult checkIn(Long patientId);

    /**
     * 获取签到状态
     */
    CheckInStatus getCheckInStatus(Long patientId);

    // ========== 徽章相关 ==========

    /**
     * 获取所有徽章列表
     */
    List<Badge> getAllBadges();

    /**
     * 获取用户徽章
     */
    List<UserBadge> getUserBadges(Long patientId);

    /**
     * 颁发徽章
     */
    boolean awardBadge(Long patientId, Long badgeId);

    /**
     * 检查并自动颁发徽章
     */
    void checkAndAwardBadges(Long patientId);

    // ========== 任务相关 ==========

    /**
     * 获取每日任务列表
     */
    List<DailyTask> getDailyTasks();

    /**
     * 获取用户任务进度
     */
    List<UserTask> getUserTasks(Long patientId, LocalDate date);

    /**
     * 更新任务进度
     */
    UserTask updateTaskProgress(Long patientId, Long taskId, Integer currentValue);

    /**
     * 领取任务奖励
     */
    boolean claimTaskReward(Long patientId, Long userTaskId);

    // ========== 排行榜相关 ==========

    /**
     * 获取排行榜
     */
    List<LeaderboardEntry> getLeaderboard(Leaderboard.BoardType type, Leaderboard.PeriodType period, Integer limit);

    /**
     * 获取用户排名
     */
    Integer getUserRank(Long patientId, Leaderboard.BoardType type, Leaderboard.PeriodType period);

    // ========== 奖励兑换相关 ==========

    /**
     * 获取可兑换奖励列表
     */
    List<Reward> getAvailableRewards();

    /**
     * 兑换奖励
     */
    RewardRedemption redeemReward(Long patientId, Long rewardId, Integer quantity);

    /**
     * 获取用户兑换记录
     */
    List<RewardRedemption> getUserRedemptions(Long patientId);

    // ========== 内部类 ==========

    /**
     * 签到结果
     */
    class CheckInResult {
        private boolean success;
        private Integer consecutiveDays;
        private Integer pointsEarned;
        private String message;

        public CheckInResult(boolean success, Integer consecutiveDays, Integer pointsEarned, String message) {
            this.success = success;
            this.consecutiveDays = consecutiveDays;
            this.pointsEarned = pointsEarned;
            this.message = message;
        }

        public boolean isSuccess() { return success; }
        public Integer getConsecutiveDays() { return consecutiveDays; }
        public Integer getPointsEarned() { return pointsEarned; }
        public String getMessage() { return message; }
    }

    /**
     * 签到状态
     */
    class CheckInStatus {
        private boolean checkedToday;
        private Integer consecutiveDays;
        private LocalDate lastCheckInDate;

        public CheckInStatus(boolean checkedToday, Integer consecutiveDays, LocalDate lastCheckInDate) {
            this.checkedToday = checkedToday;
            this.consecutiveDays = consecutiveDays;
            this.lastCheckInDate = lastCheckInDate;
        }

        public boolean isCheckedToday() { return checkedToday; }
        public Integer getConsecutiveDays() { return consecutiveDays; }
        public LocalDate getLastCheckInDate() { return lastCheckInDate; }
    }

    /**
     * 排行榜条目
     */
    class LeaderboardEntry {
        private Long patientId;
        private String patientName;
        private Integer rank;
        private Integer score;
        private String trend;
        private Integer changeValue;

        public LeaderboardEntry(Long patientId, String patientName, Integer rank, Integer score, String trend, Integer changeValue) {
            this.patientId = patientId;
            this.patientName = patientName;
            this.rank = rank;
            this.score = score;
            this.trend = trend;
            this.changeValue = changeValue;
        }

        public Long getPatientId() { return patientId; }
        public String getPatientName() { return patientName; }
        public Integer getRank() { return rank; }
        public Integer getScore() { return score; }
        public String getTrend() { return trend; }
        public Integer getChangeValue() { return changeValue; }
    }
}
