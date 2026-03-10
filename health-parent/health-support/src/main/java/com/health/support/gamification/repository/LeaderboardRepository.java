package com.health.support.gamification.repository;

import com.health.support.gamification.entity.Leaderboard;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * 排行榜Repository
 */
@Repository
public interface LeaderboardRepository extends JpaRepository<Leaderboard, Long> {

    /**
     * 获取指定类型和周期的排行榜
     */
    List<Leaderboard> findByBoardTypeAndPeriodAndBoardDateOrderByRankAsc(
            Leaderboard.BoardType boardType,
            Leaderboard.PeriodType period,
            LocalDate boardDate
    );

    /**
     * 获取用户在指定排行榜的记录
     */
    List<Leaderboard> findByPatientIdAndBoardTypeAndPeriodOrderByBoardDateDesc(
            Long patientId,
            Leaderboard.BoardType boardType,
            Leaderboard.PeriodType period
    );

    /**
     * 查找用户今天的排行榜记录
     */
    @Query("SELECT l FROM Leaderboard l WHERE l.patientId = :patientId AND l.boardDate = :date")
    List<Leaderboard> findTodayByPatientId(@Param("patientId") Long patientId, @Param("date") LocalDate date);
}
