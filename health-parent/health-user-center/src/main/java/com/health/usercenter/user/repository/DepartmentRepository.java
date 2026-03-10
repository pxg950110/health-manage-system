package com.health.usercenter.user.repository;

import com.health.usercenter.user.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.PagingAndSortingRepository;

import java.util.List;
import java.util.Optional;

/**
 * 科室 Repository
 */
public interface DepartmentRepository extends
        JpaRepository<Department, Long>,
        JpaSpecificationExecutor<Department>,
        PagingAndSortingRepository<Department, Long> {

    /**
     * 根据编码查找科室
     */
    Optional<Department> findByCode(String code);

    /**
     * 根据名称查找科室
     */
    Optional<Department> findByName(String name);

    /**
     * 检查编码是否存在
     */
    boolean existsByCode(String code);

    /**
     * 检查名称是否存在
     */
    boolean existsByName(String name);

    /**
     * 根据父科室ID查找
     */
    List<Department> findByParentId(Long parentId);

    /**
     * 根据类型查找
     */
    List<Department> findByType(String type);

    /**
     * 根据状态查找
     */
    List<Department> findByIsEnabled(Integer isEnabled);

    /**
     * 根据父科室ID和状态查找
     */
    List<Department> findByParentIdAndIsEnabled(Long parentId, Integer isEnabled);
}

