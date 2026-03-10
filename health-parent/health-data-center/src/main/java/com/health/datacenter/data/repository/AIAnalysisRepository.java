package com.health.datacenter.data.repository;

import com.health.datacenter.data.entity.AIAnalysis;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AIAnalysisRepository extends JpaRepository<AIAnalysis, Long> {
    Page<AIAnalysis> findByUserId(Long userId, Pageable pageable);
    Page<AIAnalysis> findByUserIdAndAnalysisType(Long userId, String analysisType, Pageable pageable);
    List<AIAnalysis> findByUserId(Long userId);
    List<AIAnalysis> findByUserIdAndAnalysisType(Long userId, String analysisType);
}
