package com.health.datacenter.data.repository;

import com.health.datacenter.data.entity.CdrSurgeryRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * CDR手术记录Repository
 * 提供手术数据的数据库访问操作
 */
@Repository
public interface CdrSurgeryRecordRepository extends JpaRepository<CdrSurgeryRecord, Long> {

    /**
     * 根据患者ID查询
     */
    List<CdrSurgeryRecord> findByPatientId(String patientId);

    /**
     * 根据患者ID按手术日期降序查询
     */
    List<CdrSurgeryRecord> findByPatientIdOrderBySurgeryDateDesc(String patientId);

    /**
     * 根据住院ID查询
     */
    List<CdrSurgeryRecord> findByAdmissionId(String admissionId);

    /**
     * 根据手术号查询
     */
    Optional<CdrSurgeryRecord> findBySurgeryNo(String surgeryNo);

    /**
     * 根据手术日期范围查询
     */
    List<CdrSurgeryRecord> findBySurgeryDateBetween(LocalDate startDate, LocalDate endDate);

    /**
     * 根据患者ID和手术日期范围查询
     */
    List<CdrSurgeryRecord> findByPatientIdAndSurgeryDateBetween(String patientId, LocalDate startDate, LocalDate endDate);

    /**
     * 根据手术编码查询
     */
    List<CdrSurgeryRecord> findBySurgeryCode(String surgeryCode);

    /**
     * 根据主刀医生编码查询
     */
    List<CdrSurgeryRecord> findBySurgeonCode(String surgeonCode);

    /**
     * 根据麻醉方式查询
     */
    List<CdrSurgeryRecord> findByAnesthesiaType(String anesthesiaType);

    /**
     * 根据手术等级查询
     */
    List<CdrSurgeryRecord> findBySurgeryLevel(String surgeryLevel);

    /**
     * 根据状态查询
     */
    List<CdrSurgeryRecord> findByStatus(String status);

    /**
     * 根据患者ID和状态查询
     */
    List<CdrSurgeryRecord> findByPatientIdAndStatus(String patientId, String status);

    /**
     * 统计患者手术次数
     */
    long countByPatientId(String patientId);

    /**
     * 统计住院期间的手术次数
     */
    long countByAdmissionId(String admissionId);

    /**
     * 检查手术号是否存在
     */
    boolean existsBySurgeryNo(String surgeryNo);
}
