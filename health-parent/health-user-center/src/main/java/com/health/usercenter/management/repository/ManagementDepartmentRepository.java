package com.health.usercenter.management.repository;

import com.health.usercenter.management.entity.ManagementDepartment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 管理模块-科室Repository
 * 重命名以避免与user模块的DepartmentRepository冲突
 */
@Repository
public interface ManagementDepartmentRepository extends JpaRepository<ManagementDepartment, Long> {
    
    Optional<ManagementDepartment> findByCode(String code);
    
    List<ManagementDepartment> findByIsActiveTrueOrderBySortOrderAsc();
    
    List<ManagementDepartment> findByParentIdOrderBySortOrderAsc(Long parentId);
    
    @Query("SELECT d FROM ManagementDepartment d WHERE " +
           "(:keyword IS NULL OR LOWER(d.deptName) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
           "(:isActive IS NULL OR d.isActive = :isActive)")
    List<ManagementDepartment> searchDepartments(
        @Param("keyword") String keyword,
        @Param("isActive") Boolean isActive
    );
    
    @Query("SELECT d FROM ManagementDepartment d WHERE d.parentId IS NULL AND d.isActive = true ORDER BY d.sortOrder")
    List<ManagementDepartment> findRootDepartments();
    
    boolean existsByCode(String code);
}
