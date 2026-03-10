package com.health.support.gamification.repository;

import com.health.support.gamification.entity.UserPoints;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 用户积分Repository
 */
@Repository
public interface UserPointsRepository extends JpaRepository<UserPoints, Long> {

    /**
     * 根据患者ID查找
     */
    Optional<UserPoints> findByPatientId(Long patientId);

    /**
     * 查询积分排行榜
     */
    @Query("SELECT u FROM UserPoints u ORDER BY u.totalPoints DESC")
    Iterable<UserPoints> findLeaderboard();

    /**
     * 查询指定等级范围内的用户
     */
    @Query("SELECT u FROM UserPoints u WHERE u.currentLevel BETWEEN :minLevel AND :maxLevel ORDER BY u.currentLevel DESC")
    Iterable<UserPoints> findByLevelRange(@Param("minLevel") Integer minLevel, @Param("maxLevel") Integer maxLevel);

    /**
     * 统计用户总数
     */
    @Query("SELECT COUNT(u) FROM UserPoints u")
    Long countTotalUsers();
}
