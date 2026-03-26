package com.health.support.dictionary.repository;

import com.health.support.dictionary.entity.Dictionary;
import com.health.support.dictionary.enums.DictionaryStatus;
import com.health.support.dictionary.enums.DictionaryType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 数据字典 Repository 接口
 * <p>
 * 提供数据字典实体的数据访问操作，包括基本的 CRUD 操作和自定义查询方法。
 * 支持按编码、类型、状态、租户等条件进行查询，并提供分页查询功能。
 * </p>
 *
 * @author health-system
 * @since 1.0.0
 */
@Repository
public interface DictionaryRepository extends JpaRepository<Dictionary, Long> {

    /**
     * 根据字典编码查找字典
     *
     * @param code 字典编码
     * @return 字典对象（可选）
     */
    Optional<Dictionary> findByCode(String code);

    /**
     * 根据字典编码和租户ID查找字典
     * <p>
     * 用于多租户环境下，查找特定租户的字典配置
     * </p>
     *
     * @param code     字典编码
     * @param tenantId 租户ID
     * @return 字典对象（可选）
     */
    Optional<Dictionary> findByCodeAndTenantId(String code, Long tenantId);

    /**
     * 根据字典类型查找所有字典
     *
     * @param type 字典类型
     * @return 字典列表
     */
    List<Dictionary> findByType(DictionaryType type);

    /**
     * 根据字典类型和租户ID查找所有字典
     *
     * @param type     字典类型
     * @param tenantId 租户ID
     * @return 字典列表
     */
    List<Dictionary> findByTypeAndTenantId(DictionaryType type, Long tenantId);

    /**
     * 根据字典状态查找所有字典
     *
     * @param status 字典状态
     * @return 字典列表
     */
    List<Dictionary> findByStatus(DictionaryStatus status);

    /**
     * 根据租户ID查找所有字典
     *
     * @param tenantId 租户ID
     * @return 字典列表
     */
    List<Dictionary> findByTenantId(Long tenantId);

    /**
     * 根据父级字典编码查找所有子字典
     *
     * @param parentCode 父级字典编码
     * @return 子字典列表
     */
    List<Dictionary> findByParentCode(String parentCode);

    /**
     * 多条件分页查询字典
     * <p>
     * 支持按类型、状态、租户ID和关键字进行组合查询。
     * 关键字匹配字典名称和编码。
     * </p>
     *
     * @param type     字典类型（可选）
     * @param status   字典状态（可选）
     * @param tenantId 租户ID（可选）
     * @param keyword  搜索关键字（可选）
     * @param pageable 分页参数
     * @return 分页结果
     */
    @Query("SELECT d FROM Dictionary d WHERE " +
           "(:type IS NULL OR d.type = :type) AND " +
           "(:status IS NULL OR d.status = :status) AND " +
           "(:tenantId IS NULL OR d.tenantId = :tenantId) AND " +
           "(:keyword IS NULL OR d.name LIKE %:keyword% OR d.code LIKE %:keyword%)")
    Page<Dictionary> findByConditions(
        @Param("type") DictionaryType type,
        @Param("status") DictionaryStatus status,
        @Param("tenantId") Long tenantId,
        @Param("keyword") String keyword,
        Pageable pageable);

    /**
     * 检查指定编码的字典是否存在
     *
     * @param code 字典编码
     * @return 存在返回 true，否则返回 false
     */
    boolean existsByCode(String code);

    /**
     * 检查指定编码和租户ID的字典是否存在
     *
     * @param code     字典编码
     * @param tenantId 租户ID
     * @return 存在返回 true，否则返回 false
     */
    boolean existsByCodeAndTenantId(String code, Long tenantId);
}
