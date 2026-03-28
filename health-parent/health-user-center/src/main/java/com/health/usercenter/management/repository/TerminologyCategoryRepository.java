package com.health.usercenter.management.repository;

import com.health.usercenter.management.entity.TerminologyCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TerminologyCategoryRepository extends JpaRepository<TerminologyCategory, Long> {

    List<TerminologyCategory> findByParentIdIsNullOrderBySortOrderAsc();

    List<TerminologyCategory> findByParentIdOrderBySortOrderAsc(Long parentId);

    List<TerminologyCategory> findByIsActiveTrueOrderBySortOrderAsc();

    Optional<TerminologyCategory> findByCode(String code);

    boolean existsByCode(String code);

    @Query("SELECT c FROM TerminologyCategory c WHERE c.isActive = true ORDER BY c.sortOrder ASC")
    List<TerminologyCategory> findAllActiveOrderBySortOrder();

    @Query("SELECT COUNT(t) FROM Terminology t WHERE t.categoryId = :categoryId AND t.isActive = true")
    long countActiveTerminologiesByCategoryId(@Param("categoryId") Long categoryId);
}

