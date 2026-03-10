package com.health.support.gamification.repository;

import com.health.support.gamification.entity.RewardRedemption;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 奖励兑换记录Repository
 */
@Repository
public interface RewardRedemptionRepository extends JpaRepository<RewardRedemption, Long> {

    /**
     * 查找用户的兑换记录
     */
    List<RewardRedemption> findByPatientIdOrderByRedeemedAtDesc(Long patientId);

    /**
     * 根据状态查询
     */
    List<RewardRedemption> findByStatus(RewardRedemption.RedemptionStatus status);

    /**
     * 统计用户兑换次数
     */
    @Query("SELECT COUNT(rr) FROM RewardRedemption rr WHERE rr.patientId = :patientId AND rr.rewardId = :rewardId")
    Long countUserRedemptions(@Param("patientId") Long patientId, @Param("rewardId") Long rewardId);
}
