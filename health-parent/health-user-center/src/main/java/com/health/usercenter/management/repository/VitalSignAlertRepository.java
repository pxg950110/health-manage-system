package com.health.usercenter.management.repository;

import com.health.usercenter.management.entity.VitalSignAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 生命体征预警Repository
 */
@Repository
public interface VitalSignAlertRepository extends JpaRepository<VitalSignAlert, Long> {

    /**
     * 根据患者ID查询预警列表
     */
    List<VitalSignAlert> findByPatientIdOrderByCreatedAtDesc(Long patientId);

    /**
     * 根据患者ID和状态查询预警
     */
    List<VitalSignAlert> findByPatientIdAndStatus(Long patientId, String status);

    /**
     * 检查患者是否存在活跃预警
     */
    boolean existsByPatientIdAndStatus(Long patientId, String status);

    /**
     * 根据患者ID和预警级别查询
     */
    List<VitalSignAlert> findByPatientIdAndAlertLevel(Long patientId, String alertLevel);

    /**
     * 根据患者ID查询未读预警
     */
    List<VitalSignAlert> findByPatientIdAndIsReadFalse(Long patientId);

    /**
     * 根据生命体征记录ID查询预警
     */
    List<VitalSignAlert> findByVitalSignId(Long vitalSignId);
}
