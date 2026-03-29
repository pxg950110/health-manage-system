package com.health.datacenter.standard.repository;

import com.health.datacenter.standard.entity.ClinicalGuideline;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 临床指南Repository
 */
@Repository
public interface GuidelineRepository extends JpaRepository<ClinicalGuideline, Long> {

    /**
     * 根据标题模糊查询
     */
    @Query("SELECT g FROM ClinicalGuideline g WHERE g.title LIKE %:title%")
    List<ClinicalGuideline> findByTitleContaining(@Param("title") String title);

    /**
     * 根据疾病类型查询
     */
    List<ClinicalGuideline> findByDiseaseType(String diseaseType);

    /**
     * 根据来源查询
     */
    List<ClinicalGuideline> findBySource(String source);

    /**
     * 统计总数
     */
    @Query("SELECT COUNT(g) FROM ClinicalGuideline g")
    Long countAll();

    /**
     * 分页查询
     */
    Page<ClinicalGuideline> findAll(Pageable pageable);
}
