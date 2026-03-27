package com.health.support.dictionary.service.impl;

import com.health.common.exception.BusinessException;
import com.health.support.dictionary.dto.DictionaryEntryDTO;
import com.health.support.dictionary.dto.DictionaryQueryRequest;
import com.health.support.dictionary.entity.Dictionary;
import com.health.support.dictionary.entity.DictionaryEntry;
import com.health.support.dictionary.repository.DictionaryEntryRepository;
import com.health.support.dictionary.repository.DictionaryRepository;
import com.health.support.dictionary.service.DictionaryEntryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 数据字典条目服务实现类
 * <p>
 * 提供数据字典条目的完整业务逻辑实现，包括条目的 CRUD 操作、树形结构管理和批量操作。
 * </p>
 *
 * @author health-system
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DictionaryEntryServiceImpl implements DictionaryEntryService {

    private final DictionaryRepository dictionaryRepository;
    private final DictionaryEntryRepository entryRepository;

    // ==================== CRUD 操作 ====================

    @Override
    @Transactional
    public DictionaryEntryDTO create(String dictionaryCode, DictionaryEntryDTO dto) {
        log.info("Creating entry for dictionary: {} with code: {}", dictionaryCode, dto.getCode());

        // 检查字典是否存在
        Dictionary dictionary = dictionaryRepository.findByCode(dictionaryCode)
                .orElseThrow(() -> new BusinessException("Dictionary not found: " + dictionaryCode));

        // 检查条目编码是否已存在
        if (entryRepository.findByDictionaryCodeAndCode(dictionaryCode, dto.getCode()).isPresent()) {
            throw new BusinessException("Entry code already exists in this dictionary: " + dto.getCode());
        }

        // 验证父级条目
        if (dto.getParentCode() != null && !dto.getParentCode().isEmpty()) {
            entryRepository.findByDictionaryCodeAndCode(dictionaryCode, dto.getParentCode())
                    .orElseThrow(() -> new BusinessException("Parent entry not found: " + dto.getParentCode()));
        }

        DictionaryEntry entity = new DictionaryEntry();
        entity.setDictionaryCode(dictionaryCode);
        entity.setCode(dto.getCode());
        entity.setName(dto.getName());
        entity.setValue(dto.getValue());
        entity.setShortName(dto.getShortName());
        entity.setDescription(dto.getDescription());
        entity.setParentCode(dto.getParentCode());
        entity.setLevel(calculateLevel(dto.getParentCode(), dictionaryCode));
        entity.setSortOrder(dto.getSortOrder() != null ? dto.getSortOrder() : 0);
        entity.setIsEnabled(dto.getIsEnabled() != null ? dto.getIsEnabled() : true);
        entity.setIsDefault(dto.getIsDefault() != null ? dto.getIsDefault() : false);
        entity.setAttributes(dto.getAttributes());
        entity.setVersion(dictionary.getCurrentVersion());
        entity.setIsStandard(dto.getIsStandard() != null ? dto.getIsStandard() : false);

        DictionaryEntry saved = entryRepository.save(entity);
        log.info("Entry created successfully with id: {}", saved.getId());

        return DictionaryEntryDTO.fromEntity(saved);
    }

    @Override
    @Transactional
    public DictionaryEntryDTO update(String dictionaryCode, Long entryId, DictionaryEntryDTO dto) {
        log.info("Updating entry {} for dictionary: {}", entryId, dictionaryCode);

        // 检查字典是否存在
        if (!dictionaryRepository.existsByCode(dictionaryCode)) {
            throw new BusinessException("Dictionary not found: " + dictionaryCode);
        }

        // 查找条目
        DictionaryEntry entity = entryRepository.findById(entryId)
                .orElseThrow(() -> new BusinessException("Entry not found: " + entryId));

        // 验证条目属于该字典
        if (!dictionaryCode.equals(entity.getDictionaryCode())) {
            throw new BusinessException("Entry does not belong to dictionary: " + dictionaryCode);
        }

        // 更新字段
        if (dto.getName() != null) {
            entity.setName(dto.getName());
        }
        if (dto.getValue() != null) {
            entity.setValue(dto.getValue());
        }
        if (dto.getShortName() != null) {
            entity.setShortName(dto.getShortName());
        }
        if (dto.getDescription() != null) {
            entity.setDescription(dto.getDescription());
        }
        if (dto.getSortOrder() != null) {
            entity.setSortOrder(dto.getSortOrder());
        }
        if (dto.getIsEnabled() != null) {
            entity.setIsEnabled(dto.getIsEnabled());
        }
        if (dto.getIsDefault() != null) {
            entity.setIsDefault(dto.getIsDefault());
        }
        if (dto.getAttributes() != null) {
            entity.setAttributes(dto.getAttributes());
        }

        DictionaryEntry updated = entryRepository.save(entity);
        log.info("Entry updated successfully: {}", entryId);

        return DictionaryEntryDTO.fromEntity(updated);
    }

    @Override
    @Transactional
    public void delete(String dictionaryCode, Long entryId) {
        log.info("Deleting entry {} from dictionary: {}", entryId, dictionaryCode);

        // 检查字典是否存在
        if (!dictionaryRepository.existsByCode(dictionaryCode)) {
            throw new BusinessException("Dictionary not found: " + dictionaryCode);
        }

        // 查找条目
        DictionaryEntry entity = entryRepository.findById(entryId)
                .orElseThrow(() -> new BusinessException("Entry not found: " + entryId));

        // 验证条目属于该字典
        if (!dictionaryCode.equals(entity.getDictionaryCode())) {
            throw new BusinessException("Entry does not belong to dictionary: " + dictionaryCode);
        }

        // 递归删除所有子条目
        deleteChildrenRecursive(entity.getCode());

        // 删除条目
        entryRepository.delete(entity);
        log.info("Entry deleted successfully: {}", entryId);
    }

    @Override
    public DictionaryEntryDTO getByCode(String dictionaryCode, String entryCode) {
        log.debug("Getting entry {} from dictionary: {}", entryCode, dictionaryCode);

        DictionaryEntry entity = entryRepository.findByDictionaryCodeAndCode(dictionaryCode, entryCode)
                .orElseThrow(() -> new BusinessException(
                        "Entry not found: " + entryCode + " in dictionary: " + dictionaryCode));

        return DictionaryEntryDTO.fromEntity(entity);
    }

    // ==================== 列表查询 ====================

    @Override
    public List<DictionaryEntryDTO> listByDictionary(String dictionaryCode, String version) {
        log.debug("Listing entries for dictionary: {} with version: {}", dictionaryCode, version);

        // 检查字典是否存在
        if (!dictionaryRepository.existsByCode(dictionaryCode)) {
            throw new BusinessException("Dictionary not found: " + dictionaryCode);
        }

        List<DictionaryEntry> entries;
        if (version != null && !version.isEmpty()) {
            entries = entryRepository.findByDictionaryCodeAndVersion(dictionaryCode, version);
        } else {
            entries = entryRepository.findByDictionaryCode(dictionaryCode);
        }

        return entries.stream()
                .map(DictionaryEntryDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public Page<DictionaryEntryDTO> listPaged(String dictionaryCode, DictionaryQueryRequest request) {
        log.debug("Listing paged entries for dictionary: {}", dictionaryCode);

        // 检查字典是否存在
        if (!dictionaryRepository.existsByCode(dictionaryCode)) {
            throw new BusinessException("Dictionary not found: " + dictionaryCode);
        }

        Pageable pageable = createPageable(request);

        String keyword = request.getKeyword() != null && !request.getKeyword().isEmpty()
                ? request.getKeyword()
                : null;

        Page<DictionaryEntry> page = entryRepository.findByConditions(
                dictionaryCode,
                keyword,
                request.getIsEnabled(),
                keyword,
                pageable
        );

        return page.map(DictionaryEntryDTO::fromEntity);
    }

    // ==================== 树形结构 ====================

    @Override
    public List<DictionaryEntryDTO> getTree(String dictionaryCode, String version) {
        log.debug("Getting entry tree for dictionary: {} with version: {}", dictionaryCode, version);

        // 获取所有条目
        List<DictionaryEntryDTO> allEntries = listByDictionary(dictionaryCode, version);

        // 构建树形结构
        return buildTree(allEntries, null);
    }

    @Override
    public List<DictionaryEntryDTO> getChildren(String dictionaryCode, String parentCode, String version) {
        log.debug("Getting children for parent: {} in dictionary: {}", parentCode, dictionaryCode);

        // 检查字典是否存在
        if (!dictionaryRepository.existsByCode(dictionaryCode)) {
            throw new BusinessException("Dictionary not found: " + dictionaryCode);
        }

        List<DictionaryEntry> entries;
        if (version != null && !version.isEmpty()) {
            entries = entryRepository.findByDictionaryCodeAndVersion(dictionaryCode, version);
        } else {
            entries = entryRepository.findByDictionaryCode(dictionaryCode);
        }

        // 过滤出指定父级的子条目
        String effectiveParentCode = parentCode != null ? parentCode : "";
        return entries.stream()
                .filter(e -> effectiveParentCode.equals(e.getParentCode() != null ? e.getParentCode() : ""))
                .sorted((e1, e2) -> {
                    int sortCompare = Integer.compare(
                            e1.getSortOrder() != null ? e1.getSortOrder() : 0,
                            e2.getSortOrder() != null ? e2.getSortOrder() : 0);
                    if (sortCompare != 0) return sortCompare;
                    return e1.getName().compareTo(e2.getName());
                })
                .map(DictionaryEntryDTO::fromEntity)
                .collect(Collectors.toList());
    }

    // ==================== 批量操作 ====================

    @Override
    @Transactional
    public void batchCreate(String dictionaryCode, List<DictionaryEntryDTO> entries) {
        log.info("Batch creating {} entries for dictionary: {}", entries.size(), dictionaryCode);

        for (DictionaryEntryDTO dto : entries) {
            create(dictionaryCode, dto);
        }

        log.info("Batch creation completed for dictionary: {}", dictionaryCode);
    }

    @Override
    @Transactional
    public void batchUpdate(String dictionaryCode, List<DictionaryEntryDTO> entries) {
        log.info("Batch updating {} entries for dictionary: {}", entries.size(), dictionaryCode);

        // 检查字典是否存在
        if (!dictionaryRepository.existsByCode(dictionaryCode)) {
            throw new BusinessException("Dictionary not found: " + dictionaryCode);
        }

        for (DictionaryEntryDTO dto : entries) {
            if (dto.getId() != null) {
                update(dictionaryCode, dto.getId(), dto);
            }
        }

        log.info("Batch update completed for dictionary: {}", dictionaryCode);
    }

    @Override
    @Transactional
    public void batchDelete(String dictionaryCode, List<Long> entryIds) {
        log.info("Batch deleting {} entries from dictionary: {}", entryIds.size(), dictionaryCode);

        for (Long entryId : entryIds) {
            delete(dictionaryCode, entryId);
        }

        log.info("Batch deletion completed for dictionary: {}", dictionaryCode);
    }

    @Override
    @Transactional
    public void batchEnable(String dictionaryCode, List<Long> entryIds, boolean enabled) {
        log.info("Batch {} {} entries for dictionary: {}", enabled ? "enabling" : "disabling", entryIds.size(), dictionaryCode);

        // 检查字典是否存在
        if (!dictionaryRepository.existsByCode(dictionaryCode)) {
            throw new BusinessException("Dictionary not found: " + dictionaryCode);
        }

        List<DictionaryEntry> entries = entryRepository.findAllById(entryIds);
        if (entries.size() != entryIds.size()) {
            // 找出缺失的条目 ID
            List<Long> foundIds = entries.stream().map(DictionaryEntry::getId).collect(Collectors.toList());
            List<Long> missingIds = entryIds.stream().filter(id -> !foundIds.contains(id)).collect(Collectors.toList());
            throw new BusinessException("Entries not found: " + missingIds);
        }

        for (DictionaryEntry entity : entries) {
            if (!dictionaryCode.equals(entity.getDictionaryCode())) {
                throw new BusinessException("Entry " + entity.getId() + " does not belong to dictionary: " + dictionaryCode);
            }
        }

        entries.forEach(e -> e.setIsEnabled(enabled));
        entryRepository.saveAll(entries);

        log.info("Batch enable/disable completed for dictionary: {}", dictionaryCode);
    }

    // ==================== 统计 ====================

    @Override
    public long countByDictionary(String dictionaryCode) {
        log.debug("Counting entries for dictionary: {}", dictionaryCode);

        // 检查字典是否存在
        if (!dictionaryRepository.existsByCode(dictionaryCode)) {
            throw new BusinessException("Dictionary not found: " + dictionaryCode);
        }

        return entryRepository.countByDictionaryCode(dictionaryCode);
    }

    // ==================== 辅助方法 ====================

    /**
     * 计算条目层级
     */
    private int calculateLevel(String parentCode, String dictionaryCode) {
        if (parentCode == null || parentCode.isEmpty()) {
            return 1;
        }
        DictionaryEntry parent = entryRepository.findByDictionaryCodeAndCode(dictionaryCode, parentCode)
                .orElse(null);
        if (parent == null) {
            return 1;
        }
        return parent.getLevel() + 1;
    }

    /**
     * 递归删除子条目
     */
    private void deleteChildrenRecursive(String parentCode) {
        List<DictionaryEntry> children = entryRepository.findByParentCode(parentCode);
        for (DictionaryEntry child : children) {
            deleteChildrenRecursive(child.getCode());
            entryRepository.delete(child);
        }
    }

    /**
     * 构建树形结构
     */
    private List<DictionaryEntryDTO> buildTree(List<DictionaryEntryDTO> allEntries, String parentCode) {
        List<DictionaryEntryDTO> result = new ArrayList<>();
        String effectiveParentCode = parentCode != null ? parentCode : "";

        for (DictionaryEntryDTO entry : allEntries) {
            String entryParentCode = entry.getParentCode() != null ? entry.getParentCode() : "";
            if (entryParentCode.equals(effectiveParentCode)) {
                entry.setChildren(buildTree(allEntries, entry.getCode()));
                result.add(entry);
            }
        }

        // 按排序号排序
        result.sort((e1, e2) -> {
            int sortCompare = Integer.compare(
                    e1.getSortOrder() != null ? e1.getSortOrder() : 0,
                    e2.getSortOrder() != null ? e2.getSortOrder() : 0);
            if (sortCompare != 0) return sortCompare;
            return e1.getName().compareTo(e2.getName());
        });

        return result;
    }

    /**
     * 创建分页对象
     */
    private Pageable createPageable(DictionaryQueryRequest request) {
        String sortField = request.getSortField() != null ? request.getSortField() : "sortOrder";
        String sortOrder = request.getSortOrder() != null ? request.getSortOrder() : "ASC";
        Sort sort = Sort.by("DESC".equalsIgnoreCase(sortOrder) ? Sort.Direction.DESC : Sort.Direction.ASC, sortField);
        return PageRequest.of(request.getPageNum() - 1, request.getPageSize(), sort);
    }
}
