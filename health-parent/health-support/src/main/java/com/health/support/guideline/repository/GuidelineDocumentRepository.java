package com.health.support.guideline.repository;

import com.health.support.guideline.entity.GuidelineDocument;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 指南文档 Repository
 *
 * @author Health Manager System
 * @since 2026-03-27
 */
@Repository
public interface GuidelineDocumentRepository extends JpaRepository<GuidelineDocument, Long> {

    /**
     * 根据ID查询(排除已删除)
     *
     * @param id 主键ID
     * @return 文档实体
     */
    Optional<GuidelineDocument> findByIdAndIsDeletedFalse(Long id);

    /**
     * 根据状态查询
     *
     * @param status   状态
     * @param pageable 分页参数
     * @return 文档列表
     */
    Page<GuidelineDocument> findByStatusAndIsDeletedFalse(String status, Pageable pageable);

    /**
     * 根据状态查询(不分页)
     *
     * @param status 状态
     * @return 文档列表
     */
    List<GuidelineDocument> findByStatusAndIsDeletedFalse(String status);

    /**
     * 根据类型查询
     *
     * @param type     类型
     * @param pageable 分页参数
     * @return 文档列表
     */
    Page<GuidelineDocument> findByTypeAndIsDeletedFalse(String type, Pageable pageable);

    /**
     * 根据分类查询
     *
     * @param category 分类
     * @param pageable 分页参数
     * @return 文档列表
     */
    Page<GuidelineDocument> findByCategoryAndIsDeletedFalse(String category, Pageable pageable);

    /**
     * 根据类型和分类查询
     *
     * @param type     类型
     * @param category 分类
     * @param pageable 分页参数
     * @return 文档列表
     */
    Page<GuidelineDocument> findByTypeAndCategoryAndIsDeletedFalse(String type, String category, Pageable pageable);

    /**
     * 根据类型和状态查询
     *
     * @param type   类型
     * @param status 状态
     * @return 文档列表
     */
    List<GuidelineDocument> findByTypeAndStatusAndIsDeletedFalse(String type, String status);

    /**
     * 查询所有未删除的文档
     *
     * @param pageable 分页参数
     * @return 文档列表
     */
    Page<GuidelineDocument> findByIsDeletedFalse(Pageable pageable);

    /**
     * 根据标题模糊搜索
     *
     * @param keyword  关键词
     * @param pageable 分页参数
     * @return 文档列表
     */
    @Query("SELECT d FROM GuidelineDocument d WHERE d.isDeleted = false AND " +
           "(LOWER(d.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(d.category) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<GuidelineDocument> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);

    /**
     * 多条件查询
     *
     * @param type     类型(可选)
     * @param category 分类(可选)
     * @param status   状态(可选)
     * @param keyword  关键词(可选)
     * @param pageable 分页参数
     * @return 文档列表
     */
    @Query("SELECT d FROM GuidelineDocument d WHERE d.isDeleted = false " +
           "AND (:type IS NULL OR d.type = :type) " +
           "AND (:category IS NULL OR d.category = :category) " +
           "AND (:status IS NULL OR d.status = :status) " +
           "AND (:keyword IS NULL OR LOWER(d.title) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<GuidelineDocument> findByConditions(
            @Param("type") String type,
            @Param("category") String category,
            @Param("status") String status,
            @Param("keyword") String keyword,
            Pageable pageable);

    /**
     * 根据租户查询
     *
     * @param tenantId 租户ID
     * @param pageable 分页参数
     * @return 文档列表
     */
    Page<GuidelineDocument> findByTenantIdAndIsDeletedFalse(Long tenantId, Pageable pageable);

    /**
     * 统计各状态文档数量
     *
     * @param status 状态
     * @return 数量
     */
    long countByStatusAndIsDeletedFalse(String status);

    /**
     * 统计各类型文档数量
     *
     * @param type 类型
     * @return 数量
     */
    long countByTypeAndIsDeletedFalse(String type);

    /**
     * 查询已发布的文档(用于前端展示)
     *
     * @param pageable 分页参数
     * @return 文档列表
     */
    @Query("SELECT d FROM GuidelineDocument d WHERE d.status = 'PUBLISHED' AND d.isDeleted = false ORDER BY d.publishedAt DESC")
    Page<GuidelineDocument> findPublishedDocuments(Pageable pageable);

    /**
     * 查询最近的文档
     *
     * @param pageable 分页参数
     * @return 文档列表
     */
    @Query("SELECT d FROM GuidelineDocument d WHERE d.isDeleted = false ORDER BY d.createdAt DESC")
    Page<GuidelineDocument> findRecentDocuments(Pageable pageable);

    /**
     * 统计所有未删除的文档数量
     *
     * @return 总数
     */
    long countByIsDeletedFalse();

    /**
     * 按类型分组统计数量
     *
     * @return 类型与数量的映射
     */
    @Query("SELECT d.type, COUNT(d) FROM GuidelineDocument d WHERE d.isDeleted = false GROUP BY d.type")
    List<Object[]> countGroupByType();

    /**
     * 按分类分组统计数量
     *
     * @return 分类与数量的映射
     */
    @Query("SELECT d.category, COUNT(d) FROM GuidelineDocument d WHERE d.isDeleted = false GROUP BY d.category")
    List<Object[]> countGroupByCategory();
}
