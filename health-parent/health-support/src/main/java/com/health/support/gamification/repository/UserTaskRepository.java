package com.health.support.gamification.repository;

import com.health.support.gamification.entity.UserTask;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * 用户任务Repository
 */
@Repository
public interface UserTaskRepository extends JpaRepository<UserTask, Long> {

    /**
     * 查找用户在指定日期的所有任务
     */
    List<UserTask> findByPatientIdAndTaskDateOrderByCreatedAtDesc(Long patientId, LocalDate taskDate);

    /**
     * 查找用户的特定任务
     */
    Optional<UserTask> findByPatientIdAndTaskIdAndTaskDate(Long patientId, Long taskId, LocalDate taskDate);

    /**
     * 统计用户已完成任务数
     */
    @Query("SELECT COUNT(ut) FROM UserTask ut WHERE ut.patientId = :patientId AND ut.status = 'COMPLETED'")
    Long countCompletedTasks(@Param("patientId") Long patientId);

    /**
     * 统计用户今日已完成任务数
     */
    @Query("SELECT COUNT(ut) FROM UserTask ut WHERE ut.patientId = :patientId AND ut.taskDate = :date AND ut.status = 'COMPLETED'")
    Long countTodayCompletedTasks(@Param("patientId") Long patientId, @Param("date") LocalDate date);
}
