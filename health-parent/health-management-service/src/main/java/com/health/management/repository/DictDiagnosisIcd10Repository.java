package com.health.management.repository;

import com.health.management.entity.DictDiagnosisIcd10;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DictDiagnosisIcd10Repository extends JpaRepository<DictDiagnosisIcd10, Long> {
    
    Optional<DictDiagnosisIcd10> findByIcdCode(String icdCode);
    
    List<DictDiagnosisIcd10> findByParentCode(String parentCode);
    
    List<DictDiagnosisIcd10> findByChapter(String chapter);
    
    List<DictDiagnosisIcd10> findByIsChronicTrue();
    
    List<DictDiagnosisIcd10> findByIsInfectiousTrue();
    
    @Query("SELECT d FROM DictDiagnosisIcd10 d WHERE d.isLeaf = true")
    List<DictDiagnosisIcd10> findAllLeafNodes();
    
    @Query("SELECT d FROM DictDiagnosisIcd10 d WHERE d.icdCode LIKE :prefix%")
    List<DictDiagnosisIcd10> findByCodePrefix(@Param("prefix") String prefix);
    
    @Query("SELECT d FROM DictDiagnosisIcd10 d WHERE d.icdName LIKE %:keyword% OR d.icdCode LIKE %:keyword%")
    List<DictDiagnosisIcd10> searchByKeyword(@Param("keyword") String keyword);
    
    @Query("SELECT d FROM DictDiagnosisIcd10 d WHERE d.chapter = :chapter ORDER BY d.icdCode")
    List<DictDiagnosisIcd10> findByChapterOrderByCode(@Param("chapter") String chapter);
    
    boolean existsByIcdCode(String icdCode);
}
