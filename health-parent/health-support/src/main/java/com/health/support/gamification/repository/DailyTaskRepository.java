package com.health.support.gamification.repository;

import com.health.support.gamification.entity.DailyTask;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 每日任务Repository
 */
@Repository
public interface DailyTaskRepository extends JpaRepository<DailyTask, Long> {

    /**
     * 根据编码查找
     */
    DailyTask findByCode(String code);

    /**
     * 根据类别查找
     */
    List<DailyTask> findByCategory(DailyTask.TaskCategory category);

    /**
     * 查找激活的任务
     */
    List<DailyTask> findByIsActiveTrueOrderBySortOrder();

    /**
     * 查找每日任务
     */
    List<DailyTask> findByIsDailyTrueAndIsActiveTrueOrderBySortOrder();
}
