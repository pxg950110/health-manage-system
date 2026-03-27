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
 * 数据字典条目 Repository 接口
 * <p>
 * 提供数据字典条目实体的数据访问操作，包括基本的 CRUD 操作和自定义查询方法。
 * 支持按字典编码、版本、父级条目等条件进行查询，并提供分页查询功能。
 * </p>
 *
 * @author health-system
 * @since 1.0.0
 */
@Repository
public interface DictionaryEntryRepository extends JpaRepository<DictionaryEntry, Long> {

    /**
     * 根据字典编码查找所有条目
     *
     * @param dictionaryCode 字典编码
     * @return 条目列表
     */
    List<DictionaryEntry> findByDictionaryCode(String dictionaryCode);

    /**
     * 根据字典编码和版本查找所有条目
     *
     * @param dictionaryCode 字典编码
     * @param version        版本号
     * @return 条目列表
     */
    List<DictionaryEntry> findByDictionaryCodeAndVersion(String dictionaryCode, String version);

    /**
     * 根据字典编码和条目编码查找条目
     *
     * @param dictionaryCode 字典编码
     * @param code           条目编码
     * @return 条目对象（可选）
     */
    Optional<DictionaryEntry> findByDictionaryCodeAndCode(String dictionaryCode, String code);

    /**
     * 根据字典编码、条目编码和版本查找条目
     *
     * @param dictionaryCode 字典编码
     * @param code           条目编码
     * @param version        版本号
     * @return 条目对象（可选）
     */
    Optional<DictionaryEntry> findByDictionaryCodeAndCodeAndVersion(String dictionaryCode, String code, String version);

    /**
     * 根据父级条目编码查找所有子条目
     *
     * @param parentCode 父级条目编码
     * @return 子条目列表
     */
    List<DictionaryEntry> findByParentCode(String parentCode);

    /**
     * 根据字典编码查找所有顶级条目（无父级的条目）
     *
     * @param dictionaryCode 字典编码
     * @return 顶级条目列表
     */
    List<DictionaryEntry> findByDictionaryCodeAndParentCodeIsNull(String dictionaryCode);

    /**
     * 多条件分页查询字典条目
     * <p>
     * 支持按版本、启用状态和关键字进行组合查询。
     * 关键字匹配条目名称和编码。
     * </p>
     *
     * @param dictionaryCode 字典编码
     * @param version        版本号（可选）
     * @param isEnabled      是否启用（可选）
     * @param keyword        搜索关键字（可选）
     * @param pageable       分页参数
     * @return 分页结果
     */
    @Query("SELECT e FROM DictionaryEntry e WHERE e.dictionaryCode = :dictionaryCode " +
           "AND (:version IS NULL OR e.version = :version) " +
           "AND (:isEnabled IS NULL OR e.isEnabled = :isEnabled) " +
           "AND (:keyword IS NULL OR e.name LIKE %:keyword% OR e.code LIKE %:keyword%)")
    Page<DictionaryEntry> findByConditions(
        @Param("dictionaryCode") String dictionaryCode,
        @Param("version") String version,
        @Param("isEnabled") Boolean isEnabled,
        @Param("keyword") String keyword,
        Pageable pageable);

    /**
     * 统计指定字典的条目数量
     *
     * @param dictionaryCode 字典编码
     * @return 条目数量
     */
    @Query("SELECT COUNT(e) FROM DictionaryEntry e WHERE e.dictionaryCode = :dictionaryCode")
    long countByDictionaryCode(@Param("dictionaryCode") String dictionaryCode);

    /**
     * 删除指定字典的所有条目
     * <p>
     * 注意：此操作需要在事务中执行
     * </p>
     *
     * @param dictionaryCode 字典编码
     */
    @Modifying
    @Query("DELETE FROM DictionaryEntry e WHERE e.dictionaryCode = :dictionaryCode")
    void deleteByDictionaryCode(@Param("dictionaryCode") String dictionaryCode);

    /**
     * 根据字典编码和排序号查找条目
     *
     * @param dictionaryCode 字典编码
     * @param sortOrder      排序号
     * @return 条目列表
     */
    List<DictionaryEntry> findByDictionaryCodeAndSortOrder(String dictionaryCode, Integer sortOrder);

    /**
     * 根据字典编码查找启用的条目
     *
     * @param dictionaryCode 字典编码
     * @return 启用的条目列表
     */
    List<DictionaryEntry> findByDictionaryCodeAndIsEnabledTrue(String dictionaryCode);

    /**
     * 根据字典编码查找默认条目
     *
     * @param dictionaryCode 字典编码
     * @return 默认条目（可选）
     */
    Optional<DictionaryEntry> findByDictionaryCodeAndIsDefaultTrue(String dictionaryCode);
}
