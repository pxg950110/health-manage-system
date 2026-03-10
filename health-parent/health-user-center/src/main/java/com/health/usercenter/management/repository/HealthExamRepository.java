package com.health.usercenter.management.repository;

import com.health.usercenter.management.entity.HealthExam;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface HealthExamRepository extends JpaRepository<HealthExam, Long> {

    Optional<HealthExam> findByExamNo(String examNo);

    List<HealthExam> findByPatientIdOrderByExamDateDesc(Long patientId);

    List<HealthExam> findByEmpiOrderByExamDateDesc(String empi);

    /**
     * 根据EMPI ID查询体检记录
     *
     * @param empiId EMPI ID
     * @return 体检记录列表
     */
    @Query("SELECT e FROM HealthExam e WHERE e.empi = CAST(:empiId AS string) ORDER BY e.examDate DESC")
    List<HealthExam> findByEmpiIdOrderByExamDateDesc(Long empiId);

    Page<HealthExam> findByPatientId(Long patientId, Pageable pageable);

    Page<HealthExam> findByEmpi(String empi, Pageable pageable);

    @Query("SELECT e FROM HealthExam e WHERE " +
           "(:patientId IS NULL OR e.patientId = :patientId) AND " +
           "(:empi IS NULL OR e.empi = :empi) AND " +
           "(:examType IS NULL OR e.examType = :examType) AND " +
           "(:startDate IS NULL OR e.examDate >= :startDate) AND " +
           "(:endDate IS NULL OR e.examDate <= :endDate)")
    Page<HealthExam> findByConditions(
        @Param("patientId") Long patientId,
        @Param("empi") String empi,
        @Param("examType") String examType,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate,
        Pageable pageable
    );

    @Query("SELECT COUNT(e) FROM HealthExam e WHERE e.patientId = :patientId")
    Long countByPatientId(@Param("patientId") Long patientId);

    @Query("SELECT e FROM HealthExam e WHERE e.patientId = :patientId ORDER BY e.examDate DESC LIMIT 1")
    Optional<HealthExam> findLatestByPatientId(@Param("patientId") Long patientId);

    /**
     * 根据体检编号检查是否存在
     *
     * @param examNo 体检编号
     * @return 是否存在
     */
    boolean existsByExamNo(String examNo);

    /**
     * 根据日期范围查询体检记录
     *
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 体检记录列表
     */
    List<HealthExam> findByExamDateBetween(LocalDate startDate, LocalDate endDate);

    /**
     * 统计日期范围内的体检记录数量
     *
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 数量
     */
    @Query("SELECT COUNT(e) FROM HealthExam e WHERE e.examDate BETWEEN :startDate AND :endDate")
    Long countByDateRange(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    /**
     * 统计指定日期之后的体检记录数量
     *
     * @param date 日期
     * @return 数量
     */
    Long countByExamDateAfter(LocalDate date);
}

