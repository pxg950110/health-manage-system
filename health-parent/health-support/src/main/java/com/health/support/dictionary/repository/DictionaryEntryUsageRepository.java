package com.health.support.dictionary.repository;

import com.health.support.dictionary.entity.DictionaryEntryUsage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 字典条目使用记录 Repository 接口
 *
 * @author health-system
 * @since 1.0.0
 */
@Repository
public interface DictionaryEntryUsageRepository extends JpaRepository<DictionaryEntryUsage, Long> {

    /**
     * 查询指定字典的所有使用记录
     */
    List<DictionaryEntryUsage> findByDictionaryCode(String dictionaryCode);

    /**
     * 查询指定条目的所有使用记录
     */
    List<DictionaryEntryUsage> findByDictionaryCodeAndEntryCode(String dictionaryCode, String entryCode);

    /**
     * 查询指定引用的使用记录
     */
    List<DictionaryEntryUsage> findByReferenceTypeAndReferenceId(String referenceType, Long referenceId);

    /**
     * 统计指定条目的使用次数
     */
    long countByDictionaryCodeAndEntryCode(String dictionaryCode, String entryCode);

    /**
     * 按条目编码统计（别名）
     */
    @Query("SELECT COUNT(u) FROM DictionaryEntryUsage u WHERE u.dictionaryCode = :dictionaryCode AND u.entryCode = :entryCode")
    long countByEntryCode(@Param("dictionaryCode") String dictionaryCode, @Param("entryCode") String entryCode);

    /**
     * 检查条目是否被引用
     */
    @Query("SELECT CASE WHEN COUNT(u) > 0 THEN true ELSE false END FROM DictionaryEntryUsage u WHERE u.dictionaryCode = :dictionaryCode AND u.entryCode = :entryCode")
    boolean isEntryInUse(@Param("dictionaryCode") String dictionaryCode, @Param("entryCode") String entryCode);

    /**
     * 删除指定引用的所有使用记录
     */
    @Modifying
    @Query("DELETE FROM DictionaryEntryUsage u WHERE u.referenceType = :referenceType AND u.referenceId = :referenceId")
    void deleteByReference(@Param("referenceType") String referenceType, @Param("referenceId") Long referenceId);

    /**
     * 查询以指定前缀开头的所有条目使用记录
     */
    @Query("SELECT u FROM DictionaryEntryUsage u WHERE u.dictionaryCode = :dictionaryCode AND u.entryCode LIKE CONCAT(:prefix, '%')")
    List<DictionaryEntryUsage> findByEntryCodePrefix(@Param("dictionaryCode") String dictionaryCode, @Param("prefix") String prefix);
}
