package com.health.support.guideline.repository;

import com.health.support.guideline.entity.GuidelineVersion;
import com.health.support.guideline.enums.GuidelineStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 指南版本 Repository 接口
 * <p>
 * 提供指南版本实体的数据访问操作，包括基本的 CRUD 操作和自定义查询方法。
 * 支持按文档ID、版本号、状态等条件进行查询，并提供分页查询功能。
 * </p>
 *
 * @author health-system
 * @since 1.0.0
 */
@Repository
public interface GuidelineVersionRepository extends JpaRepository<GuidelineVersion, Long> {

    /**
     * 根据文档ID查找所有版本，按创建时间降序排列
     *
     * @param documentId 文档ID
     * @return 版本列表（按创建时间降序）
     */
    List<GuidelineVersion> findByDocumentIdOrderByCreatedAtDesc(Long documentId);

    /**
     * 根据文档ID和版本号查找版本
     *
     * @param documentId 文档ID
     * @param version    版本号
     * @return 版本对象（可选）
     */
    Optional<GuidelineVersion> findByDocumentIdAndVersion(Long documentId, String version);

    /**
     * 根据文档ID分页查询版本
     *
     * @param documentId 文档ID
     * @param pageable   分页参数
     * @return 分页结果
     */
    Page<GuidelineVersion> findByDocumentId(Long documentId, Pageable pageable);

    /**
     * 根据文档ID和状态分页查询版本
     *
     * @param documentId 文档ID
     * @param status     版本状态（可选）
     * @param pageable   分页参数
     * @return 分页结果
     */
    @Query("SELECT v FROM GuidelineVersion v WHERE v.documentId = :documentId " +
           "AND (:status IS NULL OR v.status = :status)")
    Page<GuidelineVersion> findByDocumentIdAndStatus(
        @Param("documentId") Long documentId,
        @Param("status") GuidelineStatus status,
        Pageable pageable);

    /**
     * 检查指定文档ID和版本号是否存在
     *
     * @param documentId 文档ID
     * @param version    版本号
     * @return 存在返回 true，否则返回 false
     */
    boolean existsByDocumentIdAndVersion(Long documentId, String version);

    /**
     * 查找指定文档的最新已发布版本
     * <p>
     * 按创建时间降序排列，返回最新的已发布版本
     * </p>
     *
     * @param documentId 文档ID
     * @return 最新已发布版本（可选）
     */
    @Query("SELECT v FROM GuidelineVersion v WHERE v.documentId = :documentId " +
           "AND v.status = 'PUBLISHED' ORDER BY v.createdAt DESC")
    Optional<GuidelineVersion> findLatestPublished(@Param("documentId") Long documentId);

    /**
     * 根据状态查找所有版本
     *
     * @param status 版本状态
     * @return 版本列表
     */
    List<GuidelineVersion> findByStatus(GuidelineStatus status);

    /**
     * 根据创建人查找版本
     *
     * @param createdBy 创建人
     * @return 版本列表
     */
    List<GuidelineVersion> findByCreatedBy(String createdBy);

    /**
     * 统计指定文档的版本数量
     *
     * @param documentId 文档ID
     * @return 版本数量
     */
    long countByDocumentId(Long documentId);

    /**
     * 删除指定文档的所有版本
     *
     * @param documentId 文档ID
     */
    void deleteByDocumentId(Long documentId);
}
