package com.health.management.repository;

import com.health.management.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DepartmentRepository extends JpaRepository<Department, Long> {
    
    Optional<Department> findByCode(String code);
    
    List<Department> findByIsActiveTrueOrderBySortOrderAsc();
    
    List<Department> findByParentIdOrderBySortOrderAsc(Long parentId);
    
    @Query("SELECT d FROM Department d WHERE " +
           "(:keyword IS NULL OR LOWER(d.name) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(d.shortName) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
           "(:isActive IS NULL OR d.isActive = :isActive)")
    List<Department> searchDepartments(
        @Param("keyword") String keyword,
        @Param("isActive") Boolean isActive
    );
    
    @Query("SELECT d FROM Department d WHERE d.parentId IS NULL AND d.isActive = true ORDER BY d.sortOrder")
    List<Department> findRootDepartments();
    
    boolean existsByCode(String code);
}
