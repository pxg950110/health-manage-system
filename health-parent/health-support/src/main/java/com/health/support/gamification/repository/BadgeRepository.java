package com.health.support.gamification.repository;

import com.health.support.gamification.entity.Badge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 徽章Repository
 */
@Repository
public interface BadgeRepository extends JpaRepository<Badge, Long> {

    /**
     * 根据编码查找
     */
    Badge findByCode(String code);

    /**
     * 根据类别查找
     */
    List<Badge> findByCategory(Badge.BadgeCategory category);

    /**
     * 根据级别查找
     */
    List<Badge> findByLevel(Badge.BadgeLevel level);

    /**
     * 查找激活的徽章
     */
    List<Badge> findByIsActiveTrue();

    /**
     * 查找稀有徽章
     */
    List<Badge> findByIsRareTrue();
}
