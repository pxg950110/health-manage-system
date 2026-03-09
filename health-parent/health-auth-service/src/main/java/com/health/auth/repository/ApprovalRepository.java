package com.health.auth.repository;

import com.health.auth.entity.Approval;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 审批 Repository
 */
@Repository
public interface ApprovalRepository extends JpaRepository<Approval, Long> {

    /**
     * 根据状态查询审批列表
     */
    List<Approval> findByStatusOrderByCreatedAtDesc(String status);

    /**
     * 根据申请人查询审批列表
     */
    List<Approval> findByRequesterIdOrderByCreatedAtDesc(Long requesterId);

    /**
     * 统计指定状态的审批数量
     */
    long countByStatus(String status);

    /**
     * 根据类型和目标查询审批
     */
    List<Approval> findByTypeAndTargetIdOrderByCreatedAtDesc(String type, Long targetId);
}
