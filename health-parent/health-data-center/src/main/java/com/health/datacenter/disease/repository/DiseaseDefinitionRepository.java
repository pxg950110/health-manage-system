package com.health.datacenter.disease.repository;

import com.health.datacenter.disease.entity.DiseaseDefinition;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 专病定义Repository
 */
@Repository
public interface DiseaseDefinitionRepository extends JpaRepository<DiseaseDefinition, Long> {

    Optional<DiseaseDefinition> findByDiseaseCode(String diseaseCode);

    List<DiseaseDefinition> findByCategory(String category);

    List<DiseaseDefinition> findByStatus(String status);

    Page<DiseaseDefinition> findByStatus(String status, Pageable pageable);

    List<DiseaseDefinition> findByStatusIn(List<String> statuses);

    boolean existsByDiseaseCode(String diseaseCode);

    @Query("SELECT d FROM DiseaseDefinition d WHERE d.diseaseName LIKE %:keyword% OR d.description LIKE %:keyword%")
    List<DiseaseDefinition> searchByKeyword(@Param("keyword") String keyword);

    @Query("SELECT d.category, COUNT(d) FROM DiseaseDefinition d GROUP BY d.category")
    List<Object[]> countGroupByCategory();

    @Query(value = "SELECT * FROM disease_definition WHERE :icdCode = ANY(string_to_array(replace(replace(icd10_codes, '[', ''), ']', ''), ','))", nativeQuery = true)
    List<DiseaseDefinition> findByIcd10Code(@Param("icdCode") String icdCode);
}
