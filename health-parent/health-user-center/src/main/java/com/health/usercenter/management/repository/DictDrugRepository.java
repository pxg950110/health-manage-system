package com.health.usercenter.management.repository;

import com.health.usercenter.management.entity.DictDrug;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DictDrugRepository extends JpaRepository<DictDrug, Long> {
    
    Optional<DictDrug> findByDrugCode(String drugCode);
    
    List<DictDrug> findByDrugCategory(String drugCategory);
    
    List<DictDrug> findByDrugType(String drugType);
    
    List<DictDrug> findByIsActiveTrue();
    
    @Query("SELECT d FROM DictDrug d WHERE d.drugCategory = :category AND d.isActive = true")
    List<DictDrug> findActiveByCategory(@Param("category") String category);
    
    @Query("SELECT d FROM DictDrug d WHERE d.drugName LIKE %:keyword% OR d.genericName LIKE %:keyword% OR d.tradeName LIKE %:keyword% OR d.drugCode LIKE %:keyword%")
    List<DictDrug> searchByKeyword(@Param("keyword") String keyword);
    
    @Query("SELECT DISTINCT d.drugCategory FROM DictDrug d WHERE d.isActive = true")
    List<String> findAllCategories();
    
    @Query("SELECT d FROM DictDrug d WHERE d.isOtc = true AND d.isActive = true")
    List<DictDrug> findOtcDrugs();
    
    @Query("SELECT d FROM DictDrug d WHERE d.isAntibiotic = true AND d.isActive = true")
    List<DictDrug> findAntibiotics();
    
    @Query("SELECT d FROM DictDrug d WHERE d.isNarcotic = true AND d.isActive = true")
    List<DictDrug> findNarcoticDrugs();
    
    boolean existsByDrugCode(String drugCode);
}

