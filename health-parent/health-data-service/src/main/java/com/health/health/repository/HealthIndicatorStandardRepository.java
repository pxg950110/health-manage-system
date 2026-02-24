package com.health.health.repository;

import com.health.health.entity.HealthIndicatorStandard;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface HealthIndicatorStandardRepository extends JpaRepository<HealthIndicatorStandard, Long> {
    Optional<HealthIndicatorStandard> findByIndicatorCode(String indicatorCode);
}
