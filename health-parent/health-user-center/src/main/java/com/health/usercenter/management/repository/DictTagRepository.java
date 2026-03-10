package com.health.usercenter.management.repository;

import com.health.usercenter.management.entity.DictTag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DictTagRepository extends JpaRepository<DictTag, Long> {
    
    Optional<DictTag> findByTagCode(String tagCode);
    
    List<DictTag> findByCategoryId(Long categoryId);
    
    List<DictTag> findByIsActiveTrueOrderBySortOrder();
    
    @Query("SELECT t FROM DictTag t WHERE t.categoryId = :categoryId AND t.isActive = true ORDER BY t.sortOrder")
    List<DictTag> findActiveByCategoryId(@Param("categoryId") Long categoryId);
    
    @Query("SELECT t FROM DictTag t WHERE t.dataSource = :dataSource AND t.isActive = true")
    List<DictTag> findByDataSource(@Param("dataSource") String dataSource);
    
    @Query("SELECT t FROM DictTag t WHERE t.tagName LIKE %:keyword% AND t.isActive = true")
    List<DictTag> searchByKeyword(@Param("keyword") String keyword);
    
    boolean existsByTagCode(String tagCode);
}

