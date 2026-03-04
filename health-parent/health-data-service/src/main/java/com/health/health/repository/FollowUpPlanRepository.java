package com.health.health.repository;

import com.health.health.entity.FollowUpPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 随访计划Repository
 */
@Repository
public interface FollowUpPlanRepository extends JpaRepository<FollowUpPlan, Long> {

    List<FollowUpPlan> findByPatientIdOrderByCreatedTimeDesc(Long patientId);

    List<FollowUpPlan> findByChronicRecordId(Long chronicRecordId);

    List<FollowUpPlan> findByStatus(String status);

    List<FollowUpPlan> findByDiseaseId(Long diseaseId);

    List<FollowUpPlan> findByUserId(Long userId);
}
