package com.health.management.repository;

import com.health.management.entity.TagRuleCondition;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TagRuleConditionRepository extends JpaRepository<TagRuleCondition, Long> {
    
    List<TagRuleCondition> findByRuleIdOrderByConditionGroupAscConditionOrderAsc(Long ruleId);
    
    @Query("SELECT c FROM TagRuleCondition c WHERE c.ruleId = :ruleId AND c.isActive = true ORDER BY c.conditionGroup, c.conditionOrder")
    List<TagRuleCondition> findActiveByRuleId(@Param("ruleId") Long ruleId);
    
    @Query("SELECT c FROM TagRuleCondition c WHERE c.ruleId = :ruleId AND c.conditionGroup = :group ORDER BY c.conditionOrder")
    List<TagRuleCondition> findByRuleIdAndConditionGroup(@Param("ruleId") Long ruleId, @Param("group") Integer group);
}
