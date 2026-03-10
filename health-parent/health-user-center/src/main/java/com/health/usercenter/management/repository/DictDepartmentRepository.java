package com.health.usercenter.management.repository;

import com.health.usercenter.management.entity.DictDepartment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DictDepartmentRepository extends JpaRepository<DictDepartment, Long> {
    
    Optional<DictDepartment> findByDeptCode(String deptCode);
    
    List<DictDepartment> findByParentIdOrderBySortOrder(Long parentId);
    
    List<DictDepartment> findByParentIdIsNullOrderBySortOrder();
    
    List<DictDepartment> findByDeptType(String deptType);
    
    List<DictDepartment> findByIsActiveTrueOrderBySortOrder();
    
    @Query("SELECT d FROM DictDepartment d WHERE d.isActive = true AND d.deptType = :deptType ORDER BY d.sortOrder")
    List<DictDepartment> findActiveByDeptType(@Param("deptType") String deptType);
    
    @Query("SELECT d FROM DictDepartment d WHERE d.isActive = true AND d.isClinical = true ORDER BY d.sortOrder")
    List<DictDepartment> findClinicalDepartments();
    
    @Query("SELECT d FROM DictDepartment d WHERE d.deptName LIKE %:keyword% AND d.isActive = true")
    List<DictDepartment> searchByKeyword(@Param("keyword") String keyword);
    
    boolean existsByDeptCode(String deptCode);
}

