package com.health.support.guideline.service.impl;

import com.health.support.guideline.dto.*;
import com.health.support.guideline.entity.GuidelineDocument;
import com.health.support.guideline.entity.GuidelineVersion;
import com.health.support.guideline.repository.GuidelineDocumentRepository;
import com.health.support.guideline.repository.GuidelineVersionRepository;
import com.health.support.guideline.service.GuidelineService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 指南文档服务实现类
 *
 * @author Health Manager System
 * @since 2026-03-27
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GuidelineServiceImpl implements GuidelineService {

    private final GuidelineDocumentRepository documentRepository;
    private final GuidelineVersionRepository versionRepository;

    /**
     * 文档类型常量
     */
    private static final String TYPE_CLINICAL_GUIDELINE = "CLINICAL_GUIDELINE";
    private static final String TYPE_OPERATION_MANUAL = "OPERATION_MANUAL";
    private static final String TYPE_POLICY = "POLICY";

    /**
     * 文档状态常量
     */
    private static final String STATUS_DRAFT = "DRAFT";
    private static final String STATUS_REVIEWING = "REVIEWING";
    private static final String STATUS_PUBLISHED = "PUBLISHED";
    private static final String STATUS_ARCHIVED = "ARCHIVED";

    @Override
    @Transactional
    public GuidelineDocumentDTO createDocument(GuidelineCreateRequest request) {
        log.info("Creating guideline document with title: {}", request.getTitle());

        // 创建文档实体
        GuidelineDocument document = new GuidelineDocument();
        document.setTitle(request.getTitle());
        document.setType(request.getType());
        document.setCategory(request.getCategory());
        document.setSubCategory(request.getSubCategory());
        document.setContent(request.getContent());
        document.setRelatedDiseases(request.getRelatedDiseases());
        document.setAuthor(request.getAuthor());
        document.setStatus(STATUS_DRAFT);
        document.setCurrentVersion("1.0.0");
        document.setIsDeleted(false);

        // 保存文档
        document = documentRepository.save(document);

        // 创建初始版本
        createVersion(document.getId(), "1.0.0", document.getContent(), request.getChangeLog());

        return convertToDTO(document);
    }

    @Override
    @Transactional
    public GuidelineDocumentDTO updateDocument(Long id, GuidelineUpdateRequest request) {
        log.info("Updating guideline document with id: {}", id);

        GuidelineDocument document = findDocumentById(id);

        // 检查是否可以修改
        if (STATUS_PUBLISHED.equals(document.getStatus())) {
            throw new IllegalStateException("已发布的文档不能直接修改，请先创建新版本");
        }

        // 更新字段
        if (request.getTitle() != null) {
            document.setTitle(request.getTitle());
        }
        if (request.getType() != null) {
            document.setType(request.getType());
        }
        if (request.getCategory() != null) {
            document.setCategory(request.getCategory());
        }
        if (request.getSubCategory() != null) {
            document.setSubCategory(request.getSubCategory());
        }
        if (request.getContent() != null) {
            document.setContent(request.getContent());
        }
        if (request.getRelatedDiseases() != null) {
            document.setRelatedDiseases(request.getRelatedDiseases());
        }
        if (request.getAuthor() != null) {
            document.setAuthor(request.getAuthor());
        }

        // 递增版本号
        String newVersion = incrementVersion(document.getCurrentVersion());
        document.setCurrentVersion(newVersion);

        // 保存文档
        document = documentRepository.save(document);

        // 创建新版本记录
        createVersion(document.getId(), newVersion, document.getContent(), request.getChangeLog());

        return convertToDTO(document);
    }

    @Override
    @Transactional
    public void deleteDocument(Long id) {
        log.info("Deleting guideline document with id: {}", id);

        GuidelineDocument document = findDocumentById(id);

        // 逻辑删除
        document.setIsDeleted(true);
        documentRepository.save(document);
    }

    @Override
    public GuidelineDocumentDTO getDocumentById(Long id) {
        GuidelineDocument document = findDocumentById(id);
        return convertToDTO(document);
    }

    @Override
    public Page<GuidelineDocumentDTO> queryDocuments(GuidelineQueryRequest request) {
        Pageable pageable = createPageable(request);

        Page<GuidelineDocument> page = documentRepository.findByConditions(
                request.getType(),
                request.getCategory(),
                request.getStatus(),
                request.getKeyword(),
                pageable);

        return page.map(this::convertToDTO);
    }

    @Override
    public List<GuidelineDocumentDTO> getAllDocuments() {
        return documentRepository.findByIsDeletedFalse(Pageable.unpaged())
                .getContent()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public GuidelineDocumentDTO submitForReview(Long id) {
        log.info("Submitting guideline document for review, id: {}", id);

        GuidelineDocument document = findDocumentById(id);

        // 只有草稿状态才能提交审核
        if (!STATUS_DRAFT.equals(document.getStatus())) {
            throw new IllegalStateException("只有草稿状态的文档才能提交审核");
        }

        document.setStatus(STATUS_REVIEWING);
        document = documentRepository.save(document);

        return convertToDTO(document);
    }

    @Override
    @Transactional
    public GuidelineDocumentDTO approveAndPublish(Long id, String reviewer) {
        log.info("Approving and publishing guideline document, id: {}", id);

        GuidelineDocument document = findDocumentById(id);

        // 只有审核中状态才能发布
        if (!STATUS_REVIEWING.equals(document.getStatus())) {
            throw new IllegalStateException("只有审核中状态的文档才能发布");
        }

        document.setStatus(STATUS_PUBLISHED);
        document.setReviewer(reviewer);
        document.setReviewedAt(LocalDateTime.now());
        document.setPublishedAt(LocalDateTime.now());
        document = documentRepository.save(document);

        // 更新版本状态
        Optional<GuidelineVersion> versionOpt = versionRepository.findByDocumentIdAndVersion(
                document.getId(), document.getCurrentVersion());
        versionOpt.ifPresent(version -> {
            version.setStatus(STATUS_PUBLISHED);
            versionRepository.save(version);
        });

        return convertToDTO(document);
    }

    @Override
    @Transactional
    public GuidelineDocumentDTO reject(Long id, String reviewer, String reason) {
        log.info("Rejecting guideline document, id: {}", id);

        GuidelineDocument document = findDocumentById(id);

        // 只有审核中状态才能驳回
        if (!STATUS_REVIEWING.equals(document.getStatus())) {
            throw new IllegalStateException("只有审核中状态的文档才能驳回");
        }

        document.setStatus(STATUS_DRAFT);
        document.setReviewer(reviewer);
        document.setReviewedAt(LocalDateTime.now());
        document = documentRepository.save(document);

        log.info("Document {} rejected by {}, reason: {}", id, reviewer, reason);

        return convertToDTO(document);
    }

    @Override
    @Transactional
    public GuidelineDocumentDTO archiveDocument(Long id) {
        log.info("Archiving guideline document, id: {}", id);

        GuidelineDocument document = findDocumentById(id);

        document.setStatus(STATUS_ARCHIVED);
        document = documentRepository.save(document);

        return convertToDTO(document);
    }

    @Override
    public Page<GuidelineVersionDTO> getDocumentVersions(Long documentId, int page, int size) {
        // 检查文档是否存在
        findDocumentById(documentId);

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<GuidelineVersion> versionPage = versionRepository.findByDocumentIdOrderByCreatedAtDesc(documentId, pageable);
        return versionPage.map(this::convertVersionToDTO);
    }

    @Override
    public GuidelineVersionDTO getDocumentVersion(Long documentId, String version) {
        GuidelineVersion guidelineVersion = versionRepository.findByDocumentIdAndVersion(documentId, version)
                .orElseThrow(() -> new IllegalArgumentException(
                        "版本不存在: documentId=" + documentId + ", version=" + version));
        return convertVersionToDTO(guidelineVersion);
    }

    @Override
    @Transactional
    public GuidelineDocumentDTO rollbackToVersion(Long documentId, String version) {
        log.info("Rolling back document {} to version {}", documentId, version);

        GuidelineDocument document = findDocumentById(documentId);

        // 获取目标版本
        GuidelineVersion targetVersion = versionRepository.findByDocumentIdAndVersion(documentId, version)
                .orElseThrow(() -> new IllegalArgumentException("目标版本不存在: " + version));

        // 更新文档内容
        document.setContent(targetVersion.getContent());
        document.setCurrentVersion(version);
        document = documentRepository.save(document);

        return convertToDTO(document);
    }

    @Override
    public GuidelineStatisticsDTO getStatistics() {
        long total = documentRepository.countByStatusAndIsDeletedFalse(null);
        long draft = documentRepository.countByStatusAndIsDeletedFalse(STATUS_DRAFT);
        long reviewing = documentRepository.countByStatusAndIsDeletedFalse(STATUS_REVIEWING);
        long published = documentRepository.countByStatusAndIsDeletedFalse(STATUS_PUBLISHED);
        long archived = documentRepository.countByStatusAndIsDeletedFalse(STATUS_ARCHIVED);

        // 按类型统计
        Map<String, Long> byType = new HashMap<>();
        byType.put(TYPE_CLINICAL_GUIDELINE, documentRepository.countByTypeAndIsDeletedFalse(TYPE_CLINICAL_GUIDELINE));
        byType.put(TYPE_OPERATION_MANUAL, documentRepository.countByTypeAndIsDeletedFalse(TYPE_OPERATION_MANUAL));
        byType.put(TYPE_POLICY, documentRepository.countByTypeAndIsDeletedFalse(TYPE_POLICY));

        // 按分类统计 (暂时为空)
        Map<String, Long> byCategory = new HashMap<>();

        return new GuidelineStatisticsDTO(total, draft, reviewing, published, archived, byType, byCategory);
    }

    @Override
    public List<GuidelineDocumentDTO> getDocumentsByType(String type) {
        return documentRepository.findByTypeAndStatusAndIsDeletedFalse(type, STATUS_PUBLISHED)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<GuidelineDocumentDTO> getDocumentsByStatus(String status) {
        return documentRepository.findByStatusAndIsDeletedFalse(status)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * 根据ID查找文档
     */
    private GuidelineDocument findDocumentById(Long id) {
        return documentRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new IllegalArgumentException("文档不存在: " + id));
    }

    /**
     * 创建版本记录
     */
    private void createVersion(Long documentId, String version, String content, String changeLog) {
        GuidelineVersion guidelineVersion = new GuidelineVersion();
        guidelineVersion.setDocumentId(documentId);
        guidelineVersion.setVersion(version);
        guidelineVersion.setContent(content);
        guidelineVersion.setChangeLog(changeLog);
        guidelineVersion.setStatus(STATUS_DRAFT);
        versionRepository.save(guidelineVersion);
    }

    /**
     * 递增版本号
     */
    private String incrementVersion(String currentVersion) {
        if (currentVersion == null || currentVersion.isEmpty()) {
            return "1.0.0";
        }
        String[] parts = currentVersion.split("\\.");
        if (parts.length != 3) {
            return "1.0.0";
        }
        try {
            int major = Integer.parseInt(parts[0]);
            int minor = Integer.parseInt(parts[1]);
            int patch = Integer.parseInt(parts[2]) + 1;
            if (patch > 99) {
                patch = 0;
                minor++;
            }
            if (minor > 99) {
                minor = 0;
                major++;
            }
            return String.format("%d.%d.%d", major, minor, patch);
        } catch (NumberFormatException e) {
            return "1.0.0";
        }
    }

    /**
     * 创建分页参数
     */
    private Pageable createPageable(GuidelineQueryRequest request) {
        String sortBy = request.getSortBy();
        if (sortBy == null || sortBy.isEmpty()) {
            sortBy = "createdAt";
        }

        Sort.Direction direction = Sort.Direction.DESC;
        if ("ASC".equalsIgnoreCase(request.getSortOrder())) {
            direction = Sort.Direction.ASC;
        }

        int page = request.getPage() != null ? request.getPage() : 0;
        int size = request.getSize() != null ? request.getSize() : 20;
        size = Math.min(size, 100); // 最大100条

        return PageRequest.of(page, size, Sort.by(direction, sortBy));
    }

    /**
     * 转换文档实体为DTO
     */
    private GuidelineDocumentDTO convertToDTO(GuidelineDocument entity) {
        GuidelineDocumentDTO dto = new GuidelineDocumentDTO();
        dto.setId(entity.getId());
        dto.setTitle(entity.getTitle());
        dto.setType(entity.getType());
        dto.setCategory(entity.getCategory());
        dto.setSubCategory(entity.getSubCategory());
        dto.setContent(entity.getContent());
        dto.setRelatedDiseases(entity.getRelatedDiseases());
        dto.setCurrentVersion(entity.getCurrentVersion());
        dto.setStatus(entity.getStatus());
        dto.setAuthor(entity.getAuthor());
        dto.setReviewer(entity.getReviewer());
        dto.setReviewedAt(entity.getReviewedAt());
        dto.setPublishedAt(entity.getPublishedAt());
        dto.setTenantId(entity.getTenantId());
        dto.setCreatedBy(entity.getCreatedBy());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedBy(entity.getUpdatedBy());
        dto.setUpdatedAt(entity.getUpdatedAt());
        return dto;
    }

    /**
     * 转换版本实体为DTO
     */
    private GuidelineVersionDTO convertVersionToDTO(GuidelineVersion entity) {
        GuidelineVersionDTO dto = new GuidelineVersionDTO();
        dto.setId(entity.getId());
        dto.setDocumentId(entity.getDocumentId());
        dto.setVersion(entity.getVersion());
        dto.setContent(entity.getContent());
        dto.setChangeLog(entity.getChangeLog());
        dto.setStatus(entity.getStatus());
        dto.setCreatedBy(entity.getCreatedBy());
        dto.setCreatedAt(entity.getCreatedAt());
        return dto;
    }
}
