package com.health.support.dictionary.service;

import com.health.support.dictionary.entity.DictionaryEntryUsage;

import java.util.List;
import java.util.Map;

/**
 * 字典条目使用统计服务接口
 */
public interface DictionaryEntryUsageService {

    /**
     * 记录条目使用
     */
    void recordUsage(String dictionaryCode, String entryCode, String referenceType,
                     Long referenceId, String referenceName);

    /**
     * 删除引用的所有使用记录
     */
    void deleteByReference(String referenceType, Long referenceId);

    /**
     * 检查条目是否被使用
     */
    boolean isEntryInUse(String dictionaryCode, String entryCode);

    /**
     * 获取条目的使用次数
     */
    long getUsageCount(String dictionaryCode, String entryCode);

    /**
     * 获取条目的所有使用记录
     */
    List<DictionaryEntryUsage> getEntryUsages(String dictionaryCode, String entryCode);

    /**
     * 获取引用的使用记录
     */
    List<DictionaryEntryUsage> getReferenceUsages(String referenceType, Long referenceId);

    /**
     * 获取字典的使用统计
     */
    Map<String, Long> getUsageStatistics(String dictionaryCode);

    /**
     * 检查条目前缀是否有使用记录
     */
    boolean hasUsageByPrefix(String dictionaryCode, String prefix);
}
