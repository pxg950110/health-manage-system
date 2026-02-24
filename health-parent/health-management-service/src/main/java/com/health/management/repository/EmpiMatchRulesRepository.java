package com.health.management.repository;

import com.health.management.entity.EmpiMatchRules;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmpiMatchRulesRepository extends JpaRepository<EmpiMatchRules, Long> {
    
    List<EmpiMatchRules> findByIsActiveTrueOrderByPriorityAsc();
    
    List<EmpiMatchRules> findByRuleTypeOrderByPriorityAsc(String ruleType);
    
    @Query("SELECT e FROM EmpiMatchRules e WHERE e.isActive = true ORDER BY e.priority ASC")
    List<EmpiMatchRules> findAllActiveRules();
}
