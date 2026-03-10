package com.health.usercenter.user.repository;

import com.health.usercenter.user.entity.UserDepartment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.PagingAndSortingRepository;

import java.util.List;
import java.util.Optional;

/**
 * 科室 Repository
 */
public interface DepartmentRepository extends
        JpaRepository<UserDepartment, Long>,
        JpaSpecificationExecutor<UserDepartment>,
        PagingAndSortingRepository<UserDepartment, Long> {

    /**
     * 根据编码查找科室
     */
    Optional<UserDepartment> findByCode(String code);

    /**
     * 根据名称查找科室
     */
    Optional<UserDepartment> findByName(String name);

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
    List<UserDepartment> findByParentId(Long parentId);

    /**
     * 根据类型查找
     */
    List<UserDepartment> findByType(String type);

    /**
     * 根据状态查找
     */
    List<UserDepartment> findByIsEnabled(Integer isEnabled);

    /**
     * 根据父科室ID和状态查找
     */
    List<UserDepartment> findByParentIdAndIsEnabled(Long parentId, Integer isEnabled);
}

