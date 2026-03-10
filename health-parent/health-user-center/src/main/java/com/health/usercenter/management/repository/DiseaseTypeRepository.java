package com.health.usercenter.management.repository;

import com.health.usercenter.management.entity.DiseaseType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DiseaseTypeRepository extends JpaRepository<DiseaseType, Long> {
    
    List<DiseaseType> findByStatusOrderBySortOrderAsc(Integer status);
    
    List<DiseaseType> findByCategoryAndStatusOrderBySortOrderAsc(String category, Integer status);
    
    @Query("SELECT DISTINCT d.category FROM DiseaseType d WHERE d.status = 1 ORDER BY d.category")
    List<String> findAllCategories();
}

