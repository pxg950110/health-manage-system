package com.health.usercenter.management.repository;

import com.health.usercenter.management.entity.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TagRepository extends JpaRepository<Tag, Long> {
    
    Optional<Tag> findByCode(String code);
    
    List<Tag> findByCategoryId(Long categoryId);
    
    List<Tag> findByIsActiveTrue();
    
    List<Tag> findByIsSystemTrue();
    
    @Query("SELECT t FROM Tag t WHERE " +
           "(:categoryId IS NULL OR t.categoryId = :categoryId) AND " +
           "(:keyword IS NULL OR LOWER(t.name) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
           "(:isActive IS NULL OR t.isActive = :isActive)")
    Page<Tag> searchTags(
        @Param("categoryId") Long categoryId,
        @Param("keyword") String keyword,
        @Param("isActive") Boolean isActive,
        Pageable pageable
    );
    
    @Query(value = "SELECT * FROM dict_tag WHERE jsonb_exists(applicable_to::jsonb, :entityType) AND is_active = true", nativeQuery = true)
    List<Tag> findByApplicableTo(@Param("entityType") String entityType);
    
    boolean existsByCode(String code);
    
    List<Tag> findByCategoryIdOrderByUsageCountDesc(Long categoryId);
}

