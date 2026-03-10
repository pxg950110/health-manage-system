package com.health.datacenter.data.repository;

import com.health.datacenter.data.entity.FollowUpTask;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface FollowUpTaskRepository extends JpaRepository<FollowUpTask, Long> {
    
    List<FollowUpTask> findByPlanIdOrderByScheduledDateAsc(Long planId);
    
    List<FollowUpTask> findByPatientIdOrderByScheduledDateAsc(Long patientId);
    
    List<FollowUpTask> findByStatus(String status);
    
    List<FollowUpTask> findByScheduledDateBetween(LocalDateTime start, LocalDateTime end);
}
