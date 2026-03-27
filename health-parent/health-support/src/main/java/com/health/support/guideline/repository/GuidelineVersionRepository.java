package com.health.support.guideline.repository;

import com.health.support.guideline.entity.GuidelineVersion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 指南文档版本 Repository
 *
 * @author Health Manager System
 * @since 2026-03-27
 */
@Repository
public interface GuidelineVersionRepository extends JpaRepository<GuidelineVersion, Long> {

    /**
     * 根据文档ID查询所有版本
     *
     * @param documentId 文档ID
     * @return 版本列表
     */
    List<GuidelineVersion> findByDocumentIdOrderByCreatedAtDesc(Long documentId);

    /**
     * 根据文档ID分页查询版本
     *
     * @param documentId 文档ID
     * @param pageable   分页参数
     * @return 版本列表
     */
    Page<GuidelineVersion> findByDocumentIdOrderByCreatedAtDesc(Long documentId, Pageable pageable);

    /**
     * 根据文档ID和版本号查询
     *
     * @param documentId 文档ID
     * @param version    版本号
     * @return 版本实体
     */
    Optional<GuidelineVersion> findByDocumentIdAndVersion(Long documentId, String version);

    /**
     * 检查版本号是否已存在
     *
     * @param documentId 文档ID
     * @param version    版本号
     * @return 是否存在
     */
    boolean existsByDocumentIdAndVersion(Long documentId, String version);

    /**
     * 查询文档的最新版本
     *
     * @param documentId 文档ID
     * @return 最新版本
     */
    @Query("SELECT v FROM GuidelineVersion v WHERE v.documentId = :documentId ORDER BY v.createdAt DESC LIMIT 1")
    Optional<GuidelineVersion> findLatestVersion(@Param("documentId") Long documentId);

    /**
     * 查询文档的已发布版本
     *
     * @param documentId 文档ID
     * @param pageable   分页参数
     * @return 已发布版本列表
     */
    @Query("SELECT v FROM GuidelineVersion v WHERE v.documentId = :documentId AND v.status = 'PUBLISHED' ORDER BY v.createdAt DESC")
    Page<GuidelineVersion> findPublishedVersions(@Param("documentId") Long documentId, Pageable pageable);

    /**
     * 统计文档的版本数量
     *
     * @param documentId 文档ID
     * @return 版本数量
     */
    long countByDocumentId(Long documentId);

    /**
     * 删除文档的所有版本
     *
     * @param documentId 文档ID
     */
    void deleteByDocumentId(Long documentId);
}
