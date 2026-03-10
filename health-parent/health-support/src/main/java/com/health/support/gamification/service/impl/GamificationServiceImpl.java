package com.health.support.gamification.service.impl;

import com.health.support.gamification.entity.*;
import com.health.support.gamification.entity.PointsTransaction.TransactionType;
import com.health.support.gamification.entity.Leaderboard.PeriodType;
import com.health.support.gamification.repository.*;
import com.health.support.gamification.service.GamificationService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 激励系统服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GamificationServiceImpl implements GamificationService {

    private final UserPointsRepository userPointsRepository;
    private final BadgeRepository badgeRepository;
    private final UserBadgeRepository userBadgeRepository;
    private final DailyTaskRepository dailyTaskRepository;
    private final UserTaskRepository userTaskRepository;
    private final RewardRepository rewardRepository;
    private final RewardRedemptionRepository rewardRedemptionRepository;
    private final LeaderboardRepository leaderboardRepository;
    private final PointsTransactionRepository pointsTransactionRepository;

    // ========== 积分相关 ==========

    @Override
    public UserPoints getUserPoints(Long patientId) {
        return userPointsRepository.findByPatientId(patientId)
                .orElseGet(() -> createDefaultUserPoints(patientId));
    }

    @Override
    @Transactional
    public void addPoints(Long patientId, Integer points, PointsTransaction.TransactionType type, String description) {
        UserPoints userPoints = getUserPoints(patientId);
        Integer before = userPoints.getTotalPoints();

        userPoints.setTotalPoints(before + points);
        userPoints.setAvailablePoints(userPoints.getAvailablePoints() + points);

        // 检查是否升级
        checkLevelUp(userPoints);

        userPointsRepository.save(userPoints);

        // 记录交易
        PointsTransaction transaction = new PointsTransaction();
        transaction.setPatientId(patientId);
        transaction.setTransactionType(type);
        transaction.setPointsChange(points);
        transaction.setPointsBefore(before);
        transaction.setPointsAfter(userPoints.getTotalPoints());
        transaction.setDescription(description);
        pointsTransactionRepository.save(transaction);

        log.info("Added {} points to patient {}. Total: {}", points, patientId, userPoints.getTotalPoints());
    }

    @Override
    @Transactional
    public boolean deductPoints(Long patientId, Integer points, String description) {
        UserPoints userPoints = getUserPoints(patientId);
        if (userPoints.getAvailablePoints() < points) {
            log.warn("Insufficient points for patient {}. Required: {}, Available: {}",
                    patientId, points, userPoints.getAvailablePoints());
            return false;
        }

        Integer before = userPoints.getTotalPoints();
        userPoints.setAvailablePoints(userPoints.getAvailablePoints() - points);
        userPoints.setUsedPoints(userPoints.getUsedPoints() + points);

        userPointsRepository.save(userPoints);

        // 记录交易
        PointsTransaction transaction = new PointsTransaction();
        transaction.setPatientId(patientId);
        transaction.setTransactionType(TransactionType.REWARD_REDEMPTION);
        transaction.setPointsChange(-points);
        transaction.setPointsBefore(before);
        transaction.setPointsAfter(userPoints.getTotalPoints());
        transaction.setDescription(description);
        pointsTransactionRepository.save(transaction);

        log.info("Deducted {} points from patient {}. Remaining: {}", points, patientId, userPoints.getAvailablePoints());
        return true;
    }

    @Override
    public List<PointsTransaction> getPointsTransactions(Long patientId) {
        return pointsTransactionRepository.findByPatientIdOrderByCreatedAtDesc(patientId);
    }

    // ========== 签到相关 ==========

    @Override
    @Transactional
    public CheckInResult checkIn(Long patientId) {
        UserPoints userPoints = getUserPoints(patientId);
        LocalDate today = LocalDate.now();
        LocalDateTime now = LocalDateTime.now();

        // 检查今天是否已签到
        if (userPoints.getLastCheckInDate() != null &&
            userPoints.getLastCheckInDate().toLocalDate().equals(today)) {
            return new CheckInResult(false, userPoints.getConsecutiveDays(), 0, "今日已签到");
        }

        // 检查是否连续签到
        LocalDate yesterday = today.minusDays(1);
        if (userPoints.getLastCheckInDate() != null &&
            userPoints.getLastCheckInDate().toLocalDate().equals(yesterday)) {
            userPoints.setConsecutiveDays(userPoints.getConsecutiveDays() + 1);
        } else {
            userPoints.setConsecutiveDays(1);
        }

        // 计算签到奖励
        Integer points = calculateCheckInPoints(userPoints.getConsecutiveDays());
        userPoints.setLastCheckInDate(now);
        userPointsRepository.save(userPoints);

        addPoints(patientId, points, TransactionType.CHECK_IN,
                "连续签到" + userPoints.getConsecutiveDays() + "天");

        // 检查徽章
        checkAndAwardBadges(patientId);

        String message = String.format("签到成功！连续签到%d天，获得%d积分",
                userPoints.getConsecutiveDays(), points);
        return new CheckInResult(true, userPoints.getConsecutiveDays(), points, message);
    }

    @Override
    public CheckInStatus getCheckInStatus(Long patientId) {
        UserPoints userPoints = getUserPoints(patientId);
        LocalDate today = LocalDate.now();
        boolean checkedToday = userPoints.getLastCheckInDate() != null &&
                userPoints.getLastCheckInDate().toLocalDate().equals(today);
        return new CheckInStatus(checkedToday, userPoints.getConsecutiveDays(),
                userPoints.getLastCheckInDate() != null ?
                        userPoints.getLastCheckInDate().toLocalDate() : null);
    }

    private Integer calculateCheckInPoints(Integer consecutiveDays) {
        // 基础积分
        Integer basePoints = 10;
        // 连续奖励
        if (consecutiveDays >= 30) return basePoints + 50;
        if (consecutiveDays >= 14) return basePoints + 30;
        if (consecutiveDays >= 7) return basePoints + 20;
        if (consecutiveDays >= 3) return basePoints + 10;
        return basePoints;
    }

    // ========== 徽章相关 ==========

    @Override
    public List<Badge> getAllBadges() {
        return badgeRepository.findByIsActiveTrue();
    }

    @Override
    public List<UserBadge> getUserBadges(Long patientId) {
        return userBadgeRepository.findByPatientIdOrderByEarnedAtDesc(patientId);
    }

    @Override
    @Transactional
    public boolean awardBadge(Long patientId, Long badgeId) {
        // 检查是否已获得
        if (userBadgeRepository.findByPatientIdAndBadgeId(patientId, badgeId) != null) {
            return false;
        }

        Badge badge = badgeRepository.findById(badgeId).orElse(null);
        if (badge == null || !badge.getIsActive()) {
            return false;
        }

        UserBadge userBadge = new UserBadge();
        userBadge.setPatientId(patientId);
        userBadge.setBadgeId(badgeId);
        userBadge.setEarnedAt(LocalDateTime.now());
        userBadgeRepository.save(userBadge);

        // 给予徽章奖励积分
        if (badge.getRewardPoints() > 0) {
            addPoints(patientId, badge.getRewardPoints(),
                    TransactionType.BADGE_EARNED,
                    "获得徽章: " + badge.getName());
        }

        log.info("Awarded badge {} to patient {}", badge.getName(), patientId);
        return true;
    }

    @Override
    public void checkAndAwardBadges(Long patientId) {
        UserPoints userPoints = getUserPoints(patientId);

        // 检查签到徽章
        if (userPoints.getConsecutiveDays() >= 7) {
            awardBadgeByCode(patientId, "CHECK_IN_7");
        }
        if (userPoints.getConsecutiveDays() >= 30) {
            awardBadgeByCode(patientId, "CHECK_IN_30");
        }

        // 检查等级徽章
        if (userPoints.getCurrentLevel() >= 5) {
            awardBadgeByCode(patientId, "LEVEL_5");
        }
        if (userPoints.getCurrentLevel() >= 10) {
            awardBadgeByCode(patientId, "LEVEL_10");
        }

        // 检查任务徽章
        Long todayCompleted = userTaskRepository.countTodayCompletedTasks(patientId, LocalDate.now());
        if (todayCompleted >= 3) {
            awardBadgeByCode(patientId, "TASK_MASTER");
        }
    }

    private boolean awardBadgeByCode(Long patientId, String code) {
        Badge badge = badgeRepository.findByCode(code);
        if (badge != null) {
            return awardBadge(patientId, badge.getId());
        }
        return false;
    }

    // ========== 任务相关 ==========

    @Override
    public List<DailyTask> getDailyTasks() {
        return dailyTaskRepository.findByIsDailyTrueAndIsActiveTrueOrderBySortOrder();
    }

    @Override
    public List<UserTask> getUserTasks(Long patientId, LocalDate date) {
        // 获取每日任务
        List<DailyTask> dailyTasks = getDailyTasks();
        List<UserTask> userTasks = new ArrayList<>();

        for (DailyTask task : dailyTasks) {
            UserTask userTask = userTaskRepository
                    .findByPatientIdAndTaskIdAndTaskDate(patientId, task.getId(), date)
                    .orElseGet(() -> createUserTask(patientId, task, date));
            userTasks.add(userTask);
        }

        return userTasks;
    }

    @Override
    @Transactional
    public UserTask updateTaskProgress(Long patientId, Long taskId, Integer currentValue) {
        LocalDate today = LocalDate.now();
        
        // 首先检查任务是否存在
        DailyTask task = dailyTaskRepository.findById(taskId).orElse(null);
        if (task == null) {
            log.warn("Task not found with id: {}", taskId);
            return null;
        }
        
        UserTask userTask = userTaskRepository
                .findByPatientIdAndTaskIdAndTaskDate(patientId, taskId, today)
                .orElseGet(() -> createUserTaskInternal(patientId, task, today));

        if (userTask == null) {
            return null;
        }

        userTask.setCurrentValue(currentValue);

        // 检查是否完成
        if (currentValue >= task.getTargetValue()) {
            userTask.setStatus(UserTask.TaskStatus.COMPLETED);
            userTask.setCompletedAt(LocalDateTime.now());
        }

        return userTaskRepository.save(userTask);
    }

    private UserTask createUserTaskInternal(Long patientId, DailyTask task, LocalDate date) {
        if (task == null) return null;

        UserTask userTask = new UserTask();
        userTask.setPatientId(patientId);
        userTask.setTaskId(task.getId());
        userTask.setTaskDate(date);
        userTask.setCurrentValue(0);
        userTask.setStatus(UserTask.TaskStatus.NOT_STARTED);
        return userTaskRepository.save(userTask);
    }

    @Override
    @Transactional
    public boolean claimTaskReward(Long patientId, Long userTaskId) {
        UserTask userTask = userTaskRepository.findById(userTaskId).orElse(null);
        if (userTask == null || !userTask.getPatientId().equals(patientId)) {
            return false;
        }

        if (userTask.getStatus() != UserTask.TaskStatus.COMPLETED || userTask.getIsClaimed()) {
            return false;
        }

        DailyTask task = dailyTaskRepository.findById(userTask.getTaskId()).orElse(null);
        if (task == null) {
            return false;
        }

        // 给予奖励
        if (task.getRewardPoints() > 0) {
            addPoints(patientId, task.getRewardPoints(),
                    TransactionType.TASK_REWARD,
                    "完成任务: " + task.getName());
        }

        // 增加经验值
        UserPoints userPoints = getUserPoints(patientId);
        if (task.getRewardExp() > 0) {
            userPoints.setCurrentExp(userPoints.getCurrentExp() + task.getRewardExp());
            checkLevelUp(userPoints);
            userPointsRepository.save(userPoints);
        }

        userTask.setIsClaimed(true);
        userTask.setClaimedAt(LocalDateTime.now());
        userTask.setStatus(UserTask.TaskStatus.CLAIMED);
        userTaskRepository.save(userTask);

        // 检查徽章
        checkAndAwardBadges(patientId);

        return true;
    }

    private UserTask createUserTask(Long patientId, DailyTask task, LocalDate date) {
        return createUserTaskInternal(patientId, task, date);
    }

    // ========== 排行榜相关 ==========

    @Override
    public List<LeaderboardEntry> getLeaderboard(Leaderboard.BoardType type, Leaderboard.PeriodType period, Integer limit) {
        LocalDate date = getDateForPeriod(period);

        List<Leaderboard> leaderboards = leaderboardRepository
                .findByBoardTypeAndPeriodAndBoardDateOrderByRankAsc(type, period, date);

        return leaderboards.stream()
                .limit(limit)
                .map(lb -> new LeaderboardEntry(
                        lb.getPatientId(),
                        "患者" + lb.getPatientId(), // 实际应从用户服务获取
                        lb.getRank(),
                        lb.getScore(),
                        lb.getTrend(),
                        lb.getChangeValue()))
                .collect(Collectors.toList());
    }

    @Override
    public Integer getUserRank(Long patientId, Leaderboard.BoardType type, Leaderboard.PeriodType period) {
        LocalDate date = getDateForPeriod(period);
        List<Leaderboard> leaderboards = leaderboardRepository
                .findByBoardTypeAndPeriodAndBoardDateOrderByRankAsc(type, period, date);

        for (Leaderboard lb : leaderboards) {
            if (lb.getPatientId().equals(patientId)) {
                return lb.getRank();
            }
        }
        return null;
    }

    // ========== 奖励兑换相关 ==========

    @Override
    public List<Reward> getAvailableRewards() {
        return rewardRepository.findAll().stream()
                .filter(Reward::getIsAvailable)
                .sorted(Comparator.comparing(Reward::getSortOrder))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public RewardRedemption redeemReward(Long patientId, Long rewardId, Integer quantity) {
        Reward reward = rewardRepository.findById(rewardId).orElse(null);
        if (reward == null || !reward.getIsAvailable()) {
            throw new IllegalArgumentException("奖励不存在或不可兑换");
        }

        Integer totalPoints = reward.getPointsRequired() * quantity;
        UserPoints userPoints = getUserPoints(patientId);

        if (userPoints.getAvailablePoints() < totalPoints) {
            throw new IllegalArgumentException("积分不足");
        }

        // 检查兑换限制
        if (reward.getRedemptionLimit() != null) {
            Long redeemedCount = rewardRedemptionRepository.countUserRedemptions(patientId, rewardId);
            if (redeemedCount >= reward.getRedemptionLimit()) {
                throw new IllegalArgumentException("超过兑换限制");
            }
        }

        // 扣减积分
        deductPoints(patientId, totalPoints, "兑换: " + reward.getName());

        // 创建兑换记录
        RewardRedemption redemption = new RewardRedemption();
        redemption.setPatientId(patientId);
        redemption.setRewardId(rewardId);
        redemption.setPointsSpent(totalPoints);
        redemption.setQuantity(quantity);
        redemption.setStatus(RewardRedemption.RedemptionStatus.PENDING);
        redemption.setRedeemedAt(LocalDateTime.now());
        return rewardRedemptionRepository.save(redemption);
    }

    @Override
    public List<RewardRedemption> getUserRedemptions(Long patientId) {
        return rewardRedemptionRepository.findByPatientIdOrderByRedeemedAtDesc(patientId);
    }

    // ========== 辅助方法 ==========

    private UserPoints createDefaultUserPoints(Long patientId) {
        UserPoints userPoints = new UserPoints();
        userPoints.setPatientId(patientId);
        userPoints.setTotalPoints(0);
        userPoints.setAvailablePoints(0);
        userPoints.setUsedPoints(0);
        userPoints.setCurrentLevel(1);
        userPoints.setCurrentExp(0);
        userPoints.setNextLevelExp(100);
        userPoints.setConsecutiveDays(0);
        return userPointsRepository.save(userPoints);
    }

    private void checkLevelUp(UserPoints userPoints) {
        while (userPoints.getCurrentExp() >= userPoints.getNextLevelExp()) {
            userPoints.setCurrentExp(userPoints.getCurrentExp() - userPoints.getNextLevelExp());
            userPoints.setCurrentLevel(userPoints.getCurrentLevel() + 1);
            // 升级所需经验递增
            userPoints.setNextLevelExp(userPoints.getNextLevelExp() + 50);

            log.info("User {} leveled up to level {}", userPoints.getPatientId(), userPoints.getCurrentLevel());

            // 升级奖励
            addPoints(userPoints.getPatientId(), userPoints.getCurrentLevel() * 10,
                    PointsTransaction.TransactionType.LEVEL_UP,
                    "升级到" + userPoints.getCurrentLevel() + "级");
        }
    }

    private LocalDate getDateForPeriod(PeriodType period) {
        return switch (period) {
            case DAILY -> LocalDate.now();
            case WEEKLY -> LocalDate.now().minusDays(LocalDate.now().getDayOfWeek().getValue() - 1);
            case MONTHLY -> LocalDate.now().withDayOfMonth(1);
            case ALL_TIME -> LocalDate.of(2000, 1, 1);
        };
    }

    // ========== 定时任务：刷新排行榜 ==========

    @Scheduled(cron = "0 0 1 * * ?") // 每天凌晨1点执行
    @Transactional
    public void refreshLeaderboards() {
        log.info("Refreshing leaderboards...");

        // 刷新积分榜
        refreshPointsLeaderboard();
        // 刷新等级榜
        refreshLevelLeaderboard();
        // 刷新签到天数榜
        refreshCheckInDaysLeaderboard();

        log.info("Leaderboard refresh completed");
    }

    private void refreshPointsLeaderboard() {
        LocalDate today = LocalDate.now();
        int rank = 1;
        for (UserPoints up : userPointsRepository.findLeaderboard()) {
            Leaderboard lb = new Leaderboard();
            lb.setPatientId(up.getPatientId());
            lb.setBoardType(Leaderboard.BoardType.POINTS);
            lb.setPeriod(Leaderboard.PeriodType.ALL_TIME);
            lb.setBoardDate(today);
            lb.setRank(rank++);
            lb.setScore(up.getTotalPoints());
            leaderboardRepository.save(lb);
        }
    }

    private void refreshLevelLeaderboard() {
        LocalDate today = LocalDate.now();
        int rank = 1;
        for (UserPoints up : userPointsRepository.findLeaderboard()) {
            Leaderboard lb = new Leaderboard();
            lb.setPatientId(up.getPatientId());
            lb.setBoardType(Leaderboard.BoardType.LEVEL);
            lb.setPeriod(Leaderboard.PeriodType.ALL_TIME);
            lb.setBoardDate(today);
            lb.setRank(rank++);
            lb.setScore(up.getCurrentLevel());
            leaderboardRepository.save(lb);
        }
    }

    private void refreshCheckInDaysLeaderboard() {
        LocalDate today = LocalDate.now();
        int rank = 1;
        for (UserPoints up : userPointsRepository.findLeaderboard()) {
            Leaderboard lb = new Leaderboard();
            lb.setPatientId(up.getPatientId());
            lb.setBoardType(Leaderboard.BoardType.CHECK_IN_DAYS);
            lb.setPeriod(Leaderboard.PeriodType.ALL_TIME);
            lb.setBoardDate(today);
            lb.setRank(rank++);
            lb.setScore(up.getConsecutiveDays());
            leaderboardRepository.save(lb);
        }
    }

    // ========== 定时任务：刷新每日任务 ==========

    @Scheduled(cron = "0 0 0 * * ?") // 每天凌晨0点执行
    public void refreshDailyTasks() {
        log.info("Refreshing daily tasks...");
        // 可以在这里重置任务状态等操作
        log.info("Daily tasks refresh completed");
    }
}
