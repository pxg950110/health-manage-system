package com.health.health.repository;

import com.health.health.entity.AnomalyAlert;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AnomalyAlertRepository extends JpaRepository<AnomalyAlert, Long> {
    List<AnomalyAlert> findByUserId(Long userId);
    Page<AnomalyAlert> findByUserId(Long userId, Pageable pageable);
    List<AnomalyAlert> findByUserIdAndIsReadFalse(Long userId);
    List<AnomalyAlert> findByUserIdAndIsResolvedFalse(Long userId);
}
