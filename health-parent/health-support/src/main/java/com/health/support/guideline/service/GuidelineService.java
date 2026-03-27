package com.health.support.guideline.service;

import com.health.support.guideline.dto.*;
import org.springframework.data.domain.Page;

/**
 * 指南文档服务接口
 *
 * @author Health Manager System
 * @since 2026-03-27
 */
public interface GuidelineService {

    /**
     * 创建指南文档
     *
     * @param request 创建请求
     * @return 创建后的文档DTO
     */
    GuidelineDocumentDTO createDocument(GuidelineCreateRequest request);

    /**
     * 更新指南文档
     *
     * @param id      文档ID
     * @param request 更新请求
     * @return 更新后的文档DTO
     */
    GuidelineDocumentDTO updateDocument(Long id, GuidelineUpdateRequest request);

    /**
     * 根据ID获取文档详情
     *
     * @param id 文档ID
     * @return 文档DTO
     */
    GuidelineDocumentDTO getDocumentById(Long id);

    /**
     * 删除文档(逻辑删除)
     *
     * @param id 文档ID
     */
    void deleteDocument(Long id);

    /**
     * 分页查询文档列表
     *
     * @param request 查询请求
     * @return 分页结果
     */
    Page<GuidelineDocumentDTO> queryDocuments(GuidelineQueryRequest request);

    /**
     * 获取所有文档列表(不分页)
     *
     * @return 文档列表
     */
    java.util.List<GuidelineDocumentDTO> getAllDocuments();

    /**
     * 提交审核
     *
     * @param id 文档ID
     * @return 更新后的文档DTO
     */
    GuidelineDocumentDTO submitForReview(Long id);

    /**
     * 审核通过并发布
     *
     * @param id       文档ID
     * @param reviewer 审核人
     * @return 更新后的文档DTO
     */
    GuidelineDocumentDTO approveAndPublish(Long id, String reviewer);

    /**
     * 审核驳回
     *
     * @param id       文档ID
     * @param reviewer 审核人
     * @param reason   驳回原因
     * @return 更新后的文档DTO
     */
    GuidelineDocumentDTO reject(Long id, String reviewer, String reason);

    /**
     * 归档文档
     *
     * @param id 文档ID
     * @return 更新后的文档DTO
     */
    GuidelineDocumentDTO archiveDocument(Long id);

    /**
     * 获取文档版本历史
     *
     * @param documentId 文档ID
     * @param page       页码
     * @param size       每页大小
     * @return 版本历史分页
     */
    Page<GuidelineVersionDTO> getDocumentVersions(Long documentId, int page, int size);

    /**
     * 获取特定版本详情
     *
     * @param documentId 文档ID
     * @param version    版本号
     * @return 版本DTO
     */
    GuidelineVersionDTO getDocumentVersion(Long documentId, String version);

    /**
     * 回滚到指定版本
     *
     * @param documentId 文档ID
     * @param version    目标版本号
     * @return 更新后的文档DTO
     */
    GuidelineDocumentDTO rollbackToVersion(Long documentId, String version);

    /**
     * 获取统计数据
     *
     * @return 统计数据
     */
    GuidelineStatisticsDTO getStatistics();

    /**
     * 根据类型获取文档列表
     *
     * @param type 文档类型
     * @return 文档列表
     */
    java.util.List<GuidelineDocumentDTO> getDocumentsByType(String type);

    /**
     * 根据状态获取文档列表
     *
     * @param status 文档状态
     * @return 文档列表
     */
    java.util.List<GuidelineDocumentDTO> getDocumentsByStatus(String status);
}
