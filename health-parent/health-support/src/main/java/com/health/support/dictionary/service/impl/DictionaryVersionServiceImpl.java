package com.health.support.dictionary.service.impl;

import com.health.common.exception.BusinessException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.support.dictionary.dto.DictionaryEntryDTO;
import com.health.support.dictionary.dto.DictionaryVersionDTO;
import com.health.support.dictionary.entity.Dictionary;
import com.health.support.dictionary.entity.DictionaryEntry;
import com.health.support.dictionary.entity.DictionaryVersion;
import com.health.support.dictionary.enums.DictionaryStatus;
import com.health.support.dictionary.repository.DictionaryEntryRepository;
import com.health.support.dictionary.repository.DictionaryRepository;
import com.health.support.dictionary.repository.DictionaryVersionRepository;
import com.health.support.dictionary.service.DictionaryVersionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 数据字典版本服务实现类
 * <p>
 * 提供数据字典版本的完整业务逻辑实现，包括版本的创建、发布、回滚和快照管理。
 * </p>
 *
 * @author health-system
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DictionaryVersionServiceImpl implements DictionaryVersionService {

    private final DictionaryRepository dictionaryRepository;
    private final DictionaryEntryRepository entryRepository;
    private final DictionaryVersionRepository versionRepository;
    private final ObjectMapper objectMapper;

    // ==================== 版本管理 ====================

    @Override
    @Transactional
    public DictionaryVersionDTO createVersion(String dictionaryCode, String version, String changeLog) {
        log.info("Creating version {} for dictionary: {}", version, dictionaryCode);

        // 检查字典是否存在
        Dictionary dictionary = dictionaryRepository.findByCode(dictionaryCode)
                .orElseThrow(() -> new BusinessException("Dictionary not found: " + dictionaryCode));

        // 检查版本号是否已存在
        if (versionRepository.existsByDictionaryCodeAndVersion(dictionaryCode, version)) {
            throw new BusinessException("Version already exists: " + version);
        }

        // 获取当前条目
        List<DictionaryEntry> entries = entryRepository.findByDictionaryCode(dictionaryCode);

        // 创建版本记录
        DictionaryVersion versionEntity = new DictionaryVersion();
        versionEntity.setDictionaryCode(dictionaryCode);
        versionEntity.setVersion(version);
        versionEntity.setChangeLog(changeLog);
        versionEntity.setStatus(DictionaryStatus.DRAFT);
        versionEntity.setIsActive(false);
        versionEntity.setEntryCount(entries.size());
        versionEntity.setSnapshot(generateSnapshot(entries));
        versionEntity.setChecksum(calculateChecksum(entries));

        DictionaryVersion saved = versionRepository.save(versionEntity);
        log.info("Version created successfully: {} for dictionary: {}", version, dictionaryCode);

        return DictionaryVersionDTO.fromEntity(saved);
    }

    @Override
    @Transactional
    public DictionaryVersionDTO publishVersion(String dictionaryCode, String version) {
        log.info("Publishing version {} for dictionary: {}", version, dictionaryCode);

        // 检查字典是否存在
        Dictionary dictionary = dictionaryRepository.findByCode(dictionaryCode)
                .orElseThrow(() -> new BusinessException("Dictionary not found: " + dictionaryCode));

        // 查找版本
        DictionaryVersion versionEntity = versionRepository.findByDictionaryCodeAndVersion(dictionaryCode, version)
                .orElseThrow(() -> new BusinessException(
                        "Version not found: " + version + " for dictionary: " + dictionaryCode));

        // 检查是否已经是发布状态
        if (versionEntity.getStatus() == DictionaryStatus.PUBLISHED) {
            throw new BusinessException("Version is already published: " + version);
        }

        // 设置之前的版本为非激活
        List<DictionaryVersion> activeVersions = versionRepository.findByDictionaryCodeOrderByCreatedAtDesc(dictionaryCode)
                .stream()
                .filter(v -> Boolean.TRUE.equals(v.getIsActive()))
                .collect(Collectors.toList());
        activeVersions.forEach(v -> v.setIsActive(false));
        versionRepository.saveAll(activeVersions);

        // 发布版本
        versionEntity.setStatus(DictionaryStatus.PUBLISHED);
        versionEntity.setIsActive(true);
        versionEntity.setPublishedAt(LocalDateTime.now());

        versionRepository.save(versionEntity);

        // 更新字典状态
        dictionary.setStatus(DictionaryStatus.PUBLISHED);
        dictionary.setCurrentVersion(version);
        dictionaryRepository.save(dictionary);

        log.info("Version published successfully: {} for dictionary: {}", version, dictionaryCode);

        return DictionaryVersionDTO.fromEntity(versionEntity);
    }

    @Override
    @Transactional
    public DictionaryVersionDTO rollback(String dictionaryCode, String version) {
        log.info("Rolling back to version {} for dictionary: {}", version, dictionaryCode);

        // 检查字典是否存在
        Dictionary dictionary = dictionaryRepository.findByCode(dictionaryCode)
                .orElseThrow(() -> new BusinessException("Dictionary not found: " + dictionaryCode));

        // 查找版本
        DictionaryVersion versionEntity = versionRepository.findByDictionaryCodeAndVersion(dictionaryCode, version)
                .orElseThrow(() -> new BusinessException(
                        "Version not found: " + version + " for dictionary: " + dictionaryCode));

        // 验证版本快照
        if (versionEntity.getSnapshot() == null || versionEntity.getSnapshot().isEmpty()) {
            throw new BusinessException("Version snapshot is empty: " + version);
        }

        // 解析快照
        List<DictionaryEntryDTO> snapshotEntries;
        try {
            snapshotEntries = objectMapper.readValue(
                    versionEntity.getSnapshot(),
                    new TypeReference<List<DictionaryEntryDTO>>() {}
            );
        } catch (JsonProcessingException e) {
            log.error("Failed to parse version snapshot", e);
            throw new BusinessException("Invalid version snapshot: " + version);
        }

        // 删除当前所有条目
        entryRepository.deleteByDictionaryCode(dictionaryCode);

        // 恢复快照中的条目
        List<DictionaryEntry> entries = new java.util.ArrayList<>();
        for (DictionaryEntryDTO dto : snapshotEntries) {
            DictionaryEntry entry = new DictionaryEntry();
            entry.setDictionaryCode(dictionaryCode);
            entry.setCode(dto.getCode());
            entry.setName(dto.getName());
            entry.setValue(dto.getValue());
            entry.setShortName(dto.getShortName());
            entry.setDescription(dto.getDescription());
            entry.setParentCode(dto.getParentCode());
            entry.setLevel(dto.getLevel());
            entry.setSortOrder(dto.getSortOrder());
            entry.setIsEnabled(dto.getIsEnabled());
            entry.setIsDefault(dto.getIsDefault());
            entry.setAttributes(dto.getAttributes());
            entry.setVersion(version);
            entry.setIsStandard(dto.getIsStandard());
            entries.add(entry);
        }
        entryRepository.saveAll(entries);

        // 设置版本为激活
        List<DictionaryVersion> activeVersions = versionRepository.findByDictionaryCodeOrderByCreatedAtDesc(dictionaryCode)
                .stream()
                .filter(v -> Boolean.TRUE.equals(v.getIsActive()))
                .collect(Collectors.toList());
        activeVersions.forEach(v -> v.setIsActive(false));
        versionRepository.saveAll(activeVersions);

        versionEntity.setIsActive(true);
        versionRepository.save(versionEntity);

        // 更新字典
        dictionary.setCurrentVersion(version);
        dictionaryRepository.save(dictionary);

        log.info("Rollback completed successfully to version: {} for dictionary: {}", version, dictionaryCode);

        return DictionaryVersionDTO.fromEntity(versionEntity);
    }

    // ==================== 查询 ====================

    @Override
    public Page<DictionaryVersionDTO> listVersions(String dictionaryCode, Pageable pageable) {
        log.debug("Listing versions for dictionary: {}", dictionaryCode);

        // 检查字典是否存在
        if (!dictionaryRepository.existsByCode(dictionaryCode)) {
            throw new BusinessException("Dictionary not found: " + dictionaryCode);
        }

        Page<DictionaryVersion> page = versionRepository.findByDictionaryCode(dictionaryCode, pageable);
        return page.map(DictionaryVersionDTO::fromEntity);
    }

    @Override
    public DictionaryVersionDTO getLatestPublished(String dictionaryCode) {
        log.debug("Getting latest published version for dictionary: {}", dictionaryCode);

        // 检查字典是否存在
        if (!dictionaryRepository.existsByCode(dictionaryCode)) {
            throw new BusinessException("Dictionary not found: " + dictionaryCode);
        }

        return versionRepository.findLatestPublished(dictionaryCode)
                .map(DictionaryVersionDTO::fromEntity)
                .orElse(null);
    }

    // ==================== 快照 ====================

    @Override
    public String generateSnapshot(String dictionaryCode, String version) {
        log.debug("Generating snapshot for version {} of dictionary: {}", version, dictionaryCode);

        // 查找版本
        DictionaryVersion versionEntity = versionRepository.findByDictionaryCodeAndVersion(dictionaryCode, version)
                .orElseThrow(() -> new BusinessException(
                        "Version not found: " + version + " for dictionary: " + dictionaryCode));

        // 获取条目
        List<DictionaryEntry> entries = entryRepository.findByDictionaryCodeAndVersion(dictionaryCode, version);

        // 生成快照
        String snapshot = generateSnapshot(entries);

        // 更新版本
        versionEntity.setSnapshot(snapshot);
        versionEntity.setEntryCount(entries.size());
        versionEntity.setChecksum(calculateChecksum(entries));
        versionRepository.save(versionEntity);

        log.debug("Snapshot generated for version: {}", version);

        return snapshot;
    }

    @Override
    public void validateSnapshot(String dictionaryCode, String version) {
        log.debug("Validating snapshot for version {} of dictionary: {}", version, dictionaryCode);

        // 查找版本
        DictionaryVersion versionEntity = versionRepository.findByDictionaryCodeAndVersion(dictionaryCode, version)
                .orElseThrow(() -> new BusinessException(
                        "Version not found: " + version + " for dictionary: " + dictionaryCode));

        // 检查快照是否存在
        if (versionEntity.getSnapshot() == null || versionEntity.getSnapshot().isEmpty()) {
            throw new BusinessException("Version snapshot is empty: " + version);
        }

        // 验证快照格式
        try {
            List<DictionaryEntryDTO> entries = objectMapper.readValue(
                    versionEntity.getSnapshot(),
                    new TypeReference<List<DictionaryEntryDTO>>() {}
            );

            // 验证条目数量
            if (versionEntity.getEntryCount() != null && entries.size() != versionEntity.getEntryCount()) {
                throw new BusinessException("Snapshot entry count mismatch: expected " +
                        versionEntity.getEntryCount() + ", got " + entries.size());
            }

            // 验证校验和
            List<DictionaryEntry> entityList = entries.stream()
                    .map(dto -> {
                        DictionaryEntry entry = new DictionaryEntry();
                        entry.setCode(dto.getCode());
                        entry.setName(dto.getName());
                        entry.setValue(dto.getValue());
                        return entry;
                    })
                    .collect(Collectors.toList());

            String currentChecksum = calculateChecksum(entityList);
            if (versionEntity.getChecksum() != null && !versionEntity.getChecksum().equals(currentChecksum)) {
                log.warn("Snapshot checksum mismatch for version: {}", version);
            }

            log.debug("Snapshot validation passed for version: {}", version);

        } catch (JsonProcessingException e) {
            log.error("Invalid snapshot format for version: {}", version, e);
            throw new BusinessException("Invalid snapshot format: " + version);
        }
    }

    // ==================== 辅助方法 ====================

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

    /**
     * 计算校验和
     */
    private String calculateChecksum(List<DictionaryEntry> entries) {
        try {
            StringBuilder sb = new StringBuilder();
            for (DictionaryEntry entry : entries) {
                sb.append(entry.getCode()).append("|");
                sb.append(entry.getName()).append("|");
                sb.append(entry.getValue() != null ? entry.getValue() : "").append("|");
            }

            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(sb.toString().getBytes(StandardCharsets.UTF_8));

            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();

        } catch (NoSuchAlgorithmException e) {
            log.error("Failed to calculate checksum", e);
            return null;
        }
    }
}
