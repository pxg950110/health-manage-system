package com.health.support.dictionary.service.impl;

import com.health.support.dictionary.entity.DictionaryEntryUsage;
import com.health.support.dictionary.repository.DictionaryEntryUsageRepository;
import com.health.support.dictionary.service.DictionaryEntryUsageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 字典条目使用统计服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DictionaryEntryUsageServiceImpl implements DictionaryEntryUsageService {

    private final DictionaryEntryUsageRepository usageRepository;

    @Override
    @Transactional
    public void recordUsage(String dictionaryCode, String entryCode, String referenceType,
                           Long referenceId, String referenceName) {
        DictionaryEntryUsage usage = new DictionaryEntryUsage();
        usage.setDictionaryCode(dictionaryCode);
        usage.setEntryCode(entryCode);
        usage.setReferenceType(referenceType);
        usage.setReferenceId(referenceId);
        usage.setReferenceName(referenceName);
        usageRepository.save(usage);
        log.debug("Recorded usage: {}:{} -> {}:{}", dictionaryCode, entryCode, referenceType, referenceId);
    }

    @Override
    @Transactional
    public void deleteByReference(String referenceType, Long referenceId) {
        usageRepository.deleteByReference(referenceType, referenceId);
        log.debug("Deleted usages for reference: {}:{}", referenceType, referenceId);
    }

    @Override
    public boolean isEntryInUse(String dictionaryCode, String entryCode) {
        return usageRepository.isEntryInUse(dictionaryCode, entryCode);
    }

    @Override
    public long getUsageCount(String dictionaryCode, String entryCode) {
        return usageRepository.countByDictionaryCodeAndEntryCode(dictionaryCode, entryCode);
    }

    @Override
    public List<DictionaryEntryUsage> getEntryUsages(String dictionaryCode, String entryCode) {
        return usageRepository.findByDictionaryCodeAndEntryCode(dictionaryCode, entryCode);
    }

    @Override
    public List<DictionaryEntryUsage> getReferenceUsages(String referenceType, Long referenceId) {
        return usageRepository.findByReferenceTypeAndReferenceId(referenceType, referenceId);
    }

    @Override
    public Map<String, Long> getUsageStatistics(String dictionaryCode) {
        List<DictionaryEntryUsage> usages = usageRepository.findByDictionaryCode(dictionaryCode);
        Map<String, Long> statistics = new HashMap<>();
        for (DictionaryEntryUsage usage : usages) {
            statistics.merge(usage.getEntryCode(), 1L, Long::sum);
        }
        return statistics;
    }

    @Override
    public boolean hasUsageByPrefix(String dictionaryCode, String prefix) {
        List<DictionaryEntryUsage> usages = usageRepository.findByEntryCodePrefix(dictionaryCode, prefix);
        return !usages.isEmpty();
    }
}
