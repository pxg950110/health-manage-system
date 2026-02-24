package com.health.health.repository;

import com.health.health.entity.HealthRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HealthRecordRepository extends JpaRepository<HealthRecord, Long> {
    Page<HealthRecord> findByUserId(Long userId, Pageable pageable);
    Page<HealthRecord> findByUserIdAndDataType(Long userId, String dataType, Pageable pageable);
    List<HealthRecord> findByUserId(Long userId);
    List<HealthRecord> findByUserIdAndDataType(Long userId, String dataType);
    List<HealthRecord> findByUserIdAndDataType(Long userId, String dataType, Pageable pageable);
}
