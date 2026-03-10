package com.health.datacenter.data.repository;

import com.health.datacenter.data.entity.HealthRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface HealthRecordRepository extends JpaRepository<HealthRecord, Long> {
    
    /**
     * 根据患者ID分页查询健康记录
     */
    Page<HealthRecord> findByPatientId(Long patientId, Pageable pageable);
    
    /**
     * 根据患者ID和记录类型分页查询
     */
    Page<HealthRecord> findByPatientIdAndRecordType(Long patientId, String recordType, Pageable pageable);
    
    /**
     * 根据患者ID查询所有健康记录
     */
    List<HealthRecord> findByPatientId(Long patientId);
    
    /**
     * 根据患者ID和记录类型查询所有健康记录
     */
    List<HealthRecord> findByPatientIdAndRecordType(Long patientId, String recordType);
    
    /**
     * 根据患者ID和记录日期范围查询
     */
    List<HealthRecord> findByPatientIdAndRecordDateBetween(Long patientId, LocalDate startDate, LocalDate endDate);
}
