package com.health.usercenter.management.repository;

import com.health.usercenter.management.entity.SpecialDiseaseType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 专病类型配置 Repository
 */
@Repository
public interface SpecialDiseaseTypeRepository extends JpaRepository<SpecialDiseaseType, Long>, JpaSpecificationExecutor<SpecialDiseaseType> {

    /**
     * 根据专病编码查询
     */
    Optional<SpecialDiseaseType> findByDiseaseCode(String diseaseCode);

    /**
     * 根据状态查询列表
     */
    List<SpecialDiseaseType> findByStatusOrderBySortOrderAsc(String status);

    /**
     * 根据分类查询列表
     */
    List<SpecialDiseaseType> findByCategoryAndStatusOrderBySortOrderAsc(String category, String status);

    /**
     * 查询所有分类
     */
    @Query("SELECT DISTINCT t.category FROM SpecialDiseaseType t WHERE t.category IS NOT NULL AND t.status = :status ORDER BY t.category")
    List<String> findAllCategories(@Param("status") String status);

    /**
     * 根据名称模糊查询
     */
    List<SpecialDiseaseType> findByDiseaseNameContainingAndStatusOrderBySortOrderAsc(String diseaseName, String status);

    /**
     * 检查编码是否存在
     */
    boolean existsByDiseaseCode(String diseaseCode);

    /**
     * 检查编码是否存在(排除指定ID)
     */
    boolean existsByDiseaseCodeAndIdNot(String diseaseCode, Long id);

    /**
     * 统计指定状态的类型数量
     */
    long countByStatus(String status);

    /**
     * 根据ID列表查询
     */
    List<SpecialDiseaseType> findByIdIn(List<Long> ids);
}
