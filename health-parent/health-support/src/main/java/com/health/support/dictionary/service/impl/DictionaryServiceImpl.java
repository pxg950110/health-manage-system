package com.health.support.dictionary.service.impl;

import com.health.common.exception.BusinessException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.support.dictionary.dto.DictionaryDTO;
import com.health.support.dictionary.dto.DictionaryEntryDTO;
import com.health.support.dictionary.dto.DictionaryQueryRequest;
import com.health.support.dictionary.dto.DictionaryVersionDTO;
import com.health.support.dictionary.entity.Dictionary;
import com.health.support.dictionary.entity.DictionaryEntry;
import com.health.support.dictionary.entity.DictionaryVersion;
import com.health.support.dictionary.enums.DictionaryStatus;
import com.health.support.dictionary.enums.DictionaryType;
import com.health.support.dictionary.repository.DictionaryEntryRepository;
import com.health.support.dictionary.repository.DictionaryRepository;
import com.health.support.dictionary.repository.DictionaryVersionRepository;
import com.health.support.dictionary.service.DictionaryService;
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
 * 数据字典服务实现类
 * <p>
 * 提供数据字典的完整业务逻辑实现，包括字典的 CRUD 操作、发布管理、版本控制和复制功能。
 * </p>
 *
 * @author health-system
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DictionaryServiceImpl implements DictionaryService {

    private final DictionaryRepository dictionaryRepository;
    private final DictionaryEntryRepository entryRepository;
    private final DictionaryVersionRepository versionRepository;
    private final ObjectMapper objectMapper;

    // ==================== CRUD 操作 ====================

    @Override
    @Transactional
    public DictionaryDTO create(DictionaryDTO dto) {
        log.info("Creating dictionary with code: {}", dto.getCode());

        // 检查编码是否已存在
        if (dictionaryRepository.existsByCode(dto.getCode())) {
            throw new BusinessException("Dictionary code already exists: " + dto.getCode());
        }

        // 验证父级字典
        if (dto.getParentCode() != null && !dictionaryRepository.existsByCode(dto.getParentCode())) {
            throw new BusinessException("Parent dictionary not found: " + dto.getParentCode());
        }

        Dictionary entity = new Dictionary();
        entity.setCode(dto.getCode());
        entity.setName(dto.getName());
        entity.setType(dto.getType() != null ? dto.getType() : DictionaryType.CUSTOM);
        entity.setDescription(dto.getDescription());
        entity.setParentCode(dto.getParentCode());
        entity.setTenantId(dto.getTenantId());
        entity.setStatus(DictionaryStatus.DRAFT);
        entity.setSettings(dto.getSettings());

        Dictionary saved = dictionaryRepository.save(entity);
        log.info("Dictionary created successfully with id: {}", saved.getId());

        return DictionaryDTO.fromEntity(saved);
    }

    @Override
    @Transactional
    public DictionaryDTO update(String code, DictionaryDTO dto) {
        log.info("Updating dictionary with code: {}", code);

        Dictionary entity = dictionaryRepository.findByCode(code)
                .orElseThrow(() -> new BusinessException("Dictionary not found: " + code));

        // 检查是否可以修改
        if (entity.getStatus() == DictionaryStatus.DEPRECATED) {
            throw new BusinessException("Cannot update deprecated dictionary: " + code);
        }

        // 更新字段
        if (dto.getName() != null) {
            entity.setName(dto.getName());
        }
        if (dto.getDescription() != null) {
            entity.setDescription(dto.getDescription());
        }
        if (dto.getType() != null) {
            entity.setType(dto.getType());
        }
        if (dto.getSettings() != null) {
            entity.setSettings(dto.getSettings());
        }

        Dictionary updated = dictionaryRepository.save(entity);
        log.info("Dictionary updated successfully: {}", code);

        return DictionaryDTO.fromEntity(updated);
    }

    @Override
    @Transactional
    public void delete(String code) {
        log.info("Deleting dictionary with code: {}", code);

        Dictionary entity = dictionaryRepository.findByCode(code)
                .orElseThrow(() -> new BusinessException("Dictionary not found: " + code));

        // 检查是否可以删除
        if (entity.getStatus() == DictionaryStatus.PUBLISHED) {
            throw new BusinessException("Cannot delete published dictionary. Please deprecate it first: " + code);
        }

        // 检查是否有子字典
        List<Dictionary> children = dictionaryRepository.findByParentCode(code);
        if (!children.isEmpty()) {
            throw new BusinessException("Cannot delete dictionary with child dictionaries: " + code);
        }

        // 删除所有条目
        entryRepository.deleteByDictionaryCode(code);

        // 删除所有版本
        List<DictionaryVersion> versions = versionRepository.findByDictionaryCodeOrderByCreatedAtDesc(code);
        versionRepository.deleteAll(versions);

        // 删除字典
        dictionaryRepository.delete(entity);
        log.info("Dictionary deleted successfully: {}", code);
    }

    @Override
    public DictionaryDTO getByCode(String code) {
        log.debug("Getting dictionary by code: {}", code);

        Dictionary entity = dictionaryRepository.findByCode(code)
                .orElseThrow(() -> new BusinessException("Dictionary not found: " + code));

        DictionaryDTO dto = DictionaryDTO.fromEntity(entity);

        // 统计条目数量
        long entryCount = entryRepository.countByDictionaryCode(code);
        dto.setEntryCount((int) entryCount);

        return dto;
    }

    @Override
    public Page<DictionaryDTO> list(DictionaryQueryRequest request) {
        log.debug("Listing dictionaries with request: {}", request);

        Pageable pageable = createPageable(request);

        Page<Dictionary> page = dictionaryRepository.findByConditions(
                request.getType(),
                request.getStatus(),
                request.getTenantId(),
                request.getKeyword(),
                pageable
        );

        return page.map(entity -> {
            DictionaryDTO dto = DictionaryDTO.fromEntity(entity);
            // 统计条目数量
            long entryCount = entryRepository.countByDictionaryCode(entity.getCode());
            dto.setEntryCount((int) entryCount);
            return dto;
        });
    }

    // ==================== 业务方法 ====================

    @Override
    @Transactional
    public DictionaryDTO publish(String code, String changeLog) {
        log.info("Publishing dictionary with code: {}", code);

        Dictionary entity = dictionaryRepository.findByCode(code)
                .orElseThrow(() -> new BusinessException("Dictionary not found: " + code));

        // 检查是否可以发布
        if (entity.getStatus() == DictionaryStatus.DEPRECATED) {
            throw new BusinessException("Cannot publish deprecated dictionary: " + code);
        }

        // 生成版本号
        String version = generateVersionNumber(entity.getCurrentVersion());

        // 创建版本记录
        DictionaryVersion versionEntity = new DictionaryVersion();
        versionEntity.setDictionaryCode(code);
        versionEntity.setVersion(version);
        versionEntity.setChangeLog(changeLog);
        versionEntity.setStatus(DictionaryStatus.PUBLISHED);
        versionEntity.setIsActive(true);
        versionEntity.setPublishedAt(LocalDateTime.now());

        // 生成快照
        List<DictionaryEntry> entries = entryRepository.findByDictionaryCode(code);
        versionEntity.setEntryCount(entries.size());
        versionEntity.setSnapshot(generateSnapshot(entries));

        // 设置之前的版本为非激活
        List<DictionaryVersion> activeVersions = versionRepository.findByDictionaryCodeOrderByCreatedAtDesc(code)
                .stream()
                .filter(v -> Boolean.TRUE.equals(v.getIsActive()))
                .collect(Collectors.toList());
        activeVersions.forEach(v -> v.setIsActive(false));
        versionRepository.saveAll(activeVersions);

        versionRepository.save(versionEntity);

        // 更新字典状态和版本
        entity.setStatus(DictionaryStatus.PUBLISHED);
        entity.setCurrentVersion(version);
        dictionaryRepository.save(entity);

        log.info("Dictionary published successfully: {} with version: {}", code, version);

        return DictionaryDTO.fromEntity(entity);
    }

    @Override
    @Transactional
    public DictionaryDTO duplicate(String sourceCode, String newCode, String newName) {
        log.info("Duplicating dictionary from {} to {}", sourceCode, newCode);

        // 检查源字典
        Dictionary source = dictionaryRepository.findByCode(sourceCode)
                .orElseThrow(() -> new BusinessException("Source dictionary not found: " + sourceCode));

        // 检查新编码是否已存在
        if (dictionaryRepository.existsByCode(newCode)) {
            throw new BusinessException("Dictionary code already exists: " + newCode);
        }

        // 创建新字典
        Dictionary newDictionary = new Dictionary();
        newDictionary.setCode(newCode);
        newDictionary.setName(newName);
        newDictionary.setType(source.getType());
        newDictionary.setDescription(source.getDescription());
        newDictionary.setParentCode(source.getParentCode());
        newDictionary.setTenantId(source.getTenantId());
        newDictionary.setStatus(DictionaryStatus.DRAFT);
        newDictionary.setSettings(source.getSettings());

        Dictionary saved = dictionaryRepository.save(newDictionary);

        // 复制条目
        List<DictionaryEntry> sourceEntries = entryRepository.findByDictionaryCode(sourceCode);
        List<DictionaryEntry> newEntries = new java.util.ArrayList<>();
        for (DictionaryEntry entry : sourceEntries) {
            DictionaryEntry newEntry = new DictionaryEntry();
            newEntry.setDictionaryCode(newCode);
            newEntry.setCode(entry.getCode());
            newEntry.setName(entry.getName());
            newEntry.setValue(entry.getValue());
            newEntry.setShortName(entry.getShortName());
            newEntry.setDescription(entry.getDescription());
            newEntry.setParentCode(entry.getParentCode());
            newEntry.setLevel(entry.getLevel());
            newEntry.setSortOrder(entry.getSortOrder());
            newEntry.setIsEnabled(entry.getIsEnabled());
            newEntry.setIsDefault(entry.getIsDefault());
            newEntry.setAttributes(entry.getAttributes());
            newEntry.setIsStandard(false);
            newEntries.add(newEntry);
        }
        entryRepository.saveAll(newEntries);

        log.info("Dictionary duplicated successfully: {} with {} entries", newCode, sourceEntries.size());

        return DictionaryDTO.fromEntity(saved);
    }

    @Override
    public List<DictionaryDTO> listByType(DictionaryType type) {
        log.debug("Listing dictionaries by type: {}", type);

        List<Dictionary> dictionaries = dictionaryRepository.findByType(type);
        return dictionaries.stream()
                .map(entity -> {
                    DictionaryDTO dto = DictionaryDTO.fromEntity(entity);
                    long entryCount = entryRepository.countByDictionaryCode(entity.getCode());
                    dto.setEntryCount((int) entryCount);
                    return dto;
                })
                .collect(Collectors.toList());
    }

    // ==================== 版本管理 ====================

    @Override
    public List<DictionaryVersionDTO> getVersionHistory(String code) {
        log.debug("Getting version history for dictionary: {}", code);

        // 检查字典是否存在
        if (!dictionaryRepository.existsByCode(code)) {
            throw new BusinessException("Dictionary not found: " + code);
        }

        List<DictionaryVersion> versions = versionRepository.findByDictionaryCodeOrderByCreatedAtDesc(code);
        return versions.stream()
                .map(DictionaryVersionDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public DictionaryVersionDTO getVersion(String code, String version) {
        log.debug("Getting version {} for dictionary: {}", version, code);

        DictionaryVersion versionEntity = versionRepository.findByDictionaryCodeAndVersion(code, version)
                .orElseThrow(() -> new BusinessException(
                        "Version not found: " + version + " for dictionary: " + code));

        return DictionaryVersionDTO.fromEntity(versionEntity);
    }

    // ==================== 辅助方法 ====================

    /**
     * 创建分页对象
     */
    private Pageable createPageable(DictionaryQueryRequest request) {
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

    /**
     * 生成条目快照
     */
    private String generateSnapshot(List<DictionaryEntry> entries) {
        try {
            List<DictionaryEntryDTO> dtos = entries.stream()
                    .map(DictionaryEntryDTO::fromEntity)
                    .collect(Collectors.toList());
            return objectMapper.writeValueAsString(dtos);
        } catch (JsonProcessingException e) {
            log.error("Failed to generate snapshot", e);
            return "[]";
        }
    }
}
