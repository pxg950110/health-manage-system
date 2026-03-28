package com.health.usercenter.management.repository;

import com.health.usercenter.management.entity.Terminology;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TerminologyRepository extends JpaRepository<Terminology, Long> {
    
    Optional<Terminology> findByCode(String code);
    
    List<Terminology> findByCategoryId(Long categoryId);
    
    Page<Terminology> findByCategoryId(Long categoryId, Pageable pageable);
    
    List<Terminology> findByIsActiveTrue();
    
    List<Terminology> findByIsStandardTrue();
    
    @Query("SELECT t FROM Terminology t WHERE " +
           "(:categoryId IS NULL OR t.categoryId = :categoryId) AND " +
           "(COALESCE(:keyword, '') = '' OR LOWER(t.name) LIKE LOWER(CONCAT('%', COALESCE(:keyword, ''), '%')) " +
           "OR LOWER(t.englishName) LIKE LOWER(CONCAT('%', COALESCE(:keyword, ''), '%')) " +
           "OR LOWER(t.code) LIKE LOWER(CONCAT('%', COALESCE(:keyword, ''), '%'))) AND " +
           "(:isActive IS NULL OR t.isActive = :isActive) ORDER BY t.name ASC")
    Page<Terminology> searchTerminologies(
        @Param("categoryId") Long categoryId,
        @Param("keyword") String keyword,
        @Param("isActive") Boolean isActive,
        Pageable pageable
    );
    
    @Query("SELECT t FROM Terminology t WHERE t.icdCode = :icdCode")
    Optional<Terminology> findByIcdCode(@Param("icdCode") String icdCode);
    
    boolean existsByCode(String code);
}

