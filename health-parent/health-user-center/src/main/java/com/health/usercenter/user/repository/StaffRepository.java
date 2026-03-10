package com.health.usercenter.user.repository;

import com.health.usercenter.user.entity.Staff;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.PagingAndSortingRepository;

import java.util.List;
import java.util.Optional;

/**
 * 员工 Repository
 */
public interface StaffRepository extends
        JpaRepository<Staff, Long>,
        JpaSpecificationExecutor<Staff>,
        PagingAndSortingRepository<Staff, Long> {

    /**
     * 根据工号查找员工
     */
    Optional<Staff> findByEmployeeNo(String employeeNo);

    /**
     * 检查工号是否存在
     */
    boolean existsByEmployeeNo(String employeeNo);

    /**
     * 根据姓名查找员工
     */
    List<Staff> findByName(String name);

    /**
     * 根据科室ID查找员工
     */
    List<Staff> findByDepartmentId(Long departmentId);

    /**
     * 根据状态查找员工
     */
    List<Staff> findByIsActive(Integer isActive);

    /**
     * 根据科室ID和状态查找员工
     */
    List<Staff> findByDepartmentIdAndIsActive(Long departmentId, Integer isActive);

    /**
     * 根据职位查找员工
     */
    List<Staff> findByPosition(String position);

    /**
     * 根据职称查找员工
     */
    List<Staff> findByTitle(String title);
}

