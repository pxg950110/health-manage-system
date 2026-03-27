package com.health.support.dictionary.service.impl;

import com.health.support.dictionary.common.PageResult;
import com.health.support.dictionary.dto.*;
import com.health.support.dictionary.entity.Dictionary;
import com.health.support.dictionary.entity.DictionaryVersion;
import com.health.support.dictionary.exception.DictionaryNotFoundException;
import com.health.support.dictionary.exception.DuplicateDictionaryCodeException;
import com.health.support.dictionary.repository.DictionaryRepository;
import com.health.support.dictionary.repository.DictionaryEntryRepository;
import com.health.support.dictionary.repository.DictionaryVersionRepository;
import com.health.support.dictionary.service.DictionaryService;
import com.health.support.dictionary.service.DictionaryVersionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 数据字典服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DictionaryServiceImpl implements DictionaryService {

    private final DictionaryRepository dictionaryRepository;
    private final DictionaryEntryRepository entryRepository;
    private final DictionaryVersionRepository versionRepository;
    private final DictionaryVersionService versionService;

    @Override
    @Transactional
    public DictionaryDTO create(CreateDictionaryRequest request) {
        log.info("创建字典: code={}, name={}", request.getCode(), request.getName());

        // 检查代码是否已存在
        if (dictionaryRepository.existsByCode(request.getCode())) {
            throw new DuplicateDictionaryCodeException(request.getCode());
        }

        Dictionary dictionary = new Dictionary();
        dictionary.setCode(request.getCode());
        dictionary.setName(request.getName());
        dictionary.setType(request.getType());
        dictionary.setDescription(request.getDescription());
        dictionary.setParentCode(request.getParentCode());
        dictionary.setTenantId(request.getTenantId());
        dictionary.setSettings(request.getSettings());
        dictionary.setStatus("DRAFT");
        dictionary.setCreatedBy("system"); // TODO: 从安全上下文获取

        dictionary = dictionaryRepository.save(dictionary);

        // 创建初始版本
        String initialVersion = "1.0.0";
        versionService.createVersion(dictionary.getCode(), initialVersion);
        dictionary.setCurrentVersion(initialVersion);
        dictionary = dictionaryRepository.save(dictionary);

        log.info("字典创建成功: id={}, code={}", dictionary.getId(), dictionary.getCode());
        return DictionaryDTO.fromEntity(dictionary);
    }

    @Override
    @Transactional
    public DictionaryDTO update(String code, UpdateDictionaryRequest request) {
        log.info("更新字典: code={}", code);

        Dictionary dictionary = getEntityByCode(code);

        dictionary.setName(request.getName());
        dictionary.setDescription(request.getDescription());
        if (request.getStatus() != null) {
            dictionary.setStatus(request.getStatus());
        }
        if (request.getSettings() != null) {
            dictionary.setSettings(request.getSettings());
        }
        dictionary.setUpdatedBy("system"); // TODO: 从安全上下文获取

        dictionary = dictionaryRepository.save(dictionary);

        log.info("字典更新成功: code={}", code);
        return DictionaryDTO.fromEntity(dictionary);
    }

    @Override
    public DictionaryDTO getByCode(String code) {
        Dictionary dictionary = getEntityByCode(code);
        DictionaryDTO dto = DictionaryDTO.fromEntity(dictionary);

        // 查询条目数量
        if (dictionary.getCurrentVersion() != null) {
            long entryCount = entryRepository.countByDictionaryCodeAndVersion(
                    dictionary.getCode(), dictionary.getCurrentVersion());
            dto.setEntryCount((int) entryCount);
        }

        return dto;
    }

    @Override
    public DictionaryDTO getById(Long id) {
        Dictionary dictionary = dictionaryRepository.findById(id)
                .orElseThrow(() -> new DictionaryNotFoundException(id));
        DictionaryDTO dto = DictionaryDTO.fromEntity(dictionary);

        // 查询条目数量
        if (dictionary.getCurrentVersion() != null) {
            long entryCount = entryRepository.countByDictionaryCodeAndVersion(
                    dictionary.getCode(), dictionary.getCurrentVersion());
            dto.setEntryCount((int) entryCount);
        }

        return dto;
    }

    @Override
    @Transactional
    public void delete(String code) {
        log.info("删除字典: code={}", code);

        Dictionary dictionary = getEntityByCode(code);

        // 删除条目
        entryRepository.deleteByDictionaryCode(code);

        // 删除版本
        versionRepository.deleteByDictionaryCode(code);

        // 删除字典
        dictionaryRepository.delete(dictionary);

        log.info("字典删除成功: code={}", code);
    }

    @Override
    public PageResult<DictionaryDTO> query(DictionaryQueryRequest request) {
        Sort sort = Sort.by(
                "DESC".equalsIgnoreCase(request.getSortDirection())
                        ? Sort.Direction.DESC
                        : Sort.Direction.ASC,
                request.getSortBy()
        );

        PageRequest pageRequest = PageRequest.of(request.getPage(), request.getSize(), sort);

        Page<Dictionary> page = dictionaryRepository.search(
                request.getCode(),
                request.getName(),
                request.getType(),
                request.getStatus(),
                request.getTenantId(),
                request.getParentCode(),
                pageRequest
        );

        List<DictionaryDTO> content = page.getContent().stream()
                .map(entity -> {
                    DictionaryDTO dto = DictionaryDTO.fromEntity(entity);
                    if (Boolean.TRUE.equals(request.getIncludeEntryCount()) && entity.getCurrentVersion() != null) {
                        long count = entryRepository.countByDictionaryCodeAndVersion(
                                entity.getCode(), entity.getCurrentVersion());
                        dto.setEntryCount((int) count);
                    }
                    return dto;
                })
                .collect(Collectors.toList());

        return new PageResult<>(content, page.getTotalElements(), page.getNumber(), page.getSize());
    }

    @Override
    public List<DictionaryDTO> listAll() {
        return dictionaryRepository.findAll().stream()
                .map(DictionaryDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public List<DictionaryDTO> listByType(String type) {
        return dictionaryRepository.findByType(type).stream()
                .map(DictionaryDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public List<DictionaryDTO> listByStatus(String status) {
        return dictionaryRepository.findByStatus(status).stream()
                .map(DictionaryDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public List<DictionaryDTO> listByParentCode(String parentCode) {
        return dictionaryRepository.findByParentCode(parentCode).stream()
                .map(DictionaryDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public boolean existsByCode(String code) {
        return dictionaryRepository.existsByCode(code);
    }

    @Override
    @Transactional
    public DictionaryVersionDTO publishVersion(String code, PublishVersionRequest request) {
        log.info("发布字典版本: code={}", code);

        Dictionary dictionary = getEntityByCode(code);

        // 确定新版本号
        String newVersion = request.getVersion();
        if (newVersion == null || newVersion.isBlank()) {
            newVersion = versionService.generateNextVersion(code);
        }

        // 发布版本
        DictionaryVersionDTO versionDTO = versionService.publishVersion(code, newVersion, request.getChangeLog());

        // 更新字典当前版本
        dictionary.setCurrentVersion(newVersion);
        dictionary.setStatus("PUBLISHED");
        dictionaryRepository.save(dictionary);

        log.info("字典版本发布成功: code={}, version={}", code, newVersion);
        return versionDTO;
    }

    @Override
    public Dictionary getEntityByCode(String code) {
        return dictionaryRepository.findByCode(code)
                .orElseThrow(() -> new DictionaryNotFoundException(code));
    }
}
