package com.health.management.repository;

import com.health.management.entity.TagRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TagRuleRepository extends JpaRepository<TagRule, Long> {
    
    Optional<TagRule> findByRuleCode(String ruleCode);
    
    List<TagRule> findByTagId(Long tagId);
    
    List<TagRule> findByIsActiveTrueOrderByRulePriority();
    
    @Query("SELECT r FROM TagRule r WHERE r.triggerType = :triggerType AND r.isActive = true ORDER BY r.rulePriority")
    List<TagRule> findByTriggerType(@Param("triggerType") String triggerType);
    
    @Query("SELECT r FROM TagRule r WHERE r.isAutoExecute = true AND r.isActive = true ORDER BY r.rulePriority")
    List<TagRule> findAutoExecuteRules();
    
    boolean existsByRuleCode(String ruleCode);
}
