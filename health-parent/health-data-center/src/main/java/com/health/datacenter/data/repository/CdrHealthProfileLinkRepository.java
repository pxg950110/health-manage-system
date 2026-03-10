package com.health.datacenter.data.repository;

import com.health.datacenter.data.entity.CdrHealthProfileLink;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * CDR健康档案关联Repository
 * 提供CDR患者与个人健康档案关联数据的数据库访问操作
 */
@Repository
public interface CdrHealthProfileLinkRepository extends JpaRepository<CdrHealthProfileLink, Long> {

    /**
     * 根据患者ID查询
     */
    List<CdrHealthProfileLink> findByPatientId(String patientId);

    /**
     * 根据健康档案ID查询
     */
    List<CdrHealthProfileLink> findByHealthProfileId(Long healthProfileId);

    /**
     * 根据关联类型查询
     */
    List<CdrHealthProfileLink> findByLinkType(String linkType);

    /**
     * 根据关联状态查询
     */
    List<CdrHealthProfileLink> findByLinkStatus(String linkStatus);

    /**
     * 根据患者ID和关联状态查询
     */
    List<CdrHealthProfileLink> findByPatientIdAndLinkStatus(String patientId, String linkStatus);

    /**
     * 根据健康档案ID和关联状态查询
     */
    List<CdrHealthProfileLink> findByHealthProfileIdAndLinkStatus(Long healthProfileId, String linkStatus);

    /**
     * 根据验证状态查询
     */
    List<CdrHealthProfileLink> findByVerified(Boolean verified);

    /**
     * 根据患者ID查询已验证的关联
     */
    List<CdrHealthProfileLink> findByPatientIdAndVerified(String patientId, Boolean verified);

    /**
     * 根据健康档案ID查询已验证的关联
     */
    List<CdrHealthProfileLink> findByHealthProfileIdAndVerified(Long healthProfileId, Boolean verified);

    /**
     * 根据关联ID查询
     */
    Optional<CdrHealthProfileLink> findByLinkId(String linkId);

    /**
     * 根据患者ID和健康档案ID查询关联
     */
    Optional<CdrHealthProfileLink> findByPatientIdAndHealthProfileId(String patientId, Long healthProfileId);

    /**
     * 根据验证时间范围查询
     */
    List<CdrHealthProfileLink> findByVerifiedAtBetween(LocalDateTime startDate, LocalDateTime endDate);

    /**
     * 根据创建时间范围查询
     */
    List<CdrHealthProfileLink> findByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate);

    /**
     * 统计患者的关联数量
     */
    long countByPatientId(String patientId);

    /**
     * 统计健康档案的关联数量
     */
    long countByHealthProfileId(Long healthProfileId);

    /**
     * 统计指定状态的关联数量
     */
    long countByLinkStatus(String linkStatus);

    /**
     * 统计已验证的关联数量
     */
    long countByVerified(Boolean verified);

    /**
     * 检查关联ID是否存在
     */
    boolean existsByLinkId(String linkId);

    /**
     * 检查患者与档案的关联是否存在
     */
    boolean existsByPatientIdAndHealthProfileId(String patientId, Long healthProfileId);
}
