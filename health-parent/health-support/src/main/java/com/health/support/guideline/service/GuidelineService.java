package com.health.support.guideline.service;

import com.health.support.guideline.dto.GuidelineDocumentDTO;
import com.health.support.guideline.dto.GuidelineQueryRequest;
import com.health.support.guideline.dto.GuidelineVersionDTO;
import com.health.support.guideline.enums.GuidelineType;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * 指南文档服务接口
 * <p>
 * 提供指南文档的管理功能，包括文档的创建、更新、删除、查询、发布、归档等操作。
 * 支持文档的版本管理和审核流程。
 * </p>
 *
 * @author health-system
 * @since 1.0.0
 */
public interface GuidelineService {

    // ==================== CRUD 操作 ====================

    /**
     * 创建指南文档
     *
     * @param dto 指南文档数据传输对象
     * @return 创建后的指南文档信息
     * @throws IllegalArgumentException 当参数无效时抛出
     */
    GuidelineDocumentDTO create(GuidelineDocumentDTO dto);

    /**
     * 更新指南文档
     *
     * @param id  文档ID
     * @param dto 指南文档数据传输对象
     * @return 更新后的指南文档信息
     * @throws IllegalArgumentException 当文档不存在或参数无效时抛出
     */
    GuidelineDocumentDTO update(Long id, GuidelineDocumentDTO dto);

    /**
     * 删除指南文档
     * <p>
     * 删除文档时，将同时删除该文档的所有版本信息。
     * 已发布的文档不能直接删除，需要先归档。
     * </p>
     *
     * @param id 文档ID
     * @throws IllegalArgumentException 当文档不存在或文档状态不允许删除时抛出
     */
    void delete(Long id);

    /**
     * 根据ID获取指南文档详情
     *
     * @param id 文档ID
     * @return 指南文档信息
     * @throws IllegalArgumentException 当文档不存在时抛出
     */
    GuidelineDocumentDTO getById(Long id);

    /**
     * 分页查询指南文档列表
     *
     * @param request 查询请求参数
     * @return 分页结果
     */
    Page<GuidelineDocumentDTO> list(GuidelineQueryRequest request);

    // ==================== 审核与发布 ====================

    /**
     * 提交审核
     * <p>
     * 将文档状态从草稿变更为审核中。
     * </p>
     *
     * @param id       文档ID
     * @param reviewer 审核人
     * @return 提交后的文档信息
     * @throws IllegalArgumentException 当文档不存在或状态不允许提交时抛出
     */
    GuidelineDocumentDTO submitReview(Long id, String reviewer);

    /**
     * 发布指南文档
     * <p>
     * 将文档状态从审核中变更为已发布，并创建一个新的版本记录。
     * </p>
     *
     * @param id        文档ID
     * @param changeLog 变更日志
     * @return 发布后的文档信息
     * @throws IllegalArgumentException 当文档不存在或状态不允许发布时抛出
     */
    GuidelineDocumentDTO publish(Long id, String changeLog);

    /**
     * 归档指南文档
     * <p>
     * 将文档状态变更为已归档，归档后的文档不再使用。
     * </p>
     *
     * @param id 文档ID
     * @return 归档后的文档信息
     * @throws IllegalArgumentException 当文档不存在或状态不允许归档时抛出
     */
    GuidelineDocumentDTO archive(Long id);

    // ==================== 版本管理 ====================

    /**
     * 获取指南文档的版本历史
     *
     * @param id 文档ID
     * @return 版本历史列表
     * @throws IllegalArgumentException 当文档不存在时抛出
     */
    List<GuidelineVersionDTO> getVersionHistory(Long id);

    /**
     * 获取指南文档的指定版本
     *
     * @param id      文档ID
     * @param version 版本号
     * @return 版本信息
     * @throws IllegalArgumentException 当文档或版本不存在时抛出
     */
    GuidelineVersionDTO getVersion(Long id, String version);

    // ==================== 查询方法 ====================

    /**
     * 根据类型获取指南文档列表
     *
     * @param type 指南类型
     * @return 指南文档列表
     */
    List<GuidelineDocumentDTO> listByType(GuidelineType type);

    /**
     * 根据分类获取指南文档列表
     *
     * @param category 分类
     * @return 指南文档列表
     */
    List<GuidelineDocumentDTO> listByCategory(String category);

    /**
     * 获取所有分类列表
     *
     * @return 分类列表
     */
    List<String> listAllCategories();

    /**
     * 根据分类获取子分类列表
     *
     * @param category 分类
     * @return 子分类列表
     */
    List<String> listSubCategories(String category);
}
