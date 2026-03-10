package com.health.datacenter.alert.repository;

import com.health.datacenter.alert.entity.Alert;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 预警Repository
 */
@Repository
public interface AlertRepository extends JpaRepository<Alert, Long>, JpaSpecificationExecutor<Alert> {

    /**
     * 根据患者ID查询预警
     */
    List<Alert> findByPatientId(Long patientId);

    /**
     * 根据患者ID分页查询预警
     */
    Page<Alert> findByPatientId(Long patientId, Pageable pageable);

    /**
     * 根据状态查询预警
     */
    List<Alert> findByStatus(Alert.AlertStatus status);

    /**
     * 根据患者ID、预警类型和状态查询预警
     */
    List<Alert> findByPatientIdAndAlertTypeAndStatus(Long patientId, Alert.AlertType alertType, Alert.AlertStatus status);

    /**
     * 根据状态分页查询预警
     */
    Page<Alert> findByStatus(Alert.AlertStatus status, Pageable pageable);

    /**
     * 根据严重程度查询预警
     */
    List<Alert> findBySeverity(Alert.AlertSeverity severity);

    /**
     * 根据预警类型查询预警
     */
    List<Alert> findByAlertType(Alert.AlertType alertType);

    /**
     * 查询待处理的紧急预警
     */
    List<Alert> findByStatusAndSeverityOrderByCreatedAtDesc(
            Alert.AlertStatus status,
            Alert.AlertSeverity severity
    );

    /**
     * 统计各状态的预警数量
     */
    @Query("SELECT a.status, COUNT(a) FROM Alert a GROUP BY a.status")
    List<Object[]> countByStatus();

    /**
     * 统计指定状态的预警数量
     */
    Long countByStatus(Alert.AlertStatus status);

    /**
     * 统计各严重程度的预警数量
     */
    @Query("SELECT a.severity, COUNT(a) FROM Alert a GROUP BY a.severity")
    List<Object[]> countBySeverity();

    /**
     * 统计各类型的预警数量
     */
    @Query("SELECT a.alertType, COUNT(a) FROM Alert a GROUP BY a.alertType")
    List<Object[]> countByAlertType();

    /**
     * 根据患者ID统计待处理预警数量
     */
    @Query("SELECT COUNT(a) FROM Alert a WHERE a.patientId = :patientId AND a.status IN :statuses")
    Long countByPatientIdAndStatusIn(
            @Param("patientId") Long patientId,
            @Param("statuses") List<Alert.AlertStatus> statuses
    );

    /**
     * 检查患者是否有未处理的同类型预警（在冷却时间内）
     */
    @Query("SELECT COUNT(a) FROM Alert a WHERE a.patientId = :patientId " +
            "AND a.alertType = :alertType " +
            "AND a.status IN :statuses " +
            "AND a.createdAt > :since")
    Long countRecentAlerts(
            @Param("patientId") Long patientId,
            @Param("alertType") Alert.AlertType alertType,
            @Param("statuses") List<Alert.AlertStatus> statuses,
            @Param("since") LocalDateTime since
    );

    /**
     * 查询指定时间范围内的预警
     */
    List<Alert> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);

    /**
     * 查询指定患者的最新预警
     */
    @Query("SELECT a FROM Alert a WHERE a.patientId = :patientId ORDER BY a.createdAt DESC")
    List<Alert> findLatestByPatientId(@Param("patientId") Long patientId, Pageable pageable);

    /**
     * 根据规则ID查询预警
     */
    List<Alert> findByRuleId(Long ruleId);

    /**
     * 批量更新预警状态
     */
    @Query("UPDATE Alert a SET a.status = :status, a.handledBy = :handledBy, a.handledAt = :handledAt " +
            "WHERE a.id IN :ids")
    int batchUpdateStatus(
            @Param("ids") List<Long> ids,
            @Param("status") Alert.AlertStatus status,
            @Param("handledBy") Long handledBy,
            @Param("handledAt") LocalDateTime handledAt
    );
}
