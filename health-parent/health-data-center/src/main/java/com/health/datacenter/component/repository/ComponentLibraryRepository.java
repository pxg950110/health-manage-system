package com.health.datacenter.component.repository;

import com.health.datacenter.component.entity.ComponentLibrary;
import com.health.datacenter.component.entity.ComponentLibrary.ComponentStatus;
import com.health.datacenter.component.entity.ComponentLibrary.ComponentType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 组件库数据访问层
 */
@Repository
public interface ComponentLibraryRepository extends JpaRepository<ComponentLibrary, Long> {

    /**
     * 根据组件代码查询
     */
    Optional<ComponentLibrary> findByComponentCode(String componentCode);

    /**
     * 根据状态查询
     */
    List<ComponentLibrary> findByStatus(ComponentStatus status);

    /**
     * 根据类型查询
     */
    List<ComponentLibrary> findByComponentType(ComponentType componentType);

    /**
     * 根据状态查询并按排序权重升序
     */
    List<ComponentLibrary> findByStatusOrderBySortOrderAsc(ComponentStatus status);

    /**
     * 根据疾病代码和状态查询
     */
    @Query("SELECT c FROM ComponentLibrary c WHERE :diseaseCode MEMBER OF c.diseaseCodes AND c.status = :status ORDER BY c.sortOrder ASC")
    List<ComponentLibrary> findByDiseaseCodeAndStatus(@Param("diseaseCode") String diseaseCode, @Param("status") ComponentStatus status);

    /**
     * 查询适用于指定疾病的所有组件（包括通用组件）
     */
    @Query("SELECT c FROM ComponentLibrary c WHERE (c.diseaseCodes IS NULL OR c.diseaseCodes IS EMPTY OR :diseaseCode MEMBER OF c.diseaseCodes) AND c.status = :status ORDER BY c.sortOrder ASC")
    List<ComponentLibrary> findAvailableForDisease(@Param("diseaseCode") String diseaseCode, @Param("status") ComponentStatus status);

    /**
     * 查询所有已发布的组件类型
     */
    @Query("SELECT DISTINCT c.componentType FROM ComponentLibrary c WHERE c.status = 'PUBLISHED'")
    List<ComponentType> findAllPublishedTypes();

    /**
     * 分页查询（按类型和状态筛选）
     */
    Page<ComponentLibrary> findByStatusAndComponentType(ComponentStatus status, ComponentType componentType, Pageable pageable);

    /**
     * 检查组件代码是否存在
     */
    boolean existsByComponentCode(String componentCode);

    /**
     * 根据状态分页查询（按排序权重升序）
     */
    Page<ComponentLibrary> findByStatus(ComponentStatus status, Pageable pageable);
}
