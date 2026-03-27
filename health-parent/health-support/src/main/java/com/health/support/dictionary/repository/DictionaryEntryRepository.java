package com.health.support.dictionary.repository;

import com.health.support.dictionary.entity.DictionaryEntry;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 字典条目 Repository
 */
@Repository
public interface DictionaryEntryRepository extends JpaRepository<DictionaryEntry, Long> {

    /**
     * 根据字典代码和版本查询条目列表
     */
    List<DictionaryEntry> findByDictionaryCodeAndVersionOrderBySortOrder(String dictionaryCode, String version);

    /**
     * 根据字典代码和版本查询条目（分页）
     */
    Page<DictionaryEntry> findByDictionaryCodeAndVersion(String dictionaryCode, String version, Pageable pageable);

    /**
     * 根据字典代码、条目代码和版本查询
     */
    Optional<DictionaryEntry> findByDictionaryCodeAndCodeAndVersion(String dictionaryCode, String code, String version);

    /**
     * 检查条目代码是否存在
     */
    boolean existsByDictionaryCodeAndCodeAndVersion(String dictionaryCode, String code, String version);

    /**
     * 根据字典代码和父条目代码查询子条目
     */
    List<DictionaryEntry> findByDictionaryCodeAndParentCodeAndVersionOrderBySortOrder(
            String dictionaryCode, String parentCode, String version);

    /**
     * 根据字典代码查询所有启用的条目
     */
    @Query("SELECT e FROM DictionaryEntry e WHERE e.dictionaryCode = :dictionaryCode " +
           "AND e.version = :version AND e.isEnabled = true ORDER BY e.sortOrder")
    List<DictionaryEntry> findEnabledEntries(@Param("dictionaryCode") String dictionaryCode, @Param("version") String version);

    /**
     * 多条件查询条目
     */
    @Query("SELECT e FROM DictionaryEntry e WHERE " +
           "e.dictionaryCode = :dictionaryCode AND " +
           "e.version = :version AND " +
           "(:code IS NULL OR e.code LIKE %:code%) AND " +
           "(:name IS NULL OR e.name LIKE %:name%) AND " +
           "(:parentCode IS NULL OR e.parentCode = :parentCode) AND " +
           "(:isEnabled IS NULL OR e.isEnabled = :isEnabled)")
    Page<DictionaryEntry> searchEntries(
            @Param("dictionaryCode") String dictionaryCode,
            @Param("version") String version,
            @Param("code") String code,
            @Param("name") String name,
            @Param("parentCode") String parentCode,
            @Param("isEnabled") Boolean isEnabled,
            Pageable pageable);

    /**
     * 统计字典条目数量
     */
    long countByDictionaryCodeAndVersion(String dictionaryCode, String version);

    /**
     * 检查条目是否有子条目
     */
    @Query("SELECT COUNT(e) > 0 FROM DictionaryEntry e WHERE e.dictionaryCode = :dictionaryCode " +
           "AND e.parentCode = :code AND e.version = :version")
    boolean hasChildren(@Param("dictionaryCode") String dictionaryCode, @Param("code") String code, @Param("version") String version);

    /**
     * 根据ID和字典代码查询
     */
    Optional<DictionaryEntry> findByIdAndDictionaryCode(Long id, String dictionaryCode);

    /**
     * 删除字典的所有条目
     */
    @Modifying
    @Query("DELETE FROM DictionaryEntry e WHERE e.dictionaryCode = :dictionaryCode")
    void deleteByDictionaryCode(@Param("dictionaryCode") String dictionaryCode);

    /**
     * 删除字典指定版本的所有条目
     */
    @Modifying
    @Query("DELETE FROM DictionaryEntry e WHERE e.dictionaryCode = :dictionaryCode AND e.version = :version")
    void deleteByDictionaryCodeAndVersion(@Param("dictionaryCode") String dictionaryCode, @Param("version") String version);
}
