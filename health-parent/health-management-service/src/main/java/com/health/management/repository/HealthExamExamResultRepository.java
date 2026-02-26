package com.health.management.repository;

import com.health.management.entity.HealthExamExamResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HealthExamExamResultRepository extends JpaRepository<HealthExamExamResult, Long> {

    /**
     * 根据体检ID查询检查结果
     *
     * @param examId 体检ID
     * @return 检查结果列表
     */
    List<HealthExamExamResult> findByExamId(Long examId);

    List<HealthExamExamResult> findByExamIdOrderBySortOrder(Long examId);

    List<HealthExamExamResult> findByExamIdAndIsAbnormalTrue(Long examId);

    @Query("SELECT r FROM HealthExamExamResult r WHERE r.examId = :examId AND r.examCategory = :category ORDER BY r.sortOrder")
    List<HealthExamExamResult> findByExamIdAndCategory(@Param("examId") Long examId, @Param("category") String category);

    @Query("SELECT DISTINCT r.examCategory FROM HealthExamExamResult r WHERE r.examId = :examId ORDER BY r.examCategory")
    List<String> findCategoriesByExamId(@Param("examId") Long examId);

    @Query("SELECT COUNT(r) FROM HealthExamExamResult r WHERE r.examId = :examId AND r.isAbnormal = true")
    Long countAbnormalByExamId(@Param("examId") Long examId);
}
