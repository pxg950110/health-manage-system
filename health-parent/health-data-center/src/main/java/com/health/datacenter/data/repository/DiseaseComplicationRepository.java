package com.health.datacenter.data.repository;

import com.health.datacenter.data.entity.DiseaseComplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DiseaseComplicationRepository extends JpaRepository<DiseaseComplication, Long> {
    List<DiseaseComplication> findByDiseaseId(Long diseaseId);
}
