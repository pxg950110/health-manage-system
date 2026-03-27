package com.health.support.dictionary.service.impl;

import com.health.support.dictionary.common.PageResult;
import com.health.support.dictionary.dto.*;
import com.health.support.dictionary.entity.Dictionary;
import com.health.support.dictionary.entity.DictionaryEntry;
import com.health.support.dictionary.exception.DictionaryEntryNotFoundException;
import com.health.support.dictionary.exception.DictionaryNotFoundException;
import com.health.support.dictionary.exception.DuplicateEntryCodeException;
import com.health.support.dictionary.repository.DictionaryEntryRepository;
import com.health.support.dictionary.repository.DictionaryRepository;
import com.health.support.dictionary.service.DictionaryEntryService;
import com.health.support.dictionary.service.DictionaryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 字典条目服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DictionaryEntryServiceImpl implements DictionaryEntryService {

    private final DictionaryEntryRepository entryRepository;
    private final DictionaryRepository dictionaryRepository;
    private final DictionaryService dictionaryService;

    @Override
    @Transactional
    public DictionaryEntryDTO create(CreateDictionaryEntryRequest request) {
        log.info("创建字典条目: dictionaryCode={}, code={}", request.getDictionaryCode(), request.getCode());

        // 验证字典是否存在
        Dictionary dictionary = dictionaryRepository.findByCode(request.getDictionaryCode())
                .orElseThrow(() -> new DictionaryNotFoundException(request.getDictionaryCode()));

        String version = dictionary.getCurrentVersion();
        if (version == null) {
            version = "1.0.0";
        }

        // 检查条目代码是否已存在
        if (entryRepository.existsByDictionaryCodeAndCodeAndVersion(
                request.getDictionaryCode(), request.getCode(), version)) {
            throw new DuplicateEntryCodeException(request.getDictionaryCode(), request.getCode());
        }

        DictionaryEntry entry = new DictionaryEntry();
        entry.setDictionaryCode(request.getDictionaryCode());
        entry.setCode(request.getCode());
        entry.setName(request.getName());
        entry.setParentCode(request.getParentCode());
        entry.setSortOrder(request.getSortOrder() != null ? request.getSortOrder() : 0);
        entry.setIsEnabled(request.getIsEnabled() != null ? request.getIsEnabled() : true);
        entry.setIsStandard(request.getIsStandard() != null ? request.getIsStandard() : false);
        entry.setAttributes(request.getAttributes());
        entry.setVersion(version);
        entry.setTenantId(request.getTenantId());

        entry = entryRepository.save(entry);

        log.info("字典条目创建成功: id={}", entry.getId());
        return DictionaryEntryDTO.fromEntity(entry);
    }

    @Override
    @Transactional
    public DictionaryEntryDTO update(Long id, UpdateDictionaryEntryRequest request) {
        log.info("更新字典条目: id={}", id);

        DictionaryEntry entry = entryRepository.findById(id)
                .orElseThrow(() -> new DictionaryEntryNotFoundException(id));

        // 检查是否为标准条目
        if (Boolean.TRUE.equals(entry.getIsStandard())) {
            log.warn("标准条目不允许修改: id={}", id);
            throw new IllegalStateException("标准条目不允许修改");
        }

        entry.setName(request.getName());
        if (request.getParentCode() != null) {
            entry.setParentCode(request.getParentCode());
        }
        if (request.getSortOrder() != null) {
            entry.setSortOrder(request.getSortOrder());
        }
        if (request.getIsEnabled() != null) {
            entry.setIsEnabled(request.getIsEnabled());
        }
        if (request.getAttributes() != null) {
            entry.setAttributes(request.getAttributes());
        }

        entry = entryRepository.save(entry);

        log.info("字典条目更新成功: id={}", id);
        return DictionaryEntryDTO.fromEntity(entry);
    }

    @Override
    public DictionaryEntryDTO getById(Long id) {
        DictionaryEntry entry = entryRepository.findById(id)
                .orElseThrow(() -> new DictionaryEntryNotFoundException(id));
        return DictionaryEntryDTO.fromEntity(entry);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        log.info("删除字典条目: id={}", id);

        DictionaryEntry entry = entryRepository.findById(id)
                .orElseThrow(() -> new DictionaryEntryNotFoundException(id));

        // 检查是否有子条目
        if (entryRepository.hasChildren(entry.getDictionaryCode(), entry.getCode(), entry.getVersion())) {
            log.warn("存在子条目，无法删除: id={}", id);
            throw new IllegalStateException("存在子条目，无法删除");
        }

        // 检查是否为标准条目
        if (Boolean.TRUE.equals(entry.getIsStandard())) {
            log.warn("标准条目不允许删除: id={}", id);
            throw new IllegalStateException("标准条目不允许删除");
        }

        entryRepository.delete(entry);

        log.info("字典条目删除成功: id={}", id);
    }

    @Override
    @Transactional
    public void batchDelete(List<Long> ids) {
        log.info("批量删除字典条目: ids={}", ids);

        for (Long id : ids) {
            try {
                delete(id);
            } catch (Exception e) {
                log.warn("删除条目失败: id={}, error={}", id, e.getMessage());
            }
        }
    }

    @Override
    public List<DictionaryEntryDTO> listByDictionaryCode(String dictionaryCode) {
        Dictionary dictionary = dictionaryService.getEntityByCode(dictionaryCode);
        String version = dictionary.getCurrentVersion() != null ? dictionary.getCurrentVersion() : "1.0.0";

        return entryRepository.findByDictionaryCodeAndVersionOrderBySortOrder(dictionaryCode, version).stream()
                .map(DictionaryEntryDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public PageResult<DictionaryEntryDTO> query(String dictionaryCode, String code, String name,
                                                  String parentCode, Boolean isEnabled, int page, int size) {
        Dictionary dictionary = dictionaryService.getEntityByCode(dictionaryCode);
        String version = dictionary.getCurrentVersion() != null ? dictionary.getCurrentVersion() : "1.0.0";

        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("sortOrder").ascending());

        Page<DictionaryEntry> pageResult = entryRepository.searchEntries(
                dictionaryCode, version, code, name, parentCode, isEnabled, pageRequest
        );

        List<DictionaryEntryDTO> content = pageResult.getContent().stream()
                .map(DictionaryEntryDTO::fromEntity)
                .collect(Collectors.toList());

        return new PageResult<>(content, pageResult.getTotalElements(), pageResult.getNumber(), pageResult.getSize());
    }

    @Override
    public List<DictionaryEntryDTO> getTree(String dictionaryCode) {
        List<DictionaryEntryDTO> allEntries = listByDictionaryCode(dictionaryCode);

        // 构建树形结构
        Map<String, List<DictionaryEntryDTO>> childrenMap = allEntries.stream()
                .filter(e -> e.getParentCode() != null && !e.getParentCode().isEmpty())
                .collect(Collectors.groupingBy(DictionaryEntryDTO::getParentCode));

        // 找出根节点
        List<DictionaryEntryDTO> rootEntries = allEntries.stream()
                .filter(e -> e.getParentCode() == null || e.getParentCode().isEmpty())
                .collect(Collectors.toList());

        // 递归设置子节点
        for (DictionaryEntryDTO root : rootEntries) {
            setChildren(root, childrenMap);
        }

        return rootEntries;
    }

    /**
     * 递归设置子节点
     */
    private void setChildren(DictionaryEntryDTO parent, Map<String, List<DictionaryEntryDTO>> childrenMap) {
        List<DictionaryEntryDTO> children = childrenMap.get(parent.getCode());
        if (children != null && !children.isEmpty()) {
            parent.setChildren(children);
            parent.setHasChildren(true);
            for (DictionaryEntryDTO child : children) {
                setChildren(child, childrenMap);
            }
        } else {
            parent.setChildren(new ArrayList<>());
            parent.setHasChildren(false);
        }
    }

    @Override
    public List<DictionaryEntryDTO> listByParentCode(String dictionaryCode, String parentCode) {
        Dictionary dictionary = dictionaryService.getEntityByCode(dictionaryCode);
        String version = dictionary.getCurrentVersion() != null ? dictionary.getCurrentVersion() : "1.0.0";

        return entryRepository.findByDictionaryCodeAndParentCodeAndVersionOrderBySortOrder(
                dictionaryCode, parentCode, version).stream()
                .map(DictionaryEntryDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public DictionaryEntryDTO toggleEnabled(Long id, boolean enabled) {
        log.info("切换条目启用状态: id={}, enabled={}", id, enabled);

        DictionaryEntry entry = entryRepository.findById(id)
                .orElseThrow(() -> new DictionaryEntryNotFoundException(id));

        entry.setIsEnabled(enabled);
        entry = entryRepository.save(entry);

        return DictionaryEntryDTO.fromEntity(entry);
    }

    @Override
    public boolean existsByCode(String dictionaryCode, String entryCode) {
        Dictionary dictionary = dictionaryService.getEntityByCode(dictionaryCode);
        String version = dictionary.getCurrentVersion() != null ? dictionary.getCurrentVersion() : "1.0.0";

        return entryRepository.existsByDictionaryCodeAndCodeAndVersion(dictionaryCode, entryCode, version);
    }

    @Override
    @Transactional
    public void copyToVersion(String dictionaryCode, String fromVersion, String toVersion) {
        log.info("复制条目到新版本: dictionaryCode={}, from={}, to={}", dictionaryCode, fromVersion, toVersion);

        List<DictionaryEntry> sourceEntries = entryRepository.findByDictionaryCodeAndVersionOrderBySortOrder(
                dictionaryCode, fromVersion);

        for (DictionaryEntry source : sourceEntries) {
            DictionaryEntry newEntry = new DictionaryEntry();
            newEntry.setDictionaryCode(source.getDictionaryCode());
            newEntry.setCode(source.getCode());
            newEntry.setName(source.getName());
            newEntry.setParentCode(source.getParentCode());
            newEntry.setSortOrder(source.getSortOrder());
            newEntry.setIsEnabled(source.getIsEnabled());
            newEntry.setIsStandard(source.getIsStandard());
            newEntry.setAttributes(source.getAttributes());
            newEntry.setVersion(toVersion);
            newEntry.setTenantId(source.getTenantId());

            entryRepository.save(newEntry);
        }

        log.info("条目复制完成: count={}", sourceEntries.size());
    }

    @Override
    public long countByDictionaryCode(String dictionaryCode) {
        Dictionary dictionary = dictionaryService.getEntityByCode(dictionaryCode);
        String version = dictionary.getCurrentVersion() != null ? dictionary.getCurrentVersion() : "1.0.0";

        return entryRepository.countByDictionaryCodeAndVersion(dictionaryCode, version);
    }
}
