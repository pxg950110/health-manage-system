package com.health.support.metadata.repository;

import com.health.support.metadata.entity.AnalysisTask;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 分析任务 Repository
 */
@Repository
public interface AnalysisTaskRepository extends JpaRepository<AnalysisTask, Long> {

    /**
     * 根据专病ID查找任务
     */
    List<AnalysisTask> findByDiseaseId(Long diseaseId);

    /**
     * 根据状态查找任务
     */
    List<AnalysisTask> findByStatus(String status);

    /**
     * 根据创建人查找任务
     */
    List<AnalysisTask> findByCreatedBy(Long createdBy);

    /**
     * 根据专病ID和状态查找任务
     */
    List<AnalysisTask> findByDiseaseIdAndStatus(Long diseaseId, String status);

    /**
     * 根据分析类型查找任务
     */
    List<AnalysisTask> findByAnalysisType(String analysisType);

    /**
     * 查找待处理的任务
     */
    @Query("SELECT t FROM AnalysisTask t WHERE t.status = 'pending' ORDER BY t.createdAt ASC")
    List<AnalysisTask> findPendingTasks();

    /**
     * 查找正在运行的任务
     */
    @Query("SELECT t FROM AnalysisTask t WHERE t.status = 'running' ORDER BY t.createdAt ASC")
    List<AnalysisTask> findRunningTasks();
}
