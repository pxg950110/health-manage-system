package com.health.usercenter.management.repository;

import com.health.usercenter.management.entity.DictLabItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DictLabItemRepository extends JpaRepository<DictLabItem, Long> {
    
    Optional<DictLabItem> findByLabCode(String labCode);
    
    Optional<DictLabItem> findByLoincCode(String loincCode);
    
    List<DictLabItem> findByLabCategory(String labCategory);
    
    List<DictLabItem> findByIsActiveTrue();
    
    @Query("SELECT l FROM DictLabItem l WHERE l.labCategory = :category AND l.isActive = true")
    List<DictLabItem> findActiveByCategory(@Param("category") String category);
    
    @Query("SELECT l FROM DictLabItem l WHERE l.labName LIKE %:keyword% OR l.labCode LIKE %:keyword% OR l.loincCode LIKE %:keyword%")
    List<DictLabItem> searchByKeyword(@Param("keyword") String keyword);
    
    @Query("SELECT DISTINCT l.labCategory FROM DictLabItem l WHERE l.isActive = true")
    List<String> findAllCategories();
    
    @Query("SELECT l FROM DictLabItem l WHERE l.specimenType = :specimenType AND l.isActive = true")
    List<DictLabItem> findBySpecimenType(@Param("specimenType") String specimenType);
    
    boolean existsByLabCode(String labCode);
}

