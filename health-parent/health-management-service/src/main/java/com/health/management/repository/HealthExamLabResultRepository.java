package com.health.management.repository;

import com.health.management.entity.HealthExamLabResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HealthExamLabResultRepository extends JpaRepository<HealthExamLabResult, Long> {

    /**
     * 根据体检ID查询检验结果
     *
     * @param examId 体检ID
     * @return 检验结果列表
     */
    List<HealthExamLabResult> findByExamId(Long examId);

    List<HealthExamLabResult> findByExamIdOrderBySortOrder(Long examId);

    List<HealthExamLabResult> findByExamIdAndIsAbnormalTrue(Long examId);

    @Query("SELECT r FROM HealthExamLabResult r WHERE r.examId = :examId AND r.labCategory = :category ORDER BY r.sortOrder")
    List<HealthExamLabResult> findByExamIdAndCategory(@Param("examId") Long examId, @Param("category") String category);

    @Query("SELECT DISTINCT r.labCategory FROM HealthExamLabResult r WHERE r.examId = :examId ORDER BY r.labCategory")
    List<String> findCategoriesByExamId(@Param("examId") Long examId);

    @Query("SELECT COUNT(r) FROM HealthExamLabResult r WHERE r.examId = :examId AND r.isAbnormal = true")
    Long countAbnormalByExamId(@Param("examId") Long examId);
}
