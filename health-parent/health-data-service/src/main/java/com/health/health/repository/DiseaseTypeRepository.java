package com.health.health.repository;

import com.health.health.entity.DiseaseType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DiseaseTypeRepository extends JpaRepository<DiseaseType, Long> {
    List<DiseaseType> findByCategory(String category);
    Optional<DiseaseType> findByIcdCode(String icdCode);
    List<DiseaseType> findByNameContaining(String name);
}
