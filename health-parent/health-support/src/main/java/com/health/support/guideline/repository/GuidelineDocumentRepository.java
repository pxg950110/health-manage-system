package com.health.support.guideline.repository;

import com.health.support.guideline.entity.GuidelineDocument;
import com.health.support.guideline.enums.GuidelineStatus;
import com.health.support.guideline.enums.GuidelineType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 指南文档 Repository 接口
 * <p>
 * 提供指南文档实体的数据访问操作，包括基本的 CRUD 操作和自定义查询方法。
 * 支持按类型、状态、分类、租户等条件进行查询，并提供分页查询功能。
 * </p>
 *
 * @author health-system
 * @since 1.0.0
 */
@Repository
public interface GuidelineDocumentRepository extends JpaRepository<GuidelineDocument, Long> {

    /**
     * 根据ID查找指南文档
     *
     * @param id 文档ID
     * @return 指南文档对象（可选）
     */
    Optional<GuidelineDocument> findById(Long id);

    /**
     * 根据类型查找所有指南文档
     *
     * @param type 指南类型
     * @return 指南文档列表
     */
    List<GuidelineDocument> findByType(GuidelineType type);

    /**
     * 根据类型和租户ID查找所有指南文档
     *
     * @param type     指南类型
     * @param tenantId 租户ID
     * @return 指南文档列表
     */
    List<GuidelineDocument> findByTypeAndTenantId(GuidelineType type, Long tenantId);

    /**
     * 根据状态查找所有指南文档
     *
     * @param status 状态
     * @return 指南文档列表
     */
    List<GuidelineDocument> findByStatus(GuidelineStatus status);

    /**
     * 根据状态和租户ID查找所有指南文档
     *
     * @param status   状态
     * @param tenantId 租户ID
     * @return 指南文档列表
     */
    List<GuidelineDocument> findByStatusAndTenantId(GuidelineStatus status, Long tenantId);

    /**
     * 根据分类查找所有指南文档
     *
     * @param category 分类
     * @return 指南文档列表
     */
    List<GuidelineDocument> findByCategory(String category);

    /**
     * 根据租户ID查找所有指南文档
     *
     * @param tenantId 租户ID
     * @return 指南文档列表
     */
    List<GuidelineDocument> findByTenantId(Long tenantId);

    /**
     * 根据作者查找所有指南文档
     *
     * @param author 作者
     * @return 指南文档列表
     */
    List<GuidelineDocument> findByAuthor(String author);

    /**
     * 根据作者和租户ID查找所有指南文档
     *
     * @param author   作者
     * @param tenantId 租户ID
     * @return 指南文档列表
     */
    List<GuidelineDocument> findByAuthorAndTenantId(String author, Long tenantId);

    /**
     * 多条件分页查询指南文档
     * <p>
     * 支持按类型、状态、分类、子分类、作者、租户ID和关键字进行组合查询。
     * 关键词匹配标题和内容。
     * </p>
     *
     * @param type        指南类型（可选）
     * @param status      状态（可选）
     * @param category    分类（可选）
     * @param subCategory 子分类（可选）
     * @param author      作者（可选）
     * @param tenantId    租户ID（可选）
     * @param keyword     搜索关键字（可选）
     * @param pageable    分页参数
     * @return 分页结果
     */
    @Query("SELECT g FROM GuidelineDocument g WHERE " +
           "(:type IS NULL OR g.type = :type) AND " +
           "(:status IS NULL OR g.status = :status) AND " +
           "(:category IS NULL OR g.category = :category) AND " +
           "(:subCategory IS NULL OR g.subCategory = :subCategory) AND " +
           "(:author IS NULL OR g.author = :author) AND " +
           "(:tenantId IS NULL OR g.tenantId = :tenantId) AND " +
           "(:keyword IS NULL OR g.title LIKE %:keyword% OR g.content LIKE %:keyword%)")
    Page<GuidelineDocument> findByConditions(
        @Param("type") GuidelineType type,
        @Param("status") GuidelineStatus status,
        @Param("category") String category,
        @Param("subCategory") String subCategory,
        @Param("author") String author,
        @Param("tenantId") Long tenantId,
        @Param("keyword") String keyword,
        Pageable pageable);

    /**
     * 根据关联专病查询指南文档
     * <p>
     * 使用 JSON 函数查询 related_diseases 字段中包含指定专病代码的文档
     * </p>
     *
     * @param diseaseCode 专病代码
     * @param pageable    分页参数
     * @return 分页结果
     */
    @Query(value = "SELECT * FROM sys_guideline_document g WHERE " +
           "JSON_CONTAINS(g.related_diseases, :diseaseCode)",
           nativeQuery = true)
    Page<GuidelineDocument> findByRelatedDisease(
        @Param("diseaseCode") String diseaseCode,
        Pageable pageable);

    /**
     * 检查指定ID的指南文档是否存在
     *
     * @param id 文档ID
     * @return 存在返回 true，否则返回 false
     */
    boolean existsById(Long id);

    /**
     * 统计指定状态的指南文档数量
     *
     * @param status 状态
     * @return 文档数量
     */
    long countByStatus(GuidelineStatus status);

    /**
     * 统计指定类型和状态的指南文档数量
     *
     * @param type   指南类型
     * @param status 状态
     * @return 文档数量
     */
    long countByTypeAndStatus(GuidelineType type, GuidelineStatus status);

    /**
     * 查找指定分类下的所有子分类
     *
     * @param category 分类
     * @return 子分类列表
     */
    @Query("SELECT DISTINCT g.subCategory FROM GuidelineDocument g WHERE g.category = :category")
    List<String> findSubCategoriesByCategory(@Param("category") String category);

    /**
     * 查找所有分类
     *
     * @return 分类列表
     */
    @Query("SELECT DISTINCT g.category FROM GuidelineDocument g WHERE g.category IS NOT NULL")
    List<String> findAllCategories();
}
