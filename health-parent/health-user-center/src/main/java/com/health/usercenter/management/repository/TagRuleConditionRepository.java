package com.health.usercenter.management.repository;

import com.health.usercenter.management.entity.TagRuleCondition;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TagRuleConditionRepository extends JpaRepository<TagRuleCondition, Long> {
    
    List<TagRuleCondition> findByRuleId(Long ruleId);
    
    @Query("SELECT c FROM TagRuleCondition c WHERE c.ruleId = :ruleId ORDER BY c.id ASC")
    List<TagRuleCondition> findByRuleIdOrderByConditionOrder(@Param("ruleId") Long ruleId);
    
    @Query("SELECT c FROM TagRuleCondition c WHERE c.ruleId = :ruleId AND c.isActive = true ORDER BY c.id ASC")
    List<TagRuleCondition> findActiveByRuleId(@Param("ruleId") Long ruleId);
    
    void deleteByRuleId(Long ruleId);
}

