package com.health.usercenter.management.repository;

import com.health.usercenter.management.entity.AiTagTask;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AiTagTaskRepository extends JpaRepository<AiTagTask, Long> {
    
    Optional<AiTagTask> findByTaskCode(String taskCode);
    
    List<AiTagTask> findByModelId(Long modelId);
    
    List<AiTagTask> findByStatus(String status);
    
    List<AiTagTask> findByCreatedBy(Long createdBy);
    
    @Query("SELECT t FROM AiTagTask t WHERE t.modelId = :modelId ORDER BY t.createdAt DESC")
    List<AiTagTask> findByModelIdOrderByCreatedAtDesc(@Param("modelId") Long modelId);
    
    @Query("SELECT t FROM AiTagTask t WHERE t.status = :status ORDER BY t.createdAt ASC")
    List<AiTagTask> findPendingTasks(@Param("status") String status);
    
    boolean existsByTaskCode(String taskCode);
}

