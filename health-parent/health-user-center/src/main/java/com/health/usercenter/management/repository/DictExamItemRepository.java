package com.health.usercenter.management.repository;

import com.health.usercenter.management.entity.DictExamItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DictExamItemRepository extends JpaRepository<DictExamItem, Long> {
    
    Optional<DictExamItem> findByExamCode(String examCode);
    
    List<DictExamItem> findByExamCategory(String examCategory);
    
    List<DictExamItem> findByIsActiveTrue();
    
    @Query("SELECT e FROM DictExamItem e WHERE e.examCategory = :category AND e.isActive = true")
    List<DictExamItem> findActiveByCategory(@Param("category") String category);
    
    @Query("SELECT e FROM DictExamItem e WHERE e.examName LIKE %:keyword% OR e.examCode LIKE %:keyword%")
    List<DictExamItem> searchByKeyword(@Param("keyword") String keyword);
    
    @Query("SELECT DISTINCT e.examCategory FROM DictExamItem e WHERE e.isActive = true")
    List<String> findAllCategories();
    
    boolean existsByExamCode(String examCode);
}

