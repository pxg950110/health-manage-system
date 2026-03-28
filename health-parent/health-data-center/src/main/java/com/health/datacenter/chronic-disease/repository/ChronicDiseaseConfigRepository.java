package com.health.datacenter.chronicdisease.repository;

import com.health.datacenter.chronicdisease.entity.ChronicDiseaseConfig;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 专病配置 Repository
 */
@Repository
public interface ChronicDiseaseConfigRepository extends JpaRepository<ChronicDiseaseConfig, Long> {

    /**
     * 根据 configId 查找
     */
    Optional<ChronicDiseaseConfig> findByConfigId(String configId);

    /**
     * 根据 code 查找
     */
    Optional<ChronicDiseaseConfig> findByCode(String code);

    /**
     * 检查 code 是否存在
     */
    boolean existsByCode(String code);

    /**
     * 检查 code 是否存在（排除指定ID）
     */
    @Query("SELECT CASE WHEN COUNT(c) > 0 THEN true ELSE false END FROM ChronicDiseaseConfig c WHERE c.code = :code AND c.configId != :excludeId")
    boolean existsByCodeAndExcludeId(@Param("code") String code, @Param("excludeId") String excludeId);

    /**
     * 根据状态查找
     */
    List<ChronicDiseaseConfig> findByStatus(ChronicDiseaseConfig.ConfigStatus status);

    /**
     * 根据状态分页查找
     */
    Page<ChronicDiseaseConfig> findByStatus(ChronicDiseaseConfig.ConfigStatus status, Pageable pageable);

    /**
     * 查找已发布的配置
     */
    @Query("SELECT c FROM ChronicDiseaseConfig c WHERE c.status = 'PUBLISHED' ORDER BY c.name")
    List<ChronicDiseaseConfig> findPublishedConfigs();

    /**
     * 搜索配置
     */
    @Query("SELECT c FROM ChronicDiseaseConfig c WHERE " +
           "(:keyword IS NULL OR :keyword = '' OR c.name LIKE %:keyword% OR c.code LIKE %:keyword% OR c.description LIKE %:keyword%) AND " +
           "(:status IS NULL OR c.status = :status)")
    Page<ChronicDiseaseConfig> searchConfigs(
            @Param("keyword") String keyword,
            @Param("status") ChronicDiseaseConfig.ConfigStatus status,
            Pageable pageable);

    /**
     * 查找包含指定 ICD 前缀的配置
     * 使用 native query 查询 JSON 字段
     */
    @Query(value = "SELECT * FROM chronic_disease_config WHERE status = 'PUBLISHED' AND " +
           "patient_identification @> CAST(:jsonFilter AS jsonb)", nativeQuery = true)
    List<ChronicDiseaseConfig> findByIcdPrefix(@Param("jsonFilter") String jsonFilter);

    /**
     * 获取所有专病代码列表
     */
    @Query("SELECT c.code FROM ChronicDiseaseConfig c WHERE c.status = 'PUBLISHED'")
    List<String> findAllDiseaseCodes();

    /**
     * 统计配置数量
     */
    @Query("SELECT COUNT(c) FROM ChronicDiseaseConfig c WHERE c.status = :status")
    Long countByStatus(@Param("status") ChronicDiseaseConfig.ConfigStatus status);
}
