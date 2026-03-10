package com.health.usercenter.management.repository;

import com.health.usercenter.management.entity.TagRule;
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
    
    @Query("SELECT r FROM TagRule r WHERE r.isActive = true ORDER BY r.rulePriority")
    List<TagRule> findByIsActiveTrueOrderByRulePriority();

    @Query("SELECT r FROM TagRule r WHERE r.isActive = true AND r.autoExecute = true")
    List<TagRule> findAutoExecuteRules();

    boolean existsByRuleCode(String ruleCode);
}

