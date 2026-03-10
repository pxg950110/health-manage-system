package com.health.datacenter.questionnaire.repository;

import com.health.datacenter.questionnaire.entity.UserQuestionnaire;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserQuestionnaireRepository extends JpaRepository<UserQuestionnaire, Long> {
    List<UserQuestionnaire> findByUserId(Long userId);
    Page<UserQuestionnaire> findByUserId(Long userId, Pageable pageable);
    Page<UserQuestionnaire> findByUserIdAndStatus(Long userId, String status, Pageable pageable);
    List<UserQuestionnaire> findByUserIdAndStatus(Long userId, String status);
    List<UserQuestionnaire> findByTemplateId(Long templateId);
}
