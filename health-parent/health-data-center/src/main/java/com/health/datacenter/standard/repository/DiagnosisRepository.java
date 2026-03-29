package com.health.datacenter.standard.repository;

import com.health.datacenter.standard.entity.DictDiagnosisIcd10;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * ICD-10疾病诊断Repository
 */
@Repository
public interface DiagnosisRepository extends JpaRepository<DictDiagnosisIcd10, Long> {

    /**
     * 根据编码查询
     */
    List<DictDiagnosisIcd10> findByCodeContaining(String code);

    /**
     * 根据名称模糊查询
     */
    @Query("SELECT d FROM DictDiagnosisIcd10 d WHERE d.icdName LIKE %:name%")
    List<DictDiagnosisIcd10> findByIcdNameContaining(@Param("name") String name);

    /**
     * 根据中文名称模糊查询
     */
    @Query("SELECT d FROM DictDiagnosisIcd10 d WHERE d.icdNameEn LIKE %:nameEn%")
    List<DictDiagnosisIcd10> findByIcdNameEnContaining(@Param("nameEn") String nameEn);

    /**
     * 根据分类查询
     */
    List<DictDiagnosisIcd10> findByCategory(String category);

    /**
     * 统计总数
     */
    @Query("SELECT COUNT(d) FROM DictDiagnosisIcd10 d")
    Long countAll();

    /**
     * 分页查询
     */
    Page<DictDiagnosisIcd10> findAll(Pageable pageable);
}
