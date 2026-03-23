package com.health.usercenter.management.repository;

import com.health.usercenter.management.entity.PatientMergeLog;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 患者合并日志 Repository
 */
@Repository
public interface PatientMergeLogRepository extends JpaRepository<PatientMergeLog, Long> {

    /**
     * 分页查询所有合并日志，按合并时间倒序排列
     */
    List<PatientMergeLog> findAllByOrderByMergedAtDesc(Pageable pageable);

    /**
     * 根据主患者ID查询合并日志，按合并时间倒序排列
     */
    List<PatientMergeLog> findByMasterPatientIdOrderByMergedAtDesc(Long masterPatientId);

    /**
     * 根据被合并患者ID查询合并日志
     */
    List<PatientMergeLog> findByMergedPatientIdsJsonContaining(String patientId);
}
