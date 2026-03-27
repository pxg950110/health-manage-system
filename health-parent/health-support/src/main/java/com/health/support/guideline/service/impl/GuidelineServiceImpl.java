package com.health.support.guideline.service.impl;

import com.health.common.exception.BusinessException;
import com.health.support.guideline.dto.GuidelineDocumentDTO;
import com.health.support.guideline.dto.GuidelineQueryRequest;
import com.health.support.guideline.dto.GuidelineVersionDTO;
import com.health.support.guideline.entity.GuidelineDocument;
import com.health.support.guideline.entity.GuidelineVersion;
import com.health.support.guideline.enums.GuidelineStatus;
import com.health.support.guideline.enums.GuidelineType;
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
import java.util.List;
import java.util.stream.Collectors;

/**
 * 指南文档服务实现类
 * <p>
 * 提供指南文档的完整业务逻辑实现，包括文档的 CRUD 操作、审核发布、版本管理和归档功能。
 * </p>
 *
 * @author health-system
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GuidelineServiceImpl implements GuidelineService {

    private final GuidelineDocumentRepository documentRepository;
    private final GuidelineVersionRepository versionRepository;

    // ==================== CRUD 操作 ====================

    @Override
    @Transactional
    public GuidelineDocumentDTO create(GuidelineDocumentDTO dto) {
        log.info("Creating guideline document with title: {}", dto.getTitle());

        GuidelineDocument entity = dto.toEntity();
        entity.setStatus(GuidelineStatus.DRAFT);
        entity.setCurrentVersion(null);

        GuidelineDocument saved = documentRepository.save(entity);
        log.info("Guideline document created successfully with id: {}", saved.getId());

        return GuidelineDocumentDTO.fromEntity(saved);
    }

    @Override
    @Transactional
    public GuidelineDocumentDTO update(Long id, GuidelineDocumentDTO dto) {
        log.info("Updating guideline document with id: {}", id);

        GuidelineDocument entity = documentRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Guideline document not found: " + id));

        // 检查是否可以修改
        if (entity.getStatus() == GuidelineStatus.ARCHIVED) {
            throw new BusinessException("Cannot update archived guideline document: " + id);
        }

        // 如果是已发布状态，修改后变为草稿状态
        boolean needNewVersion = entity.getStatus() == GuidelineStatus.PUBLISHED;

        // 更新字段
        if (dto.getTitle() != null) {
            entity.setTitle(dto.getTitle());
        }
        if (dto.getType() != null) {
            entity.setType(dto.getType());
        }
        if (dto.getCategory() != null) {
            entity.setCategory(dto.getCategory());
        }
        if (dto.getSubCategory() != null) {
            entity.setSubCategory(dto.getSubCategory());
        }
        if (dto.getContent() != null) {
            entity.setContent(dto.getContent());
        }
        if (dto.getRelatedDiseases() != null) {
            entity.setRelatedDiseases(dto.getRelatedDiseases());
        }
        if (dto.getAuthor() != null) {
            entity.setAuthor(dto.getAuthor());
        }
        if (dto.getTenantId() != null) {
            entity.setTenantId(dto.getTenantId());
        }

        // 如果是已发布状态修改，重置为草稿
        if (needNewVersion) {
            entity.setStatus(GuidelineStatus.DRAFT);
            log.info("Published document modified, reset to DRAFT status: {}", id);
        }

        GuidelineDocument updated = documentRepository.save(entity);
        log.info("Guideline document updated successfully: {}", id);

        return GuidelineDocumentDTO.fromEntity(updated);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        log.info("Deleting guideline document with id: {}", id);

        GuidelineDocument entity = documentRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Guideline document not found: " + id));

        // 检查是否可以删除
        if (entity.getStatus() == GuidelineStatus.PUBLISHED) {
            throw new BusinessException("Cannot delete published guideline document. Please archive it first: " + id);
        }

        // 删除所有版本
        versionRepository.deleteByDocumentId(id);

        // 删除文档
        documentRepository.delete(entity);
        log.info("Guideline document deleted successfully: {}", id);
    }

    @Override
    public GuidelineDocumentDTO getById(Long id) {
        log.debug("Getting guideline document by id: {}", id);

        GuidelineDocument entity = documentRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Guideline document not found: " + id));

        return GuidelineDocumentDTO.fromEntity(entity);
    }

    @Override
    public Page<GuidelineDocumentDTO> list(GuidelineQueryRequest request) {
        log.debug("Listing guideline documents with request: {}", request);

        Pageable pageable = createPageable(request);

        Page<GuidelineDocument> page = documentRepository.findByConditions(
                request.getType(),
                request.getStatus(),
                request.getCategory(),
                request.getSubCategory(),
                request.getAuthor(),
                request.getTenantId(),
                request.getKeyword(),
                pageable
        );

        return page.map(GuidelineDocumentDTO::fromEntity);
    }

    // ==================== 审核与发布 ====================

    @Override
    @Transactional
    public GuidelineDocumentDTO submitReview(Long id, String reviewer) {
        log.info("Submitting guideline document for review: id={}, reviewer={}", id, reviewer);

        GuidelineDocument entity = documentRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Guideline document not found: " + id));

        // 检查是否可以提交审核
        if (entity.getStatus() != GuidelineStatus.DRAFT) {
            throw new BusinessException("Only DRAFT documents can be submitted for review. Current status: " + entity.getStatus());
        }

        entity.setStatus(GuidelineStatus.REVIEWING);
        entity.setReviewer(reviewer);

        GuidelineDocument updated = documentRepository.save(entity);
        log.info("Guideline document submitted for review: {}", id);

        return GuidelineDocumentDTO.fromEntity(updated);
    }

    @Override
    @Transactional
    public GuidelineDocumentDTO publish(Long id, String changeLog) {
        log.info("Publishing guideline document: id={}", id);

        GuidelineDocument entity = documentRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Guideline document not found: " + id));

        // 检查是否可以发布（草稿或审核中状态都可以发布）
        if (entity.getStatus() != GuidelineStatus.DRAFT && entity.getStatus() != GuidelineStatus.REVIEWING) {
            throw new BusinessException("Only DRAFT or REVIEWING documents can be published. Current status: " + entity.getStatus());
        }

        // 生成版本号
        String version = generateVersionNumber(entity.getCurrentVersion());

        // 创建版本记录
        GuidelineVersion versionEntity = new GuidelineVersion();
        versionEntity.setDocumentId(id);
        versionEntity.setVersion(version);
        versionEntity.setContent(entity.getContent());
        versionEntity.setChangeLog(changeLog);
        versionEntity.setStatus(GuidelineStatus.PUBLISHED);

        versionRepository.save(versionEntity);

        // 更新文档状态和版本
        entity.setStatus(GuidelineStatus.PUBLISHED);
        entity.setCurrentVersion(version);
        entity.setPublishedAt(LocalDateTime.now());
        entity.setReviewedAt(LocalDateTime.now());

        GuidelineDocument updated = documentRepository.save(entity);
        log.info("Guideline document published successfully: {} with version: {}", id, version);

        return GuidelineDocumentDTO.fromEntity(updated);
    }

    @Override
    @Transactional
    public GuidelineDocumentDTO archive(Long id) {
        log.info("Archiving guideline document: id={}", id);

        GuidelineDocument entity = documentRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Guideline document not found: " + id));

        // 检查是否可以归档
        if (entity.getStatus() == GuidelineStatus.DRAFT) {
            throw new BusinessException("DRAFT documents cannot be archived. Please delete or publish them first.");
        }

        entity.setStatus(GuidelineStatus.ARCHIVED);

        GuidelineDocument updated = documentRepository.save(entity);
        log.info("Guideline document archived successfully: {}", id);

        return GuidelineDocumentDTO.fromEntity(updated);
    }

    // ==================== 版本管理 ====================

    @Override
    public List<GuidelineVersionDTO> getVersionHistory(Long id) {
        log.debug("Getting version history for guideline document: {}", id);

        // 检查文档是否存在
        if (!documentRepository.existsById(id)) {
            throw new BusinessException("Guideline document not found: " + id);
        }

        List<GuidelineVersion> versions = versionRepository.findByDocumentIdOrderByCreatedAtDesc(id);
        return versions.stream()
                .map(GuidelineVersionDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public GuidelineVersionDTO getVersion(Long id, String version) {
        log.debug("Getting version {} for guideline document: {}", version, id);

        GuidelineVersion versionEntity = versionRepository.findByDocumentIdAndVersion(id, version)
                .orElseThrow(() -> new BusinessException(
                        "Version not found: " + version + " for document: " + id));

        return GuidelineVersionDTO.fromEntity(versionEntity);
    }

    // ==================== 查询方法 ====================

    @Override
    public List<GuidelineDocumentDTO> listByType(GuidelineType type) {
        log.debug("Listing guideline documents by type: {}", type);

        List<GuidelineDocument> documents = documentRepository.findByType(type);
        return documents.stream()
                .map(GuidelineDocumentDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public List<GuidelineDocumentDTO> listByCategory(String category) {
        log.debug("Listing guideline documents by category: {}", category);

        List<GuidelineDocument> documents = documentRepository.findByCategory(category);
        return documents.stream()
                .map(GuidelineDocumentDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public List<String> listAllCategories() {
        log.debug("Listing all categories");
        return documentRepository.findAllCategories();
    }

    @Override
    public List<String> listSubCategories(String category) {
        log.debug("Listing sub-categories for category: {}", category);
        return documentRepository.findSubCategoriesByCategory(category);
    }

    // ==================== 辅助方法 ====================

    /**
     * 创建分页对象
     */
    private Pageable createPageable(GuidelineQueryRequest request) {
        String sortField = request.getSortField() != null ? request.getSortField() : "createdAt";
        String sortOrder = request.getSortOrder() != null ? request.getSortOrder() : "DESC";
        Sort sort = Sort.by("DESC".equalsIgnoreCase(sortOrder) ? Sort.Direction.DESC : Sort.Direction.ASC, sortField);
        return PageRequest.of(request.getPageNum() - 1, request.getPageSize(), sort);
    }

    /**
     * 生成新版本号
     */
    private String generateVersionNumber(String currentVersion) {
        if (currentVersion == null || currentVersion.isEmpty()) {
            return "1.0.0";
        }
        try {
            String[] parts = currentVersion.split("\\.");
            int major = Integer.parseInt(parts[0]);
            int minor = parts.length > 1 ? Integer.parseInt(parts[1]) : 0;
            int patch = parts.length > 2 ? Integer.parseInt(parts[2]) : 0;
            return major + "." + minor + "." + (patch + 1);
        } catch (Exception e) {
            return "1.0.0";
        }
    }
}
