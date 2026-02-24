package com.health.management.repository;

import com.health.management.entity.EmpiMergeLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmpiMergeLogRepository extends JpaRepository<EmpiMergeLog, Long> {
    
    List<EmpiMergeLog> findByMasterEmpiIdOrderByMergeTimeDesc(Long masterEmpiId);
    
    List<EmpiMergeLog> findByMergedEmpiIdOrderByMergeTimeDesc(Long mergedEmpiId);
    
    @Query("SELECT e FROM EmpiMergeLog e WHERE e.masterEmpiId = :masterEmpiId AND e.rollbackTime IS NULL")
    List<EmpiMergeLog> findActiveMergesByMasterEmpiId(@Param("masterEmpiId") Long masterEmpiId);
    
    @Query("SELECT e FROM EmpiMergeLog e WHERE e.mergedEmpiId = :mergedEmpiId AND e.rollbackTime IS NULL")
    Optional<EmpiMergeLog> findActiveMergeByMergedEmpiId(@Param("mergedEmpiId") Long mergedEmpiId);
}
