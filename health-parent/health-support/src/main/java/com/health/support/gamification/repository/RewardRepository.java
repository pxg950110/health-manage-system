package com.health.support.gamification.repository;

import com.health.support.gamification.entity.Reward;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 奖励商品Repository
 */
@Repository
public interface RewardRepository extends JpaRepository<Reward, Long> {

    /**
     * 根据编码查找
     */
    Reward findByCode(String code);

    /**
     * 根据类别查找
     */
    List<Reward> findByCategory(Reward.RewardCategory category);

    /**
     * 查找可用的奖励
     */
    List<Reward> findByIsAvailableTrueOrderBySortOrder();

    /**
     * 按积分范围查找
     */
    @Query("SELECT r FROM Reward r WHERE r.isAvailable = true AND r.pointsRequired BETWEEN :minPoints AND :maxPoints ORDER BY r.pointsRequired")
    List<Reward> findByPointsRange(@Param("minPoints") Integer minPoints, @Param("maxPoints") Integer maxPoints);
}
