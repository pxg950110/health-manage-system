package com.health.usercenter.management.repository;

import com.health.usercenter.management.entity.DictStaff;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DictStaffRepository extends JpaRepository<DictStaff, Long> {
    
    Optional<DictStaff> findByStaffCode(String staffCode);
    
    List<DictStaff> findByDepartmentId(Long departmentId);
    
    // 使用 employmentType 替代 staffType
    List<DictStaff> findByEmploymentType(String employmentType);
    
    List<DictStaff> findByIsActiveTrue();
    
    @Query("SELECT s FROM DictStaff s WHERE s.departmentId = :deptId AND s.isActive = true")
    List<DictStaff> findActiveByDepartmentId(@Param("deptId") Long deptId);
    
    @Query("SELECT s FROM DictStaff s WHERE s.employmentType = :staffType AND s.isActive = true")
    List<DictStaff> findActiveByStaffType(@Param("staffType") String staffType);
    
    @Query("SELECT s FROM DictStaff s WHERE s.name LIKE %:keyword% AND s.isActive = true")
    List<DictStaff> searchByKeyword(@Param("keyword") String keyword);
    
    @Query("SELECT s FROM DictStaff s WHERE s.isExpert = true AND s.isActive = true")
    List<DictStaff> findExperts();
    
    boolean existsByStaffCode(String staffCode);
}

