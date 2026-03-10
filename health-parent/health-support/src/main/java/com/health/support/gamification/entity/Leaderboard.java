package com.health.support.gamification.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 排行榜实体
 */
@Data
@Entity
@Table(name = "leaderboards", indexes = {
        @Index(name = "idx_type", columnList = "board_type"),
        @Index(name = "idx_period", columnList = "period"),
        @Index(name = "idx_date", columnList = "board_date")
})
public class Leaderboard {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 患者ID
     */
    @Column(name = "patient_id", nullable = false)
    private Long patientId;

    /**
     * 排行榜类型
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "board_type", nullable = false, length = 50)
    private BoardType boardType;

    /**
     * 统计周期
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "period", nullable = false, length = 20)
    private PeriodType period;

    /**
     * 排行榜日期
     */
    @Column(name = "board_date", nullable = false)
    private LocalDate boardDate;

    /**
     * 排名
     */
    @Column(name = "rank")
    private Integer rank;

    /**
     * 积分值
     */
    @Column(name = "score", nullable = false)
    private Integer score;

    /**
     * 变化趋势（上升/下降/持平）
     */
    @Column(name = "trend", length = 10)
    private String trend;

    /**
     * 变化数值
     */
    @Column(name = "change_value")
    private Integer changeValue;

    /**
     * 创建时间
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    /**
     * 排行榜类型
     */
    public enum BoardType {
        POINTS,           // 积分榜
        LEVEL,            // 等级榜
        CHECK_IN_DAYS,    // 签到天数榜
        EXERCISE,         // 运动榜
        STEP_COUNT,       // 步数榜
        TASK_COMPLETION,  // 任务完成榜
        BADGE_COUNT       // 徽章数量榜
    }

    /**
     * 统计周期
     */
    public enum PeriodType {
        DAILY,    // 日榜
        WEEKLY,   // 周榜
        MONTHLY,  // 月榜
        ALL_TIME  // 总榜
    }
}
