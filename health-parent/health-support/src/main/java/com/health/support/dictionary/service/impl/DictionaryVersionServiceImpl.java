package com.health.support.dictionary.service.impl;

import com.health.support.dictionary.dto.DictionaryVersionDTO;
import com.health.support.dictionary.entity.DictionaryVersion;
import com.health.support.dictionary.repository.DictionaryEntryRepository;
import com.health.support.dictionary.repository.DictionaryVersionRepository;
import com.health.support.dictionary.service.DictionaryEntryService;
import com.health.support.dictionary.service.DictionaryVersionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 字典版本服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DictionaryVersionServiceImpl implements DictionaryVersionService {

    private final DictionaryVersionRepository versionRepository;
    private final DictionaryEntryRepository entryRepository;
    private final DictionaryEntryService entryService;

    @Override
    @Transactional
    public DictionaryVersionDTO createVersion(String dictionaryCode, String version) {
        log.info("创建字典版本: dictionaryCode={}, version={}", dictionaryCode, version);

        // 检查版本是否已存在
        if (versionRepository.existsByDictionaryCodeAndVersion(dictionaryCode, version)) {
            throw new IllegalStateException("版本已存在: " + dictionaryCode + "/" + version);
        }

        DictionaryVersion dictionaryVersion = new DictionaryVersion();
        dictionaryVersion.setDictionaryCode(dictionaryCode);
        dictionaryVersion.setVersion(version);
        dictionaryVersion.setStatus("DRAFT");

        dictionaryVersion = versionRepository.save(dictionaryVersion);

        log.info("字典版本创建成功: id={}", dictionaryVersion.getId());
        return DictionaryVersionDTO.fromEntity(dictionaryVersion);
    }

    @Override
    @Transactional
    public DictionaryVersionDTO publishVersion(String dictionaryCode, String version, String changeLog) {
        log.info("发布字典版本: dictionaryCode={}, version={}", dictionaryCode, version);

        DictionaryVersion dictionaryVersion = versionRepository.findByDictionaryCodeAndVersion(dictionaryCode, version)
                .orElseGet(() -> {
                    // 如果版本不存在，创建新版本
                    DictionaryVersion newVersion = new DictionaryVersion();
                    newVersion.setDictionaryCode(dictionaryCode);
                    newVersion.setVersion(version);
                    return newVersion;
                });

        // 如果是新版本，需要从上一版本复制条目
        if (dictionaryVersion.getId() == null) {
            // 获取最新已发布版本
            versionRepository.findLatestPublishedVersion(dictionaryCode).ifPresent(latestVersion -> {
                entryService.copyToVersion(dictionaryCode, latestVersion.getVersion(), version);
            });
        }

        // 统计条目数量
        long entryCount = entryRepository.countByDictionaryCodeAndVersion(dictionaryCode, version);

        dictionaryVersion.setStatus("PUBLISHED");
        dictionaryVersion.setChangeLog(changeLog);
        dictionaryVersion.setEntryCount((int) entryCount);
        dictionaryVersion.setPublishedAt(LocalDateTime.now());
        dictionaryVersion.setPublishedBy("system"); // TODO: 从安全上下文获取

        dictionaryVersion = versionRepository.save(dictionaryVersion);

        log.info("字典版本发布成功: id={}, version={}", dictionaryVersion.getId(), version);
        return DictionaryVersionDTO.fromEntity(dictionaryVersion);
    }

    @Override
    public List<DictionaryVersionDTO> listByDictionaryCode(String dictionaryCode) {
        return versionRepository.findByDictionaryCodeOrderByCreatedAtDesc(dictionaryCode).stream()
                .map(DictionaryVersionDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public DictionaryVersionDTO getByDictionaryCodeAndVersion(String dictionaryCode, String version) {
        return versionRepository.findByDictionaryCodeAndVersion(dictionaryCode, version)
                .map(DictionaryVersionDTO::fromEntity)
                .orElse(null);
    }

    @Override
    public DictionaryVersionDTO getLatestVersion(String dictionaryCode) {
        return versionRepository.findLatestVersion(dictionaryCode)
                .map(DictionaryVersionDTO::fromEntity)
                .orElse(null);
    }

    @Override
    public DictionaryVersionDTO getLatestPublishedVersion(String dictionaryCode) {
        return versionRepository.findLatestPublishedVersion(dictionaryCode)
                .map(DictionaryVersionDTO::fromEntity)
                .orElse(null);
    }

    @Override
    @Transactional
    public DictionaryVersionDTO deprecateVersion(String dictionaryCode, String version) {
        log.info("废弃字典版本: dictionaryCode={}, version={}", dictionaryCode, version);

        DictionaryVersion dictionaryVersion = versionRepository.findByDictionaryCodeAndVersion(dictionaryCode, version)
                .orElseThrow(() -> new IllegalStateException("版本不存在: " + dictionaryCode + "/" + version));

        dictionaryVersion.setStatus("DEPRECATED");
        dictionaryVersion = versionRepository.save(dictionaryVersion);

        log.info("字典版本废弃成功: version={}", version);
        return DictionaryVersionDTO.fromEntity(dictionaryVersion);
    }

    @Override
    @Transactional
    public void deleteVersion(String dictionaryCode, String version) {
        log.info("删除字典版本: dictionaryCode={}, version={}", dictionaryCode, version);

        // 删除该版本的所有条目
        entryRepository.deleteByDictionaryCodeAndVersion(dictionaryCode, version);

        // 删除版本记录
        versionRepository.findByDictionaryCodeAndVersion(dictionaryCode, version)
                .ifPresent(versionRepository::delete);

        log.info("字典版本删除成功: version={}", version);
    }

    @Override
    public String generateNextVersion(String dictionaryCode) {
        DictionaryVersion latestVersion = versionRepository.findLatestVersion(dictionaryCode).orElse(null);

        if (latestVersion == null) {
            return "1.0.0";
        }

        String currentVersion = latestVersion.getVersion();
        return incrementVersion(currentVersion);
    }

    /**
     * 递增版本号
     */
    private String incrementVersion(String version) {
        try {
            String[] parts = version.split("\\.");
            if (parts.length != 3) {
                return "1.0.0";
            }

            int major = Integer.parseInt(parts[0]);
            int minor = Integer.parseInt(parts[1]);
            int patch = Integer.parseInt(parts[2]);

            // 默认增加 patch 版本
            patch++;

            return String.format("%d.%d.%d", major, minor, patch);
        } catch (Exception e) {
            log.warn("无法解析版本号: {}, 返回默认版本", version);
            return "1.0.0";
        }
    }

    @Override
    public boolean existsVersion(String dictionaryCode, String version) {
        return versionRepository.existsByDictionaryCodeAndVersion(dictionaryCode, version);
    }

    @Override
    public long countByDictionaryCode(String dictionaryCode) {
        return versionRepository.countByDictionaryCode(dictionaryCode);
    }
}
