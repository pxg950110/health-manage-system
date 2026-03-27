package com.health.support.dictionary.repository;

import com.health.support.dictionary.entity.Dictionary;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 数据字典 Repository
 */
@Repository
public interface DictionaryRepository extends JpaRepository<Dictionary, Long> {

    /**
     * 根据代码查找字典
     */
    Optional<Dictionary> findByCode(String code);

    /**
     * 检查代码是否存在
     */
    boolean existsByCode(String code);

    /**
     * 根据类型查找字典列表
     */
    List<Dictionary> findByType(String type);

    /**
     * 根据状态查找字典列表
     */
    List<Dictionary> findByStatus(String status);

    /**
     * 根据租户ID查找字典列表
     */
    List<Dictionary> findByTenantId(Long tenantId);

    /**
     * 根据父字典代码查找子字典
     */
    List<Dictionary> findByParentCode(String parentCode);

    /**
     * 根据类型和状态查找
     */
    List<Dictionary> findByTypeAndStatus(String type, String status);

    /**
     * 多条件查询
     */
    @Query("SELECT d FROM Dictionary d WHERE " +
           "(:code IS NULL OR d.code LIKE %:code%) AND " +
           "(:name IS NULL OR d.name LIKE %:name%) AND " +
           "(:type IS NULL OR d.type = :type) AND " +
           "(:status IS NULL OR d.status = :status) AND " +
           "(:tenantId IS NULL OR d.tenantId = :tenantId) AND " +
           "(:parentCode IS NULL OR d.parentCode = :parentCode)")
    Page<Dictionary> search(
            @Param("code") String code,
            @Param("name") String name,
            @Param("type") String type,
            @Param("status") String status,
            @Param("tenantId") Long tenantId,
            @Param("parentCode") String parentCode,
            Pageable pageable);
}
