package com.health.usercenter.management.repository;

import com.health.usercenter.management.entity.Visit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface VisitRepository extends JpaRepository<Visit, Long> {

    /**
     * 查询患者的所有就诊记录，按就诊日期倒序排列
     */
    List<Visit> findByPatientIdOrderByVisitDateDesc(Long patientId);

    /**
     * 查询患者的最新就诊记录
     */
    Visit findFirstByPatientIdOrderByVisitDateDesc(Long patientId);

    /**
     * 查询患者指定状态的就诊记录
     */
    List<Visit> findByPatientIdAndStatus(Long patientId, String status);

    /**
     * 检查就诊号是否已存在
     */
    boolean existsByVisitNo(String visitNo);

    /**
     * 根据就诊号查询
     */
    Optional<Visit> findByVisitNo(String visitNo);

    /**
     * 检查就诊号是否存在（排除指定ID）
     */
    @Query("SELECT CASE WHEN COUNT(v) > 0 THEN true ELSE false END FROM Visit v WHERE v.visitNo = :visitNo AND v.id != :id")
    boolean existsByVisitNoAndIdNot(@Param("visitNo") String visitNo, @Param("id") Long id);

    /**
     * 查询医生的所有就诊记录
     */
    List<Visit> findByDoctorIdOrderByVisitDateDesc(Long doctorId);

    /**
     * 查询科室的所有就诊记录
     */
    List<Visit> findByDepartmentIdOrderByVisitDateDesc(Long departmentId);

    /**
     * 查询指定日期范围内的就诊记录
     */
    List<Visit> findByVisitDateBetweenOrderByVisitDateDesc(LocalDate startDate, LocalDate endDate);

    /**
     * 统计患者的就诊次数
     */
    @Query("SELECT COUNT(v) FROM Visit v WHERE v.patientId = :patientId")
    long countByPatientId(@Param("patientId") Long patientId);

    /**
     * 统计指定状态的就诊数量
     */
    @Query("SELECT COUNT(v) FROM Visit v WHERE v.status = :status")
    long countByStatus(@Param("status") String status);

    /**
     * 查询高风险患者的就诊记录
     */
    @Query("SELECT v FROM Visit v WHERE v.patientId IN " +
           "(SELECT p.id FROM Patient p WHERE p.riskLevel IN ('high', 'critical')) " +
           "AND v.status = 'active' ORDER BY v.visitDate DESC")
    List<Visit> findActiveVisitsForHighRiskPatients();
}
