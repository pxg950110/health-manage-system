package com.health.support.dictionary.repository;

import com.health.support.dictionary.entity.DictionaryVersion;
import com.health.support.dictionary.enums.DictionaryStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 数据字典版本 Repository 接口
 * <p>
 * 提供数据字典版本实体的数据访问操作，包括基本的 CRUD 操作和自定义查询方法。
 * 支持按字典编码、版本号、状态等条件进行查询，并提供分页查询功能。
 * </p>
 *
 * @author health-system
 * @since 1.0.0
 */
@Repository
public interface DictionaryVersionRepository extends JpaRepository<DictionaryVersion, Long> {

    /**
     * 根据字典编码查找所有版本，按创建时间降序排列
     *
     * @param dictionaryCode 字典编码
     * @return 版本列表（按创建时间降序）
     */
    List<DictionaryVersion> findByDictionaryCodeOrderByCreatedAtDesc(String dictionaryCode);

    /**
     * 根据字典编码和版本号查找版本
     *
     * @param dictionaryCode 字典编码
     * @param version        版本号
     * @return 版本对象（可选）
     */
    Optional<DictionaryVersion> findByDictionaryCodeAndVersion(String dictionaryCode, String version);

    /**
     * 根据字典编码分页查询版本
     *
     * @param dictionaryCode 字典编码
     * @param pageable       分页参数
     * @return 分页结果
     */
    Page<DictionaryVersion> findByDictionaryCode(String dictionaryCode, Pageable pageable);

    /**
     * 根据字典编码和状态分页查询版本
     *
     * @param dictionaryCode 字典编码
     * @param status         版本状态（可选）
     * @param pageable       分页参数
     * @return 分页结果
     */
    @Query("SELECT v FROM DictionaryVersion v WHERE v.dictionaryCode = :dictionaryCode " +
           "AND (:status IS NULL OR v.status = :status)")
    Page<DictionaryVersion> findByDictionaryCodeAndStatus(
        @Param("dictionaryCode") String dictionaryCode,
        @Param("status") DictionaryStatus status,
        Pageable pageable);

    /**
     * 检查指定字典编码和版本号是否存在
     *
     * @param dictionaryCode 字典编码
     * @param version        版本号
     * @return 存在返回 true，否则返回 false
     */
    boolean existsByDictionaryCodeAndVersion(String dictionaryCode, String version);

    /**
     * 查找指定字典的最新已发布版本
     * <p>
     * 按发布时间降序排列，返回最新的已发布版本
     * </p>
     *
     * @param dictionaryCode 字典编码
     * @return 最新已发布版本（可选）
     */
    @Query("SELECT v FROM DictionaryVersion v WHERE v.dictionaryCode = :dictionaryCode " +
           "AND v.status = 'PUBLISHED' ORDER BY v.publishedAt DESC")
    Optional<DictionaryVersion> findLatestPublished(@Param("dictionaryCode") String dictionaryCode);

    /**
     * 查找指定字典的当前激活版本
     *
     * @param dictionaryCode 字典编码
     * @return 当前激活版本（可选）
     */
    Optional<DictionaryVersion> findByDictionaryCodeAndIsActiveTrue(String dictionaryCode);

    /**
     * 根据状态查找所有版本
     *
     * @param status 版本状态
     * @return 版本列表
     */
    List<DictionaryVersion> findByStatus(DictionaryStatus status);

    /**
     * 根据发布人查找版本
     *
     * @param publishedBy 发布人
     * @return 版本列表
     */
    List<DictionaryVersion> findByPublishedBy(String publishedBy);

    /**
     * 统计指定字典的版本数量
     *
     * @param dictionaryCode 字典编码
     * @return 版本数量
     */
    long countByDictionaryCode(String dictionaryCode);
}
