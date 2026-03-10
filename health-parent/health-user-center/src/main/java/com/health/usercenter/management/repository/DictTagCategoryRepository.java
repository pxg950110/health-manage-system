package com.health.usercenter.management.repository;

import com.health.usercenter.management.entity.DictTagCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DictTagCategoryRepository extends JpaRepository<DictTagCategory, Long> {
    
    Optional<DictTagCategory> findByCategoryCode(String categoryCode);
    
    List<DictTagCategory> findByParentIdOrderBySortOrder(Long parentId);
    
    List<DictTagCategory> findByParentIdIsNullOrderBySortOrder();
    
    List<DictTagCategory> findByIsActiveTrueOrderBySortOrder();
    
    @Query("SELECT c FROM DictTagCategory c WHERE c.categoryType = :categoryType AND c.isActive = true ORDER BY c.sortOrder")
    List<DictTagCategory> findByCategoryType(String categoryType);
    
    boolean existsByCategoryCode(String categoryCode);
}

