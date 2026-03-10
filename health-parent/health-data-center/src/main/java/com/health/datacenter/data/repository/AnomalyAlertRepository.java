package com.health.datacenter.data.repository;

import com.health.datacenter.data.entity.AnomalyAlert;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AnomalyAlertRepository extends JpaRepository<AnomalyAlert, Long> {
    List<AnomalyAlert> findByUserId(Long userId);
    Page<AnomalyAlert> findByUserId(Long userId, Pageable pageable);
    List<AnomalyAlert> findByUserIdAndIsReadFalse(Long userId);
    List<AnomalyAlert> findByUserIdAndIsResolvedFalse(Long userId);

    /**
     * 根据用户ID按创建时间降序查询
     */
    List<AnomalyAlert> findByUserIdOrderByCreatedAtDesc(Long userId);

    /**
     * 根据用户ID查询未读预警，按创建时间降序
     */
    List<AnomalyAlert> findByUserIdAndIsReadFalseOrderByCreatedAtDesc(Long userId);

    /**
     * 根据数据类型查询
     */
    List<AnomalyAlert> findByDataType(String dataType);

    /**
     * 根据用户ID和数据类型查询
     */
    List<AnomalyAlert> findByUserIdAndDataType(Long userId, String dataType);

    /**
     * 根据预警类型查询
     */
    List<AnomalyAlert> findByAlertType(String alertType);

    /**
     * 统计用户未读预警数量
     */
    long countByUserIdAndIsReadFalse(Long userId);
}
