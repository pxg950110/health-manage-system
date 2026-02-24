package com.health.health.repository;

import com.health.health.entity.DiseaseComplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DiseaseComplicationRepository extends JpaRepository<DiseaseComplication, Long> {
    List<DiseaseComplication> findByDiseaseId(Long diseaseId);
}
