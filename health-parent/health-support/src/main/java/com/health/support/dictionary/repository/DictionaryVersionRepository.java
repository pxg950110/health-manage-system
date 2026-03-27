package com.health.support.dictionary.repository;

import com.health.support.dictionary.entity.DictionaryVersion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 字典版本 Repository
 */
@Repository
public interface DictionaryVersionRepository extends JpaRepository<DictionaryVersion, Long> {

    /**
     * 根据字典代码查询所有版本
     */
    List<DictionaryVersion> findByDictionaryCodeOrderByCreatedAtDesc(String dictionaryCode);

    /**
     * 根据字典代码和版本号查询
     */
    Optional<DictionaryVersion> findByDictionaryCodeAndVersion(String dictionaryCode, String version);

    /**
     * 检查版本是否存在
     */
    boolean existsByDictionaryCodeAndVersion(String dictionaryCode, String version);

    /**
     * 查询字典的最新版本
     */
    @Query("SELECT v FROM DictionaryVersion v WHERE v.dictionaryCode = :dictionaryCode " +
           "ORDER BY v.createdAt DESC LIMIT 1")
    Optional<DictionaryVersion> findLatestVersion(@Param("dictionaryCode") String dictionaryCode);

    /**
     * 查询字典的最新已发布版本
     */
    @Query("SELECT v FROM DictionaryVersion v WHERE v.dictionaryCode = :dictionaryCode " +
           "AND v.status = 'PUBLISHED' ORDER BY v.publishedAt DESC LIMIT 1")
    Optional<DictionaryVersion> findLatestPublishedVersion(@Param("dictionaryCode") String dictionaryCode);

    /**
     * 根据状态查询版本列表
     */
    List<DictionaryVersion> findByDictionaryCodeAndStatusOrderByCreatedAtDesc(String dictionaryCode, String status);

    /**
     * 统计字典的版本数量
     */
    long countByDictionaryCode(String dictionaryCode);

    /**
     * 删除字典的所有版本
     */
    void deleteByDictionaryCode(String dictionaryCode);
}
