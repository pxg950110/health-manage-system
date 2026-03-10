package com.health.support.gamification.repository;

import com.health.support.gamification.entity.UserBadge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 用户徽章Repository
 */
@Repository
public interface UserBadgeRepository extends JpaRepository<UserBadge, Long> {

    /**
     * 查找用户的所有徽章
     */
    List<UserBadge> findByPatientIdOrderByEarnedAtDesc(Long patientId);

    /**
     * 查找用户的特定徽章
     */
    UserBadge findByPatientIdAndBadgeId(Long patientId, Long badgeId);

    /**
     * 统计用户徽章数量
     */
    @Query("SELECT COUNT(ub) FROM UserBadge ub WHERE ub.patientId = :patientId")
    Long countByPatientId(@Param("patientId") Long patientId);

    /**
     * 查找展示的徽章
     */
    List<UserBadge> findByPatientIdAndIsDisplayedTrueOrderByDisplayOrder(Long patientId);
}
